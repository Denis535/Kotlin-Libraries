package com.denis535.game_engine_pro

public data class Quaternion(
    public val X: Float,
    public val Y: Float,
    public val Z: Float,
    public val W: Float,
) {
    public companion object {

        public val Identity: Quaternion = Quaternion(0f, 0f, 0f, 1f)

        public fun Axes(axisX: Vector3, axisY: Vector3, axisZ: Vector3): Quaternion {
            if (axisX.X + axisY.Y + axisZ.Z > 0f) {
                val s = Math.Sqrt(axisX.X + axisY.Y + axisZ.Z + 1f) * 2f
                return Quaternion(
                    (axisY.Z - axisZ.Y) / s,
                    (axisZ.X - axisX.Z) / s,
                    (axisX.Y - axisY.X) / s,
                    0.25f * s,
                )
            }
            if (axisX.X > axisY.Y && axisX.X > axisZ.Z) {
                val s = Math.Sqrt(1f + axisX.X - axisY.Y - axisZ.Z) * 2f
                return Quaternion(
                    0.25f * s,
                    (axisY.X + axisX.Y) / s,
                    (axisZ.X + axisX.Z) / s,
                    (axisY.Z - axisZ.Y) / s,
                )
            }
            if (axisY.Y > axisZ.Z) {
                val s = Math.Sqrt(1f + axisY.Y - axisX.X - axisZ.Z) * 2f
                return Quaternion(
                    (axisY.X + axisX.Y) / s,
                    0.25f * s,
                    (axisZ.Y + axisY.Z) / s,
                    (axisZ.X - axisX.Z) / s,
                )
            }
            run {
                val s = Math.Sqrt(1f + axisZ.Z - axisX.X - axisY.Y) * 2f
                return Quaternion(
                    (axisZ.X + axisX.Z) / s,
                    (axisZ.Y + axisY.Z) / s,
                    0.25f * s,
                    (axisX.Y - axisY.X) / s,
                )
            }
        }

        public fun AngleAroundAxis(angle: Float, axis: Vector3): Quaternion {
            val sin = Math.Sin(angle / 2f * Math.DEG_TO_RAD)
            val cos = Math.Cos(angle / 2f * Math.DEG_TO_RAD)
            return Quaternion(
                axis.X * sin,
                axis.Y * sin,
                axis.Z * sin,
                cos,
            )
        }

        public fun AngleAroundAxisX(angle: Float): Quaternion {
            // https://github.com/Unity-Technologies/Unity.Mathematics/blob/master/src/Unity.Mathematics/quaternion.cs#L352
            val sinX = Math.Sin(angle / 2f * Math.DEG_TO_RAD)
            val cosX = Math.Cos(angle / 2f * Math.DEG_TO_RAD)
            return Quaternion(
                sinX,
                0f,
                0f,
                cosX,
            )
        }

        public fun AngleAroundAxisY(angle: Float): Quaternion {
            val sinY = Math.Sin(angle / 2f * Math.DEG_TO_RAD)
            val cosY = Math.Cos(angle / 2f * Math.DEG_TO_RAD)
            return Quaternion(
                0f,
                sinY,
                0f,
                cosY,
            )
        }

        public fun AngleAroundAxisZ(angle: Float): Quaternion {
            val sinZ = Math.Sin(angle / 2f * Math.DEG_TO_RAD)
            val cosZ = Math.Cos(angle / 2f * Math.DEG_TO_RAD)
            return Quaternion(
                0f,
                0f,
                sinZ,
                cosZ,
            )
        }

        public fun EulerZXY(angleX: Float, angleY: Float, angleZ: Float): Quaternion {
            // http://github.com/Unity-Technologies/Unity.Mathematics/blob/master/src/Unity.Mathematics/quaternion.cs
            // X - right
            // Y - up
            // Z - forward
            return this.AngleAroundAxisY(angleY).Mul(this.AngleAroundAxisX(angleX).Mul(this.AngleAroundAxisZ(angleZ)))
        }

        public fun LookAt(axisZ: Vector3, axisY: Vector3 = Vector3.AxisY): Quaternion {
            // X - right
            // Y - up
            // Z - forward
            val axisX = axisY.Cross(axisZ).Normalized
            val axisY = axisZ.Cross(axisX)
            return this.Axes(axisX, axisY, axisZ)
        }

        public fun Slerp(v0: Quaternion, v1: Quaternion, t: Float): Quaternion {
            var dot = v0.Dot(v1)
            var v1_X = v1.X
            var v1_Y = v1.Y
            var v1_Z = v1.Z
            var v1_W = v1.W

            if (dot < 0f) {
                dot = -dot
                v1_X = -v1_X
                v1_Y = -v1_Y
                v1_Z = -v1_Z
                v1_W = -v1_W
            }

            val theta = Math.Acos(dot)

            val sinTheta = Math.Sin(theta)
            val cosTheta = dot

            val sinTheta_t = Math.Sin(theta * t)
            val cosTheta_t = Math.Cos(theta * t)

            val k0 = cosTheta_t - cosTheta * sinTheta_t / sinTheta
            val k1 = sinTheta_t / sinTheta

            return Quaternion(
                v0.X * k0 + v1_X * k1,
                v0.Y * k0 + v1_Y * k1,
                v0.Z * k0 + v1_Z * k1,
                v0.W * k0 + v1_W * k1,
            )
        }

        public fun Angle(v0: Quaternion, v1: Quaternion): Float {
            var dot = v0.Dot(v1)
            if (dot < 0f) {
                dot = -dot
            }
            val theta = Math.Acos(dot)
            return theta * 2f * Math.RAD_TO_DEG
        }

    }

    public val Length: Float
        get() {
            return Math.Sqrt(this.LengthSquared)
        }

    public val LengthSquared: Float
        get() {
            return this.X * this.X + this.Y * this.Y + this.Z * this.Z + this.W * this.W
        }

    public val Normalized: Quaternion
        get() {
            val length = this.Length
            return Quaternion(this.X / length, this.Y / length, this.Z / length, this.W / length)
        }

    public val AxisX: Vector3
        get() {
            val x2 = this.X * 2f
            val y2 = this.Y * 2f
            val z3 = this.Z * 2f
            val xx = this.X * x2
            val yy = this.Y * y2
            val zz = this.Z * z3
            val xy = this.X * y2
            val xz = this.X * z3
            val yz = this.Y * z3
            val wx = this.W * x2
            val wy = this.W * y2
            val wz = this.W * z3

            val axisX_X = 1f - (yy + zz)
            val axisX_Y = xy + wz
            val axisX_Z = xz - wy

//            val axisY_X = xy - wz
//            val axisY_Y = 1f - (xx + zz)
//            val axisY_Z = yz + wx
//
//            val axisZ_X = xz + wy
//            val axisZ_Y = yz - wx
//            val axisZ_Z = 1f - (xx + yy)
            return Vector3(axisX_X, axisX_Y, axisX_Z)
        }

    public val AxisY: Vector3
        get() {
            val x2 = this.X * 2f
            val y2 = this.Y * 2f
            val z3 = this.Z * 2f
            val xx = this.X * x2
            val yy = this.Y * y2
            val zz = this.Z * z3
            val xy = this.X * y2
            val xz = this.X * z3
            val yz = this.Y * z3
            val wx = this.W * x2
            val wy = this.W * y2
            val wz = this.W * z3

//            val axisX_X = 1f - (yy + zz)
//            val axisX_Y = xy + wz
//            val axisX_Z = xz - wy

            val axisY_X = xy - wz
            val axisY_Y = 1f - (xx + zz)
            val axisY_Z = yz + wx

//            val axisZ_X = xz + wy
//            val axisZ_Y = yz - wx
//            val axisZ_Z = 1f - (xx + yy)

            return Vector3(axisY_X, axisY_Y, axisY_Z)
        }

    public val AxisZ: Vector3
        get() {
            val x2 = this.X * 2f
            val y2 = this.Y * 2f
            val z3 = this.Z * 2f
            val xx = this.X * x2
            val yy = this.Y * y2
            val zz = this.Z * z3
            val xy = this.X * y2
            val xz = this.X * z3
            val yz = this.Y * z3
            val wx = this.W * x2
            val wy = this.W * y2
            val wz = this.W * z3

//            val axisX_X = 1f - (yy + zz)
//            val axisX_Y = xy + wz
//            val axisX_Z = xz - wy
//
//            val axisY_X = xy - wz
//            val axisY_Y = 1f - (xx + zz)
//            val axisY_Z = yz + wx

            val axisZ_X = xz + wy
            val axisZ_Y = yz - wx
            val axisZ_Z = 1f - (xx + yy)

            return Vector3(axisZ_X, axisZ_Y, axisZ_Z)
        }

    public fun Mul(quaternion: Quaternion): Quaternion {
        // https://github.com/Unity-Technologies/Unity.Mathematics/blob/master/src/Unity.Mathematics/quaternion.cs
        return Quaternion(
            this.W * quaternion.X + this.X * quaternion.W + this.Y * quaternion.Z - this.Z * quaternion.Y,
            this.W * quaternion.Y + this.Y * quaternion.W + this.Z * quaternion.X - this.X * quaternion.Z,
            this.W * quaternion.Z + this.Z * quaternion.W + this.X * quaternion.Y - this.Y * quaternion.X,
            this.W * quaternion.W - this.X * quaternion.X - this.Y * quaternion.Y - this.Z * quaternion.Z,
        )
    }

    public fun Dot(quaternion: Quaternion): Float {
        return this.X * quaternion.X + this.Y * quaternion.Y + this.Z * quaternion.Z + this.W * quaternion.W
    }

}
