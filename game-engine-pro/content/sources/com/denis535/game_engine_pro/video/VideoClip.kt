package com.denis535.game_engine_pro.video

public class VideoClip {
    public class Frame(
        public val TimestampNS: ULong,
        public val Color: ColorFrame,
        public val Alpha: AlphaFrame?
    )

    public class ColorFrame(
        public val Width: Int,
        public val Height: Int,
        public val Pixels: UByteArray,
    )

    public class AlphaFrame(
        public val Width: Int,
        public val Height: Int,
        public val Pixels: UByteArray,
    )

    public val Width: Int
        get() = this.Frames.first().Color.Width
    public val Height: Int
        get() = this.Frames.first().Color.Height
    public val HasAlpha: Boolean
        get() = this.Frames.first().Alpha != null
    public val Duration: Double
        get() {
            val fps = this.FramesPerSecond
            return this.Frames.size / fps
        }
    public val FrameCount: Int
        get() = this.Frames.size
    public val FramesPerSecond: Double // 24, 30, 60...
        get() {
            val span = this.Frames.last().TimestampNS - this.Frames.first().TimestampNS
            return (this.Frames.size - 1) * 1_000_000_000.0 / span.toDouble()
        }
    public val Frames: List<Frame>

    public constructor(frames: List<Frame>) {
        this.Frames = frames
    }

}
