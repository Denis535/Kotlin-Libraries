package com.denis535.game_engine_pro.content.scene

public class AnimationClip(
    public val Name: String?,
    public val Tracks: List<AnimationTrack>,
)

public class AnimationTrack(
    public val TargetNode: Node,
    public val TargetPath: TargetPath,
    public val Times: FloatArray,
    public val Values: FloatArray,
    public val Interpolation: Interpolation,
)

public enum class TargetPath {
    Translation,
    Rotation,
    Scale,
    MeshMorphTargetWeights,
}

public enum class Interpolation {
    Linear,
    Step,
    CubicSpline,
}
