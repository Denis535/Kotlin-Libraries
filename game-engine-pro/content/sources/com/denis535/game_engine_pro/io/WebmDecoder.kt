package com.denis535.game_engine_pro.io

import cnames.structs.*
import com.denis535.game_engine_pro.audio.*
import com.denis535.game_engine_pro.video.*
import dav1d.*
import kotlinx.cinterop.*
import platform.posix.*

public object WebmDecoder {

    // webm (av1 + opus)
    @OptIn(ExperimentalForeignApi::class)
    public fun DecodeVideoAndAudioClip(data: UByteArray, isAlpha: Boolean = false, isStereo: Boolean = false): Pair<VideoClip?, AudioClip?>? {
        val result = FindVideoAndAudioTrackData(data)
        if (result != null) {
            val videoTrackData = result.first
            val audioTrackData = result.second
            videoTrackData?.let { track ->
                if (isAlpha) {
                    for (packet in track.Packets) {
                        val colorData = packet.Data[0]
                        val alphaData = packet.AdditionalData
                    }
                } else {
                    for (packet in track.Packets) {
                        val colorData = packet.Data[0]
                    }
                }
            }
            audioTrackData?.let { track ->
//                if (isStereo) {
//                } else {
//                }
            }
        }
        return null
    }

//    @OptIn(ExperimentalForeignApi::class)
//    private fun DecodeVideoClip(colorPackets: List<UByteArray>): List<UByteArray>? {
//        memScoped {
//            val settings = run {
//                val result = this.alloc<Dav1dSettings>()
//                dav1d_default_settings(result.ptr)
//                result.max_frame_delay = 1
//                result
//            }
//            run {
//                val decoder = run {
//                    val result = this.alloc<CPointerVar<Dav1dContext>>()
//                    if (dav1d_open(result.ptr, settings.ptr) != 0) return null
//                    result
//                }
//                try {
//                    val frames = mutableListOf<UByteArray>()
//                    for (packet in colorPackets) {
//                        frames += this@WebmDecoder.ReadColorPacket(decoder.value!!, packet) ?: return null
//                    }
//                    return frames
//                } finally {
//                    dav1d_close(decoder.ptr)
//                }
//            }
//        }
//    }
//
//    @OptIn(ExperimentalForeignApi::class)
//    private fun DecodeVideoClip2(alphaPackets: List<UByteArray>): List<UByteArray>? {
//        memScoped {
//            val settings = run {
//                val result = this.alloc<Dav1dSettings>()
//                dav1d_default_settings(result.ptr)
//                result.max_frame_delay = 1
//                result
//            }
//            run {
//                val decoder = run {
//                    val result = this.alloc<CPointerVar<Dav1dContext>>()
//                    if (dav1d_open(result.ptr, settings.ptr) != 0) return null
//                    result
//                }
//                try {
//                    val frames = mutableListOf<UByteArray>()
//                    for (packet in alphaPackets) {
//                        frames += this@WebmDecoder.ReadAlphaPacket(decoder.value!!, packet) ?: return null
//                    }
//                    return frames
//                } finally {
//                    dav1d_close(decoder.ptr)
//                }
//            }
//        }
//    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ReadColorPacket(decoder: CPointer<Dav1dContext>, data: UByteArray): UByteArray? {
        // Y - яркость (luma)
        // U (Cb), V (Cr) - цветоразностные компоненты (chroma)
        // Note: U, V могут храниться в уменьшенном разрешении, потому что глаз слабее различает цвет, чем яркость
        return this.ReadPacket(decoder, data) { picture ->
            val width = picture.p.w
            val height = picture.p.h
            val bitsPerComponent = picture.p.bpc // 8/10/12

            val pixelLayout = picture.p.layout
            val hasChromaPlanes = pixelLayout != Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I400
            val isChromaHalfWidth = pixelLayout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420 || pixelLayout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I422
            val isChromaHalfHeight = pixelLayout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420

            val lumaStride = picture.stride[0]
            val chromaStride = picture.stride[1]
            val lumaPlane = picture.data[0]!!
            val chromaBluePlane = picture.data[1]
            val chromaRedPlane = picture.data[2]

            val header = picture.seq_hdr!!.pointed
            val isFullRange = header.color_range.toUInt() != 0u
            val weightRed = when (header.mtrx) {
                DAV1D_MC_BT709 -> 0.2126f
                DAV1D_MC_BT2020_NCL -> 0.2627f
                else -> 0.299f
            }
            val weightBlue = when (header.mtrx) {
                DAV1D_MC_BT709 -> 0.0722f
                DAV1D_MC_BT2020_NCL -> 0.0593f
                else -> 0.114f
            }
            val weightGreen = 1f - weightRed - weightBlue

            when (bitsPerComponent) {
                8 -> {
                    val result = UByteArray(width * height * 3)
                    val lumaPlane = lumaPlane.reinterpret<UByteVar>()
                    val lumaBlackLevel = if (isFullRange) 0f else 16f
                    val lumaRange = if (isFullRange) 255f else 219f
                    val chromaBluePlane = chromaBluePlane?.reinterpret<UByteVar>()
                    val chromaRedPlane = chromaRedPlane?.reinterpret<UByteVar>()
                    val chromaMidpoint = 128
                    val chromaRange = if (isFullRange) 255f else 224f
                    for (y in 0 until height) {
                        for (x in 0 until width) {
                            val chromaX = if (isChromaHalfWidth) x / 2 else x
                            val chromaY = if (isChromaHalfHeight) y / 2 else y

                            val luma = lumaPlane[y * lumaStride + x].toInt()
                            val chromaBlue = if (hasChromaPlanes) chromaBluePlane!![chromaY * chromaStride + chromaX].toInt() else chromaMidpoint
                            val chromaRed = if (hasChromaPlanes) chromaRedPlane!![chromaY * chromaStride + chromaX].toInt() else chromaMidpoint

                            val lumaNorm = (luma - lumaBlackLevel) / lumaRange
                            val chromaBlueNorm = (chromaBlue - chromaMidpoint) / chromaRange
                            val chromaRedNorm = (chromaRed - chromaMidpoint) / chromaRange

                            val red = lumaNorm + 2f * (1f - weightRed) * chromaRedNorm
                            val blue = lumaNorm + 2f * (1f - weightBlue) * chromaBlueNorm
                            val green = (lumaNorm - weightRed * red - weightBlue * blue) / weightGreen

                            val index = (y * width + x) * 3
                            result[index + 0] = (red.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                            result[index + 1] = (green.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                            result[index + 2] = (blue.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                        }
                    }
                    result
                }
                10 -> {
                    val result = UByteArray(width * height * 3)
                    val lumaPlane = lumaPlane.reinterpret<UShortVar>()
                    val lumaBlackLevel = if (isFullRange) 0f else 16f * 4f
                    val lumaRange = if (isFullRange) 1023f else 219f * 4f
                    val chromaBluePlane = chromaBluePlane?.reinterpret<UShortVar>()
                    val chromaRedPlane = chromaRedPlane?.reinterpret<UShortVar>()
                    val chromaMidpoint = 128 * 4
                    val chromaRange = if (isFullRange) 1023f else 224f * 4f
                    for (y in 0 until height) {
                        for (x in 0 until width) {
                            val chromaX = if (isChromaHalfWidth) x / 2 else x
                            val chromaY = if (isChromaHalfHeight) y / 2 else y

                            val luma = lumaPlane[y * lumaStride / 2 + x].toInt()
                            val chromaBlue = if (hasChromaPlanes) chromaBluePlane!![chromaY * chromaStride / 2 + chromaX].toInt() else chromaMidpoint
                            val chromaRed = if (hasChromaPlanes) chromaRedPlane!![chromaY * chromaStride / 2 + chromaX].toInt() else chromaMidpoint

                            val lumaNorm = (luma - lumaBlackLevel) / lumaRange
                            val chromaBlueNorm = (chromaBlue - chromaMidpoint) / chromaRange
                            val chromaRedNorm = (chromaRed - chromaMidpoint) / chromaRange

                            val red = lumaNorm + 2f * (1f - weightRed) * chromaRedNorm
                            val blue = lumaNorm + 2f * (1f - weightBlue) * chromaBlueNorm
                            val green = (lumaNorm - weightRed * red - weightBlue * blue) / weightGreen

                            val index = (y * width + x) * 3
                            result[index + 0] = (red.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                            result[index + 1] = (green.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                            result[index + 2] = (blue.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                        }
                    }
                    result
                }
                12 -> {
                    val result = UByteArray(width * height * 3)
                    val lumaPlane = lumaPlane.reinterpret<UShortVar>()
                    val lumaBlackLevel = if (isFullRange) 0f else 16f * 16f
                    val lumaRange = if (isFullRange) 4095f else 219f * 16f
                    val chromaBluePlane = chromaBluePlane?.reinterpret<UShortVar>()
                    val chromaRedPlane = chromaRedPlane?.reinterpret<UShortVar>()
                    val chromaMidpoint = 128 * 16
                    val chromaRange = if (isFullRange) 4095f else 224f * 16f
                    for (y in 0 until height) {
                        for (x in 0 until width) {
                            val chromaX = if (isChromaHalfWidth) x / 2 else x
                            val chromaY = if (isChromaHalfHeight) y / 2 else y

                            val luma = lumaPlane[y * lumaStride / 2 + x].toInt()
                            val chromaBlue = if (hasChromaPlanes) chromaBluePlane!![chromaY * chromaStride / 2 + chromaX].toInt() else chromaMidpoint
                            val chromaRed = if (hasChromaPlanes) chromaRedPlane!![chromaY * chromaStride / 2 + chromaX].toInt() else chromaMidpoint

                            val lumaNorm = (luma - lumaBlackLevel) / lumaRange
                            val chromaBlueNorm = (chromaBlue - chromaMidpoint) / chromaRange
                            val chromaRedNorm = (chromaRed - chromaMidpoint) / chromaRange

                            val red = lumaNorm + 2f * (1f - weightRed) * chromaRedNorm
                            val blue = lumaNorm + 2f * (1f - weightBlue) * chromaBlueNorm
                            val green = (lumaNorm - weightRed * red - weightBlue * blue) / weightGreen

                            val index = (y * width + x) * 3
                            result[index + 0] = (red.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                            result[index + 1] = (green.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                            result[index + 2] = (blue.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                        }
                    }
                    result
                }
                else -> {
                    null
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ReadAlphaPacket(decoder: CPointer<Dav1dContext>, data: UByteArray): UByteArray? {
        return this.ReadPacket(decoder, data) { picture ->
            val width = picture.p.w
            val height = picture.p.h
            val bitsPerComponent = picture.p.bpc // 8/10/12
            val alphaStride = picture.stride[0]
            val alphaPlane = picture.data[0]!!
            when (bitsPerComponent) {
                8 -> {
                    val result = UByteArray(width * height)
                    val alphaPlane = alphaPlane.reinterpret<UByteVar>()
                    for (y in 0 until height) {
                        for (x in 0 until width) {
                            result[y * width + x] = alphaPlane[y * alphaStride + x]
                        }
                    }
                    result
                }
                10 -> {
                    val result = UByteArray(width * height)
                    val alphaPlane = alphaPlane.reinterpret<UShortVar>()
                    for (y in 0 until height) {
                        for (x in 0 until width) {
                            result[y * width + x] = (alphaPlane[y * alphaStride / 2 + x].toInt() shr 2).toUByte() // 10 bits to 8 bits
                        }
                    }
                    result
                }
                12 -> {
                    val result = UByteArray(width * height)
                    val alphaPlane = alphaPlane.reinterpret<UShortVar>()
                    for (y in 0 until height) {
                        for (x in 0 until width) {
                            result[y * width + x] = (alphaPlane[y * alphaStride / 2 + x].toInt() shr 4).toUByte() // 12 bits to 8 bits
                        }
                    }
                    result
                }
                else -> {
                    null
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun <TResult> ReadPacket(decoder: CPointer<Dav1dContext>, data: UByteArray, selector: (Dav1dPicture) -> TResult?): TResult? {
        memScoped {
            val data = run {
                val result = this.alloc<Dav1dData>()
                if (dav1d_data_create(result.ptr, data.size.toULong()) == null) return null
                data.usePinned { data ->
                    memcpy(result.data, data.addressOf(0), data.get().size.toULong())
                }
                result
            }
            val picture = this.alloc<Dav1dPicture>()
            try {
                if (dav1d_send_data(decoder, data.ptr) != 0) return null
                if (dav1d_get_picture(decoder, picture.ptr) != 0) return null
                try {
                    return selector(picture)
                } finally {
                    dav1d_picture_unref(picture.ptr)
                }
            } finally {
                dav1d_data_unref(data.ptr)
            }
        }
    }

}
