package com.denis535.game_engine_pro.content.scene

public data class Animation(
    public val Name: String?,
    public val Samplers: List<AnimationSampler>,
    public val Channels: List<AnimationChannel>,
)

public data class AnimationSampler(
    public val Times: FloatArray,
    public val Values: FloatArray,
    public val Interpolation: AnimationInterpolation,
)

public data class AnimationChannel(
    public val Sampler: AnimationSampler,
    public val TargetNode: Node,
    public val TargetPath: AnimationTargetPath,
)

public enum class AnimationInterpolation {
    Linear,
    Step,
    CubicSpline,
}

public enum class AnimationTargetPath {
    Translation,
    Rotation,
    Scale,
    Weights,
}
