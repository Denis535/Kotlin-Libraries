package com.denis535.game_engine_pro.content.scene

public data class Skin(
    public val Name: String?,
    public val Skeleton: Node?,
    public val Joints: List<Node>,
    public val InverseBindMatrices: List<Matrix4x4>?,
)
