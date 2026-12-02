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
    public val FrameCount: Int
    public val FramesPerSecond: Double // 24, 30, 60...
    public val Frames: List<Frame>

    public constructor(width: Int, height: Int, frameCount: Int, framesPerSecond: Double, frames: List<Frame>) {
        this.Width = width
        this.Height = height
        this.FrameCount = frameCount
        this.FramesPerSecond = framesPerSecond
        this.Frames = frames
    }

}
