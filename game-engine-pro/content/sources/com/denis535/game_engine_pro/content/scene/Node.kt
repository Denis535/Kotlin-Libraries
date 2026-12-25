package com.denis535.game_engine_pro.content.scene

public data class Node(
    public val Name: String?,
    public val Translation: Translation?,
    public val Rotation: Rotation?,
    public val Scale: Scale?,
    public val Matrix: Matrix4x4?,
    public val Mesh: Mesh?,
    public val MeshMorphTargetWeights: FloatArray?,
    public val Skin: Skin?,
    public val Camera: Camera?,
    public val Light: Light?,
    public val Children: List<Node>,
)
