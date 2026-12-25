package com.denis535.game_engine_pro.content.scene

public data class Mesh(
    public val Name: String?,
    public val Primitives: List<Primitive>,
    public val MorphTargetNames: List<String>?,
    public val MorphTargetWeights: FloatArray?,
)

public data class Primitive(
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

public data class VertexMorphTarget(
    public val VertexAttributes: List<VertexMorphTargetAttribute>,
)

public sealed class VertexAttribute {
    public abstract val Name: String?
}

public data class PositionVertexAttribute(
    public override val Name: String?,
    public val Positions: FloatArray,
) : VertexAttribute()

public data class NormalVertexAttribute(
    public override val Name: String?,
    public val Normals: FloatArray,
) : VertexAttribute()

public data class TangentVertexAttribute(
    public override val Name: String?,
    public val Tangents: FloatArray,
) : VertexAttribute()

public data class ColorVertexAttribute(
    public override val Name: String?,
    public val Colors: FloatArray,
    public val Index: Int,
) : VertexAttribute()

public data class ColorAlphaVertexAttribute(
    public override val Name: String?,
    public val Colors: FloatArray,
    public val Index: Int,
) : VertexAttribute()

public data class TexCoordVertexAttribute(
    public override val Name: String?,
    public val TexCoords: FloatArray,
    public val Index: Int,
) : VertexAttribute()

public data class JointsVertexAttribute(
    public override val Name: String?,
    public val Joints: UIntArray,
    public val Index: Int,
) : VertexAttribute()

public data class JointWeightsVertexAttribute(
    public override val Name: String?,
    public val JointWeights: FloatArray,
    public val Index: Int,
) : VertexAttribute()

public data class CustomVertexAttribute(
    public override val Name: String?,
    public val Data: FloatArray,
) : VertexAttribute()

public sealed class VertexMorphTargetAttribute {
    public abstract val Name: String?
}

public data class PositionVertexMorphTargetAttribute(
    public override val Name: String?,
    public val Positions: FloatArray,
) : VertexMorphTargetAttribute()

public data class NormalVertexMorphTargetAttribute(
    public override val Name: String?,
    public val Normals: FloatArray,
) : VertexMorphTargetAttribute()

public data class TangentVertexMorphTargetAttribute(
    public override val Name: String?,
    public val Tangents: FloatArray,
) : VertexMorphTargetAttribute()

public data class CustomVertexMorphTargetAttribute(
    public override val Name: String?,
    public val Data: FloatArray,
) : VertexMorphTargetAttribute()
