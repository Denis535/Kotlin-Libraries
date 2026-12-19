package com.denis535.game_engine_pro.utils.ttf

import com.denis535.game_engine_pro.content.*
import kotlin.collections.mutableMapOf
import kotlinx.cinterop.*
import libs.freetype.*

public object TtfDecoder {

    public val DefaultCharset: List<Char> = buildList {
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

    @OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
    public fun DecodeFont(data: UByteArray, size: Int, charset: List<Char> = this.DefaultCharset): Font {
        memScoped {
            val freetype = this.alloc<FT_LibraryVar>()
            if (FT_Init_FreeType(freetype.ptr) != 0) error("Can not decode font")
            try {
                data.usePinned { data ->
                    val face = this.alloc<FT_FaceVar>()
                    try {
                        if (FT_New_Memory_Face(freetype.value, data.addressOf(0), data.get().size.convert(), 0.convert(), face.ptr) != 0) error("Can not decode font")
                        if (FT_Set_Pixel_Sizes(face.value, 0u, size.toUInt()) != 0) error("Can not decode font")
                        val metrics = face.value!!.pointed.size!!.pointed.metrics
                        val ascender = metrics.ascender.convert<Long>().toFloat() / 64f
                        val descender = -metrics.descender.convert<Long>().toFloat() / 64f
                        val height = metrics.height.convert<Long>().toFloat() / 64f
                        val charToGlyphTable = this@TtfDecoder.GetCharToGlyphTable(face.value!!, charset)
                        val glyphs = this@TtfDecoder.GetGlyphs(face.value!!, charToGlyphTable.values)
                        val kernings = this@TtfDecoder.GetKernings(face.value!!, glyphs)
                        return Font(size, ascender, descender, height, charToGlyphTable, glyphs, kernings)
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
    private fun GetCharToGlyphTable(face: CPointer<FT_FaceRec_>, charset: List<Char>): Map<UInt, Font.GlyphID> {
        val charToGlyphTable = mutableMapOf<UInt, Font.GlyphID>()
        for (char in charset.distinct()) {
            val code = char.code.toUInt()
            val id = FT_Get_Char_Index(face, code.convert())
            if (id != 0u) {
                charToGlyphTable[code] = Font.GlyphID(id)
            }
        }
        return charToGlyphTable
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetGlyphs(face: CPointer<FT_FaceRec_>, ids: Collection<Font.GlyphID>): List<Font.Glyph> {
        val glyphs = mutableListOf<Font.Glyph>()
        glyphs += this@TtfDecoder.GetGlyph(face, Font.GlyphID(0u))
        for (id in ids.distinct()) {
            glyphs += this@TtfDecoder.GetGlyph(face, id)
        }
        return glyphs
    }

    @OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
    private fun GetGlyph(face: CPointer<FT_FaceRec_>, id: Font.GlyphID): Font.Glyph {
        val flags = FT_LOAD_RENDER.convert<Int>() or FT_LOAD_NO_HINTING.convert<Int>()
        if (FT_Load_Glyph(face, id.Value, flags) != 0) error("Can not get glyph")
        val slot = face.pointed.glyph!!.pointed
        val bitmap = slot.bitmap
        val width = bitmap.width.toInt()
        val height = bitmap.rows.toInt()
        val stride = bitmap.pitch
        val left = slot.bitmap_left
        val top = slot.bitmap_top
        val advance = slot.advance.x.convert<Long>().toFloat() / 64f
        val pixels = UByteArray(width * height)
        if (pixels.isNotEmpty()) {
            if (stride < 0) error("Can not get glyph")
            if (bitmap.pixel_mode.toUInt() != FT_PIXEL_MODE_GRAY) error("Can not get glyph")
            for (y in 0 until height) {
                bitmap.buffer!!.plus(y * stride)!!.readBytes(width).copyInto(pixels.asByteArray(), y * width)
            }
        }
        return Font.Glyph(id, width, height, left, top, advance, pixels)
    }

    @OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
    private fun GetKernings(face: CPointer<FT_FaceRec_>, glyphs: List<Font.Glyph>): List<Font.Kerning> {
        val kernings = mutableListOf<Font.Kerning>()
        memScoped {
            val delta = this.alloc<FT_Vector>()
            for (left in glyphs) {
                for (right in glyphs) {
                    if (FT_Get_Kerning(face, left.ID.Value, right.ID.Value, FT_KERNING_UNFITTED, delta.ptr) != 0) error("Can not get kernings")
                    val adjustment = delta.x.convert<Long>().toFloat() / 64f
                    if (adjustment != 0f) {
                        kernings += Font.Kerning(left.ID, right.ID, adjustment)
                    }
                }
            }
        }
        return kernings
    }

}
