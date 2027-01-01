package com.denis535.game_engine_pro.utils.ttf

import cnames.structs.*
import com.denis535.game_engine_pro.content.video.font.*
import kotlinx.cinterop.*
import libs.harfbuzz.*

public object TtfDecoder {

    public val DefaultCharset: Set<Char> = buildSet {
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
        this.add('•')
        this.add('_')
        this.addAll(listOf('·', '-', '–', '—', ',', ':', ';', '.', '?', '!', '…'))
        this.addAll(listOf('&', '|', '^', '~'))
        this.addAll(listOf('*', '#'))
        this.addAll(listOf('§', '@', '№'))
        this.addAll(listOf('/', '\\'))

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
        this.add('`')
        this.addAll(listOf('«', '»'))
        this.addAll(listOf('“', '”'))
        this.addAll(listOf('„', '‟'))
        this.addAll(listOf('‘', '’'))
        this.addAll(listOf('‚', '‛'))

        // Symbols
        this.addAll(listOf('✓', '✗'))
        this.addAll(listOf('←', '→', '↑', '↓'))
        this.addAll(listOf('◀', '▶', '▲', '▼', '●', '○', '■', '□', '♥', '★', '☆'))
        // Symbols/Units
        this.addAll(listOf('°'))
        // Symbols/Currency
        this.addAll(listOf('$', '¢', '£', '€'))
        // Symbols/Legal
        this.addAll(listOf('©', '®', '™'))
    }

    public fun DecodeFont(data: UByteArray, size: Int, charset: Set<Char> = this.DefaultCharset): Font {
        return this.DecodeFont(data, size, charset.map { it.code.toUInt() }.toSet())
    }

    @OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
    public fun DecodeFont(data: UByteArray, size: Int, charset: Set<UInt>): Font {
        memScoped {
            val freetype = this.alloc<FT_LibraryVar>()
            if (FT_Init_FreeType(freetype.ptr) != 0) error("Can not decode font")
            try {
                data.usePinned { data ->
                    val face = this.alloc<FT_FaceVar>()
                    try {
                        if (FT_New_Memory_Face(freetype.value, data.addressOf(0), data.get().size.convert(), 0.convert(), face.ptr) != 0) error("Can not decode font")
                        if (FT_Set_Pixel_Sizes(face.value, 0u, size.toUInt()) != 0) error("Can not decode font")
                        val font = hb_ft_font_create_referenced(face.value) ?: error("Can not decode font")
                        hb_ft_font_set_load_flags(font, FT_LOAD_NO_HINTING.convert())
                        try {
                            val extents = this.alloc<hb_font_extents_t>()
                            if (hb_font_get_h_extents(font, extents.ptr) == 0) error("Can not decode font")
                            val ascender = extents.ascender / 64f
                            val descender = -extents.descender / 64f
                            val lineGap = extents.line_gap / 64f
                            val charToGlyphTable = this@TtfDecoder.GetCharToGlyphTable(face.value!!, charset)
                            val glyphs = this@TtfDecoder.GetGlyphs(face.value!!, font, charToGlyphTable.values.toSet())
                            return Font(size, ascender, descender, lineGap, glyphs, charToGlyphTable)
                        } finally {
                            hb_font_destroy(font)
                        }
                    } finally {
                        FT_Done_Face(face.value)
                    }
                }
            } finally {
                FT_Done_FreeType(freetype.value)
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
    private fun GetCharToGlyphTable(face: CPointer<FT_FaceRec_>, chars: Set<UInt>): Map<UInt, GlyphID> {
        val charToGlyphTable = mutableMapOf<UInt, GlyphID>()
        for (char in chars) {
            val id = FT_Get_Char_Index(face, char.convert())
            if (id != 0u) {
                charToGlyphTable[char] = GlyphID(id)
            }
        }
        return charToGlyphTable
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetGlyphs(face: CPointer<FT_FaceRec_>, font: CPointer<hb_font_t>, ids: Set<GlyphID>): List<Glyph> {
        val glyphs = mutableListOf<Glyph>()
        glyphs += this.GetGlyph(face, font, GlyphID(0u))
        for (id in ids) {
            glyphs += this.GetGlyph(face, font, id)
        }
        return glyphs
    }

    @OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
    private fun GetGlyph(face: CPointer<FT_FaceRec_>, font: CPointer<hb_font_t>, id: GlyphID): Glyph {
        val flags = FT_LOAD_NO_HINTING.convert<Int>() or FT_LOAD_NO_BITMAP.convert<Int>() or FT_LOAD_RENDER.convert<Int>()
        if (FT_Load_Glyph(face, id.Value, flags) != 0) error("Can not get glyph")
        val slot = face.pointed.glyph!!.pointed
        val bitmap = slot.bitmap
        val width = bitmap.width.toInt()
        val height = bitmap.rows.toInt()
        val stride = bitmap.pitch
        val left = slot.bitmap_left
        val top = slot.bitmap_top
        val advance = hb_font_get_glyph_h_advance(font, id.Value) / 64f
        val pixels = if (width > 0 && height > 0) {
            val result = UByteArray(width * height)
            if (stride < 0) error("Can not get glyph")
            if (bitmap.pixel_mode.toUInt() != FT_PIXEL_MODE_GRAY) error("Can not get glyph")
            for (y in 0 until height) {
                bitmap.buffer!!.plus(y * stride)!!.ReadUBytes(width).copyInto(result, y * width)
            }
            result
        } else {
            null
        }
        return Glyph(id, width, height, left, top, advance, pixels)
    }

}

@OptIn(ExperimentalForeignApi::class)
private fun CPointer<UByteVar>.ReadUBytes(count: Int): UByteArray {
    return this.readBytes(count).asUByteArray()
}
