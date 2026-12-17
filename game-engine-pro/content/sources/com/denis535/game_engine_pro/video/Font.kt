package com.denis535.game_engine_pro.video

public class Font {
    public value class CodePoint(public val Value: UInt)

    public data class CodePointPair(public val Left: CodePoint, public val Right: CodePoint)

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
    public val Height: Int
    public val Glyphs: Map<CodePoint, Glyph>
    public val Kerning: Map<CodePointPair, Int>

    public constructor(size: Int, ascent: Int, descent: Int, height: Int, glyphs: Map<CodePoint, Glyph>, kerning: Map<CodePointPair, Int>) {
        this.Size = size
        this.Ascent = ascent
        this.Descent = descent
        this.Height = height
        this.Glyphs = glyphs
        this.Kerning = kerning
    }

}
