package com.denis535.game_engine_pro.utils.webm

import cnames.structs.*
import com.denis535.game_engine_pro.content.video.clip.AlphaPlane
import com.denis535.game_engine_pro.content.video.clip.ChromaPlane
import com.denis535.game_engine_pro.content.video.clip.ColorMatrix
import com.denis535.game_engine_pro.content.video.clip.ColorPlane
import com.denis535.game_engine_pro.content.video.clip.ColorRange
import com.denis535.game_engine_pro.content.video.clip.Frame
import com.denis535.game_engine_pro.content.video.clip.LumaPlane
import com.denis535.game_engine_pro.content.video.clip.Pixels
import com.denis535.game_engine_pro.content.video.clip.VideoTrack
import kotlinx.cinterop.*
import libs.dav1d.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
internal fun DecodeVideoTrack(track: RawVideoTrack, useAlpha: Boolean): VideoTrack {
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
            if (dav1d_open(result.ptr, settings.ptr) != 0) error("Can not decode video clip")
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
                    if (dav1d_open(result.ptr, settings.ptr) != 0) error("Can not decode video clip")
                    result
                }
                try {
                    return ReadVideoTrack_Alpha(decoder.value!!, alphaDecoder.value!!, track.Width, track.Height, track.Packets)
                } finally {
                    dav1d_close(alphaDecoder.ptr)
                }
            } else {
                return ReadVideoTrack(decoder.value!!, track.Width, track.Height, track.Packets)
            }
        } finally {
            dav1d_close(decoder.ptr)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadVideoTrack(decoder: CPointer<Dav1dContext>, width: Int, height: Int, packets: List<RawPacket>): VideoTrack {
    val frames = mutableListOf<Frame>()
    for (packet in packets) {
        require(packet.Data.size == 1) { "Can not read video track" }
        val color = ReadColorPlane(decoder, packet.Data.first())
        frames += Frame(packet.TimestampNS, color, null)
    }
    return VideoTrack(width, height, false, frames)
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadVideoTrack_Alpha(decoder: CPointer<Dav1dContext>, decoderAlpha: CPointer<Dav1dContext>, width: Int, height: Int, packets: List<RawPacket>): VideoTrack {
    val frames = mutableListOf<Frame>()
    for (packet in packets) {
        require(packet.Data.size == 1) { "Can not read video track" }
        val color = ReadColorPlane(decoder, packet.Data.first())
        val alpha = ReadAlphaPlane(decoderAlpha, packet.AdditionalData!!)
        frames += Frame(packet.TimestampNS, color, alpha)
    }
    return VideoTrack(width, height, true, frames)
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadColorPlane(decoder: CPointer<Dav1dContext>, data: UByteArray): ColorPlane {
    return ReadPicture(decoder, data) { picture ->
        val width = picture.p.w
        val height = picture.p.h
        val depth = picture.p.bpc
        val matrix = when (picture.seq_hdr!!.pointed.mtrx) {
            DAV1D_MC_IDENTITY -> ColorMatrix.Identity
            DAV1D_MC_BT709 -> ColorMatrix.BT709
            DAV1D_MC_BT470BG, DAV1D_MC_BT601 -> ColorMatrix.BT601
            DAV1D_MC_BT2020_NCL -> ColorMatrix.BT2020
            else -> null
        }
        val range = when (val range = picture.seq_hdr!!.pointed.color_range.toUInt()) {
            0u -> ColorRange.Limited
            else -> ColorRange.Full
        }
        val luma = run {
            val pixels = ReadPixels(picture.data[0]!!, width, height, picture.stride[0].toInt(), depth)
            LumaPlane(width, height, pixels)
        }
        val chroma = if (picture.p.layout != Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I400) {
            val isHalfWidth = picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420 || picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I422
            val isHalfHeight = picture.p.layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420
            val width = if (isHalfWidth) (width + 1) / 2 else width
            val height = if (isHalfHeight) (height + 1) / 2 else height
            val bluePixels = ReadPixels(picture.data[1]!!, width, height, picture.stride[1].toInt(), depth)
            val redPixels = ReadPixels(picture.data[2]!!, width, height, picture.stride[1].toInt(), depth)
            ChromaPlane(width, height, bluePixels, redPixels)
        } else {
            null
        }
        ColorPlane(matrix, range, luma, chroma)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadAlphaPlane(decoder: CPointer<Dav1dContext>, data: UByteArray): AlphaPlane {
    return ReadPicture(decoder, data) { picture ->
        val width = picture.p.w
        val height = picture.p.h
        val depth = picture.p.bpc
        val range = when (val range = picture.seq_hdr!!.pointed.color_range.toUInt()) {
            0u -> ColorRange.Limited
            else -> ColorRange.Full
        }
        run {
            val pixels = ReadPixels(picture.data[0]!!, width, height, picture.stride[0].toInt(), depth)
            AlphaPlane(width, height, range, pixels)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun <TResult> ReadPicture(decoder: CPointer<Dav1dContext>, data: UByteArray, selector: (Dav1dPicture) -> TResult): TResult {
    memScoped {
        val data2 = run {
            val result = this.alloc<Dav1dData>()
            dav1d_data_create(result.ptr, data.size.toULong()) ?: error("Can not read picture")
            result
        }
        try {
            data.usePinned { packet ->
                memcpy(data2.data, packet.addressOf(0), packet.get().size.toULong())
            }
            val picture = this.alloc<Dav1dPicture>()
            do {
                dav1d_send_data(decoder, data2.ptr).also {
                    if (it == 0 || it == -EAGAIN) {
                        dav1d_get_picture(decoder, picture.ptr).also {
                            if (it == 0) {
                                try {
                                    return selector(picture)
                                } finally {
                                    dav1d_picture_unref(picture.ptr)
                                }
                            } else {
                                if (it != -EAGAIN) error("Can not read picture")
                            }
                        }
                    } else {
                        error("Can not read picture")
                    }
                }
            } while (data2.sz > 0u)
            error("Can not read picture")
        } finally {
            dav1d_data_unref(data2.ptr)
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadPixels(src: COpaquePointer, width: Int, height: Int, stride: Int, depth: Int): Pixels {
    val src = src.reinterpret<UByteVar>()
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
            return Pixels.Depth8(dist)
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
            return Pixels.Depth10(dist)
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
            return Pixels.Depth12(dist)
        }
        else -> {
            error("Depth is not supported: $depth")
        }
    }
}
