package com.denis535.game_engine_pro.video

public class VideoClip {
    public class Frame(
        public val TimestampNS: ULong,
        public val Color: ColorFrame,
        public val Alpha: AlphaFrame?
    )

    public class ColorFrame(
        public val Depth: FrameDepth,
        public val Range: FrameRange,
        public val Matrix: FrameMatrix,
        public val Luma: LumaFrame,
        public val Chroma: ChromaFrame?,
    )

    public class LumaFrame(
        public val Width: Int,
        public val Height: Int,
        public val Plane: FramePlane,
    )

    public class ChromaFrame(
        public val Width: Int,
        public val Height: Int,
        public val BluePlane: FramePlane,
        public val RedPlane: FramePlane,
    )

    public class AlphaFrame(
        public val Width: Int,
        public val Height: Int,
        public val Depth: FrameDepth,
        public val Range: FrameRange,
        public val Plane: FramePlane,
    )

    public enum class FrameDepth {
        Bits8,
        Bits10,
        Bits12
    }

    public enum class FrameRange {
        Full,
        Limited,
    }

    public enum class FrameMatrix {
        Identity,
        BT601,
        BT709,
        BT2020,
    }

    public sealed class FramePlane {
        class U8(val Pixels: UByteArray) : FramePlane()
        class U16(val Pixels: UShortArray) : FramePlane()
    }

    public val Width: Int
        get() = this.Frames.first().Color.Luma.Width
    public val Height: Int
        get() = this.Frames.first().Color.Luma.Height
    public val HasAlpha: Boolean
        get() = this.Frames.first().Alpha != null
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

    public constructor(frames: List<Frame>) {
        this.Frames = frames
    }

}
