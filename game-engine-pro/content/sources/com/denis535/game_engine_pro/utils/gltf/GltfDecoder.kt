package com.denis535.game_engine_pro.utils.gltf

import com.denis535.game_engine_pro.content.scene.*
import kotlinx.cinterop.*
import libs.cgltf.*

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

    @OptIn(ExperimentalForeignApi::class)
    private val SceneCache = HashMap<CPointer<cgltf_scene>, Scene>()

    @OptIn(ExperimentalForeignApi::class)
    private val NodeCache = HashMap<CPointer<cgltf_node>, Node>()

    @OptIn(ExperimentalForeignApi::class)
    private val MeshCache = HashMap<CPointer<cgltf_mesh>, Mesh>()

    @OptIn(ExperimentalForeignApi::class)
    private val SkinCache = HashMap<CPointer<cgltf_skin>, Skin>()

    @OptIn(ExperimentalForeignApi::class)
    private val CameraCache = HashMap<CPointer<cgltf_camera>, Camera>()

    @OptIn(ExperimentalForeignApi::class)
    private val LightCache = HashMap<CPointer<cgltf_light>, Light>()

    @OptIn(ExperimentalForeignApi::class)
    private val AnimationClipCache = HashMap<CPointer<cgltf_animation>, AnimationClip>()

    @OptIn(ExperimentalForeignApi::class)
    private val MaterialCache = HashMap<CPointer<cgltf_material>, Material>()

    @OptIn(ExperimentalForeignApi::class)
    private val TextureCache = HashMap<CPointer<cgltf_texture>, Texture>()

    @OptIn(ExperimentalForeignApi::class)
    private val ImageCache = HashMap<CPointer<cgltf_image>, Image>()

    @OptIn(ExperimentalForeignApi::class)
    private val SamplerCache = HashMap<CPointer<cgltf_sampler>, Sampler>()

    @OptIn(ExperimentalForeignApi::class)
    private val FloatArrayCache = HashMap<CPointer<cgltf_accessor>, FloatArray>()

    @OptIn(ExperimentalForeignApi::class)
    private val UIntArrayCache = HashMap<CPointer<cgltf_accessor>, UIntArray>()

    @OptIn(ExperimentalForeignApi::class)
    private val IndexArrayCache = HashMap<CPointer<cgltf_accessor>, UIntArray>()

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
            return this@GltfDecoder.CreateScene(scene.pointed)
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
                return this@GltfDecoder.CreateScene(scene)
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
                result += this@GltfDecoder.CreateScene(scene)
            }
        }
        return result
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetNode(predicate: (String?) -> Boolean): Node? {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.nodes_count.toInt()
        val nodes = this.Gltf.pointed.nodes
        for (i in 0 until count) {
            val node = nodes!![i]
            if (predicate(node.name?.toKString())) {
                return this.CreateNode(node)
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetNodes(predicate: (String?) -> Boolean): List<Node> {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.nodes_count.toInt()
        val nodes = this.Gltf.pointed.nodes
        val result = mutableListOf<Node>()
        for (i in 0 until count) {
            val node = nodes!![i]
            val name = node.name?.toKString()
            if (predicate(name)) {
                result += this.CreateNode(node)
            }
        }
        return result
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetMesh(predicate: (String?) -> Boolean): Mesh? {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.meshes_count.toInt()
        val meshes = this.Gltf.pointed.meshes
        for (i in 0 until count) {
            val mesh = meshes!![i]
            val name = mesh.name?.toKString()
            if (predicate(name)) {
                return this.CreateMesh(mesh)
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetMeshes(predicate: (String?) -> Boolean): List<Mesh> {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.meshes_count.toInt()
        val meshes = this.Gltf.pointed.meshes
        val result = mutableListOf<Mesh>()
        for (i in 0 until count) {
            val mesh = meshes!![i]
            val name = mesh.name?.toKString()
            if (predicate(name)) {
                result += this.CreateMesh(mesh)
            }
        }
        return result
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetSkin(predicate: (String?) -> Boolean): Skin? {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.skins_count.toInt()
        val skins = this.Gltf.pointed.skins
        for (i in 0 until count) {
            val skin = skins!![i]
            val name = skin.name?.toKString()
            if (predicate(name)) {
                return this.CreateSkin(skin)
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetSkins(predicate: (String?) -> Boolean): List<Skin> {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.skins_count.toInt()
        val skins = this.Gltf.pointed.skins
        val result = mutableListOf<Skin>()
        for (i in 0 until count) {
            val skin = skins!![i]
            val name = skin.name?.toKString()
            if (predicate(name)) {
                result += this.CreateSkin(skin)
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
    public fun GetMaterial(predicate: (String?) -> Boolean): Material? {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.materials_count.toInt()
        val materials = this.Gltf.pointed.materials
        for (i in 0 until count) {
            val material = materials!![i]
            val name = material.name?.toKString()
            if (predicate(name)) {
                return this.CreateMaterial(material)
            }
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun GetMaterials(predicate: (String?) -> Boolean): List<Material> {
        check(!this.IsClosed)
        val count = this.Gltf.pointed.materials_count.toInt()
        val materials = this.Gltf.pointed.materials
        val result = mutableListOf<Material>()
        for (i in 0 until count) {
            val material = materials!![i]
            val name = material.name?.toKString()
            if (predicate(name)) {
                result += this.CreateMaterial(material)
            }
        }
        return result
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateScene(scene: cgltf_scene): Scene {
        return this.SceneCache.getOrPut(scene.ptr) {
            val name = scene.name?.toKString()
            val roots = List(scene.nodes_count.toInt()) {
                val root = scene.nodes!![it]
                this.CreateNode(root!!.pointed)
            }
            Scene(name, roots)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateNode(node: cgltf_node): Node {
        this.NodeCache[node.ptr]?.let { return it }
        return this.NodeCache.getOrPut(node.ptr) {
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
            Node(name, translation, rotation, scale, matrix)
        }.apply {
            this.Mesh = node.mesh?.let { this@GltfDecoder.CreateMesh(it.pointed) }
            this.MeshMorphTargetWeights = if (node.weights_count > 0UL) {
                FloatArray(node.weights_count.toInt()) { node.weights!![it] }
            } else {
                null
            }
            this.Skin = node.skin?.let { this@GltfDecoder.CreateSkin(it.pointed) }
            this.Camera = node.camera?.let { this@GltfDecoder.CreateCamera(it.pointed) }
            this.Light = node.light?.let { this@GltfDecoder.CreateLight(it.pointed) }
            this.Children = List(node.children_count.toInt()) {
                this@GltfDecoder.CreateNode(node.children!![it]!!.pointed)
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateMesh(mesh: cgltf_mesh): Mesh {
        return this.MeshCache.getOrPut(mesh.ptr) {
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
        this.SkinCache[skin.ptr]?.let { return it }
        return this.SkinCache.getOrPut(skin.ptr) {
            val name = skin.name?.toKString()
            Skin(name)
        }.apply {
            this.Skeleton = skin.skeleton?.let { this@GltfDecoder.CreateNode(it.pointed) }
            this.Joints = List(skin.joints_count.toInt()) { this@GltfDecoder.CreateNode(skin.joints!![it]!!.pointed) }
            this.InverseBindMatrices = skin.inverse_bind_matrices?.let { accessor ->
                val floats = this@GltfDecoder.GetFloatArray(accessor.pointed)
                List(this.Joints!!.size) {
                    val i = it * 16
                    Matrix4x4(
                        floats[i + 0], floats[i + 1], floats[i + 2], floats[i + 3],
                        floats[i + 4], floats[i + 5], floats[i + 6], floats[i + 7],
                        floats[i + 8], floats[i + 9], floats[i + 10], floats[i + 11],
                        floats[i + 12], floats[i + 13], floats[i + 14], floats[i + 15],
                    )
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateCamera(camera: cgltf_camera): Camera {
        return this.CameraCache.getOrPut(camera.ptr) {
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
        return this.LightCache.getOrPut(light.ptr) {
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
    private fun CreateAnimationClip(animation: cgltf_animation): AnimationClip {
        return this.AnimationClipCache.getOrPut(animation.ptr) {
            val name = animation.name?.toKString()
            val tracks = mutableListOf<AnimationTrack>()
            for (i in 0 until animation.channels_count.toInt()) {
                val channel = animation.channels!![i]
                val targetNode = channel.target_node?.let {
                    this.CreateNode(it.pointed)
                }
                val targetPath = when (channel.target_path) {
                    cgltf_animation_path_type.cgltf_animation_path_type_translation -> TargetPath.Translation
                    cgltf_animation_path_type.cgltf_animation_path_type_rotation -> TargetPath.Rotation
                    cgltf_animation_path_type.cgltf_animation_path_type_scale -> TargetPath.Scale
                    cgltf_animation_path_type.cgltf_animation_path_type_weights -> TargetPath.MeshMorphTargetWeights
                    else -> null
                }
                if (targetNode != null && targetPath != null) {
                    val sampler = channel.sampler!!.pointed
                    val times = this.GetFloatArray(sampler.input!!.pointed)
                    val values = this.GetFloatArray(sampler.output!!.pointed)
                    val interpolation = when (val interpolation = sampler.interpolation) {
                        cgltf_interpolation_type.cgltf_interpolation_type_linear -> Interpolation.Linear
                        cgltf_interpolation_type.cgltf_interpolation_type_step -> Interpolation.Step
                        cgltf_interpolation_type.cgltf_interpolation_type_cubic_spline -> Interpolation.CubicSpline
                        else -> error("Interpolation is not supported: $interpolation")
                    }
                    tracks += AnimationTrack(targetNode, targetPath, times, values, interpolation)
                }
            }
            AnimationClip(name, tracks)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateMaterial(material: cgltf_material): Material {
        return this.MaterialCache.getOrPut(material.ptr) {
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
    private fun CreateTextureView(textureView: cgltf_texture_view): TextureView? {
        val texture = textureView.texture
        if (texture != null) {
            val texture = this.CreateTexture(texture.pointed)
            val texCoordsIndex = textureView.texcoord
            return TextureView(texture, texCoordsIndex)
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateNormalTextureView(textureView: cgltf_texture_view): NormalTextureView? {
        val texture = textureView.texture
        if (texture != null) {
            val texture = this.CreateTexture(texture.pointed)
            val texCoordsIndex = textureView.texcoord
            val scale = textureView.scale
            return NormalTextureView(texture, texCoordsIndex, scale)
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateOcclusionTextureView(textureView: cgltf_texture_view): OcclusionTextureView? {
        val texture = textureView.texture
        if (texture != null) {
            val texture = this.CreateTexture(texture.pointed)
            val texCoordsIndex = textureView.texcoord
            val strength = textureView.scale
            return OcclusionTextureView(texture, texCoordsIndex, strength)
        }
        return null
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateTexture(texture: cgltf_texture): Texture {
        return this.TextureCache.getOrPut(texture.ptr) {
            val image = texture.image?.let { this.CreateImage(it.pointed) }
            val sampler = texture.sampler?.let { this.CreateSampler(it.pointed) }
            Texture(image, sampler)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateImage(image: cgltf_image): Image {
        return this.ImageCache.getOrPut(image.ptr) {
            val name = image.name?.toKString()
            val mimeType = image.mime_type?.toKString()
            val data = image.buffer_view?.let { view ->
                cgltf_buffer_view_data(view)?.ReadUBytes(view.pointed.size.toInt())
            }
            val uri = image.uri?.toKString()
            Image(name, mimeType, data, uri)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun CreateSampler(sampler: cgltf_sampler): Sampler {
        return this.SamplerCache.getOrPut(sampler.ptr) {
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
        return this.FloatArrayCache.getOrPut(accessor.ptr) {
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
        return this.UIntArrayCache.getOrPut(accessor.ptr) {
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
        return this.IndexArrayCache.getOrPut(accessor.ptr) {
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
            size.pointed.value = result.size.convert()
            data!!.pointed.value = result.ReadUBytesNative()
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
private fun CPointer<UByteVar>.ReadUBytes(count: Int): UByteArray {
    return this.readBytes(count).asUByteArray()
}

@OptIn(ExperimentalForeignApi::class)
private fun UByteArray.ReadUBytesNative(): CPointer<UByteVar> {
    val result = nativeHeap.allocArray<UByteVar>(this.size)
    this.usePinned {
        MemCopyTo(it.addressOf(0), result, this.size)
    }
    return result
}

@OptIn(ExperimentalForeignApi::class)
private fun MemCopyTo(
    source: CPointer<UByteVar>,
    destination: CPointer<UByteVar>,
    size: Int,
) {
    for (i in 0 until size) {
        destination[i] = source[i]
    }
}
