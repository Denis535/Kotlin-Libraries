package com.denis535.game_engine_pro.content.scene

public sealed class Light {
    public abstract val Name: String?
    public abstract val Color: RGB
    public abstract val Intensity: Float
}

public class PointLight(
    public override val Name: String?,
    public override val Color: RGB,
    public override val Intensity: Float,
    public val Range: Float?,
) : Light()

public class SpotLight(
    public override val Name: String?,
    public override val Color: RGB,
    public override val Intensity: Float,
    public val Range: Float?,
    public val InnerConeAngle: Float,
    public val OuterConeAngle: Float,
) : Light()

public class DirectionalLight(
    public override val Name: String?,
    public override val Color: RGB,
    public override val Intensity: Float,
) : Light()
