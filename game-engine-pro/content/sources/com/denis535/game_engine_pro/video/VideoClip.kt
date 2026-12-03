package com.denis535.game_engine_pro.video

public class VideoClip {
    public class ColorFrame(
        public val Width: Int,
        public val Height: Int,
        public val Pixels: UByteArray,
        public val TimestampNS: ULong,
        public val DurationNS: ULong,
    )

    public class AlphaFrame(
        public val Width: Int,
        public val Height: Int,
        public val Pixels: UByteArray,
    )

    public val Width: Int
        get() = this.Frames.first().first.Width
    public val Height: Int
        get() = this.Frames.first().first.Height
    public val IsAlpha: Boolean
        get() = this.Frames.first().second != null
    public val Duration: Double?
        get() {
            val fps = this.FramesPerSecond ?: return null
            return this.Frames.size / fps
        }
    public val FrameCount: Int
        get() = this.Frames.size
    public val FramesPerSecond: Double? // 24, 30, 60...
        get() {
            if (this.Frames.size < 2) return null
            val span = this.Frames.last().first.TimestampNS - this.Frames.first().first.TimestampNS
            if (span == 0UL) return null
            return (this.Frames.size - 1) * 1_000_000_000.0 / span.toDouble()
        }
    public val Frames: List<Pair<ColorFrame, AlphaFrame?>>

    public constructor(frames: List<Pair<ColorFrame, AlphaFrame?>>) {
        this.Frames = frames
    }

}
