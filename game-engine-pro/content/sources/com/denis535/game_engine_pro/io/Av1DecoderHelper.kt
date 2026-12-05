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
            if (useAlpha && track.HasAlpha) {
                val alphaDecoder = run {
                    val result = this.alloc<CPointerVar<Dav1dContext>>()
                    if (dav1d_open(result.ptr, settings.ptr) != 0) return null
                    result
                }
                try {
                    val frames = ReadFramesWithAlpha(decoder.value!!, alphaDecoder.value!!, track.Packets) ?: return null
                    return VideoClip(frames)
                } finally {
                    dav1d_close(alphaDecoder.ptr)
                }
            } else {
                val frames = ReadFrames(decoder.value!!, track.Packets) ?: return null
                return VideoClip(frames)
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
        val color = ReadColorFrame(decoder, packet.Data[0]) ?: return null
        frames += VideoClip.Frame(packet.TimestampNS, color, null)
    }
    return frames
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadFramesWithAlpha(decoder: CPointer<Dav1dContext>, decoderAlpha: CPointer<Dav1dContext>, packets: List<PacketData>): List<VideoClip.Frame>? {
    val frames = mutableListOf<VideoClip.Frame>()
    for (packet in packets) {
        val color = ReadColorFrame(decoder, packet.Data[0]) ?: return null
        val alpha = ReadAlphaFrame(decoderAlpha, packet.AdditionalData!!) ?: return null
        frames += VideoClip.Frame(packet.TimestampNS, color, alpha)
    }
    return frames
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadColorFrame(decoder: CPointer<Dav1dContext>, data: UByteArray): VideoClip.ColorFrame? {
    return ReadFrame(decoder, data) { picture ->
        val width = picture.p.w
        val height = picture.p.h
        val depth = when (picture.p.bpc) {
            8 -> VideoClip.FrameDepth.Bits8
            10 -> VideoClip.FrameDepth.Bits10
            12 -> VideoClip.FrameDepth.Bits12
            else -> return@ReadFrame null
        }
        val range = when (picture.seq_hdr!!.pointed.color_range.toUInt() != 0u) {
            true -> VideoClip.FrameRange.Full
            else -> VideoClip.FrameRange.Limited
        }
        val matrix = when (picture.seq_hdr!!.pointed.mtrx) {
            DAV1D_MC_IDENTITY -> VideoClip.FrameMatrix.Identity
            DAV1D_MC_BT709 -> VideoClip.FrameMatrix.BT709
            DAV1D_MC_BT2020_NCL, DAV1D_MC_BT2020_CL -> VideoClip.FrameMatrix.BT2020
            else -> VideoClip.FrameMatrix.BT601
        }
        val luma = run {
            val plane = ReadPlane(picture.data[0]!!, width, height, picture.stride[0].toInt(), depth)
            VideoClip.LumaFrame(width, height, plane)
        }
        val chroma = if (picture.p.layout != Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I400) {
            val isHalfWidth = picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420 || picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I422
            val isHalfHeight = picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420
            val width = if (isHalfWidth) (width + 1) / 2 else width
            val height = if (isHalfHeight) (height + 1) / 2 else height
            val bluePlane = ReadPlane(picture.data[1]!!, width, height, picture.stride[1].toInt(), depth)
            val redPlane = ReadPlane(picture.data[2]!!, width, height, picture.stride[1].toInt(), depth)
            VideoClip.ChromaFrame(width, height, bluePlane, redPlane)
        } else {
            null
        }
        VideoClip.ColorFrame(depth, range, matrix, luma, chroma)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadAlphaFrame(decoder: CPointer<Dav1dContext>, data: UByteArray): VideoClip.AlphaFrame? {
    return ReadFrame(decoder, data) { picture ->
        val width = picture.p.w
        val height = picture.p.h
        val depth = when (picture.p.bpc) {
            8 -> VideoClip.FrameDepth.Bits8
            10 -> VideoClip.FrameDepth.Bits10
            12 -> VideoClip.FrameDepth.Bits12
            else -> return@ReadFrame null
        }
        val range = when (picture.seq_hdr!!.pointed.color_range.toUInt() != 0u) {
            true -> VideoClip.FrameRange.Full
            else -> VideoClip.FrameRange.Limited
        }
        run {
            val plane = ReadPlane(picture.data[0]!!, width, height, picture.stride[0].toInt(), depth)
            VideoClip.AlphaFrame(width, height, depth, range, plane)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadPlane(plane: COpaquePointer, width: Int, height: Int, stride: Int, depth: VideoClip.FrameDepth): VideoClip.FramePlane {
    val plane = plane.reinterpret<UByteVar>() // байтовый указатель, stride в байтах
    if (depth == VideoClip.FrameDepth.Bits8) {
        val result = UByteArray(width * height)
        result.usePinned { result ->
            for (y in 0 until height) {
                memcpy(
                    result.addressOf(y * width),
                    plane.plus(y.toLong() * stride),
                    width.toULong()
                )
            }
        }
        return VideoClip.FramePlane.U8(result)
    } else {
        val result = UShortArray(width * height)
        result.usePinned { result ->
            for (y in 0 until height) {
                memcpy(
                    result.addressOf(y * width),
                    plane.plus(y.toLong() * stride),
                    (width * 2).toULong()
                )
            }
        }
        return VideoClip.FramePlane.U16(result)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun <TResult> ReadFrame(decoder: CPointer<Dav1dContext>, data: UByteArray, selector: (Dav1dPicture) -> TResult?): TResult? {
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
                if (data2.sz > 0u) {
                    dav1d_send_data(decoder, data2.ptr).let {
                        if (it != 0 && it != -EAGAIN) return null
                    }
                }
                dav1d_get_picture(decoder, picture.ptr).let {
                    if (it != 0 && it != -EAGAIN) return null
                    if (it == 0) {
                        try {
                            return selector(picture)
                        } finally {
                            dav1d_picture_unref(picture.ptr)
                        }
                    }
                }
            } while (data2.sz > 0u)
            return null
        } finally {
            dav1d_data_unref(data2.ptr)
        }
    }
}
