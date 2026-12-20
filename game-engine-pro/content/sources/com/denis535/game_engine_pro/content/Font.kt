package com.denis535.game_engine_pro.content

public class Font {
    public data class Glyph(
        public val ID: GlyphID,
        public val Width: Int,
        public val Height: Int,
        public val Left: Int,
        public val Top: Int,
        public val Advance: Float,
        public val Pixels: UByteArray
    )

    public value class GlyphID(public val Value: UInt)
    public data class Kerning(public val Left: GlyphID, public val Right: GlyphID, public val Adjustment: Float)

    public val Size: Int
    public val Ascender: Float
    public val Descender: Float
    public val LineGap: Float
    public val LineHeight: Float
        get() = this.Ascender + this.Descender + this.LineGap
    public val CharToGlyphTable: Map<UInt, GlyphID>
    public val Glyphs: List<Glyph>
    public val Kernings: List<Kerning>?

    public constructor(size: Int, ascender: Float, descender: Float, lineGap: Float, charToGlyphTable: Map<UInt, GlyphID>, glyphs: List<Glyph>, kernings: List<Kerning>?) {
        this.Size = size
        this.Ascender = ascender
        this.Descender = descender
        this.LineGap = lineGap
        this.CharToGlyphTable = charToGlyphTable
        this.Glyphs = glyphs
        this.Kernings = kernings
    }

}
