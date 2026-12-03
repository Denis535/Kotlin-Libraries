package com.denis535.game_engine_pro.video

public class Image {
    public val Width: Int
    public val Height: Int
    public val IsAlpha: Boolean
    public val Pixels: UByteArray

    public constructor(width: Int, height: Int, isAlpha: Boolean, pixels: UByteArray) {
        this.Width = width
        this.Height = height
        this.IsAlpha = isAlpha
        this.Pixels = pixels
    }

}

public class AnimatedImage {
    public class Frame(
        public val Pixels: UByteArray,
        public val TimestampMS: Int,
    )

    public val Width: Int
    public val Height: Int
    public val IsAlpha: Boolean
    public val Duration: Double
        get() = this.Frames.last().TimestampMS.toDouble() / 1000.0
    public val Frames: List<Frame>

    public constructor(width: Int, height: Int, isAlpha: Boolean, frames: List<Frame>) {
        this.Width = width
        this.Height = height
        this.IsAlpha = isAlpha
        this.Frames = frames
    }

}
