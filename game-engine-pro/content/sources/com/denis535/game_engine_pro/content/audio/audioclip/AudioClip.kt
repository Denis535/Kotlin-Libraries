package com.denis535.game_engine_pro.content.audio.audioclip

public class AudioClip {
    public val AudioTrack: AudioTrack

    public constructor(audioTrack: AudioTrack) {
        this.AudioTrack = audioTrack
    }

}

public class AudioTrack {
    public val IsStereo: Boolean
    public val Duration: Double
        get() = this.FrameCount.toDouble() / this.FramesPerSecond
    public val FrameCount: Int
        get() = if (this.IsStereo) this.Frames.size / 2 else this.Frames.size
    public val FramesPerSecond: Int // is always 48000 for Opus
    public val Frames: ShortArray // (L, R), (L, R), ...

    public constructor(isStereo: Boolean, framesPerSecond: Int, frames: ShortArray) {
        this.IsStereo = isStereo
        this.FramesPerSecond = framesPerSecond
        this.Frames = frames
    }

}
