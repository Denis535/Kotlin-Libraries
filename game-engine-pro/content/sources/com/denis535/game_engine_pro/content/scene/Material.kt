package com.denis535.game_engine_pro.content.scene

public class Material(
    public val Name: String?,
    public val IsUnlit: Boolean,
    public val IsDoubleSided: Boolean,
    public val AlphaMode: AlphaMode,
    public val AlphaCutOff: Float,
    public val MetallicRoughness: MetallicRoughness,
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

public data class MetallicRoughness(
    public val BaseColor: RGBA,
    public val BaseColorTexture: TextureView?,
    public val Metallic: Float,
    public val Roughness: Float,
    public val MetallicRoughnessTexture: TextureView?,
)

public data class Emissive(
    public val Color: RGB,
    public val ColorTexture: TextureView?,
    public val Strength: Float?,
)

public data class Specular(
    public val Value: Float,
    public val Texture: TextureView?,
    public val Color: RGB,
    public val ColorTexture: TextureView?,
)

public data class Anisotropy(
    public val Strength: Float,
    public val Rotation: Float,
    public val Texture: TextureView?,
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
