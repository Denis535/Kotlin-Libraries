package com.denis535.game_engine_pro.utils.ttf

import com.denis535.game_engine_pro.video.*
import freetype.*
import kotlinx.cinterop.*
import kotlinx.cinterop.value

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
                        val (glyphs, indices) = this@TtfDecoder.GetGlyphs(face.value!!, charset)
                        val kerning = this@TtfDecoder.GetKerning(face.value!!, indices)
                        return Font(size, ascender, descender, height, glyphs, kerning)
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
    private fun GetGlyphs(face: CPointer<FT_FaceRec_>, charset: List<Char>): Pair<Map<Font.CodePoint, Font.Glyph>, Map<Font.CodePoint, UInt>> {
        val glyphs = mutableMapOf<Font.CodePoint, Font.Glyph>()
        val indices = mutableMapOf<Font.CodePoint, UInt>()
        for (char in charset.distinct()) {
            val index = FT_Get_Char_Index(face, char.code.convert())
            if (index != 0u) {
                val glyph = this@TtfDecoder.GetGlyph(face, index)
                val codePoint = Font.CodePoint(char.code.toUInt())
                glyphs[codePoint] = glyph
                indices[codePoint] = index
            }
        }
        return Pair(glyphs, indices)
    }

    @OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
    private fun GetGlyph(face: CPointer<FT_FaceRec_>, index: UInt): Font.Glyph {
        val flags = FT_LOAD_RENDER.convert<Int>() or FT_LOAD_NO_HINTING.convert<Int>()
        if (FT_Load_Glyph(face, index, flags) != 0) error("Can not read glyph")
        val slot = face.pointed.glyph!!.pointed
        val bitmap = slot.bitmap
        val width = bitmap.width.toInt()
        val height = bitmap.rows.toInt()
        val stride = bitmap.pitch
        val left = slot.bitmap_left
        val top = slot.bitmap_top
        val advance = slot.advance.x.convert<Long>().toFloat() / 64f
        val pixels = ByteArray(width * height)
        if (pixels.isNotEmpty()) {
            if (bitmap.pixel_mode.toUInt() != FT_PIXEL_MODE_GRAY) error("Can not read glyph")
            if (stride >= 0) {
                for (y in 0 until height) {
                    bitmap.buffer!!.plus(y * stride)!!.readBytes(width).copyInto(pixels, y * width)
                }
            } else {
                val top = -stride * (height - 1)
                for (y in 0 until height) {
                    bitmap.buffer!!.plus(top + y * stride)!!.readBytes(width).copyInto(pixels, y * width)
                }
            }
        }
        return Font.Glyph(width, height, left, top, advance, pixels)
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun GetKerning(face: CPointer<FT_FaceRec_>, indices: Map<Font.CodePoint, UInt>): Map<Font.CodePointPair, Float> {
        val kerning = mutableMapOf<Font.CodePointPair, Float>()
        for ((leftCodePoint, leftIndex) in indices) {
            for ((rightCodePoint, rightIndex) in indices) {
                val kerningX = this@TtfDecoder.GetKerningX(face, leftIndex, rightIndex)
                if (kerningX != 0f) kerning[Font.CodePointPair(leftCodePoint, rightCodePoint)] = kerningX
            }
        }
        return kerning
    }

    @OptIn(ExperimentalForeignApi::class, UnsafeNumber::class)
    private fun GetKerningX(face: CPointer<FT_FaceRec_>, leftIndex: UInt, rightIndex: UInt): Float {
        memScoped {
            val delta = this.alloc<FT_Vector>()
            if (FT_Get_Kerning(face, leftIndex, rightIndex, FT_KERNING_UNFITTED, delta.ptr) != 0) error("Can not read kerning")
            return delta.x.convert<Long>().toFloat() / 64f
        }
    }

}
