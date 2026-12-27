package com.denis535.game_engine_pro.content.scene

public class Skin(
    public val Name: String?,
) {
    public var Skeleton: Node? = null
        internal set
    public var Joints: List<Node>? = null
        internal set
    public var InverseBindMatrices: List<Matrix4x4>? = null
        internal set
}
