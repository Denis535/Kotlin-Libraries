package com.denis535.game_engine_pro

public data class Matrix4x4(
    // X
    public val X0: Float, // AxisX.X
    public val X1: Float, // AxisX.Y
    public val X2: Float, // AxisX.Z
    public val X3: Float, // PosX
    // Y
    public val Y0: Float, // AxisY.X
    public val Y1: Float, // AxisY.Y
    public val Y2: Float, // AxisY.Z
    public val Y3: Float, // PosY
    // Z
    public val Z0: Float, // AxisZ.X
    public val Z1: Float, // AxisZ.Y
    public val Z2: Float, // AxisZ.Z
    public val Z3: Float, // PosZ
    // W
    public val W0: Float,
    public val W1: Float,
    public val W2: Float,
    public val W3: Float,
) {
    public companion object {

        public val Identity: Matrix4x4 = Matrix4x4(
            1f, 0f, 0f, 0f, // X-Column
            0f, 1f, 0f, 0f, // Y-Column
            0f, 0f, 1f, 0f, // Z-Column
            0f, 0f, 0f, 1f, // W-Column
        )

        public fun Translation(translation: Vector3): Matrix4x4 {
            return Matrix4x4(
                1f, 0f, 0f, translation.X,
                0f, 1f, 0f, translation.Y,
                0f, 0f, 1f, translation.Z,
                0f, 0f, 0f, 1f,
            )
        }

        public fun Rotation(rotation: Quaternion): Matrix4x4 {
            val xx = rotation.X * rotation.X * 2f
            val xy = rotation.X * rotation.Y * 2f
            val xz = rotation.X * rotation.Z * 2f
            val xw = rotation.X * rotation.W * 2f

            val yy = rotation.Y * rotation.Y * 2f
            val yz = rotation.Y * rotation.Z * 2f
            val yw = rotation.Y * rotation.W * 2f

            val zz = rotation.Z * rotation.Z * 2f
            val zw = rotation.Z * rotation.W * 2f

            val x0 = 1f - (yy + zz)
            val x1 = xy + zw
            val x2 = xz - yw

            val y0 = xy - zw
            val y1 = 1f - (xx + zz)
            val y2 = yz + xw

            val z0 = xz + yw
            val z1 = yz - xw
            val z2 = 1f - (xx + yy)

            return Matrix4x4(
                x0, x1, x2, 0f,
                y0, y1, y2, 0f,
                z0, z1, z2, 0f,
                0f, 0f, 0f, 1f,
            )
        }

        public fun Scale(scale: Vector3): Matrix4x4 {
            return Matrix4x4(
                scale.X, 0f, 0f, 0f,
                0f, scale.Y, 0f, 0f,
                0f, 0f, scale.Z, 0f,
                0f, 0f, 0f, 1f,
            )
        }

        public fun TRS(translation: Vector3, rotation: Quaternion, scale: Vector3): Matrix4x4 {
            return this.Translation(translation)
                .Mul(this.Rotation(rotation))
                .Mul(this.Scale(scale))
        }

        public fun TRSInversed(translation: Vector3, rotation: Quaternion, scale: Vector3): Matrix4x4 {
            val translation = -translation
            val rotation = Quaternion(-rotation.X, -rotation.Y, -rotation.Z, rotation.W)
            val scale = Vector3(1f / scale.X, 1f / scale.Y, 1f / scale.Z)
            return this.Scale(scale)
                .Mul(this.Rotation(rotation))
                .Mul(this.Translation(translation))
        }

        public fun TRS(translation: Matrix4x4, rotation: Matrix4x4, scale: Matrix4x4): Matrix4x4 {
            return translation
                .Mul(rotation)
                .Mul(scale)
        }

        public fun Ortho(
            left: Float,
            right: Float,
            bottom: Float,
            top: Float,
            zNear: Float,
            zFar: Float,
        ): Matrix4x4 {
            val scaleX = 2f / (right - left)
            val scaleY = 2f / (top - bottom)
            val scaleZ = 2f / (zFar - zNear)
            val offsetX = -(right + left) / (right - left)
            val offsetY = -(top + bottom) / (top - bottom)
            val offsetZ = -(zFar + zNear) / (zFar - zNear)
            return Matrix4x4(
                scaleX, 0f, 0f, 0f,
                0f, scaleY, 0f, 0f,
                0f, 0f, scaleZ, 0f,
                offsetX, offsetY, offsetZ, 1f,
            )
        }

        public fun Frustum(
            left: Float,
            right: Float,
            bottom: Float,
            top: Float,
            zNear: Float,
            zFar: Float,
        ): Matrix4x4 {
            val scaleX = 2f * zNear / (right - left)
            val scaleY = 2f * zNear / (top - bottom)
            val scaleZ = (zFar + zNear) / (zFar - zNear)
            val offsetX = -(right + left) / (right - left)
            val offsetY = -(top + bottom) / (top - bottom)
            val offsetZ = -2f * zFar * zNear / (zFar - zNear)
            return Matrix4x4(
                scaleX, 0f, 0f, 0f,
                0f, scaleY, 0f, 0f,
                offsetX, offsetY, scaleZ, 1f,
                0f, 0f, offsetZ, 0f,
            )
        }

        public fun Perspective(
            fov: Float,
            aspect: Float,
            zNear: Float,
            zFar: Float,
        ): Matrix4x4 {
            val tanX = Math.Tan(fov * Math.DEG_TO_RAD / 2) * aspect
            val tanY = Math.Tan(fov * Math.DEG_TO_RAD / 2)
            val left = -tanX * zNear
            val right = +tanX * zNear
            val bottom = -tanY * zNear
            val top = +tanY * zNear
            return this.Frustum(left, right, bottom, top, zNear, zFar)
        }

    }

    public val Translation: Vector3
        get() {
            return Vector3(this.X3, this.Y3, this.Z3)
        }

    public val AxisX: Vector3
        get() {
            return Vector3(this.X0, this.X1, this.X2)
        }

    public val AxisY: Vector3
        get() {
            return Vector3(this.Y0, this.Y1, this.Y2)
        }

    public val AxisZ: Vector3
        get() {
            return Vector3(this.Z0, this.Z1, this.Z2)
        }

    public fun Mul(matrix: Matrix4x4): Matrix4x4 {
        val x0 = this.X0 * matrix.X0 + this.Y0 * matrix.X1 + this.Z0 * matrix.X2 + this.W0 * matrix.X3
        val x1 = this.X1 * matrix.X0 + this.Y1 * matrix.X1 + this.Z1 * matrix.X2 + this.W1 * matrix.X3
        val x2 = this.X2 * matrix.X0 + this.Y2 * matrix.X1 + this.Z2 * matrix.X2 + this.W2 * matrix.X3
        val x3 = this.X3 * matrix.X0 + this.Y3 * matrix.X1 + this.Z3 * matrix.X2 + this.W3 * matrix.X3

        val y0 = this.X0 * matrix.Y0 + this.Y0 * matrix.Y1 + this.Z0 * matrix.Y2 + this.W0 * matrix.Y3
        val y1 = this.X1 * matrix.Y0 + this.Y1 * matrix.Y1 + this.Z1 * matrix.Y2 + this.W1 * matrix.Y3
        val y2 = this.X2 * matrix.Y0 + this.Y2 * matrix.Y1 + this.Z2 * matrix.Y2 + this.W2 * matrix.Y3
        val y3 = this.X3 * matrix.Y0 + this.Y3 * matrix.Y1 + this.Z3 * matrix.Y2 + this.W3 * matrix.Y3

        val z0 = this.X0 * matrix.Z0 + this.Y0 * matrix.Z1 + this.Z0 * matrix.Z2 + this.W0 * matrix.Z3
        val z1 = this.X1 * matrix.Z0 + this.Y1 * matrix.Z1 + this.Z1 * matrix.Z2 + this.W1 * matrix.Z3
        val z2 = this.X2 * matrix.Z0 + this.Y2 * matrix.Z1 + this.Z2 * matrix.Z2 + this.W2 * matrix.Z3
        val z3 = this.X3 * matrix.Z0 + this.Y3 * matrix.Z1 + this.Z3 * matrix.Z2 + this.W3 * matrix.Z3

        val w0 = this.X0 * matrix.W0 + this.Y0 * matrix.W1 + this.Z0 * matrix.W2 + this.W0 * matrix.W3
        val w1 = this.X1 * matrix.W0 + this.Y1 * matrix.W1 + this.Z1 * matrix.W2 + this.W1 * matrix.W3
        val w2 = this.X2 * matrix.W0 + this.Y2 * matrix.W1 + this.Z2 * matrix.W2 + this.W2 * matrix.W3
        val w3 = this.X3 * matrix.W0 + this.Y3 * matrix.W1 + this.Z3 * matrix.W2 + this.W3 * matrix.W3

        return Matrix4x4(
            x0, x1, x2, x3,
            y0, y1, y2, y3,
            z0, z1, z2, z3,
            w0, w1, w2, w3,
        )
    }

    public fun MultiplyPoint(point: Vector3): Vector3 {
        return this.MultiplyPoint(point.X, point.Y, point.Z)
    }

    public fun MultiplyPoint(x: Float, y: Float, z: Float): Vector3 {
        val rx = this.X0 * x + this.Y0 * y + this.Z0 * z + this.W0
        val ry = this.X1 * x + this.Y1 * y + this.Z1 * z + this.W1
        val rz = this.X2 * x + this.Y2 * y + this.Z2 * z + this.W2
        val rw = this.X3 * x + this.Y3 * y + this.Z3 * z + this.W3
        return Vector3(
            rx / rw,
            ry / rw,
            rz / rw,
        )
    }

}
