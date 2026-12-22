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
        "EXT_mesh_gpu_instancing",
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
                    val model = this.alloc<CPointerVar<cgltf_data>>()
                    check(cgltf_parse(options.ptr, data.addressOf(0), data.get().size.convert(), model.ptr) == cgltf_result.cgltf_result_success) { "Can not decode model" }
                    try {
                        check(cgltf_load_buffers(options.ptr, model.value, path) == cgltf_result.cgltf_result_success) { "Can not decode model" }
                        check(cgltf_validate(model.value) == cgltf_result.cgltf_result_success) { "Can not decode model" }
                        this@GltfDecoder.GetInfo(model.pointed!!)
//                        this@GltfDecoder.GetBuffers(model.pointed!!)
//                        this@GltfDecoder.GetAccessors(model.pointed!!)
                        this@GltfDecoder.GetImages(model.pointed!!)
                        this@GltfDecoder.GetSamplers(model.pointed!!)
                        this@GltfDecoder.GetTextures(model.pointed!!)
                        this@GltfDecoder.GetMaterials(model.pointed!!)
                        this@GltfDecoder.GetMeshes(model.pointed!!)
                        this@GltfDecoder.GetCameras(model.pointed!!)
                        this@GltfDecoder.GetLights(model.pointed!!)
                        this@GltfDecoder.GetSkins(model.pointed!!)
                        this@GltfDecoder.GetAnimations(model.pointed!!)
                        this@GltfDecoder.GetNodes(model.pointed!!)
                        this@GltfDecoder.GetScenes(model.pointed!!)
                    } finally {
                        cgltf_free(model.value) // до того, как data будет откреплён
                    }
                }
            }
        } finally {
            readerStableRef.dispose()
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetInfo(model: cgltf_data) {
        val asset = model.asset
        val version = asset.version?.toKString()
        val minVersion = asset.min_version?.toKString()
        val generator = asset.generator?.toKString()
        val copyright = asset.copyright?.toKString()
        for (i in 0 until model.extensions_used_count.toInt()) {
            val extension = model.extensions_used!![i]?.toKString()
        }
        for (i in 0 until model.extensions_required_count.toInt()) {
            val extension = model.extensions_required!![i]?.toKString()
            check(extension in this.SupportedExtensions) { "Extension is not supported: $extension" }
        }
        for (i in 0 until model.variants_count.toInt()) {
            val variant = model.variants!![i].name?.toKString()
        }
    }

//    @OptIn(ExperimentalForeignApi::class)
//    private fun GetBuffers(model: cgltf_data) {
//        for (i in 0 until model.buffers_count.toInt()) {
//            val buffer = model.buffers!![i]
//            val name = buffer.name?.toKString()
//            val size = buffer.size
//            val uri = buffer.uri?.toKString()
//        }
//        for (i in 0 until model.buffer_views_count.toInt()) {
//            val bufferView = model.buffer_views!![i]
//            val name = bufferView.name?.toKString()
//            val type = bufferView.type
//            val size = bufferView.size
//            val offset = bufferView.offset
//            val stride = bufferView.stride
//        }
//    }
//
//    @OptIn(ExperimentalForeignApi::class)
//    private fun GetAccessors(model: cgltf_data) {
//        for (i in 0 until model.accessors_count.toInt()) {
//            val accessor = model.accessors!![i]
//            val name = accessor.name?.toKString()
//            val elementType = accessor.type
//            val elementCount = accessor.count
//            val componentType = accessor.component_type
//            val isNormalized = accessor.normalized != 0
//            val isSparse = accessor.is_sparse != 0
//            val offset = accessor.offset
//            val stride = accessor.stride
//            val bufferView = accessor.buffer_view
//        }
//    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetImages(model: cgltf_data) {
        for (i in 0 until model.images_count.toInt()) {
            val image = model.images!![i]
            val name = image.name?.toKString()
            val type = image.mime_type?.toKString()
            val uri = image.uri?.toKString()
            val data = image.buffer_view?.let { view ->
                cgltf_buffer_view_data(view)?.readBytes(view.pointed.size.toInt())
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetSamplers(model: cgltf_data) {
        for (i in 0 until model.samplers_count.toInt()) {
            val sampler = model.samplers!![i]
            val mag = sampler.mag_filter
            val min = sampler.min_filter
            val wrapU = sampler.wrap_s
            val wrapV = sampler.wrap_t
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetTextures(model: cgltf_data) {
        for (i in 0 until model.textures_count.toInt()) {
            val texture = model.textures!![i]
            val image = texture.image // png/jpeg/webp
            val basisu = texture.basisu_image // ktx2
            val sampler = texture.sampler
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetMaterials(model: cgltf_data) {
        for (i in 0 until model.materials_count.toInt()) {
            val material = model.materials!![i]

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
//                if (material.has_iridescence != 0) {
//                    val iridescence_ = material.iridescence
//                    val iridescence = iridescence_.iridescence_factor
//                    val iridescenceTexture = iridescence_.iridescence_texture
//                    val iridescenceIor = iridescence_.iridescence_ior
//                    val iridescenceThicknessMin = iridescence_.iridescence_thickness_min
//                    val iridescenceThicknessMax = iridescence_.iridescence_thickness_max
//                    val iridescenceThicknessTexture = iridescence_.iridescence_thickness_texture
//                } else {
//                    val iridescenceIor = 1.3f
//                    val iridescenceThicknessMin = 100f
//                    val iridescenceThicknessMax = 400f
//                }
            }
//            run {
//                if (material.has_transmission != 0) {
//                    val transmission_ = material.transmission
//                    val transmission = transmission_.transmission_factor
//                    val transmissionTexture = transmission_.transmission_texture
//                }
//                if (material.has_volume != 0) {
//                    val volume_ = material.volume
//                    val thickness = volume_.thickness_factor
//                    val thicknessTexture = volume_.thickness_texture
//                    val attenuationColor = List(3) { volume_.attenuation_color[it] }
//                    val attenuationDistance = volume_.attenuation_distance
//                }
//                val dispersion = if (material.has_dispersion != 0) {
//                    material.dispersion.dispersion
//                } else {
//                    0.0f
//                }
//            }
//            run {
//                if (material.has_sheen != 0) {
//                    val sheen_ = material.sheen
//
//                    val sheenColor = List(3) { sheen_.sheen_color_factor[it] }
//                    val sheenColorTexture = sheen_.sheen_color_texture
//
//                    val sheenRoughness = sheen_.sheen_roughness_factor
//                    val sheenRoughnessTexture = sheen_.sheen_roughness_texture
//                }
//                if (material.has_clearcoat != 0) {
//                    val clearcoat_ = material.clearcoat
//
//                    val clearcoat = clearcoat_.clearcoat_factor
//                    val clearcoatTexture = clearcoat_.clearcoat_texture
//
//                    val clearcoatRoughness = clearcoat_.clearcoat_roughness_factor
//                    val clearcoatRoughnessTexture = clearcoat_.clearcoat_roughness_texture
//
//                    val clearcoatNormalTexture = clearcoat_.clearcoat_normal_texture
//                }
//            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetMeshes(model: cgltf_data) {
        for (i in 0 until model.meshes_count.toInt()) {
            val mesh = model.meshes!![i]
            val name = mesh.name?.toKString()
            val meshMorphTargetNames = List(mesh.target_names_count.toInt()) { mesh.target_names!![it]!!.toKString() }
//            val defaultMeshMorphTargetWeights = List(mesh.weights_count.toInt()) { mesh.weights!![it] }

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
//                val mappings = List(primitive.mappings_count.toInt()) {
//                    val material = primitive.mappings!![it].material
//                    val variant = primitive.mappings!![it].variant.toInt()
//                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetCameras(model: cgltf_data) {
        for (i in 0 until model.cameras_count.toInt()) {
            val camera = model.cameras!![i]
            val name = camera.name?.toKString()
            val type = camera.type
            when (type) {
                cgltf_camera_type.cgltf_camera_type_perspective -> {
                    val perspective = camera.data.perspective
                    val yfov = perspective.yfov
                    val aspect = if (perspective.has_aspect_ratio != 0) perspective.aspect_ratio else null
                    val znear = perspective.znear
                    val zfar = if (perspective.has_zfar != 0) perspective.zfar else null
                }
                cgltf_camera_type.cgltf_camera_type_orthographic -> {
                    val orthographic = camera.data.orthographic
                    val xmag = orthographic.xmag
                    val ymag = orthographic.ymag
                    val znear = orthographic.znear
                    val zfar = orthographic.zfar
                }
                else -> {}
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetLights(model: cgltf_data) {
        for (i in 0 until model.lights_count.toInt()) {
            val light = model.lights!![i]
            val name = light.name?.toKString()
            val type = light.type
            val color = List(3) { light.color[it] }
            val intensity = light.intensity
            val range = light.range
            val spot_inner_cone_angle = light.spot_inner_cone_angle
            val spot_outer_cone_angle = light.spot_outer_cone_angle
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetSkins(model: cgltf_data) {
        for (i in 0 until model.skins_count.toInt()) {
            val skin = model.skins!![i]
            val name = skin.name?.toKString()
            val joints = List(skin.joints_count.toInt()) { skin.joints!![it] }
            val inverseBindMatrices = skin.inverse_bind_matrices?.let { accessor ->
                val elements = GetFloatElements(accessor.pointed)
                check(elements.size == joints.size * 16) { "Can not get inverse bind matrices" }
                List(joints.size) { elements.copyOfRange(it * 16, it * 16 + 16) }
            }
            val skeleton = skin.skeleton
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetAnimations(model: cgltf_data) {
        for (i in 0 until model.animations_count.toInt()) {
            val animation = model.animations!![i]
            val name = animation.name?.toKString()
            val frames = List(animation.samplers_count.toInt()) {
                val frame = animation.samplers!![it]
                val interpolation = frame.interpolation
                val times = GetFloatElements(frame.input!!.pointed)
                val values = GetFloatElements(frame.output!!.pointed)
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
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetNodes(model: cgltf_data) {
        for (i in 0 until model.nodes_count.toInt()) {
            val node = model.nodes!![i]
            val name = node.name?.toKString()
            val matrix = run {
                val result = FloatArray(16)
                result.usePinned { result -> cgltf_node_transform_local(node.ptr, result.addressOf(0)) }
                result
            }
            val finalMatrix = run {
                val result = FloatArray(16)
                result.usePinned { result -> cgltf_node_transform_world(node.ptr, result.addressOf(0)) }
                result
            }
            val parent = node.parent
            val children = List(node.children_count.toInt()) { node.children!![it] }
            val mesh = node.mesh
            val camera = node.camera
            val light = node.light
            val skin = node.skin
//            val defaultMeshMorphTargetWeights = List(node.weights_count.toInt()) { node.weights!![it] }
            if (node.has_mesh_gpu_instancing != 0) {
                val instancing = node.mesh_gpu_instancing
                val attributes = List(instancing.attributes_count.toInt()) {
                    GetMeshInstancingAttribute(instancing.attributes!![it])
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetScenes(model: cgltf_data) {
        for (i in 0 until model.scenes_count.toInt()) {
            val scene = model.scenes!![i]
            val isDefault = scene.ptr == model.scene
            val name = scene.name?.toKString()
            val roots = List(scene.nodes_count.toInt()) { scene.nodes!![it] }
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
            val positions = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_normal -> {
            val normals = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_tangent -> {
            val tangents = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_color -> {
            val index = attribute.index
            val colors = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_texcoord -> {
            val index = attribute.index
            val texcoords = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_joints -> {
            val index = attribute.index
            val joints = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_weights -> {
            val index = attribute.index
            val jointsWeights = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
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
            val positions = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_normal -> {
            val normals = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_tangent -> {
            val tangents = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) }
        }
        cgltf_attribute_type.cgltf_attribute_type_custom -> {
        }
        else -> {
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun GetMeshInstancingAttribute(attribute: cgltf_attribute) {
    val name = attribute.name?.toKString()
    val type = attribute.type
    when (name) {
        "TRANSLATION" -> {
            val translations = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) } // vec3, по одному на экземпляр
        }
        "ROTATION" -> {
            val rotations = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) } // vec4, кватернион x y z w
        }
        "SCALE" -> {
            val scales = attribute.data?.let { accessor -> GetFloatElements(accessor.pointed) } // vec3
        }
        else -> {}
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun GetFloatElements(accessor: cgltf_accessor): FloatArray {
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
