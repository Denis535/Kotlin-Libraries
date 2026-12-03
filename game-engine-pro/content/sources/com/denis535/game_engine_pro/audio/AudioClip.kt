package com.denis535.game_engine_pro.audio

public class AudioClip {
    public val IsStereo: Boolean
    public val Duration: Double
        get() = this.FrameCount.toDouble() / this.FramesPerSecond
    public val Frames: UShortArray // (L, R), (L, R), ...
    public val FrameCount: Int
        get() = if (this.IsStereo) this.Frames.size / 2 else this.Frames.size
    public val FramesPerSecond: Int // is always 48000 for Opus

    public constructor(isStereo: Boolean, frames: UShortArray, framesPerSecond: Int) {
        this.IsStereo = isStereo
        this.Frames = frames
        this.FramesPerSecond = framesPerSecond
    }

}
