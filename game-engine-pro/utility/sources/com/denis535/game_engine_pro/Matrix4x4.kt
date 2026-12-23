package com.denis535.game_engine_pro

public data class Matrix4x4(
    // Row 0
    public val m00: Float, // AxisX.X
    public val m01: Float, // AxisY.X
    public val m02: Float, // AxisZ.X
    public val m03: Float, // Pos.X
    // Row 1
    public val m10: Float, // AxisX.Y
    public val m11: Float, // AxisY.Y
    public val m12: Float, // AxisZ.Y
    public val m13: Float, // Pos.Y
    // Row 2
    public val m20: Float, // AxisX.Z
    public val m21: Float, // AxisY.Z
    public val m22: Float, // AxisZ.Z
    public val m23: Float, // Pos.Z
    // Row 3
    public val m30: Float,
    public val m31: Float,
    public val m32: Float,
    public val m33: Float,
) {
    public companion object {

        public val Identity: Matrix4x4 = Matrix4x4(
            1f, 0f, 0f, 0f,
            0f, 1f, 0f, 0f,
            0f, 0f, 1f, 0f,
            0f, 0f, 0f, 1f,
        )

        public fun Create(translation: Vector3, axisX: Vector3, axisY: Vector3, axisZ: Vector3): Matrix4x4 {
            return Matrix4x4(
                axisX.X, axisY.X, axisZ.X, translation.X,
                axisX.Y, axisY.Y, axisZ.Y, translation.Y,
                axisX.Z, axisY.Z, axisZ.Z, translation.Z,
                0f, 0f, 0f, 1f,
            )
        }

        public fun Translation(translation: Vector3): Matrix4x4 {
            return Matrix4x4(
                1f, 0f, 0f, translation.X,
                0f, 1f, 0f, translation.Y,
                0f, 0f, 1f, translation.Z,
                0f, 0f, 0f, 1f,
            )
        }

        public fun Rotation(rotation: Quaternion): Matrix4x4 {
            val x = rotation.X * 2f
            val y = rotation.Y * 2f
            val z = rotation.Z * 2f
            val xx = rotation.X * x
            val yy = rotation.Y * y
            val zz = rotation.Z * z
            val xy = rotation.X * y
            val xz = rotation.X * z
            val yz = rotation.Y * z
            val wx = rotation.W * x
            val wy = rotation.W * y
            val wz = rotation.W * z

            val m00 = 1f - (yy + zz)
            val m01 = xy - wz
            val m02 = xz + wy

            val m10 = xy + wz
            val m11 = 1f - (xx + zz)
            val m12 = yz - wx

            val m20 = xz - wy
            val m21 = yz + wx
            val m22 = 1f - (xx + yy)

            return Matrix4x4(
                m00, m01, m02, 0f,
                m10, m11, m12, 0f,
                m20, m21, m22, 0f,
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
                scaleX, 0f, 0f, offsetX,
                0f, scaleY, 0f, offsetY,
                0f, 0f, scaleZ, offsetZ,
                0f, 0f, 0f, 1f,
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
            // left, right, bottom, top задаются на ближней плоскости
            val scaleX = 2f * zNear / (right - left)
            val scaleY = 2f * zNear / (top - bottom)
            val scaleZ = (zFar + zNear) / (zFar - zNear)
            val offsetX = -(right + left) / (right - left)
            val offsetY = -(top + bottom) / (top - bottom)
            val offsetZ = -2f * zFar * zNear / (zFar - zNear)
            return Matrix4x4(
                scaleX, 0f, offsetX, 0f,
                0f, scaleY, offsetY, 0f,
                0f, 0f, scaleZ, offsetZ,
                0f, 0f, 1f, 0f,
            )
        }

        public fun Perspective(
            fov: Float,
            aspect: Float,
            zNear: Float,
            zFar: Float,
        ): Matrix4x4 {
            // fov - вертикальный угол обзора в градусах, aspect = width / height
            val tanY = Math.Tan(fov * Math.DEG_TO_RAD / 2)
            val tanX = tanY * aspect
            val left = -tanX * zNear
            val right = +tanX * zNear
            val bottom = -tanY * zNear
            val top = +tanY * zNear
            return this.Frustum(left, right, bottom, top, zNear, zFar)
        }

    }

    public val Translation: Vector3
        get() {
            return Vector3(this.m03, this.m13, this.m23)
        }

    public val AxisX: Vector3
        get() {
            return Vector3(this.m00, this.m10, this.m20)
        }

    public val AxisY: Vector3
        get() {
            return Vector3(this.m01, this.m11, this.m21)
        }

    public val AxisZ: Vector3
        get() {
            return Vector3(this.m02, this.m12, this.m22)
        }

    public fun Mul(matrix: Matrix4x4): Matrix4x4 {
        val m00 = this.m00 * matrix.m00 + this.m01 * matrix.m10 + this.m02 * matrix.m20 + this.m03 * matrix.m30
        val m01 = this.m00 * matrix.m01 + this.m01 * matrix.m11 + this.m02 * matrix.m21 + this.m03 * matrix.m31
        val m02 = this.m00 * matrix.m02 + this.m01 * matrix.m12 + this.m02 * matrix.m22 + this.m03 * matrix.m32
        val m03 = this.m00 * matrix.m03 + this.m01 * matrix.m13 + this.m02 * matrix.m23 + this.m03 * matrix.m33

        val m10 = this.m10 * matrix.m00 + this.m11 * matrix.m10 + this.m12 * matrix.m20 + this.m13 * matrix.m30
        val m11 = this.m10 * matrix.m01 + this.m11 * matrix.m11 + this.m12 * matrix.m21 + this.m13 * matrix.m31
        val m12 = this.m10 * matrix.m02 + this.m11 * matrix.m12 + this.m12 * matrix.m22 + this.m13 * matrix.m32
        val m13 = this.m10 * matrix.m03 + this.m11 * matrix.m13 + this.m12 * matrix.m23 + this.m13 * matrix.m33

        val m20 = this.m20 * matrix.m00 + this.m21 * matrix.m10 + this.m22 * matrix.m20 + this.m23 * matrix.m30
        val m21 = this.m20 * matrix.m01 + this.m21 * matrix.m11 + this.m22 * matrix.m21 + this.m23 * matrix.m31
        val m22 = this.m20 * matrix.m02 + this.m21 * matrix.m12 + this.m22 * matrix.m22 + this.m23 * matrix.m32
        val m23 = this.m20 * matrix.m03 + this.m21 * matrix.m13 + this.m22 * matrix.m23 + this.m23 * matrix.m33

        val m30 = this.m30 * matrix.m00 + this.m31 * matrix.m10 + this.m32 * matrix.m20 + this.m33 * matrix.m30
        val m31 = this.m30 * matrix.m01 + this.m31 * matrix.m11 + this.m32 * matrix.m21 + this.m33 * matrix.m31
        val m32 = this.m30 * matrix.m02 + this.m31 * matrix.m12 + this.m32 * matrix.m22 + this.m33 * matrix.m32
        val m33 = this.m30 * matrix.m03 + this.m31 * matrix.m13 + this.m32 * matrix.m23 + this.m33 * matrix.m33

        return Matrix4x4(
            m00, m01, m02, m03,
            m10, m11, m12, m13,
            m20, m21, m22, m23,
            m30, m31, m32, m33,
        )
    }

    public fun MultiplyPoint(point: Vector3): Vector3 {
        return this.MultiplyPoint(point.X, point.Y, point.Z)
    }

    public fun MultiplyPoint(x: Float, y: Float, z: Float): Vector3 {
        val rx = this.m00 * x + this.m01 * y + this.m02 * z + this.m03 * 1
        val ry = this.m10 * x + this.m11 * y + this.m12 * z + this.m13 * 1
        val rz = this.m20 * x + this.m21 * y + this.m22 * z + this.m23 * 1
        val rw = this.m30 * x + this.m31 * y + this.m32 * z + this.m33 * 1
        return Vector3(
            rx / rw,
            ry / rw,
            rz / rw,
        )
    }

}
