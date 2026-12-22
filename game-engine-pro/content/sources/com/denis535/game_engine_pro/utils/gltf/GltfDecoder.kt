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
        val skin = node.skin?.let { this.GetSkin(it.pointed) }
        val camera = node.camera?.let { this.GetCamera(it.pointed) }
        val light = node.light?.let { this.GetLight(it.pointed) }
//        val defaultMeshMorphTargetWeights = List(node.weights_count.toInt()) { node.weights!![it] }
//        if (node.has_mesh_gpu_instancing != 0) {
//            val instancing = node.mesh_gpu_instancing
//            val attributes = List(instancing.attributes_count.toInt()) {
//                GetMeshInstancingAttribute(instancing.attributes!![it])
//            }
//        }
        val children = List(node.children_count.toInt()) { this.GetNode(node.children!![it]!!.pointed) }
        return Node(
            name,
            translation,
            rotation,
            scale,
            matrix,
            null,
            null,
            null,
            null,
            children
        )
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetMesh(mesh: cgltf_mesh) {
        val name = mesh.name?.toKString()
        val meshMorphTargetNames = List(mesh.target_names_count.toInt()) { mesh.target_names!![it]!!.toKString() }
//        val defaultMeshMorphTargetWeights = List(mesh.weights_count.toInt()) { mesh.weights!![it] }

        for (i in 0 until mesh.primitives_count.toInt()) {
            val primitive = mesh.primitives!![i]

            val type = primitive.type
            val attributes = List(primitive.attributes_count.toInt()) {
                GetMeshAttribute(primitive.attributes!![it])
            }
            for (i in 0 until primitive.targets_count.toInt()) {
                val meshMorphTarget = primitive.targets!![i]
                val attributes = List(meshMorphTarget.attributes_count.toInt()) {
                    GetMeshMorphTargetAttribute(meshMorphTarget.attributes!![it])
                }
            }
            val indices = primitive.indices?.let { accessor -> GetIndices(accessor.pointed) }
            val material = primitive.material
//            val mappings = List(primitive.mappings_count.toInt()) {
//                val material = primitive.mappings!![it].material
//                val variant = primitive.mappings!![it].variant.toInt()
//            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetSkin(skin: cgltf_skin) {
        val name = skin.name?.toKString()
        val joints = List(skin.joints_count.toInt()) { skin.joints!![it] }
        val inverseBindMatrices = skin.inverse_bind_matrices?.let { accessor ->
            val elements = GetFloats(accessor.pointed)
            check(elements.size == joints.size * 16) { "Can not get inverse bind matrices" }
            List(joints.size) { elements.copyOfRange(it * 16, it * 16 + 16) }
        }
        val skeleton = skin.skeleton
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetAnimation(animation: cgltf_animation) {
        val name = animation.name?.toKString()
        val frames = List(animation.samplers_count.toInt()) {
            val frame = animation.samplers!![it]
            val interpolation = frame.interpolation
            val keys = GetFloats(frame.input!!.pointed)
            val values = GetFloats(frame.output!!.pointed)
        }
        val channels = List(animation.channels_count.toInt()) {
            val channel = animation.channels!![it]
            val frame = channel.sampler
            val targetNode = channel.target_node
            val targetPath = channel.target_path
            when (targetPath) {
                cgltf_animation_path_type.cgltf_animation_path_type_translation -> {
                }
                cgltf_animation_path_type.cgltf_animation_path_type_rotation -> {
                }
                cgltf_animation_path_type.cgltf_animation_path_type_scale -> {
                }
                cgltf_animation_path_type.cgltf_animation_path_type_weights -> {
                }
                else -> {}
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetCamera(camera: cgltf_camera) {
        val name = camera.name?.toKString()
        val type = camera.type
        when (type) {
            cgltf_camera_type.cgltf_camera_type_orthographic -> {
                val orthographic = camera.data.orthographic
                val xmag = orthographic.xmag
                val ymag = orthographic.ymag
                val znear = orthographic.znear
                val zfar = orthographic.zfar
            }
            cgltf_camera_type.cgltf_camera_type_perspective -> {
                val perspective = camera.data.perspective
                val yfov = perspective.yfov
                val aspect = if (perspective.has_aspect_ratio != 0) perspective.aspect_ratio else null
                val znear = perspective.znear
                val zfar = if (perspective.has_zfar != 0) perspective.zfar else null
            }
            else -> {}
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetLight(light: cgltf_light) {
        val name = light.name?.toKString()
        val type = light.type
        val color = List(3) { light.color[it] }
        val intensity = light.intensity
        val range = light.range
        val spotInnerConeAngle = light.spot_inner_cone_angle
        val spotOuterConeAngle = light.spot_outer_cone_angle
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetMaterial(material: cgltf_material) {
        val name = material.name?.toKString()
        val alphaMode = material.alpha_mode
        val alphaCutoff = material.alpha_cutoff
        val isUnlit = material.unlit != 0
        val isDoubleSided = material.double_sided != 0

        val pbr = material.pbr_metallic_roughness
        val baseColor = List(4) { pbr.base_color_factor[it] }
        val baseColorTexture = pbr.base_color_texture
        val metallic = pbr.metallic_factor
        val roughness = pbr.roughness_factor
        val metallicRoughnessTexture = pbr.metallic_roughness_texture

        val normalTexture = material.normal_texture
        val occlusionTexture = material.occlusion_texture

        val emissive = List(3) { material.emissive_factor[it] }
        val emissiveTexture = material.emissive_texture
        val emissiveStrength = if (material.has_emissive_strength != 0) {
            material.emissive_strength.emissive_strength
        } else {
            1f
        }

        run {
            val ior = if (material.has_ior != 0) {
                material.ior.ior
            } else {
                1.5f
            }
            if (material.has_specular != 0) {
                val specular_ = material.specular
                val specular = specular_.specular_factor
                val specularTexture = specular_.specular_texture
                val specularColor = List(3) { specular_.specular_color_factor[it] }
                val specularColorTexture = specular_.specular_color_texture
            } else {
                val specular = 1f
                val specularColor = listOf(1f, 1f, 1f)
            }
            if (material.has_anisotropy != 0) {
                val anisotropy_ = material.anisotropy
                val anisotropyStrength = anisotropy_.anisotropy_strength
                val anisotropyRotation = anisotropy_.anisotropy_rotation
                val anisotropyTexture = anisotropy_.anisotropy_texture
            }
//            if (material.has_iridescence != 0) {
//                val iridescence_ = material.iridescence
//                val iridescence = iridescence_.iridescence_factor
//                val iridescenceTexture = iridescence_.iridescence_texture
//                val iridescenceIor = iridescence_.iridescence_ior
//                val iridescenceThicknessMin = iridescence_.iridescence_thickness_min
//                val iridescenceThicknessMax = iridescence_.iridescence_thickness_max
//                val iridescenceThicknessTexture = iridescence_.iridescence_thickness_texture
//            } else {
//                val iridescenceIor = 1.3f
//                val iridescenceThicknessMin = 100f
//                val iridescenceThicknessMax = 400f
//            }
        }
//        run {
//            if (material.has_transmission != 0) {
//                val transmission_ = material.transmission
//                val transmission = transmission_.transmission_factor
//                val transmissionTexture = transmission_.transmission_texture
//            }
//            if (material.has_volume != 0) {
//                val volume_ = material.volume
//                val thickness = volume_.thickness_factor
//                val thicknessTexture = volume_.thickness_texture
//                val attenuationColor = List(3) { volume_.attenuation_color[it] }
//                val attenuationDistance = volume_.attenuation_distance
//            }
//            val dispersion = if (material.has_dispersion != 0) {
//                material.dispersion.dispersion
//            } else {
//                0.0f
//            }
//        }
//        run {
//            if (material.has_sheen != 0) {
//                val sheen_ = material.sheen
//
//                val sheenColor = List(3) { sheen_.sheen_color_factor[it] }
//                val sheenColorTexture = sheen_.sheen_color_texture
//
//                val sheenRoughness = sheen_.sheen_roughness_factor
//                val sheenRoughnessTexture = sheen_.sheen_roughness_texture
//            }
//            if (material.has_clearcoat != 0) {
//                val clearcoat_ = material.clearcoat
//
//                val clearcoat = clearcoat_.clearcoat_factor
//                val clearcoatTexture = clearcoat_.clearcoat_texture
//
//                val clearcoatRoughness = clearcoat_.clearcoat_roughness_factor
//                val clearcoatRoughnessTexture = clearcoat_.clearcoat_roughness_texture
//
//                val clearcoatNormalTexture = clearcoat_.clearcoat_normal_texture
//            }
//        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetTexture(texture: cgltf_texture) {
        val image = texture.image // png/jpeg/webp
        val basisu = texture.basisu_image // ktx2
        val sampler = texture.sampler
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetSampler(sampler: cgltf_sampler) {
        val min = sampler.min_filter
        val mag = sampler.mag_filter
        val wrapU = sampler.wrap_s
        val wrapV = sampler.wrap_t
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetImage(image: cgltf_image) {
        val name = image.name?.toKString()
        val mimeType = image.mime_type?.toKString()
        val uri = image.uri?.toKString()
        val data = image.buffer_view?.let { view ->
            cgltf_buffer_view_data(view)?.readBytes(view.pointed.size.toInt())
        }
    }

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
private fun GetMeshAttribute(attribute: cgltf_attribute) {
    val name = attribute.name?.toKString()
    val type = attribute.type
    when (type) {
        cgltf_attribute_type.cgltf_attribute_type_position -> {
            val positions = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_normal -> {
            val normals = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_tangent -> {
            val tangents = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_color -> {
            val index = attribute.index
            val colors = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_texcoord -> {
            val index = attribute.index
            val texcoords = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_joints -> {
            val index = attribute.index
            val joints = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_weights -> {
            val index = attribute.index
            val jointsWeights = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_custom -> {
        }
        else -> {
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun GetMeshMorphTargetAttribute(attribute: cgltf_attribute) {
    val name = attribute.name?.toKString()
    val type = attribute.type
    when (type) {
        cgltf_attribute_type.cgltf_attribute_type_position -> {
            val positions = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_normal -> {
            val normals = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_tangent -> {
            val tangents = attribute.data?.let { accessor -> GetFloats(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_custom -> {
        }
        else -> {
        }
    }
}

//@OptIn(ExperimentalForeignApi::class)
//private fun GetMeshInstancingAttribute(attribute: cgltf_attribute) {
//    val name = attribute.name?.toKString()
//    val type = attribute.type
//    when (name) {
//        "TRANSLATION" -> {
//            val translations = attribute.data?.let { accessor -> GetFloats(accessor.pointed) } // vec3, по одному на экземпляр
//        }
//        "ROTATION" -> {
//            val rotations = attribute.data?.let { accessor -> GetFloats(accessor.pointed) } // vec4, кватернион x y z w
//        }
//        "SCALE" -> {
//            val scales = attribute.data?.let { accessor -> GetFloats(accessor.pointed) } // vec3
//        }
//        else -> {}
//    }
//}

@OptIn(ExperimentalForeignApi::class)
private fun GetFloats(accessor: cgltf_accessor): FloatArray {
    val result = FloatArray(cgltf_num_components(accessor.type).toInt() * accessor.count.toInt())
    if (result.isNotEmpty()) {
        val count = result.usePinned { result ->
            cgltf_accessor_unpack_floats(accessor.ptr, result.addressOf(0), result.get().size.convert())
        }
        check(count.toInt() == result.size) { "Can not get float elements" }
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
    public val Mesh: Any?,
    public val Skin: Any?,
    public val Camera: Any?,
    public val Light: Any?,
    public val Children: List<Node>,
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
    public val X0: Float,
    public val Y0: Float,
    public val Z0: Float,
    public val W0: Float,

    public val X1: Float,
    public val Y1: Float,
    public val Z1: Float,
    public val W1: Float,

    public val X2: Float,
    public val Y2: Float,
    public val Z2: Float,
    public val W2: Float,

    public val X3: Float,
    public val Y3: Float,
    public val Z3: Float,
    public val W3: Float,
)
