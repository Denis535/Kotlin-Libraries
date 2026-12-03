package com.denis535.game_engine_pro.video

public class VideoClip {
    public class Frame(
        public val Pixels: UByteArray,
        public val Alpha: UByteArray?,
    )

    public val Width: Int
    public val Height: Int
    public val Duration: Double
        get() = this.FrameCount.toDouble() / this.FramesPerSecond
    public val Frames: List<Frame>
    public val FrameCount: Int
        get() = this.Frames.size
    public val FramesPerSecond: Double // 24, 30, 60...

    public constructor(width: Int, height: Int, frames: List<Frame>, framesPerSecond: Double) {
        this.Width = width
        this.Height = height
        this.Frames = frames
        this.FramesPerSecond = framesPerSecond
    }

}
