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
        fun Sample(plane: COpaquePointer, x: Int, y: Int, stride: Int, bitsPerComponent: Int): Int {
            return when (bitsPerComponent) {
                8 -> plane.reinterpret<UByteVar>()[y * stride + x].toInt()
                10 -> plane.reinterpret<UShortVar>()[y * stride / 2 + x].toInt()
                else -> plane.reinterpret<UShortVar>()[y * stride / 2 + x].toInt()
            }
        }
        return this.ReadPacket(decoder, data) { picture ->
            val width = picture.p.w
            val height = picture.p.h
            val bitsPerComponent = picture.p.bpc // 8/10/12

            val pixelLayout = picture.p.layout
            val hasChromaPlanes = pixelLayout != Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I400
            val isChromaHalfWidth = pixelLayout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420 || pixelLayout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I422
            val isChromaHalfHeight = pixelLayout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420

            val lumaStride = picture.stride[0].toInt()
            val chromaStride = picture.stride[1].toInt()
            val lumaPlane = picture.data[0]!!
            val chromaBluePlane = picture.data[1]
            val chromaRedPlane = picture.data[2]

            val header = picture.seq_hdr!!.pointed
            val isFullRange = header.color_range.toUInt() != 0u
            val weightRed = when (header.mtrx) {
                DAV1D_MC_BT709 -> 0.2126f
                DAV1D_MC_BT2020_NCL, DAV1D_MC_BT2020_CL -> 0.2627f
                else -> 0.299f
            }
            val weightBlue = when (header.mtrx) {
                DAV1D_MC_BT709 -> 0.0722f
                DAV1D_MC_BT2020_NCL, DAV1D_MC_BT2020_CL -> 0.0593f
                else -> 0.114f
            }
            val weightGreen = 1f - weightRed - weightBlue

            fun SampleLumaNorm(plane: COpaquePointer, x: Int, y: Int, stride: Int, bitsPerComponent: Int): Float {
                val value = Sample(plane, x, y, stride, bitsPerComponent)
                val scale = (1 shl (bitsPerComponent - 8)).toFloat() // 1, 4, 16
                val maxValue = ((1 shl bitsPerComponent) - 1).toFloat() // 255, 1023, 4095
                return if (isFullRange) value / maxValue
                else (value - 16f * scale) / (219f * scale)
            }

            fun SampleChromaNorm(plane: COpaquePointer, x: Int, y: Int, stride: Int, bitsPerComponent: Int): Float {
                val chromaX = if (isChromaHalfWidth) x / 2 else x
                val chromaY = if (isChromaHalfHeight) y / 2 else y
                val value = Sample(plane, chromaX, chromaY, stride, bitsPerComponent)
                val scale = (1 shl (bitsPerComponent - 8)).toFloat() // 1, 4, 16
                val maxValue = ((1 shl bitsPerComponent) - 1).toFloat() // 256, 1024, 4096
                return if (isFullRange) (value - 128f * scale) / maxValue
                else (value - 128f * scale) / (224f * scale)
            }

            val result = UByteArray(width * height * 3)
            for (y in 0 until height) {
                for (x in 0 until width) {
                    var red: Float
                    var green: Float
                    var blue: Float
                    if (hasChromaPlanes) {
                        val lumaNorm = SampleLumaNorm(lumaPlane, x, y, lumaStride, bitsPerComponent)
                        val chromaBlueNorm = SampleChromaNorm(chromaBluePlane!!, x, y, chromaStride, bitsPerComponent)
                        val chromaRedNorm = SampleChromaNorm(chromaRedPlane!!, x, y, chromaStride, bitsPerComponent)

                        red = lumaNorm + 2f * (1f - weightRed) * chromaRedNorm
                        blue = lumaNorm + 2f * (1f - weightBlue) * chromaBlueNorm
                        green = (lumaNorm - weightRed * red - weightBlue * blue) / weightGreen
                    } else {
                        val lumaNorm = SampleLumaNorm(lumaPlane, x, y, lumaStride, bitsPerComponent)

                        red = lumaNorm
                        green = lumaNorm
                        blue = lumaNorm
                    }
                    val index = (y * width + x) * 3
                    result[index + 0] = (red.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                    result[index + 1] = (green.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                    result[index + 2] = (blue.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                }
            }
            result
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ReadAlphaPacket(decoder: CPointer<Dav1dContext>, data: UByteArray): UByteArray? {
        fun Sample(plane: COpaquePointer, x: Int, y: Int, stride: Int, bitsPerComponent: Int): Int {
            return when (bitsPerComponent) {
                8 -> plane.reinterpret<UByteVar>()[y * stride + x].toInt()
                10 -> plane.reinterpret<UShortVar>()[y * stride / 2 + x].toInt()
                else -> plane.reinterpret<UShortVar>()[y * stride / 2 + x].toInt()
            }
        }
        return this.ReadPacket(decoder, data) { picture ->
            val width = picture.p.w
            val height = picture.p.h
            val bitsPerComponent = picture.p.bpc // 8/10/12
            val alphaStride = picture.stride[0].toInt()
            val alphaPlane = picture.data[0]!!
            val result = UByteArray(width * height)
            for (y in 0 until height) {
                for (x in 0 until width) {
                    result[y * width + x] = Sample(alphaPlane, x, y, alphaStride, bitsPerComponent).toUByte()
                }
            }
            result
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
