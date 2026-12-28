package com.denis535.game_engine_pro.content.video.videoclip

import com.denis535.game_engine_pro.content.audio.audioclip.*

public class VideoClip {
    public val VideoTrack: VideoTrack
    public val AudioTrack: AudioTrack?

    public constructor(videoTrack: VideoTrack, audioTrack: AudioTrack?) {
        this.VideoTrack = videoTrack
        this.AudioTrack = audioTrack
    }

}

public class VideoTrack {
    public val Width: Int
    public val Height: Int
    public val HasAlpha: Boolean
    public val Duration: Double
        get() {
            val span = this.Frames.last().TimestampNS - this.Frames.first().TimestampNS
            return span.toDouble() / 1_000_000_000.0 * this.Frames.size / (this.Frames.size - 1)
        }
    public val FrameCount: Int
        get() = this.Frames.size
    public val FramesPerSecond: Double // 24, 30, 60...
        get() {
            val span = this.Frames.last().TimestampNS - this.Frames.first().TimestampNS
            return (this.Frames.size - 1) * 1_000_000_000.0 / span.toDouble()
        }
    public val Frames: List<Frame>

    public constructor(width: Int, height: Int, hasAlpha: Boolean, frames: List<Frame>) {
        this.Width = width
        this.Height = height
        this.HasAlpha = hasAlpha
        this.Frames = frames
    }

}

public data class Frame(
    public val TimestampNS: ULong,
    public val Color: ColorPlane,
    public val Alpha: AlphaPlane?
)

public data class ColorPlane(
    public val Matrix: ColorMatrix?,
    public val Range: ColorRange,
    public val Luma: LumaPlane,
    public val Chroma: ChromaPlane?,
)

public data class LumaPlane(
    public val Width: Int,
    public val Height: Int,
    public val Pixels: Pixels,
)

public data class ChromaPlane(
    public val Width: Int,
    public val Height: Int,
    public val BluePixels: Pixels,
    public val RedPixels: Pixels,
)

public data class AlphaPlane(
    public val Width: Int,
    public val Height: Int,
    public val Range: ColorRange,
    public val Pixels: Pixels,
)

public sealed class Pixels {
    public data class Depth8(public val Data: UByteArray) : Pixels()
    public data class Depth10(public val Data: UShortArray) : Pixels()
    public data class Depth12(public val Data: UShortArray) : Pixels()
}

public enum class ColorMatrix {
    Identity,
    BT601,
    BT709,
    BT2020,
}

public enum class ColorRange {
    Limited,
    Full
}
