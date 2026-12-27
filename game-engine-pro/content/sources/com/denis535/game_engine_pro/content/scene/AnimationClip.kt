package com.denis535.game_engine_pro.content.scene

public class AnimationClip(
    public val Name: String?,
    public val Tracks: List<AnimationTrack>,
)

public class AnimationTrack(
    public val TargetNode: Node,
    public val TargetPath: AnimationTargetPath,
    public val Times: FloatArray,
    public val Values: FloatArray,
    public val Interpolation: AnimationInterpolation,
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
