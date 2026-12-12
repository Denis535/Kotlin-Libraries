package com.denis535.game_engine_pro.video

import com.denis535.game_engine_pro.audio.*

public class VideoClip(
    public val VideoTrack: VideoTrack,
    public val AudioTrack: AudioTrack?
)

public class VideoTrack {
    public class Frame(
        public val TimestampNS: ULong,
        public val Color: ColorPlane,
        public val Alpha: AlphaPlane?
    )

    public class ColorPlane(
        public val Matrix: Matrix,
        public val Luma: LumaPlane,
        public val Chroma: ChromaPlane?,
    )

    public class LumaPlane(
        public val Width: Int,
        public val Height: Int,
        public val Pixels: Pixels,
    )

    public class ChromaPlane(
        public val Width: Int,
        public val Height: Int,
        public val BluePixels: Pixels,
        public val RedPixels: Pixels,
    )

    public class AlphaPlane(
        public val Width: Int,
        public val Height: Int,
        public val Pixels: Pixels,
    )

    public sealed class Pixels {
        public class Depth8(public val Data: UByteArray, public val IsFullRange: Boolean) : Pixels()
        public class Depth10(public val Data: UShortArray, public val IsFullRange: Boolean) : Pixels()
        public class Depth12(public val Data: UShortArray, public val IsFullRange: Boolean) : Pixels()
    }

    public enum class Matrix {
        Identity,
        BT601,
        BT709,
        BT2020,
    }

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
