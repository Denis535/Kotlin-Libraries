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
        this.addAll('a'..'z')
        this.addAll('A'..'Z')
        this.addAll('\u00C0'..'\u00FF')
        this.addAll('\u0100'..'\u017F')

        // Cyrillic
        this.addAll('\u0400'..'\u04FF')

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
