package com.denis535.game_engine_pro.content.scene

public class Scene(
    public val Name: String?,
    public val Roots: List<Node>,
)

public class Node(
    public val Name: String?,
    public val Translation: Translation?,
    public val Rotation: Rotation?,
    public val Scale: Scale?,
    public val Matrix: Matrix4x4?,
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
)

public class PositionVertexAttribute(
    name: String?,
    public val Positions: FloatArray,
) : VertexAttribute(name)

public class NormalVertexAttribute(
    name: String?,
    public val Normals: FloatArray,
) : VertexAttribute(name)

public class TangentVertexAttribute(
    name: String?,
    public val Tangents: FloatArray,
) : VertexAttribute(name)

public class ColorVertexAttribute(
    name: String?,
    public val Colors: FloatArray,
    public val Index: Int,
) : VertexAttribute(name)

public class ColorAlphaVertexAttribute(
    name: String?,
    public val Colors: FloatArray,
    public val Index: Int,
) : VertexAttribute(name)

public class TexCoordVertexAttribute(
    name: String?,
    public val TexCoords: FloatArray,
    public val Index: Int,
) : VertexAttribute(name)

public class JointsVertexAttribute(
    name: String?,
    public val Joints: UIntArray,
    public val Index: Int,
) : VertexAttribute(name)

public class JointWeightsVertexAttribute(
    name: String?,
    public val JointWeights: FloatArray,
    public val Index: Int,
) : VertexAttribute(name)

public class CustomVertexAttribute(
    name: String?,
    public val Data: FloatArray,
) : VertexAttribute(name)

public class VertexMorphTarget(
    public val VertexAttributes: List<VertexMorphTargetAttribute>,
)

public sealed class VertexMorphTargetAttribute(
    public val Name: String?,
)

public class PositionVertexMorphTargetAttribute(
    name: String?,
    public val Positions: FloatArray,
) : VertexMorphTargetAttribute(name)

public class NormalVertexMorphTargetAttribute(
    name: String?,
    public val Normals: FloatArray,
) : VertexMorphTargetAttribute(name)

public class TangentVertexMorphTargetAttribute(
    name: String?,
    public val Tangents: FloatArray,
) : VertexMorphTargetAttribute(name)

public class CustomVertexMorphTargetAttribute(
    name: String?,
    public val Data: FloatArray,
) : VertexMorphTargetAttribute(name)

public class Skin(
    public val Name: String?,
    public val Skeleton: Node?,
    public val Joints: List<Node>,
    public val InverseBindMatrices: List<Matrix4x4>?,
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
    public val Color: RGB,
    public val Intensity: Float,
)

public class PointLight(
    name: String?,
    color: RGB,
    intensity: Float,
    public val Range: Float?,
) : Light(name, color, intensity)

public class SpotLight(
    name: String?,
    color: RGB,
    intensity: Float,
    public val Range: Float?,
    public val InnerConeAngle: Float,
    public val OuterConeAngle: Float,
) : Light(name, color, intensity)

public class DirectionalLight(
    name: String?,
    color: RGB,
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
    public val BaseColor: RGBA,
    public val BaseColorTexture: TextureView?,
    public val Metallic: Float,
    public val Roughness: Float,
    public val MetallicRoughnessTexture: TextureView?,
)

public class Emissive(
    public val Color: RGB,
    public val ColorTexture: TextureView?,
    public val Strength: Float?,
)

public class Specular(
    public val Value: Float,
    public val Texture: TextureView?,
    public val Color: RGB,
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
    public val WrapU: WrapMode,
    public val WrapV: WrapMode,
    public val MinFilter: FilterMode?,
    public val MagFilter: FilterMode?,
)

public enum class WrapMode {
    ClampToEdge,
    Repeat,
    MirroredRepeat,
}

public enum class FilterMode {
    Linear,
    LinearMipmapLinear,
    LinearMipmapNearest,
    Nearest,
    NearestMipmapLinear,
    NearestMipmapNearest,
}

public data class Translation(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
)

public data class Rotation(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
    public val W: Float,
)

public data class Scale(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
)

public data class Matrix4x4(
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

public data class RGB(
    public val R: Float,
    public val G: Float,
    public val B: Float,
)

public data class RGBA(
    public val R: Float,
    public val G: Float,
    public val B: Float,
    public val A: Float,
)
