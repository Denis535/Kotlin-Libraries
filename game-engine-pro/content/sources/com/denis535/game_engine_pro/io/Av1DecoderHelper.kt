package com.denis535.game_engine_pro.io

import cnames.structs.*
import com.denis535.game_engine_pro.video.*
import dav1d.*
import kotlinx.cinterop.*
import kotlinx.cinterop.value
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
internal fun DecodeVideoClip(track: VideoTrackData, useAlpha: Boolean): VideoClip? {
    memScoped {
        val settings = run {
            val result = this.alloc<Dav1dSettings>()
            dav1d_default_settings(result.ptr)
            result.max_frame_delay = 1
            result
        }
        val decoder = run {
            val result = this.alloc<CPointerVar<Dav1dContext>>()
            if (dav1d_open(result.ptr, settings.ptr) != 0) return null
            result
        }
        try {
            val alphaDecoder = run {
                val result = this.alloc<CPointerVar<Dav1dContext>>()
                if (dav1d_open(result.ptr, settings.ptr) != 0) return null
                result
            }
            try {
                if (useAlpha && track.HasAlpha) {
                    val frames = ReadFramesWithAlpha(decoder.value!!, alphaDecoder.value!!, track.Packets) ?: return null
                    return VideoClip(frames)
                } else {
                    val frames = ReadFrames(decoder.value!!, track.Packets) ?: return null
                    return VideoClip(frames)
                }
            } finally {
                dav1d_close(alphaDecoder.ptr)
            }
        } finally {
            dav1d_close(decoder.ptr)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadFrames(decoder: CPointer<Dav1dContext>, packets: List<PacketData>): List<VideoClip.Frame>? {
    val frames = mutableListOf<VideoClip.Frame>()
    for (packet in packets) {
        val color = run {
            val result = ReadColorFrame(decoder, packet.Data[0]) ?: return null
            VideoClip.ColorFrame(result.first, result.second, result.third)
        }
        frames += VideoClip.Frame(packet.TimestampNS, color, null)
    }
    return frames
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadFramesWithAlpha(decoder: CPointer<Dav1dContext>, decoderAlpha: CPointer<Dav1dContext>, packets: List<PacketData>): List<VideoClip.Frame>? {
    val frames = mutableListOf<VideoClip.Frame>()
    for (packet in packets) {
        val color = run {
            val result = ReadColorFrame(decoder, packet.Data[0]) ?: return null
            VideoClip.ColorFrame(result.first, result.second, result.third)
        }
        val alpha = run {
            val result = ReadAlphaFrame(decoderAlpha, packet.AdditionalData!!) ?: return null
            VideoClip.AlphaFrame(result.first, result.second, result.third)
        }
        frames += VideoClip.Frame(packet.TimestampNS, color, alpha)
    }
    return frames
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadColorFrame(decoder: CPointer<Dav1dContext>, data: UByteArray): Triple<Int, Int, UByteArray>? {
    fun Sample(plane: COpaquePointer, x: Int, y: Int, stride: Int, bitsPerComponent: Int): Int {
        return when (bitsPerComponent) {
            8 -> plane.reinterpret<UByteVar>()[y * stride + x].toInt()
            10 -> plane.reinterpret<UShortVar>()[y * stride / 2 + x].toInt()
            else -> plane.reinterpret<UShortVar>()[y * stride / 2 + x].toInt()
        }
    }
    return ReadFrame(decoder, data) { picture ->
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
            val maxValue = ((1 shl bitsPerComponent) - 1).toFloat() // 255, 1023, 4095
            return if (isFullRange) (value - 128f * scale) / maxValue
            else (value - 128f * scale) / (224f * scale)
        }

        val pixels = UByteArray(width * height * 3)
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
                pixels[index + 0] = (red.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                pixels[index + 1] = (green.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
                pixels[index + 2] = (blue.coerceIn(0f, 1f) * 255f + 0.5f).toInt().toUByte()
            }
        }
        Triple(width, height, pixels)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadAlphaFrame(decoder: CPointer<Dav1dContext>, data: UByteArray): Triple<Int, Int, UByteArray>? {
    fun Sample(plane: COpaquePointer, x: Int, y: Int, stride: Int, bitsPerComponent: Int): Int {
        return when (bitsPerComponent) {
            8 -> plane.reinterpret<UByteVar>()[y * stride + x].toInt()
            10 -> plane.reinterpret<UShortVar>()[y * stride / 2 + x].toInt()
            else -> plane.reinterpret<UShortVar>()[y * stride / 2 + x].toInt()
        }
    }
    return ReadFrame(decoder, data) { picture ->
        val width = picture.p.w
        val height = picture.p.h
        val bitsPerComponent = picture.p.bpc // 8/10/12

        val alphaStride = picture.stride[0].toInt()
        val alphaPlane = picture.data[0]!!

        val pixels = UByteArray(width * height)
        for (y in 0 until height) {
            for (x in 0 until width) {
                pixels[y * width + x] = Sample(alphaPlane, x, y, alphaStride, bitsPerComponent).toUByte()
            }
        }
        Triple(width, height, pixels)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun <TResult> ReadFrame(decoder: CPointer<Dav1dContext>, data: UByteArray, selector: (Dav1dPicture) -> TResult?): TResult? {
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
