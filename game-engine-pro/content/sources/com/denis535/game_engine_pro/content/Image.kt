package com.denis535.game_engine_pro.content

public class Image {
    public val Width: Int
    public val Height: Int
    public val HasAlpha: Boolean
    public val Pixels: UByteArray

    public constructor(width: Int, height: Int, hasAlpha: Boolean, pixels: UByteArray) {
        this.Width = width
        this.Height = height
        this.HasAlpha = hasAlpha
        this.Pixels = pixels
    }

}

public class AnimatedImage {
    public data class Frame(
        public val BeginTimestampMS: Int,
        public val EndTimestampMS: Int,
        public val Pixels: UByteArray,
    )

    public val Width: Int
    public val Height: Int
    public val HasAlpha: Boolean
    public val Duration: Double
        get() = this.Frames.last().EndTimestampMS.toDouble() / 1000.0
    public val Frames: List<Frame>

    public constructor(width: Int, height: Int, hasAlpha: Boolean, frames: List<Frame>) {
        this.Width = width
        this.Height = height
        this.HasAlpha = hasAlpha
        this.Frames = frames
    }

}
