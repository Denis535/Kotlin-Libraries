package com.denis535.game_engine_pro.content.scene

public class TextureView(
    public val Texture: Texture,
    public val TexCoordsIndex: Int,
)

public class NormalTextureView(
    public val Texture: Texture,
    public val TexCoordsIndex: Int,
    public val Scale: Float,
)

public class OcclusionTextureView(
    public val Texture: Texture,
    public val TexCoordsIndex: Int,
    public val Strength: Float,
)
