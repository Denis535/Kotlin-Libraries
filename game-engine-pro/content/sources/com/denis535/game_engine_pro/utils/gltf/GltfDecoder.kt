package com.denis535.game_engine_pro.utils.gltf

import com.denis535.game_engine_pro.content.scene.*
import kotlinx.cinterop.*
import libs.cgltf.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
private typealias Cache = HashMap<COpaquePointer, Any>

public class GltfDecoder : AutoCloseable {

    private val SupportedExtensions = setOf(
        "KHR_mesh_quantization",
//        "KHR_texture_basisu",

        "KHR_lights_punctual",

        "KHR_materials_unlit",
        "KHR_materials_emissive_strength",
        "KHR_materials_ior",
        "KHR_materials_specular",
        "KHR_materials_anisotropy",

//        "EXT_mesh_gpu_instancing",
    )

    public var IsClosed: Boolean = false
        private set

    @OptIn(ExperimentalForeignApi::class)
    private val Data: Pinned<UByteArray>

    @OptIn(ExperimentalForeignApi::class)
    private val ReaderStableRef: StableRef<(String) -> UByteArray?>

    @OptIn(ExperimentalForeignApi::class)
    private val Gltf: CPointer<cgltf_data>

    private val Cache: Cache = Cache()

    @OptIn(ExperimentalForeignApi::class)
    public constructor(data: UByteArray, path: String?, reader: (uri: String) -> UByteArray?) {
        this.Data = data.pin()
        try {
            this.ReaderStableRef = StableRef.create(reader)
            try {
                memScoped {
                    val options = this.alloc<cgltf_options>()
                    options.file.read = staticCFunction(::ReadCallback)
                    options.file.release = staticCFunction(::ReleaseCallback)
                    options.file.user_data = this@GltfDecoder.ReaderStableRef.asCPointer()
                    this@GltfDecoder.Gltf = run {
                        val gltf = this.alloc<CPointerVar<cgltf_data>>()
                        check(cgltf_parse(options.ptr, this@GltfDecoder.Data.addressOf(0), this@GltfDecoder.Data.get().size.convert(), gltf.ptr) == cgltf_result.cgltf_result_success) { "Can not decode GLTF" }
                        gltf.value!!
                    }
                    try {
                        check(cgltf_load_buffers(options.ptr, this@GltfDecoder.Gltf, path) == cgltf_result.cgltf_result_success) { "Can not decode GLTF" }
                        check(cgltf_validate(this@GltfDecoder.Gltf) == cgltf_result.cgltf_result_success) { "Can not decode GLTF" }
                        val asset = this@GltfDecoder.Gltf.pointed.asset
                        val version = asset.version?.toKString()
                        val minVersion = asset.min_version?.toKString()
                        val generator = asset.generator?.toKString()
                        val copyright = asset.copyright?.toKString()
                        for (i in 0 until this@GltfDecoder.Gltf.pointed.extensions_used_count.toInt()) {
                            val extension = this@GltfDecoder.Gltf.pointed.extensions_used!![i]?.toKString()
                        }
                        for (i in 0 until this@GltfDecoder.Gltf.pointed.extensions_required_count.toInt()) {
                            val extension = this@GltfDecoder.Gltf.pointed.extensions_required!![i]?.toKString()
                            check(extension in this@GltfDecoder.SupportedExtensions) { "Extension is not supported: $extension" }
                        }
                    } catch (ex: Throwable) {
                        cgltf_free(this@GltfDecoder.Gltf)
                        throw ex
                    }
                }
            } catch (ex: Throwable) {
                this.ReaderStableRef.dispose()
                throw ex
            }
        } catch (ex: Throwable) {
            this.Data.unpin()
            throw ex
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public override fun close() {
        check(!this.IsClosed)
        cgltf_free(this.Gltf)
        this.ReaderStableRef.dispose()
        this.Data.unpin()
        this.IsClosed = true
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetScene(): Scene? {
        check(!this.IsClosed)
        val scene = this.Gltf.pointed.scene
        if (scene != null) {
            return this@GltfDecoder.CreateScene(scene.pointed).also {
                this@GltfDecoder.LoadSceneExtras(scene.pointed)
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetScene(predicate: (String?) -> Boolean): Scene? {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.scenes_count.toInt()
        val scenes = this.Gltf.pointed.scenes
        for (i in 0 until count) {
            val scene = scenes!![i]
            val name = scene.name?.toKString()
            if (predicate(name)) {
                return this@GltfDecoder.CreateScene(scene).also {
                    this@GltfDecoder.LoadSceneExtras(scene)
                }
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetScenes(predicate: (String?) -> Boolean): List<Scene> {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.scenes_count.toInt()
        val scenes = this.Gltf.pointed.scenes
        val result = mutableListOf<Scene>()
        for (i in 0 until count) {
            val scene = scenes!![i]
            val name = scene.name?.toKString()
            if (predicate(name)) {
                result += this@GltfDecoder.CreateScene(scene).also {
                    this@GltfDecoder.LoadSceneExtras(scene)
                }
            }
        }
        return result
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetAnimationClip(predicate: (String?) -> Boolean): AnimationClip? {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.animations_count.toInt()
        val animations = this.Gltf.pointed.animations
        for (i in 0 until count) {
            val animation = animations!![i]
            val name = animation.name?.toKString()
            if (predicate(name)) {
                return this.CreateAnimationClip(animation)
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetAnimationClips(predicate: (String?) -> Boolean): List<AnimationClip> {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.animations_count.toInt()
        val animations = this.Gltf.pointed.animations
        val result = mutableListOf<AnimationClip>()
        for (i in 0 until count) {
            val animation = animations!![i]
            val name = animation.name?.toKString()
            if (predicate(name)) {
                result += this.CreateAnimationClip(animation)
            }
        }
        return result
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateScene(scene: cgltf_scene): Scene {
        val scene = run {
            val name = scene.name?.toKString()
            val roots = List(scene.nodes_count.toInt()) {
                val root = scene.nodes!![it]
                this.CreateNode(root!!.pointed)
            }
            Scene(name, roots)
        }
        return scene
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateNode(node: cgltf_node): Node {
        return this.Cache.GetOrCreateObject(node.ptr) {
            val name = node.name?.toKString()
            val translation = if (node.has_translation != 0) {
                node.translation.let { Translation(it[0], it[1], it[2]) }
            } else {
                null
            }
            val rotation = if (node.has_rotation != 0) {
                node.rotation.let { Rotation(it[0], it[1], it[2], it[3]) }
            } else {
                null
            }
            val scale = if (node.has_scale != 0) {
                node.scale.let { Scale(it[0], it[1], it[2]) }
            } else {
                null
            }
            val matrix = if (node.has_matrix != 0) {
                node.matrix.let { Matrix4x4(it[0], it[1], it[2], it[3], it[4], it[5], it[6], it[7], it[8], it[9], it[10], it[11], it[12], it[13], it[14], it[15]) }
            } else {
                null
            }
            val children = List(node.children_count.toInt()) { this.CreateNode(node.children!![it]!!.pointed) }
            Node(
                name,
                translation,
                rotation,
                scale,
                matrix,
                children
            )
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun LoadSceneExtras(scene: cgltf_scene) {
        for (i in 0 until scene.nodes_count.toInt()) {
            this.LoadNodeExtras(scene.nodes!![i]!!.pointed)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun LoadNodeExtras(node: cgltf_node) {
        val node2 = this.Cache.GetNode(node) ?: error("Can not load node extras")
        node2.Mesh = node.mesh?.let { this.CreateMesh(it.pointed) }
        node2.MeshMorphTargetWeights = if (node.weights_count > 0UL) {
            FloatArray(node.weights_count.toInt()) { node.weights!![it] }
        } else {
            null
        }
        node2.Skin = node.skin?.let { this.CreateSkin(it.pointed) }
        node2.Camera = node.camera?.let { this.CreateCamera(it.pointed) }
        node2.Light = node.light?.let { this.CreateLight(it.pointed) }
        for (i in 0 until node.children_count.toInt()) {
            this.LoadNodeExtras(node.children!![i]!!.pointed)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateMesh(mesh: cgltf_mesh): Mesh {
        return this.Cache.GetOrCreateObject(mesh.ptr) {
            val name = mesh.name?.toKString()
            val primitives = List(mesh.primitives_count.toInt()) {
                val primitive = mesh.primitives!![it]
                val type = when (val type = primitive.type) {
                    cgltf_primitive_type.cgltf_primitive_type_points -> PrimitiveType.Points
                    cgltf_primitive_type.cgltf_primitive_type_lines -> PrimitiveType.Lines
                    cgltf_primitive_type.cgltf_primitive_type_line_loop -> PrimitiveType.LineLoop
                    cgltf_primitive_type.cgltf_primitive_type_line_strip -> PrimitiveType.LineStrip
                    cgltf_primitive_type.cgltf_primitive_type_triangles -> PrimitiveType.Triangles
                    cgltf_primitive_type.cgltf_primitive_type_triangle_strip -> PrimitiveType.TriangleStrip
                    cgltf_primitive_type.cgltf_primitive_type_triangle_fan -> PrimitiveType.TriangleFan
                    else -> error("Primitive is not supported: $type")
                }
                val vertexAttributes = List(primitive.attributes_count.toInt()) {
                    this.CreateVertexAttribute(primitive.attributes!![it])
                }
                val morphTargets = List(primitive.targets_count.toInt()) {
                    val target = primitive.targets!![it]
                    val vertexAttributes = List(target.attributes_count.toInt()) {
                        this.CreateMorphTargetVertexAttribute(target.attributes!![it])
                    }
                    MorphTarget(vertexAttributes)
                }
                val indices = primitive.indices?.let { accessor -> this.GetIndexArray(accessor.pointed) }
                val material = primitive.material?.let { this.CreateMaterial(it.pointed) }
//            val mappings = List(primitive.mappings_count.toInt()) {
//                val material = primitive.mappings!![it].material
//                val variant = primitive.mappings!![it].variant.toInt()
//            }
                Primitive(type, vertexAttributes, morphTargets, indices, material)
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
            Mesh(name, primitives, morphTargetNames, morphTargetWeights)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateVertexAttribute(attribute: cgltf_attribute): VertexAttribute {
        val name = attribute.name?.toKString()
        when (val type = attribute.type) {
            cgltf_attribute_type.cgltf_attribute_type_position -> {
                val positions = this.GetFloatArray(attribute.data!!.pointed)
                return PositionVertexAttribute(name, positions)
            }
            cgltf_attribute_type.cgltf_attribute_type_normal -> {
                val normals = this.GetFloatArray(attribute.data!!.pointed)
                return NormalVertexAttribute(name, normals)
            }
            cgltf_attribute_type.cgltf_attribute_type_tangent -> {
                val tangents = this.GetFloatArray(attribute.data!!.pointed)
                return TangentVertexAttribute(name, tangents)
            }
            cgltf_attribute_type.cgltf_attribute_type_color -> {
                val data = attribute.data!!.pointed
                val colors = this.GetFloatArray(data)
                val index = attribute.index
                return when (val type = data.type) {
                    cgltf_type.cgltf_type_vec3 -> ColorVertexAttribute(name, colors, index)
                    cgltf_type.cgltf_type_vec4 -> ColorAlphaVertexAttribute(name, colors, index)
                    else -> error("Color is not supported: $type")
                }
            }
            cgltf_attribute_type.cgltf_attribute_type_texcoord -> {
                val texCoords = this.GetFloatArray(attribute.data!!.pointed)
                val index = attribute.index
                return TexCoordVertexAttribute(name, texCoords, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_joints -> {
                val joints = this.GetUIntArray(attribute.data!!.pointed)
                val index = attribute.index
                return JointsVertexAttribute(name, joints, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_weights -> {
                val jointWeights = this.GetFloatArray(attribute.data!!.pointed)
                val index = attribute.index
                return JointWeightsVertexAttribute(name, jointWeights, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_custom -> {
                val data = this.GetFloatArray(attribute.data!!.pointed)
                return CustomVertexAttribute(name, data)
            }
            else -> {
                error("VertexAttribute is not supported: $type")
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateMorphTargetVertexAttribute(attribute: cgltf_attribute): MorphTargetVertexAttribute {
        val name = attribute.name?.toKString()
        when (val type = attribute.type) {
            cgltf_attribute_type.cgltf_attribute_type_position -> {
                val positions = this.GetFloatArray(attribute.data!!.pointed)
                return PositionMorphTargetVertexAttribute(name, positions)
            }
            cgltf_attribute_type.cgltf_attribute_type_normal -> {
                val normals = this.GetFloatArray(attribute.data!!.pointed)
                return NormalMorphTargetVertexAttribute(name, normals)
            }
            cgltf_attribute_type.cgltf_attribute_type_tangent -> {
                val tangents = this.GetFloatArray(attribute.data!!.pointed)
                return TangentMorphTargetVertexAttribute(name, tangents)
            }
            cgltf_attribute_type.cgltf_attribute_type_color -> {
                val data = attribute.data!!.pointed
                val colors = this.GetFloatArray(data)
                val index = attribute.index
                return when (val type = data.type) {
                    cgltf_type.cgltf_type_vec3 -> ColorMorphTargetVertexAttribute(name, colors, index)
                    cgltf_type.cgltf_type_vec4 -> ColorAlphaMorphTargetVertexAttribute(name, colors, index)
                    else -> error("Color is not supported: $type")
                }
            }
            cgltf_attribute_type.cgltf_attribute_type_texcoord -> {
                val texCoords = this.GetFloatArray(attribute.data!!.pointed)
                val index = attribute.index
                return TexCoordMorphTargetVertexAttribute(name, texCoords, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_custom -> {
                val data = this.GetFloatArray(attribute.data!!.pointed)
                return CustomMorphTargetVertexAttribute(name, data)
            }
            else -> {
                error("MorphTargetVertexAttribute is not supported: $type")
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateSkin(skin: cgltf_skin): Skin {
        return this.Cache.GetOrCreateObject(skin.ptr) {
            val name = skin.name?.toKString()
            val skeleton = skin.skeleton?.let {
                // We can only use loaded scenes (nodes)
                this.Cache.GetNode(it.pointed) ?: error("Can not create skin")
            }
            val joints = List(skin.joints_count.toInt()) {
                // We can only use loaded scenes (nodes)
                this.Cache.GetNode(skin.joints!![it]!!.pointed) ?: error("Can not create skin")
            }
            val inverseBindMatrices = skin.inverse_bind_matrices?.let { accessor ->
                val floats = this.GetFloatArray(accessor.pointed)
                List(joints.size) {
                    Matrix4x4(
                        floats[it * 16 + 0], floats[it * 16 + 1], floats[it * 16 + 2], floats[it * 16 + 3],
                        floats[it * 16 + 4], floats[it * 16 + 5], floats[it * 16 + 6], floats[it * 16 + 7],
                        floats[it * 16 + 8], floats[it * 16 + 9], floats[it * 16 + 10], floats[it * 16 + 11],
                        floats[it * 16 + 12], floats[it * 16 + 13], floats[it * 16 + 14], floats[it * 16 + 15],
                    )
                }
            }
            Skin(name, skeleton, joints, inverseBindMatrices)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateAnimationClip(animation: cgltf_animation): AnimationClip {
        val name = animation.name?.toKString()
        val tracks = mutableListOf<AnimationTrack>()
        for (i in 0 until animation.channels_count.toInt()) {
            val channel = animation.channels!![i]
            val targetNode = channel.target_node?.let {
                // We can only use loaded scenes (nodes)
                this.Cache.GetNode(it.pointed) ?: error("Can not create animation clip")
            }
            val targetPath = when (val targetPath = channel.target_path) {
                cgltf_animation_path_type.cgltf_animation_path_type_translation -> AnimationTargetPath.Translation
                cgltf_animation_path_type.cgltf_animation_path_type_rotation -> AnimationTargetPath.Rotation
                cgltf_animation_path_type.cgltf_animation_path_type_scale -> AnimationTargetPath.Scale
                cgltf_animation_path_type.cgltf_animation_path_type_weights -> AnimationTargetPath.Weights
                else -> null
            }
            val sampler = channel.sampler!!.pointed
            val times = this.GetFloatArray(sampler.input!!.pointed)
            val values = this.GetFloatArray(sampler.output!!.pointed)
            val interpolation = when (val interpolation = sampler.interpolation) {
                cgltf_interpolation_type.cgltf_interpolation_type_linear -> AnimationInterpolation.Linear
                cgltf_interpolation_type.cgltf_interpolation_type_step -> AnimationInterpolation.Step
                cgltf_interpolation_type.cgltf_interpolation_type_cubic_spline -> AnimationInterpolation.CubicSpline
                else -> error("Interpolation is not supported: $interpolation")
            }
            if (targetNode != null && targetPath != null) {
                tracks += AnimationTrack(targetNode, targetPath, times, values, interpolation)
            }
        }
        return AnimationClip(name, tracks)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateCamera(camera: cgltf_camera): Camera {
        return this.Cache.GetOrCreateObject(camera.ptr) {
            val name = camera.name?.toKString()
            when (val type = camera.type) {
                cgltf_camera_type.cgltf_camera_type_orthographic -> {
                    val orthographic = camera.data.orthographic
                    val xmag = orthographic.xmag
                    val ymag = orthographic.ymag
                    val znear = orthographic.znear
                    val zfar = orthographic.zfar
                    OrthographicCamera(name, xmag, ymag, znear, zfar)
                }
                cgltf_camera_type.cgltf_camera_type_perspective -> {
                    val perspective = camera.data.perspective
                    val yfov = perspective.yfov
                    val aspect = if (perspective.has_aspect_ratio != 0) perspective.aspect_ratio else null
                    val znear = perspective.znear
                    val zfar = if (perspective.has_zfar != 0) perspective.zfar else null
                    PerspectiveCamera(name, yfov, aspect, znear, zfar)
                }
                else -> {
                    error("Camera is not supported: $type")
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateLight(light: cgltf_light): Light {
        return this.Cache.GetOrCreateObject(light.ptr) {
            val name = light.name?.toKString()
            when (val type = light.type) {
                cgltf_light_type.cgltf_light_type_point -> {
                    PointLight(
                        name,
                        light.color.let { RGB(it[0], it[1], it[2]) },
                        light.intensity,
                        if (light.range > 0f) light.range else null,
                    )
                }
                cgltf_light_type.cgltf_light_type_spot -> {
                    SpotLight(
                        name,
                        light.color.let { RGB(it[0], it[1], it[2]) },
                        light.intensity,
                        if (light.range > 0f) light.range else null,
                        light.spot_inner_cone_angle,
                        light.spot_outer_cone_angle,
                    )
                }
                cgltf_light_type.cgltf_light_type_directional -> {
                    DirectionalLight(
                        name,
                        light.color.let { RGB(it[0], it[1], it[2]) },
                        light.intensity,
                    )
                }
                else -> {
                    error("Light is not supported: $type")
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateMaterial(material: cgltf_material): Material {
        return this.Cache.GetOrCreateObject(material.ptr) {
            val name = material.name?.toKString()

            val isUnlit = material.unlit != 0
            val isDoubleSided = material.double_sided != 0

            val alphaMode = when (val alphaMode = material.alpha_mode) {
                cgltf_alpha_mode.cgltf_alpha_mode_opaque -> AlphaMode.Opaque
                cgltf_alpha_mode.cgltf_alpha_mode_mask -> AlphaMode.Mask
                cgltf_alpha_mode.cgltf_alpha_mode_blend -> AlphaMode.Blend
                else -> error("AlphaMode is not supported: $alphaMode")
            }
            val alphaCutOff = material.alpha_cutoff

            val metallicRoughness = run {
                val pbr = material.pbr_metallic_roughness
                val baseColor = pbr.base_color_factor.let { RGBA(it[0], it[1], it[2], it[3]) }
                val baseColorTexture = pbr.base_color_texture.let { this.CreateTextureView(it) }
                val metallic = pbr.metallic_factor
                val roughness = pbr.roughness_factor
                val metallicRoughnessTexture = pbr.metallic_roughness_texture.let { this.CreateTextureView(it) }
                MetallicRoughness(baseColor, baseColorTexture, metallic, roughness, metallicRoughnessTexture)
            }

            val normalTexture = material.normal_texture.let { this.CreateNormalTextureView(it) }
            val occlusionTexture = material.occlusion_texture.let { this.CreateOcclusionTextureView(it) }

            val emissive = run {
                val color = material.emissive_factor.let { RGB(it[0], it[1], it[2]) }
                val colorTexture = material.emissive_texture.let { this.CreateTextureView(it) }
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
                val texture = specular.specular_texture.let { this.CreateTextureView(it) }
                val color = specular.specular_color_factor.let { RGB(it[0], it[1], it[2]) }
                val colorTexture = specular.specular_color_texture.let { this.CreateTextureView(it) }
                Specular(value, texture, color, colorTexture)
            } else {
                null
            }
            val anisotropy = if (material.has_anisotropy != 0) {
                val anisotropy = material.anisotropy
                val strength = anisotropy.anisotropy_strength
                val rotation = anisotropy.anisotropy_rotation
                val texture = anisotropy.anisotropy_texture.let { this.CreateTextureView(it) }
                Anisotropy(strength, rotation, texture)
            } else {
                null
            }

            Material(
                name,
                isUnlit,
                isDoubleSided,
                alphaMode,
                alphaCutOff,
                metallicRoughness,
                normalTexture,
                occlusionTexture,
                emissive,
                ior,
                specular,
                anisotropy,
            )
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateTextureView(textureView: cgltf_texture_view): TextureView {
        return this.Cache.GetOrCreateObject(textureView.ptr) {
            val texture = textureView.texture?.let { this.CreateTexture(it.pointed) }
            val texCoordsIndex = textureView.texcoord
            TextureView(texture, texCoordsIndex)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateNormalTextureView(textureView: cgltf_texture_view): NormalTextureView {
        return this.Cache.GetOrCreateObject(textureView.ptr) {
            val texture = textureView.texture?.let { this.CreateTexture(it.pointed) }
            val texCoordsIndex = textureView.texcoord
            val scale = textureView.scale
            NormalTextureView(texture, texCoordsIndex, scale)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateOcclusionTextureView(textureView: cgltf_texture_view): OcclusionTextureView {
        return this.Cache.GetOrCreateObject(textureView.ptr) {
            val texture = textureView.texture?.let { this.CreateTexture(it.pointed) }
            val texCoordsIndex = textureView.texcoord
            val strength = textureView.scale
            OcclusionTextureView(texture, texCoordsIndex, strength)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateTexture(texture: cgltf_texture): Texture {
        return this.Cache.GetOrCreateObject(texture.ptr) {
            val image = texture.image?.let { this.CreateImage(it.pointed) }
            val sampler = texture.sampler?.let { this.CreateSampler(it.pointed) }
            Texture(image, sampler)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateImage(image: cgltf_image): Image {
        return this.Cache.GetOrCreateObject(image.ptr) {
            val name = image.name?.toKString()
            val mimeType = image.mime_type?.toKString()
            val data = image.buffer_view?.let { view ->
                cgltf_buffer_view_data(view)?.readBytes(view.pointed.size.toInt())
            }
            val uri = image.uri?.toKString()
            Image(name, mimeType, data, uri)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateSampler(sampler: cgltf_sampler): Sampler {
        return this.Cache.GetOrCreateObject(sampler.ptr) {
            val wrapU = when (val wrapU = sampler.wrap_s) {
                cgltf_wrap_mode_clamp_to_edge -> WrapMode.ClampToEdge
                cgltf_wrap_mode_repeat -> WrapMode.Repeat
                cgltf_wrap_mode_mirrored_repeat -> WrapMode.MirroredRepeat
                else -> error("WrapU is not supported: $wrapU")
            }
            val wrapV = when (val wrapV = sampler.wrap_t) {
                cgltf_wrap_mode_clamp_to_edge -> WrapMode.ClampToEdge
                cgltf_wrap_mode_repeat -> WrapMode.Repeat
                cgltf_wrap_mode_mirrored_repeat -> WrapMode.MirroredRepeat
                else -> error("WrapV is not supported: $wrapV")
            }
            val minFilter = when (val minFilter = sampler.min_filter) {
                cgltf_filter_type_undefined -> null
                cgltf_filter_type_linear -> FilterMode.Linear
                cgltf_filter_type_linear_mipmap_linear -> FilterMode.LinearMipmapLinear
                cgltf_filter_type_linear_mipmap_nearest -> FilterMode.LinearMipmapNearest
                cgltf_filter_type_nearest -> FilterMode.Nearest
                cgltf_filter_type_nearest_mipmap_linear -> FilterMode.NearestMipmapLinear
                cgltf_filter_type_nearest_mipmap_nearest -> FilterMode.NearestMipmapNearest
                else -> error("MinFilter is not supported: $minFilter")
            }
            val magFilter = when (val magFilter = sampler.mag_filter) {
                cgltf_filter_type_undefined -> null
                cgltf_filter_type_linear -> FilterMode.Linear
                cgltf_filter_type_nearest -> FilterMode.Nearest
                else -> error("MagFilter is not supported: $magFilter")
            }
            Sampler(wrapU, wrapV, minFilter, magFilter)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetFloatArray(accessor: cgltf_accessor): FloatArray {
        return this.Cache.GetOrCreateObject(accessor.ptr) {
            val componentsCount = cgltf_num_components(accessor.type).toInt()
            val result = FloatArray(accessor.count.toInt() * componentsCount)
            if (result.isNotEmpty()) {
                result.usePinned { result ->
                    val count = cgltf_accessor_unpack_floats(accessor.ptr, result.addressOf(0), result.get().size.convert())
                    check(count == result.get().size.toULong()) { "Can not get float array" }
                }
            }
            result
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetUIntArray(accessor: cgltf_accessor): UIntArray {
        return this.Cache.GetOrCreateObject(accessor.ptr) {
            val componentsCount = cgltf_num_components(accessor.type).toInt()
            val result = UIntArray(accessor.count.toInt() * componentsCount)
            if (result.isNotEmpty()) {
                result.usePinned { result ->
                    for (i in 0 until accessor.count.toInt()) {
                        check(cgltf_accessor_read_uint(accessor.ptr, i.convert(), result.addressOf(i * componentsCount), componentsCount.convert()) == 1) { "Can not get uint array" }
                    }
                }
            }
            result
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetIndexArray(accessor: cgltf_accessor): UIntArray {
        return this.Cache.GetOrCreateObject(accessor.ptr) {
            val result = UIntArray(accessor.count.toInt())
            if (result.isNotEmpty()) {
                result.usePinned { result ->
                    val count = cgltf_accessor_unpack_indices(accessor.ptr, result.addressOf(0), UInt.SIZE_BYTES.convert(), result.get().size.convert())
                    check(count == result.get().size.toULong()) { "Can not get index array" }
                }
            }
            result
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
        val reader = file!!.pointed.user_data!!.asStableRef<(String) -> UByteArray?>().get()
        val result = reader(path!!.toKString()) ?: return cgltf_result.cgltf_result_file_not_found
        if (result.isEmpty() || result.size.toULong() < size!!.pointed.value) {
            return cgltf_result.cgltf_result_data_too_short
        }
        run {
            val result2 = nativeHeap.allocArray<ByteVar>(result.size)
            result.usePinned { result -> memcpy(result2, result.addressOf(0), result.get().size.convert()) }
            size.pointed.value = result.size.convert()
            data!!.pointed.value = result2
            return cgltf_result.cgltf_result_success
        }
    } catch (ex: OutOfMemoryError) {
        return cgltf_result.cgltf_result_out_of_memory
    } catch (ex: Throwable) {
        return cgltf_result.cgltf_result_io_error
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReleaseCallback(
    memory: CPointer<cgltf_memory_options>?,
    file: CPointer<cgltf_file_options>?,
    data: COpaquePointer?,
) {
    if (data != null) {
        nativeHeap.free(data.rawValue)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun <T> Cache.GetOrCreateObject(key: COpaquePointer, defaultValue: () -> T): T {
    return this.getOrPut(key) { defaultValue.invoke() as Any } as T
}

@OptIn(ExperimentalForeignApi::class)
private fun Cache.GetNode(node: cgltf_node): Node? {
    return this[node.ptr] as Node?
}
