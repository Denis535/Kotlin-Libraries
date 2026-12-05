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
        val decoder = run {
            val settings = run {
                val result = this.alloc<Dav1dSettings>()
                dav1d_default_settings(result.ptr)
                result.all_layers = 0
                result.max_frame_delay = 1
                result
            }
            val result = this.alloc<CPointerVar<Dav1dContext>>()
            if (dav1d_open(result.ptr, settings.ptr) != 0) return null
            result
        }
        try {
            if (useAlpha && track.HasAlpha) {
                val alphaDecoder = run {
                    val settings = run {
                        val result = this.alloc<Dav1dSettings>()
                        dav1d_default_settings(result.ptr)
                        result.all_layers = 0
                        result.max_frame_delay = 1
                        result.apply_grain = 0
                        result
                    }
                    val result = this.alloc<CPointerVar<Dav1dContext>>()
                    if (dav1d_open(result.ptr, settings.ptr) != 0) return null
                    result
                }
                try {
                    val frames = ReadVideoFramesWithAlpha(decoder.value!!, alphaDecoder.value!!, track.Packets) ?: return null
                    return VideoClip(frames)
                } finally {
                    dav1d_close(alphaDecoder.ptr)
                }
            } else {
                val frames = ReadVideoFrames(decoder.value!!, track.Packets) ?: return null
                return VideoClip(frames)
            }
        } finally {
            dav1d_close(decoder.ptr)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadVideoFrames(decoder: CPointer<Dav1dContext>, packets: List<PacketData>): List<VideoClip.Frame>? {
    val frames = mutableListOf<VideoClip.Frame>()
    for (packet in packets) {
        val color = ReadColorPlane(decoder, packet.Data[0]) ?: return null
        frames += VideoClip.Frame(packet.TimestampNS, color, null)
    }
    return frames
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadVideoFramesWithAlpha(decoder: CPointer<Dav1dContext>, decoderAlpha: CPointer<Dav1dContext>, packets: List<PacketData>): List<VideoClip.Frame>? {
    val frames = mutableListOf<VideoClip.Frame>()
    for (packet in packets) {
        val color = ReadColorPlane(decoder, packet.Data[0]) ?: return null
        val alpha = ReadAlphaPlane(decoderAlpha, packet.AdditionalData!!) ?: return null
        frames += VideoClip.Frame(packet.TimestampNS, color, alpha)
    }
    return frames
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadColorPlane(decoder: CPointer<Dav1dContext>, data: UByteArray): VideoClip.ColorPlane? {
    return ReadPicture(decoder, data) { picture ->
        val width = picture.p.w
        val height = picture.p.h
        val depth = picture.p.bpc
        val isFullRange = picture.seq_hdr!!.pointed.color_range.toUInt() != 0u
        val matrix = when (picture.seq_hdr!!.pointed.mtrx) {
            DAV1D_MC_IDENTITY -> VideoClip.Matrix.Identity
            DAV1D_MC_BT709 -> VideoClip.Matrix.BT709
            DAV1D_MC_BT470BG, DAV1D_MC_BT601 -> VideoClip.Matrix.BT601
            DAV1D_MC_BT2020_NCL, DAV1D_MC_BT2020_CL -> VideoClip.Matrix.BT2020
            else -> return@ReadPicture null
        }
        val luma = run {
            val pixels = ReadPixels(picture.data[0]!!, width, height, picture.stride[0].toInt(), depth, isFullRange) ?: return@ReadPicture null
            VideoClip.LumaPlane(width, height, pixels)
        }
        val chroma = if (picture.p.layout != Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I400) {
            val isHalfWidth = picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420 || picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I422
            val isHalfHeight = picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420
            val width = if (isHalfWidth) (width + 1) / 2 else width
            val height = if (isHalfHeight) (height + 1) / 2 else height
            val bluePixels = ReadPixels(picture.data[1]!!, width, height, picture.stride[1].toInt(), depth, isFullRange) ?: return@ReadPicture null
            val redPixels = ReadPixels(picture.data[2]!!, width, height, picture.stride[1].toInt(), depth, isFullRange) ?: return@ReadPicture null
            VideoClip.ChromaPlane(width, height, bluePixels, redPixels)
        } else {
            null
        }
        VideoClip.ColorPlane(matrix, luma, chroma)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadAlphaPlane(decoder: CPointer<Dav1dContext>, data: UByteArray): VideoClip.AlphaPlane? {
    return ReadPicture(decoder, data) { picture ->
        val width = picture.p.w
        val height = picture.p.h
        val depth = picture.p.bpc
        val isFullRange = picture.seq_hdr!!.pointed.color_range.toUInt() != 0u
        run {
            val pixels = ReadPixels(picture.data[0]!!, width, height, picture.stride[0].toInt(), depth, isFullRange) ?: return@ReadPicture null
            VideoClip.AlphaPlane(width, height, pixels)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun <TResult> ReadPicture(decoder: CPointer<Dav1dContext>, data: UByteArray, selector: (Dav1dPicture) -> TResult?): TResult? {
    memScoped {
        val data2 = run {
            val result = this.alloc<Dav1dData>()
            dav1d_data_create(result.ptr, data.size.toULong()) ?: return null
            result
        }
        try {
            data.usePinned { packet ->
                memcpy(data2.data, packet.addressOf(0), packet.get().size.toULong())
            }
            val picture = this.alloc<Dav1dPicture>()
            do {
                dav1d_send_data(decoder, data2.ptr).let {
                    if (it == 0 || it == -EAGAIN) {
                        dav1d_get_picture(decoder, picture.ptr).let {
                            if (it == 0) {
                                try {
                                    return selector(picture)
                                } finally {
                                    dav1d_picture_unref(picture.ptr)
                                }
                            } else {
                                if (it != -EAGAIN) return null
                            }
                        }
                    } else {
                        return null
                    }
                }
            } while (data2.sz > 0u)
            return null
        } finally {
            dav1d_data_unref(data2.ptr)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadPixels(src: COpaquePointer, width: Int, height: Int, stride: Int, depth: Int, isFullRange: Boolean): VideoClip.Pixels? {
    val src = src.reinterpret<UByteVar>() // байтовый указатель, stride в байтах
    when (depth) {
        8 -> {
            val dist = UByteArray(width * height)
            dist.usePinned { dist ->
                for (y in 0 until height) {
                    memcpy(
                        dist.addressOf(y * width),
                        src.plus(y.toLong() * stride),
                        width.toULong()
                    )
                }
            }
            return VideoClip.Pixels.Depth8(dist, isFullRange)
        }
        10 -> {
            val dist = UShortArray(width * height)
            dist.usePinned { dist ->
                val dist = dist.addressOf(0).reinterpret<UByteVar>()
                for (y in 0 until height) {
                    memcpy(
                        dist.plus(y * width * 2),
                        src.plus(y.toLong() * stride),
                        width.toULong() * 2UL
                    )
                }
            }
            return VideoClip.Pixels.Depth10(dist, isFullRange)
        }
        12 -> {
            val dist = UShortArray(width * height)
            dist.usePinned { dist ->
                val dist = dist.addressOf(0).reinterpret<UByteVar>()
                for (y in 0 until height) {
                    memcpy(
                        dist.plus(y * width * 2),
                        src.plus(y.toLong() * stride),
                        width.toULong() * 2UL
                    )
                }
            }
            return VideoClip.Pixels.Depth12(dist, isFullRange)
        }
        else -> {
            return null
        }
    }
}
