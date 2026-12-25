package com.denis535.game_engine_pro.content.scene

public data class TextureView(
    public val Texture: Texture?,
    public val TexCoordsIndex: Int,
)

public data class NormalTextureView(
    public val Texture: Texture?,
    public val TexCoordsIndex: Int,
    public val Scale: Float,
)

public data class OcclusionTextureView(
    public val Texture: Texture?,
    public val TexCoordsIndex: Int,
    public val Strength: Float,
)

public data class Texture(
    public val Image: Image?,
    public val Sampler: Sampler?,
)

public data class Image(
    public val Name: String?,
    public val MimeType: String?,
    public val Data: ByteArray?,
    public val Uri: String?,
)

public data class Sampler(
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
