package com.denis535.game_engine_pro.content

public class Font {
    public value class CodePoint(public val Value: UInt)

    public data class CodePointPair(public val Left: CodePoint, public val Right: CodePoint)

    public data class Glyph(
        public val Width: Int,
        public val Height: Int,
        public val Left: Int,
        public val Top: Int,
        public val Advance: Float,
        public val Pixels: UByteArray
    )

    public val Size: Int
    public val Ascent: Float
    public val Descent: Float
    public val Height: Float
    public val Glyphs: Map<CodePoint, Glyph>
    public val Kerning: Map<CodePointPair, Float>

    public constructor(size: Int, ascent: Float, descent: Float, height: Float, glyphs: Map<CodePoint, Glyph>, kerning: Map<CodePointPair, Float>) {
        this.Size = size
        this.Ascent = ascent
        this.Descent = descent
        this.Height = height
        this.Glyphs = glyphs
        this.Kerning = kerning
    }

}
