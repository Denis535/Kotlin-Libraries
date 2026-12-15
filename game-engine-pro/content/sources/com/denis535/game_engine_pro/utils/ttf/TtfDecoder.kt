package com.denis535.game_engine_pro.utils.ttf

public object TtfDecoder {

    public val DefaultCharset: List<Char> = buildList {
        // Replacement
        this.add('\uFFFD')

        // Spaces
        this.addAll(listOf(' ', '\u00A0', '\u202F', '\u2009'))

        // Numbers
        this.addAll('0'..'9')
        this.addAll(listOf('¹', '²', '³'))
        this.addAll(listOf('¼', '½', '¾'))
        this.add('∞')

        // Latin
        this.addAll('A'..'Z')
        this.addAll('a'..'z')
        this.addAll('\u00C0'..'\u00FF') // Latin-1 Supplement: À-ÿ (немецкий, французский, испанский, скандинавские и др.)
        this.addAll('\u0100'..'\u017F') // Latin Extended-A: Ā ą ć č ę ł ő ž ğ ş и др. (польский, чешский, венгерский, турецкий, прибалтийские)
        this.addAll('\u0218'..'\u021B') // Latin Extended-B, только Ș ș Ț ț (румынский с запятой, а не с седилью)

        // Cyrillic
        this.addAll('\u0400'..'\u04FF')

        // Greek
        this.addAll('\u0370'..'\u03FF')

        // Signs
        this.add('_')
        this.addAll(listOf('·', '-', '–', '—', ',', ':', ';', '.', '?', '!', '…'))
        this.addAll(listOf('/', '\\'))
        this.addAll(listOf('*', '#', '@'))
        this.addAll(listOf('&', '|', '^', '~'))
        this.add('§')
        this.add('№')
        this.add('•')
        this.add('`')

        // Signs/Math
        this.addAll(listOf('+', '−', '±', '×', '÷', '%'))
        this.addAll(listOf('=', '≈', '≠', '<', '>', '≤', '≥'))

        // Signs/Brackets
        this.addAll(listOf('(', ')'))
        this.addAll(listOf('[', ']'))
        this.addAll(listOf('{', '}'))

        // Signs/Quotes
        this.add('\'')
        this.add('"')
        this.addAll(listOf('«', '»'))
        this.addAll(listOf('“', '”'))
        this.addAll(listOf('„', '‟'))
        this.addAll(listOf('‘', '’'))
        this.addAll(listOf('‚', '‛'))

        // Symbols
        this.addAll(listOf('←', '↑', '→', '↓'))
        this.addAll(listOf('✓', '✗', '★', '☆', '♥'))
        this.addAll(listOf('▲', '▼', '◀', '▶', '●', '○', '■', '□'))
        // Symbols/Units
        this.addAll(listOf('°'))
        // Symbols/Currency
        this.addAll(listOf('$', '¢', '£', '€'))
        // Symbols/Legal
        this.addAll(listOf('©', '®', '™'))
    }

    public fun DecodeFont(data: UByteArray, size: Int, charset: List<Char> = this.DefaultCharset): Font {
        error("Not implemented")
    }

}

public class Font {
    public value class CodePoint(public val Value: UInt)

    public value class CodePointPair(public val Packed: ULong) {

        public val Left: CodePoint get() = CodePoint((this.Packed shr 32).toUInt())
        public val Right: CodePoint get() = CodePoint(this.Packed.toUInt())

        public constructor(left: CodePoint, right: CodePoint) : this((left.Value.toULong() shl 32) or right.Value.toULong())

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
