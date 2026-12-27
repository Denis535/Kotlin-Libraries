package com.denis535.game_engine_pro.content.scene

public class Node(
    public val Name: String?,
    public val Translation: Translation?,
    public val Rotation: Rotation?,
    public val Scale: Scale?,
    public val Matrix: Matrix4x4?,
) {
    public var Mesh: Mesh? = null
        internal set
    public var MeshMorphTargetWeights: FloatArray? = null
        internal set
    public var Skin: Skin? = null
        internal set
    public var Camera: Camera? = null
        internal set
    public var Light: Light? = null
        internal set
    public lateinit var Children: List<Node>
        internal set
}
