package com.denis535.game_engine_pro.content.scene

public class Scene {
    public val Name: String?
    public val Roots: List<Node>

    public constructor(name: String?, roots: List<Node>) {
        this.Name = name
        this.Roots = roots
    }

}

public data class Translation(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
)

public data class Rotation(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
    public val W: Float,
)

public data class Scale(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
)

public data class Matrix4x4(
    // Column 0
    public val m00: Float, // AxisX.X
    public val m10: Float, // AxisX.Y
    public val m20: Float, // AxisX.Z
    public val m30: Float,
    // Column 1
    public val m01: Float, // AxisY.X
    public val m11: Float, // AxisY.Y
    public val m21: Float, // AxisY.Z
    public val m31: Float,
    // Column 2
    public val m02: Float, // AxisZ.X
    public val m12: Float, // AxisZ.Y
    public val m22: Float, // AxisZ.Z
    public val m32: Float,
    // Column 3
    public val m03: Float, // Pos.X
    public val m13: Float, // Pos.Y
    public val m23: Float, // Pos.Z
    public val m33: Float,
)

public data class RGB(
    public val R: Float,
    public val G: Float,
    public val B: Float,
)

public data class RGBA(
    public val R: Float,
    public val G: Float,
    public val B: Float,
    public val A: Float,
)
