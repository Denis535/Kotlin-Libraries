package com.denis535.game_engine_pro.video

public class Font {
    public value class CodePoint(public val Value: UInt)

    public value class CodePointPair(public val Packed: ULong) {

        public val First: CodePoint get() = CodePoint((this.Packed shr 32).toUInt())
        public val Second: CodePoint get() = CodePoint(this.Packed.toUInt())

        public constructor(first: CodePoint, second: CodePoint) : this((first.Value.toULong() shl 32) or second.Value.toULong())

    }

    public data class Glyph(
        public val Width: Int,
        public val Height: Int,
        public val BearingX: Int,
        public val BearingY: Int,
        public val AdvanceX: Int,
        public val Pixels: ByteArray
    )

    public val Size: Int
    public val Ascent: Int
    public val Descent: Int
    public val LineHeight: Int
    public val Glyphs: Map<CodePoint, Glyph>
    public val Kerning: Map<CodePointPair, Int>

    public constructor(size: Int, ascent: Int, descent: Int, lineHeight: Int, glyphs: Map<CodePoint, Glyph>, kerning: Map<CodePointPair, Int>) {
        this.Size = size
        this.Ascent = ascent
        this.Descent = descent
        this.LineHeight = lineHeight
        this.Glyphs = glyphs
        this.Kerning = kerning
    }

}
