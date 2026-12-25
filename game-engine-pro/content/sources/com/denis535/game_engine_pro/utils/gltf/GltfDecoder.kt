package com.denis535.game_engine_pro.utils.gltf

import kotlinx.cinterop.*
import libs.cgltf.*
import platform.posix.*

public object GltfDecoder {

    private val SupportedExtensions = setOf(
//        "KHR_texture_basisu",
        "KHR_mesh_quantization",

        "KHR_materials_unlit",
        "KHR_materials_emissive_strength",
        "KHR_materials_ior",
        "KHR_materials_specular",
        "KHR_materials_anisotropy",
        "KHR_lights_punctual",

//        "EXT_mesh_gpu_instancing",
    )

    @OptIn(ExperimentalForeignApi::class)
    public fun DecodeScene(data: UByteArray, path: String?, reader: (uri: String) -> UByteArray) {
        val readerStableRef = StableRef.create(reader)
        try {
            memScoped {
                val options = this.alloc<cgltf_options>()
                options.file.read = staticCFunction(::ReadCallback)
                options.file.release = staticCFunction(::ReleaseCallback)
                options.file.user_data = readerStableRef.asCPointer()
                data.usePinned { data ->
                    val gltf = this.alloc<CPointerVar<cgltf_data>>()
                    check(cgltf_parse(options.ptr, data.addressOf(0), data.get().size.convert(), gltf.ptr) == cgltf_result.cgltf_result_success) { "Can not decode model" }
                    try {
                        check(cgltf_load_buffers(options.ptr, gltf.value, path) == cgltf_result.cgltf_result_success) { "Can not decode model" }
                        check(cgltf_validate(gltf.value) == cgltf_result.cgltf_result_success) { "Can not decode model" }
                        this@GltfDecoder.Validate(gltf.pointed!!)
                        this@GltfDecoder.GetScene(gltf.pointed!!.scene!!.pointed)
                    } finally {
                        cgltf_free(gltf.value) // до того, как data будет откреплён
                    }
                }
            }
        } finally {
            readerStableRef.dispose()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun Validate(gltf: cgltf_data) {
        val asset = gltf.asset
        val version = asset.version?.toKString()
        val minVersion = asset.min_version?.toKString()
        val generator = asset.generator?.toKString()
        val copyright = asset.copyright?.toKString()
        for (i in 0 until gltf.extensions_used_count.toInt()) {
            val extension = gltf.extensions_used!![i]?.toKString()
        }
        for (i in 0 until gltf.extensions_required_count.toInt()) {
            val extension = gltf.extensions_required!![i]?.toKString()
            require(extension in this.SupportedExtensions) { "Extension is not supported: $extension" }
        }
//        for (i in 0 until gltf.variants_count.toInt()) {
//            val variant = gltf.variants!![i].name?.toKString()
//        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetScene(scene: cgltf_scene): Scene {
        val name = scene.name?.toKString()
        val roots = List(scene.nodes_count.toInt()) {
            val root = scene.nodes!![it]
            this.GetNode(root!!.pointed)
        }
        return Scene(name, roots)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetNode(node: cgltf_node): Node {
        val name = node.name?.toKString()
        val translation = if (node.has_translation != 0) {
            node.translation.let { Float3(it[0], it[1], it[2]) }
        } else {
            null
        }
        val rotation = if (node.has_rotation != 0) {
            node.rotation.let { Float4(it[0], it[1], it[2], it[3]) }
        } else {
            null
        }
        val scale = if (node.has_scale != 0) {
            node.scale.let { Float3(it[0], it[1], it[2]) }
        } else {
            null
        }
        val matrix = if (node.has_matrix != 0) {
            node.matrix.let { Float16(it[0], it[1], it[2], it[3], it[4], it[5], it[6], it[7], it[8], it[9], it[10], it[11], it[12], it[13], it[14], it[15]) }
        } else {
            null
        }
        val mesh = node.mesh?.let { this.GetMesh(it.pointed) }
        val meshMorphTargetWeights = if (node.weights_count > 0UL) {
            FloatArray(node.weights_count.toInt()) { node.weights!![it] }
        } else {
            null
        }
//        if (node.has_mesh_gpu_instancing != 0) {
//            val instancing = node.mesh_gpu_instancing
//            val meshInstancingAttributes = List(instancing.attributes_count.toInt()) {
//            }
//        }
        val skin = node.skin?.let { this.GetSkin(it.pointed) }
        val camera = node.camera?.let { this.GetCamera(it.pointed) }
        val light = node.light?.let { this.GetLight(it.pointed) }
        val children = List(node.children_count.toInt()) { this.GetNode(node.children!![it]!!.pointed) }
        return Node(
            name,
            translation,
            rotation,
            scale,
            matrix,
            mesh,
            meshMorphTargetWeights,
            skin,
            camera,
            light,
            children
        )
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetMesh(mesh: cgltf_mesh): Mesh {
        val name = mesh.name?.toKString()
        val primitives = List(mesh.primitives_count.toInt()) {
            val primitive = mesh.primitives!![it]
            val type = when (primitive.type) {
                cgltf_primitive_type.cgltf_primitive_type_points -> PrimitiveType.Points
                cgltf_primitive_type.cgltf_primitive_type_lines -> PrimitiveType.Lines
                cgltf_primitive_type.cgltf_primitive_type_line_loop -> PrimitiveType.LineLoop
                cgltf_primitive_type.cgltf_primitive_type_line_strip -> PrimitiveType.LineStrip
                cgltf_primitive_type.cgltf_primitive_type_triangles -> PrimitiveType.Triangles
                cgltf_primitive_type.cgltf_primitive_type_triangle_strip -> PrimitiveType.TriangleStrip
                cgltf_primitive_type.cgltf_primitive_type_triangle_fan -> PrimitiveType.TriangleFan
                else -> error("Primitive is not supported: ${primitive.type}")
            }
            val vertexAttributes = List(primitive.attributes_count.toInt()) {
                this.GetVertexAttribute(primitive.attributes!![it])
            }
            val vertexMorphTargets = List(primitive.targets_count.toInt()) {
                val target = primitive.targets!![it]
                val vertexAttributes = List(target.attributes_count.toInt()) {
                    this.GetVertexMorphTargetAttribute(target.attributes!![it])
                }
                VertexMorphTarget(vertexAttributes)
            }
            val indices = primitive.indices?.let { accessor -> GetIndices(accessor.pointed) }
            val material = primitive.material?.let { this.GetMaterial(it.pointed) }
//            val mappings = List(primitive.mappings_count.toInt()) {
//                val material = primitive.mappings!![it].material
//                val variant = primitive.mappings!![it].variant.toInt()
//            }
            Primitive(type, vertexAttributes, vertexMorphTargets, indices, material)
        }
        val morphTargetNames = if (mesh.target_names_count > 0UL) {
            List(mesh.target_names_count.toInt()) { mesh.target_names!![it]!!.toKString() }
        } else {
            null
        }
        val morphTargetWeights = if (mesh.weights_count > 0UL) {
            FloatArray(mesh.weights_count.toInt()) { mesh.weights!![it] }
        } else {
            null
        }
        return Mesh(name, primitives, morphTargetNames, morphTargetWeights)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetVertexAttribute(attribute: cgltf_attribute): VertexAttribute {
        val name = attribute.name?.toKString()
        val type = attribute.type
        when (type) {
            cgltf_attribute_type.cgltf_attribute_type_position -> {
                val positions = GetFloats(attribute.data!!.pointed)
                return VertexAttribute.Positions(name, positions)
            }
            cgltf_attribute_type.cgltf_attribute_type_normal -> {
                val normals = GetFloats(attribute.data!!.pointed)
                return VertexAttribute.Normals(name, normals)
            }
            cgltf_attribute_type.cgltf_attribute_type_tangent -> {
                val tangents = GetFloats(attribute.data!!.pointed)
                return VertexAttribute.Tangents(name, tangents)
            }
            cgltf_attribute_type.cgltf_attribute_type_color -> {
                val colors = GetFloats(attribute.data!!.pointed)
                val index = attribute.index
                return VertexAttribute.Colors(name, colors, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_texcoord -> {
                val texCoords = GetFloats(attribute.data!!.pointed)
                val index = attribute.index
                return VertexAttribute.TexCoords(name, texCoords, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_joints -> {
                val joints = GetUInts(attribute.data!!.pointed)
                val index = attribute.index
                return VertexAttribute.Joints(name, joints, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_weights -> {
                val jointWeights = GetFloats(attribute.data!!.pointed)
                val index = attribute.index
                return VertexAttribute.JointWeights(name, jointWeights, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_custom -> {
                val data = GetFloats(attribute.data!!.pointed)
                return VertexAttribute.CustomData(name, data)
            }
            else -> {
                error("VertexAttribute is not supported: $type")
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetVertexMorphTargetAttribute(attribute: cgltf_attribute): VertexMorphTargetAttribute {
        val name = attribute.name?.toKString()
        val type = attribute.type
        when (type) {
            cgltf_attribute_type.cgltf_attribute_type_position -> {
                val positions = GetFloats(attribute.data!!.pointed)
                return VertexMorphTargetAttribute.Positions(name, positions)
            }
            cgltf_attribute_type.cgltf_attribute_type_normal -> {
                val normals = GetFloats(attribute.data!!.pointed)
                return VertexMorphTargetAttribute.Normals(name, normals)
            }
            cgltf_attribute_type.cgltf_attribute_type_tangent -> {
                val tangents = GetFloats(attribute.data!!.pointed)
                return VertexMorphTargetAttribute.Tangents(name, tangents)
            }
            cgltf_attribute_type.cgltf_attribute_type_custom -> {
                val data = GetFloats(attribute.data!!.pointed)
                return VertexMorphTargetAttribute.CustomData(name, data)
            }
            else -> {
                error("VertexMorphTargetAttribute is not supported: $type")
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetSkin(skin: cgltf_skin): Skin {
        val name = skin.name?.toKString()
        val skeleton = skin.skeleton?.let {
            this.GetNode(it.pointed)
        }
        val joints = List(skin.joints_count.toInt()) {
            this.GetNode(skin.joints!![it]!!.pointed)
        }
        val inverseBindMatrices = skin.inverse_bind_matrices?.let { accessor ->
            val floats = GetFloats(accessor.pointed)
            List(joints.size) {
                Float16(
                    floats[it * 16 + 0], floats[it * 16 + 1], floats[it * 16 + 2], floats[it * 16 + 3],
                    floats[it * 16 + 4], floats[it * 16 + 5], floats[it * 16 + 6], floats[it * 16 + 7],
                    floats[it * 16 + 8], floats[it * 16 + 9], floats[it * 16 + 10], floats[it * 16 + 11],
                    floats[it * 16 + 12], floats[it * 16 + 13], floats[it * 16 + 14], floats[it * 16 + 15],
                )
            }
        }
        return Skin(name, skeleton, joints, inverseBindMatrices)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetCamera(camera: cgltf_camera): Camera {
        val name = camera.name?.toKString()
        val type = camera.type
        when (type) {
            cgltf_camera_type.cgltf_camera_type_orthographic -> {
                val orthographic = camera.data.orthographic
                val xmag = orthographic.xmag
                val ymag = orthographic.ymag
                val znear = orthographic.znear
                val zfar = orthographic.zfar
                return OrthographicCamera(name, xmag, ymag, znear, zfar)
            }
            cgltf_camera_type.cgltf_camera_type_perspective -> {
                val perspective = camera.data.perspective
                val yfov = perspective.yfov
                val aspect = if (perspective.has_aspect_ratio != 0) perspective.aspect_ratio else null
                val znear = perspective.znear
                val zfar = if (perspective.has_zfar != 0) perspective.zfar else null
                return PerspectiveCamera(name, yfov, aspect, znear, zfar)
            }
            else -> {
                error("Camera is not supported: $type")
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetLight(light: cgltf_light): Light {
        val name = light.name?.toKString()
        val type = light.type
        when (type) {
            cgltf_light_type.cgltf_light_type_point -> {
                return PointLight(
                    name,
                    light.color.let { Float3(it[0], it[1], it[2]) },
                    light.intensity,
                    if (light.range > 0f) light.range else null,
                )
            }
            cgltf_light_type.cgltf_light_type_spot -> {
                return SpotLight(
                    name,
                    light.color.let { Float3(it[0], it[1], it[2]) },
                    light.intensity,
                    if (light.range > 0f) light.range else null,
                    light.spot_inner_cone_angle,
                    light.spot_outer_cone_angle,
                )
            }
            cgltf_light_type.cgltf_light_type_directional -> {
                return DirectionalLight(
                    name,
                    light.color.let { Float3(it[0], it[1], it[2]) },
                    light.intensity,
                )
            }
            else -> {
                error("Light is not supported: $type")
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetMaterial(material: cgltf_material): Material {
        val name = material.name?.toKString()

        val isUnlit = material.unlit != 0
        val isDoubleSided = material.double_sided != 0

        val alphaMode = when (material.alpha_mode) {
            cgltf_alpha_mode.cgltf_alpha_mode_opaque -> AlphaMode.Opaque
            cgltf_alpha_mode.cgltf_alpha_mode_mask -> AlphaMode.Mask
            cgltf_alpha_mode.cgltf_alpha_mode_blend -> AlphaMode.Blend
            else -> error("AlphaMode is not supported: ${material.alpha_mode}")
        }
        val alphaCutOff = material.alpha_cutoff

        val pbrMetallicRoughness = run {
            val pbr = material.pbr_metallic_roughness
            val baseColor = pbr.base_color_factor.let { Float4(it[0], it[1], it[2], it[3]) }
            val baseColorTexture = pbr.base_color_texture.let { this.GetTextureView(it) }
            val metallic = pbr.metallic_factor
            val roughness = pbr.roughness_factor
            val metallicRoughnessTexture = pbr.metallic_roughness_texture.let { this.GetTextureView(it) }
            PbrMetallicRoughness(baseColor, baseColorTexture, metallic, roughness, metallicRoughnessTexture)
        }

        val normalTexture = material.normal_texture.let { this.GetNormalTextureView(it) }
        val occlusionTexture = material.occlusion_texture.let { this.GetOcclusionTextureView(it) }

        val emissive = run {
            val color = material.emissive_factor.let { Float3(it[0], it[1], it[2]) }
            val colorTexture = material.emissive_texture.let { this.GetTextureView(it) }
            val strength = if (material.has_emissive_strength != 0) {
                material.emissive_strength.emissive_strength
            } else {
                null
            }
            Emissive(color, colorTexture, strength)
        }

        val ior = if (material.has_ior != 0) {
            material.ior.ior
        } else {
            null
        }
        val specular = if (material.has_specular != 0) {
            val specular = material.specular
            val value = specular.specular_factor
            val texture = specular.specular_texture.let { this.GetTextureView(it) }
            val color = specular.specular_color_factor.let { Float3(it[0], it[1], it[2]) }
            val colorTexture = specular.specular_color_texture.let { this.GetTextureView(it) }
            Specular(value, texture, color, colorTexture)
        } else {
            null
        }
        val anisotropy = if (material.has_anisotropy != 0) {
            val anisotropy = material.anisotropy
            val strength = anisotropy.anisotropy_strength
            val rotation = anisotropy.anisotropy_rotation
            val texture = anisotropy.anisotropy_texture.let { this.GetTextureView(it) }
            Anisotropy(strength, rotation, texture)
        } else {
            null
        }

        return Material(
            name,
            isUnlit,
            isDoubleSided,
            alphaMode,
            alphaCutOff,
            pbrMetallicRoughness,
            normalTexture,
            occlusionTexture,
            emissive,
            ior,
            specular,
            anisotropy,
        )
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetTexture(texture: cgltf_texture): Texture {
        val image = texture.image?.let { this.GetImage(it.pointed) }
        val sampler = texture.sampler?.let { this.GetSampler(it.pointed) }
        return Texture(image, sampler)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetTextureView(textureView: cgltf_texture_view): TextureView {
        val texture = textureView.texture?.let { this.GetTexture(it.pointed) }
        val texCoordsIndex = textureView.texcoord.toInt()
        return TextureView(texture, texCoordsIndex)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetNormalTextureView(textureView: cgltf_texture_view): NormalTextureView {
        val texture = textureView.texture?.let { this.GetTexture(it.pointed) }
        val texCoordsIndex = textureView.texcoord.toInt()
        val scale = textureView.scale
        return NormalTextureView(texture, texCoordsIndex, scale)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetOcclusionTextureView(textureView: cgltf_texture_view): OcclusionTextureView {
        val texture = textureView.texture?.let { this.GetTexture(it.pointed) }
        val texCoordsIndex = textureView.texcoord.toInt()
        val strength = textureView.scale
        return OcclusionTextureView(texture, texCoordsIndex, strength)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetImage(image: cgltf_image): Image {
        val name = image.name?.toKString()
        val mimeType = image.mime_type?.toKString()
        val data = image.buffer_view?.let { view ->
            cgltf_buffer_view_data(view)?.readBytes(view.pointed.size.toInt())
        }
        val uri = image.uri?.toKString()
        return Image(name, mimeType, data, uri)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetSampler(sampler: cgltf_sampler): Sampler {
        val wrapU = when (sampler.wrap_s) {
            cgltf_wrap_mode_clamp_to_edge -> Sampler.Wrap.ClampToEdge
            cgltf_wrap_mode_repeat -> Sampler.Wrap.Repeat
            cgltf_wrap_mode_mirrored_repeat -> Sampler.Wrap.MirroredRepeat
            else -> error("WrapU is not supported: ${sampler.wrap_s}")
        }
        val wrapV = when (sampler.wrap_t) {
            cgltf_wrap_mode_clamp_to_edge -> Sampler.Wrap.ClampToEdge
            cgltf_wrap_mode_repeat -> Sampler.Wrap.Repeat
            cgltf_wrap_mode_mirrored_repeat -> Sampler.Wrap.MirroredRepeat
            else -> error("WrapV is not supported: ${sampler.wrap_t}")
        }
        val minFilter = when (sampler.min_filter) {
            cgltf_filter_type_undefined -> null
            cgltf_filter_type_linear -> Sampler.Filter.Linear
            cgltf_filter_type_linear_mipmap_linear -> Sampler.Filter.LinearMipmapLinear
            cgltf_filter_type_linear_mipmap_nearest -> Sampler.Filter.LinearMipmapNearest
            cgltf_filter_type_nearest -> Sampler.Filter.Nearest
            cgltf_filter_type_nearest_mipmap_linear -> Sampler.Filter.NearestMipmapLinear
            cgltf_filter_type_nearest_mipmap_nearest -> Sampler.Filter.NearestMipmapNearest
            else -> error("MinFilter is not supported: ${sampler.min_filter}")
        }
        val magFilter = when (sampler.mag_filter) {
            cgltf_filter_type_undefined -> null
            cgltf_filter_type_linear -> Sampler.Filter.Linear
            cgltf_filter_type_nearest -> Sampler.Filter.Nearest
            else -> error("MagFilter is not supported: ${sampler.mag_filter}")
        }
        return Sampler(wrapU, wrapV, minFilter, magFilter)
    }

//    @OptIn(ExperimentalForeignApi::class)
//    private fun GetAnimation(animation: cgltf_animation) {
//        val name = animation.name?.toKString()
//        val frames = List(animation.samplers_count.toInt()) {
//            val frame = animation.samplers!![it]
//            val interpolation = frame.interpolation
//            val keys = GetFloats(frame.input!!.pointed)
//            val values = GetFloats(frame.output!!.pointed)
//        }
//        val channels = List(animation.channels_count.toInt()) {
//            val channel = animation.channels!![it]
//            val frame = channel.sampler
//            val targetNode = channel.target_node
//            val targetPath = channel.target_path
//            when (targetPath) {
//                cgltf_animation_path_type.cgltf_animation_path_type_translation -> {
//                }
//                cgltf_animation_path_type.cgltf_animation_path_type_rotation -> {
//                }
//                cgltf_animation_path_type.cgltf_animation_path_type_scale -> {
//                }
//                cgltf_animation_path_type.cgltf_animation_path_type_weights -> {
//                }
//                else -> {}
//            }
//        }
//    }

}

@OptIn(ExperimentalForeignApi::class)
private fun ReadCallback(
    memory: CPointer<cgltf_memory_options>?,
    file: CPointer<cgltf_file_options>?,
    path: CPointer<ByteVar>?,
    size: CPointer<ULongVar>?,
    data: CPointer<COpaquePointerVar>?,
): cgltf_result {
    try {
        val reader = file!!.pointed.user_data!!.asStableRef<(String) -> UByteArray>().get()
        val data2 = reader(path!!.toKString())
        if (data2.isEmpty() || data2.size.toULong() < size!!.pointed.value) {
            return cgltf_result.cgltf_result_data_too_short
        } else {
            val data3 = nativeHeap.allocArray<ByteVar>(data2.size)
            data2.usePinned { result -> memcpy(data3, result.addressOf(0), result.get().size.convert()) }
            size.pointed.value = data2.size.convert()
            data!!.pointed.value = data3
            return cgltf_result.cgltf_result_success
        }
    } catch (e: Throwable) {
        return cgltf_result.cgltf_result_file_not_found
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReleaseCallback(
    memory: CPointer<cgltf_memory_options>?,
    file: CPointer<cgltf_file_options>?,
    data: COpaquePointer?,
) {
    nativeHeap.free(data.rawValue)
}

@OptIn(ExperimentalForeignApi::class)
private fun GetUInts(accessor: cgltf_accessor): UIntArray {
    val componentsCount = cgltf_num_components(accessor.type).toInt()
    val result = UIntArray(accessor.count.toInt() * componentsCount)
    if (result.isNotEmpty()) {
        result.usePinned { result ->
            for (i in 0 until accessor.count.toInt()) {
                if (cgltf_accessor_read_uint(accessor.ptr, i.convert(), result.addressOf(i * componentsCount), componentsCount.convert()) == 0) error("Can not get uint array")
            }
        }
    }
    return result
}

@OptIn(ExperimentalForeignApi::class)
private fun GetFloats(accessor: cgltf_accessor): FloatArray {
    val componentsCount = cgltf_num_components(accessor.type).toInt()
    val result = FloatArray(accessor.count.toInt() * componentsCount)
    if (result.isNotEmpty()) {
        val count = result.usePinned { result ->
            cgltf_accessor_unpack_floats(accessor.ptr, result.addressOf(0), result.get().size.convert())
        }
        check(count.toInt() == result.size) { "Can not get float array" }
    }
    return result
}

@OptIn(ExperimentalForeignApi::class)
private fun GetIndices(accessor: cgltf_accessor): UIntArray {
    val result = UIntArray(accessor.count.toInt())
    if (result.isNotEmpty()) {
        val count = result.usePinned { result ->
            cgltf_accessor_unpack_indices(accessor.ptr, result.addressOf(0), UInt.SIZE_BYTES.convert(), result.get().size.convert())
        }
        check(count.toInt() == result.size) { "Can not get indices" }
    }
    return result
}

public class Scene(
    public val Name: String?,
    public val Roots: List<Node>,
)

public class Node(
    public val Name: String?,
    public val Translation: Float3?,
    public val Rotation: Float4?,
    public val Scale: Float3?,
    public val Matrix: Float16?,
    public val Mesh: Mesh?,
    public val MeshMorphTargetWeights: FloatArray?,
    public val Skin: Skin?,
    public val Camera: Camera?,
    public val Light: Light?,
    public val Children: List<Node>,
)

public class Mesh(
    public val Name: String?,
    public val Primitives: List<Primitive>,
    public val MorphTargetNames: List<String>?,
    public val MorphTargetWeights: FloatArray?,
)

public class Primitive(
    public val Type: PrimitiveType,
    public val VertexAttributes: List<VertexAttribute>,
    public val VertexMorphTargets: List<VertexMorphTarget>?,
    public val Indices: UIntArray?,
    public val Material: Material?,
)

public enum class PrimitiveType {
    Points,
    Lines,
    LineLoop,
    LineStrip,
    Triangles,
    TriangleStrip,
    TriangleFan,
}

public sealed class VertexAttribute(
    public val Name: String?,
) {
    public class Positions(
        name: String?,
        public val Positions: FloatArray,
    ) : VertexAttribute(name)

    public class Normals(
        name: String?,
        public val Normals: FloatArray,
    ) : VertexAttribute(name)

    public class Tangents(
        name: String?,
        public val Tangents: FloatArray,
    ) : VertexAttribute(name)

    public class Colors(
        name: String?,
        public val Colors: FloatArray,
        public val Index: Int,
    ) : VertexAttribute(name)

    public class TexCoords(
        name: String?,
        public val TexCoords: FloatArray,
        public val Index: Int,
    ) : VertexAttribute(name)

    public class Joints(
        name: String?,
        public val Joints: UIntArray,
        public val Index: Int,
    ) : VertexAttribute(name)

    public class JointWeights(
        name: String?,
        public val JointWeights: FloatArray,
        public val Index: Int,
    ) : VertexAttribute(name)

    public class CustomData(
        name: String?,
        public val Data: FloatArray,
    ) : VertexAttribute(name)
}

public class VertexMorphTarget(
    public val VertexAttributes: List<VertexMorphTargetAttribute>,
)

public sealed class VertexMorphTargetAttribute(
    public val Name: String?,
) {
    public class Positions(
        name: String?,
        public val Positions: FloatArray,
    ) : VertexMorphTargetAttribute(name)

    public class Normals(
        name: String?,
        public val Normals: FloatArray,
    ) : VertexMorphTargetAttribute(name)

    public class Tangents(
        name: String?,
        public val Tangents: FloatArray,
    ) : VertexMorphTargetAttribute(name)

    public class CustomData(
        name: String?,
        public val Data: FloatArray,
    ) : VertexMorphTargetAttribute(name)
}

public class Skin(
    public val Name: String?,
    public val Skeleton: Node?,
    public val Joints: List<Node>,
    public val InverseBindMatrices: List<Float16>?,
)

public sealed class Camera(
    public val Name: String?,
)

public class OrthographicCamera(
    name: String?,
    public val XMag: Float,
    public val YMag: Float,
    public val ZNear: Float,
    public val ZFar: Float,
) : Camera(name)

public class PerspectiveCamera(
    name: String?,
    public val YFov: Float,
    public val AspectRatio: Float?,
    public val ZNear: Float,
    public val ZFar: Float?,
) : Camera(name)

public sealed class Light(
    public val Name: String?,
    public val Color: Float3,
    public val Intensity: Float,
)

public class PointLight(
    name: String?,
    color: Float3,
    intensity: Float,
    public val Range: Float?,
) : Light(name, color, intensity)

public class SpotLight(
    name: String?,
    color: Float3,
    intensity: Float,
    public val Range: Float?,
    public val InnerConeAngle: Float,
    public val OuterConeAngle: Float,
) : Light(name, color, intensity)

public class DirectionalLight(
    name: String?,
    color: Float3,
    intensity: Float,
) : Light(name, color, intensity)

public class Material(
    public val Name: String?,
    public val IsUnlit: Boolean,
    public val IsDoubleSided: Boolean,
    public val AlphaMode: AlphaMode,
    public val AlphaCutOff: Float,
    public val PbrMetallicRoughness: PbrMetallicRoughness,
    public val NormalTexture: NormalTextureView?,
    public val OcclusionTexture: OcclusionTextureView?,
    public val Emissive: Emissive?,
    public val Ior: Float?,
    public val Specular: Specular?,
    public val Anisotropy: Anisotropy?,
)

public enum class AlphaMode {
    Opaque,
    Mask,
    Blend,
}

public class PbrMetallicRoughness(
    public val BaseColor: Float4,
    public val BaseColorTexture: TextureView?,
    public val Metallic: Float,
    public val Roughness: Float,
    public val MetallicRoughnessTexture: TextureView?,
)

public class Emissive(
    public val Color: Float3,
    public val ColorTexture: TextureView?,
    public val Strength: Float?,
)

public class Specular(
    public val Value: Float,
    public val Texture: TextureView?,
    public val Color: Float3,
    public val ColorTexture: TextureView?,
)

public class Anisotropy(
    public val Strength: Float,
    public val Rotation: Float,
    public val Texture: TextureView?,
)

public class Texture(
    public val Image: Image?,
    public val Sampler: Sampler?,
)

public class TextureView(
    public val Texture: Texture?,
    public val TexCoordsIndex: Int,
)

public class NormalTextureView(
    public val Texture: Texture?,
    public val TexCoordsIndex: Int,
    public val Scale: Float,
)

public class OcclusionTextureView(
    public val Texture: Texture?,
    public val TexCoordsIndex: Int,
    public val Strength: Float,
)

public class Image(
    public val Name: String?,
    public val MimeType: String?,
    public val Data: ByteArray?,
    public val Uri: String?,
)

public class Sampler(
    public val WrapU: Wrap,
    public val WrapV: Wrap,
    public val MinFilter: Filter?,
    public val MagFilter: Filter?,
) {
    public enum class Wrap {
        ClampToEdge,
        Repeat,
        MirroredRepeat,
    }

    public enum class Filter {
        Linear,
        LinearMipmapLinear,
        LinearMipmapNearest,
        Nearest,
        NearestMipmapLinear,
        NearestMipmapNearest,
    }

}

public data class Float2(
    public val X: Float,
    public val Y: Float,
)

public data class Float3(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
)

public data class Float4(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
    public val W: Float,
)

public data class Float16(
    // Column 0
    public val m00: Float, // AxisX.X
    public val m10: Float, // AxisX.Y
    public val m20: Float, // AxisX.Z
    public val m30: Float,
    // Column 1
    public val m01: Float, // AxisY.X
    public val m11: Float, // AxisY.Y
    public val m21: Float, // AxisY.Z
    public val m31: Float,
    // Column 2
    public val m02: Float, // AxisZ.X
    public val m12: Float, // AxisZ.Y
    public val m22: Float, // AxisZ.Z
    public val m32: Float,
    // Column 3
    public val m03: Float, // Pos.X
    public val m13: Float, // Pos.Y
    public val m23: Float, // Pos.Z
    public val m33: Float,
)
