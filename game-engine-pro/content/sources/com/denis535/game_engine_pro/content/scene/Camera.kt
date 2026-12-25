package com.denis535.game_engine_pro.content.scene

public sealed class Camera {
    public abstract val Name: String?
}

public data class OrthographicCamera(
    public override val Name: String?,
    public val XMag: Float,
    public val YMag: Float,
    public val ZNear: Float,
    public val ZFar: Float,
) : Camera()

public data class PerspectiveCamera(
    public override val Name: String?,
    public val YFov: Float,
    public val AspectRatio: Float?,
    public val ZNear: Float,
    public val ZFar: Float?,
) : Camera()
