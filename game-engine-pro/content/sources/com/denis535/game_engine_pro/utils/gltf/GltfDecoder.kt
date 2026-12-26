package com.denis535.game_engine_pro.utils.gltf

import com.denis535.game_engine_pro.content.scene.*
import kotlinx.cinterop.*
import libs.cgltf.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
private typealias Cache = HashMap<COpaquePointer, Any>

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
    public fun DecodeScene(data: UByteArray, path: String?, reader: (uri: String) -> UByteArray?): Scene {
        val readerStableRef = StableRef.create(reader)
        try {
            memScoped {
                val options = this.alloc<cgltf_options>()
                options.file.read = staticCFunction(::ReadCallback)
                options.file.release = staticCFunction(::ReleaseCallback)
                options.file.user_data = readerStableRef.asCPointer()
                data.usePinned { data ->
                    val gltf = this.alloc<CPointerVar<cgltf_data>>()
                    check(cgltf_parse(options.ptr, data.addressOf(0), data.get().size.convert(), gltf.ptr) == cgltf_result.cgltf_result_success) { "Can not decode scene" }
                    try {
                        check(cgltf_load_buffers(options.ptr, gltf.value, path) == cgltf_result.cgltf_result_success) { "Can not decode scene" }
                        check(cgltf_validate(gltf.value) == cgltf_result.cgltf_result_success) { "Can not decode scene" }
                        run {
                            val scene = gltf.pointed!!.scene ?: error("Can not decode scene")
                            val cache = Cache()
                            this@GltfDecoder.Validate(gltf.pointed!!)
                            return this@GltfDecoder.CreateScene(scene.pointed, gltf.pointed!!, cache)
                        }
                    } finally {
                        cgltf_free(gltf.value)
                    }
                }
            }
        } finally {
            readerStableRef.dispose()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun DecodeScenes(data: UByteArray, path: String?, reader: (uri: String) -> UByteArray?): List<Scene> {
        val readerStableRef = StableRef.create(reader)
        try {
            memScoped {
                val options = this.alloc<cgltf_options>()
                options.file.read = staticCFunction(::ReadCallback)
                options.file.release = staticCFunction(::ReleaseCallback)
                options.file.user_data = readerStableRef.asCPointer()
                data.usePinned { data ->
                    val gltf = this.alloc<CPointerVar<cgltf_data>>()
                    check(cgltf_parse(options.ptr, data.addressOf(0), data.get().size.convert(), gltf.ptr) == cgltf_result.cgltf_result_success) { "Can not decode scenes" }
                    try {
                        check(cgltf_load_buffers(options.ptr, gltf.value, path) == cgltf_result.cgltf_result_success) { "Can not decode scenes" }
                        check(cgltf_validate(gltf.value) == cgltf_result.cgltf_result_success) { "Can not decode scenes" }
                        run {
                            val count = gltf.pointed!!.scenes_count.toInt()
                            val scenes = gltf.pointed!!.scenes ?: error("Can not decode scenes")
                            val cache = Cache()
                            this@GltfDecoder.Validate(gltf.pointed!!)
                            return this@GltfDecoder.CreateScenes(count, scenes, gltf.pointed!!, cache)
                        }
                    } finally {
                        cgltf_free(gltf.value)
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
    private fun CreateScene(scene: cgltf_scene, gltf: cgltf_data, cache: Cache): Scene {
        val scene = run {
            val name = scene.name?.toKString()
            val roots = List(scene.nodes_count.toInt()) {
                val root = scene.nodes!![it]
                this.CreateNode(root!!.pointed, cache)
            }
            Scene(name, roots)
        }
        for (i in 0 until gltf.nodes_count.toInt()) {
            val nativeNode = gltf.nodes!![i]
            val node = cache[nativeNode.ptr] as? Node
            if (node != null) {
                node.Mesh = nativeNode.mesh?.let { this.CreateMesh(it.pointed, cache) }
                node.MeshMorphTargetWeights = if (nativeNode.weights_count > 0UL) {
                    FloatArray(nativeNode.weights_count.toInt()) { nativeNode.weights!![it] }
                } else {
                    null
                }
                node.Skin = nativeNode.skin?.let { this.CreateSkin(it.pointed, cache) }
                node.Camera = nativeNode.camera?.let { this.CreateCamera(it.pointed, cache) }
                node.Light = nativeNode.light?.let { this.CreateLight(it.pointed, cache) }
            }
        }
        return scene
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateScenes(count: Int, scenes: CPointer<cgltf_scene>, gltf: cgltf_data, cache: Cache): List<Scene> {
        val scenes = List(count) {
            val scene = scenes[it]
            val name = scene.name?.toKString()
            val roots = List(scene.nodes_count.toInt()) {
                val root = scene.nodes!![it]
                this.CreateNode(root!!.pointed, cache)
            }
            Scene(name, roots)
        }
        for (i in 0 until gltf.nodes_count.toInt()) {
            val nativeNode = gltf.nodes!![i]
            val node = cache[nativeNode.ptr] as? Node
            if (node != null) {
                node.Mesh = nativeNode.mesh?.let { this.CreateMesh(it.pointed, cache) }
                node.MeshMorphTargetWeights = if (nativeNode.weights_count > 0UL) {
                    FloatArray(nativeNode.weights_count.toInt()) { nativeNode.weights!![it] }
                } else {
                    null
                }
                node.Skin = nativeNode.skin?.let { this.CreateSkin(it.pointed, cache) }
                node.Camera = nativeNode.camera?.let { this.CreateCamera(it.pointed, cache) }
                node.Light = nativeNode.light?.let { this.CreateLight(it.pointed, cache) }
            }
        }
        return scenes
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateAnimation(animation: cgltf_animation, cache: Cache): Animation? {
        val name = animation.name?.toKString()
        val samplers = List(animation.samplers_count.toInt()) {
            val sampler = animation.samplers!![it]
            val times = GetFloats(sampler.input!!.pointed)
            val values = GetFloats(sampler.output!!.pointed)
            val interpolation = when (val interpolation = sampler.interpolation) {
                cgltf_interpolation_type.cgltf_interpolation_type_linear -> AnimationInterpolation.Linear
                cgltf_interpolation_type.cgltf_interpolation_type_step -> AnimationInterpolation.Step
                cgltf_interpolation_type.cgltf_interpolation_type_cubic_spline -> AnimationInterpolation.CubicSpline
                else -> error("Interpolation is not supported: $interpolation")
            }
            AnimationSampler(times, values, interpolation)
        }
        val channels = List(animation.channels_count.toInt()) {
            val channel = animation.channels!![it]
            val samplerIndex = (0 until animation.samplers_count.toInt()).first { index -> animation.samplers!![index] == channel.sampler }
            val sampler = samplers[samplerIndex]
            val targetNode = channel.target_node?.let { this.GetNode(it.pointed, cache) } ?: return null
            val targetPath = when (val targetPath = channel.target_path) {
                cgltf_animation_path_type.cgltf_animation_path_type_translation -> AnimationTargetPath.Translation
                cgltf_animation_path_type.cgltf_animation_path_type_rotation -> AnimationTargetPath.Rotation
                cgltf_animation_path_type.cgltf_animation_path_type_scale -> AnimationTargetPath.Scale
                cgltf_animation_path_type.cgltf_animation_path_type_weights -> AnimationTargetPath.Weights
                else -> error("TargetPath is not supported: $targetPath")
            }
            AnimationChannel(sampler, targetNode, targetPath)
        }
        return Animation(name, samplers, channels)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateNode(node: cgltf_node, cache: Cache): Node {
        return cache.getOrPut2(node.ptr) {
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
            val children = List(node.children_count.toInt()) { this.CreateNode(node.children!![it]!!.pointed, cache) }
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
    private fun GetNode(node: cgltf_node, cache: Cache): Node? {
        return cache[node.ptr] as Node?
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateMesh(mesh: cgltf_mesh, cache: Cache): Mesh {
        return cache.getOrPut2(mesh.ptr) {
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
                val indices = primitive.indices?.let { accessor -> GetIndices(accessor.pointed) }
                val material = primitive.material?.let { this.CreateMaterial(it.pointed, cache) }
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
                val positions = GetFloats(attribute.data!!.pointed)
                return PositionVertexAttribute(name, positions)
            }
            cgltf_attribute_type.cgltf_attribute_type_normal -> {
                val normals = GetFloats(attribute.data!!.pointed)
                return NormalVertexAttribute(name, normals)
            }
            cgltf_attribute_type.cgltf_attribute_type_tangent -> {
                val tangents = GetFloats(attribute.data!!.pointed)
                return TangentVertexAttribute(name, tangents)
            }
            cgltf_attribute_type.cgltf_attribute_type_color -> {
                val data = attribute.data!!.pointed
                val colors = GetFloats(data)
                val index = attribute.index
                return when (val type = data.type) {
                    cgltf_type.cgltf_type_vec3 -> ColorVertexAttribute(name, colors, index)
                    cgltf_type.cgltf_type_vec4 -> ColorAlphaVertexAttribute(name, colors, index)
                    else -> error("Color is not supported: $type")
                }
            }
            cgltf_attribute_type.cgltf_attribute_type_texcoord -> {
                val texCoords = GetFloats(attribute.data!!.pointed)
                val index = attribute.index
                return TexCoordVertexAttribute(name, texCoords, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_joints -> {
                val joints = GetUInts(attribute.data!!.pointed)
                val index = attribute.index
                return JointsVertexAttribute(name, joints, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_weights -> {
                val jointWeights = GetFloats(attribute.data!!.pointed)
                val index = attribute.index
                return JointWeightsVertexAttribute(name, jointWeights, index)
            }
            cgltf_attribute_type.cgltf_attribute_type_custom -> {
                val data = GetFloats(attribute.data!!.pointed)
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
                val positions = GetFloats(attribute.data!!.pointed)
                return PositionMorphTargetVertexAttribute(name, positions)
            }
            cgltf_attribute_type.cgltf_attribute_type_normal -> {
                val normals = GetFloats(attribute.data!!.pointed)
                return NormalMorphTargetVertexAttribute(name, normals)
            }
            cgltf_attribute_type.cgltf_attribute_type_tangent -> {
                val tangents = GetFloats(attribute.data!!.pointed)
                return TangentMorphTargetVertexAttribute(name, tangents)
            }
            cgltf_attribute_type.cgltf_attribute_type_custom -> {
                val data = GetFloats(attribute.data!!.pointed)
                return CustomMorphTargetVertexAttribute(name, data)
            }
            else -> {
                error("MorphTargetVertexAttribute is not supported: $type")
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateSkin(skin: cgltf_skin, cache: Cache): Skin {
        return cache.getOrPut2(skin.ptr) {
            val name = skin.name?.toKString()
            val skeleton = skin.skeleton?.let {
                this.GetNode(it.pointed, cache) ?: error("Can not create skin")
            }
            val joints = List(skin.joints_count.toInt()) {
                this.GetNode(skin.joints!![it]!!.pointed, cache) ?: error("Can not create skin")
            }
            val inverseBindMatrices = skin.inverse_bind_matrices?.let { accessor ->
                val floats = GetFloats(accessor.pointed)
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
    private fun CreateCamera(camera: cgltf_camera, cache: Cache): Camera {
        return cache.getOrPut2(camera.ptr) {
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
    private fun CreateLight(light: cgltf_light, cache: Cache): Light {
        return cache.getOrPut2(light.ptr) {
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
    private fun CreateMaterial(material: cgltf_material, cache: Cache): Material {
        return cache.getOrPut2(material.ptr) {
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
                val baseColorTexture = pbr.base_color_texture.let { this.CreateTextureView(it, cache) }
                val metallic = pbr.metallic_factor
                val roughness = pbr.roughness_factor
                val metallicRoughnessTexture = pbr.metallic_roughness_texture.let { this.CreateTextureView(it, cache) }
                MetallicRoughness(baseColor, baseColorTexture, metallic, roughness, metallicRoughnessTexture)
            }

            val normalTexture = material.normal_texture.let { this.CreateNormalTextureView(it, cache) }
            val occlusionTexture = material.occlusion_texture.let { this.CreateOcclusionTextureView(it, cache) }

            val emissive = run {
                val color = material.emissive_factor.let { RGB(it[0], it[1], it[2]) }
                val colorTexture = material.emissive_texture.let { this.CreateTextureView(it, cache) }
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
                val texture = specular.specular_texture.let { this.CreateTextureView(it, cache) }
                val color = specular.specular_color_factor.let { RGB(it[0], it[1], it[2]) }
                val colorTexture = specular.specular_color_texture.let { this.CreateTextureView(it, cache) }
                Specular(value, texture, color, colorTexture)
            } else {
                null
            }
            val anisotropy = if (material.has_anisotropy != 0) {
                val anisotropy = material.anisotropy
                val strength = anisotropy.anisotropy_strength
                val rotation = anisotropy.anisotropy_rotation
                val texture = anisotropy.anisotropy_texture.let { this.CreateTextureView(it, cache) }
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
    private fun CreateTextureView(textureView: cgltf_texture_view, cache: Cache): TextureView {
        return cache.getOrPut2(textureView.ptr) {
            val texture = textureView.texture?.let { this.CreateTexture(it.pointed, cache) }
            val texCoordsIndex = textureView.texcoord
            TextureView(texture, texCoordsIndex)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateNormalTextureView(textureView: cgltf_texture_view, cache: Cache): NormalTextureView {
        return cache.getOrPut2(textureView.ptr) {
            val texture = textureView.texture?.let { this.CreateTexture(it.pointed, cache) }
            val texCoordsIndex = textureView.texcoord
            val scale = textureView.scale
            NormalTextureView(texture, texCoordsIndex, scale)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateOcclusionTextureView(textureView: cgltf_texture_view, cache: Cache): OcclusionTextureView {
        return cache.getOrPut2(textureView.ptr) {
            val texture = textureView.texture?.let { this.CreateTexture(it.pointed, cache) }
            val texCoordsIndex = textureView.texcoord
            val strength = textureView.scale
            OcclusionTextureView(texture, texCoordsIndex, strength)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateTexture(texture: cgltf_texture, cache: Cache): Texture {
        return cache.getOrPut2(texture.ptr) {
            val image = texture.image?.let { this.CreateImage(it.pointed, cache) }
            val sampler = texture.sampler?.let { this.CreateSampler(it.pointed, cache) }
            Texture(image, sampler)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateImage(image: cgltf_image, cache: Cache): Image {
        return cache.getOrPut2(image.ptr) {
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
    private fun CreateSampler(sampler: cgltf_sampler, cache: Cache): Sampler {
        return cache.getOrPut2(sampler.ptr) {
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

}

@OptIn(ExperimentalForeignApi::class)
private fun <TValue> Cache.getOrPut2(key: COpaquePointer, defaultValue: () -> TValue): TValue {
    return this.getOrPut(key) { defaultValue.invoke() as Any } as TValue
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
        val result = reader(path!!.toKString())
        if (result == null) {
            return cgltf_result.cgltf_result_file_not_found
        }
        if (result.isEmpty()) {
            return cgltf_result.cgltf_result_data_too_short
        }
        val result2 = nativeHeap.allocArray<ByteVar>(result.size)
        result.usePinned { result -> memcpy(result2, result.addressOf(0), result.get().size.convert()) }
        size!!.pointed.value = result.size.convert()
        data!!.pointed.value = result2
        return cgltf_result.cgltf_result_success
    } catch (e: OutOfMemoryError) {
        return cgltf_result.cgltf_result_out_of_memory
    } catch (e: Throwable) {
        return cgltf_result.cgltf_result_io_error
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
