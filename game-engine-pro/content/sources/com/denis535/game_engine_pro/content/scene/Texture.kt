package com.denis535.game_engine_pro.content.scene

public class Texture(
    public val Image: Image?,
    public val Sampler: Sampler?,
)

public class Image(
    public val Name: String?,
    public val MimeType: String?,
    public val Data: UByteArray?,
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
