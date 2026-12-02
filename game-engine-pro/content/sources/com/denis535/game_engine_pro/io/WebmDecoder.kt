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
//                if (isAlpha) {
//                    val colorPackets = track.Packets.map { it.Data[0] }
//                    val alphaPackets = track.Packets.map { it.AdditionalData }
//                    val frames = this@WebmDecoder.DecodeVideoClip(colorPackets) ?: return null
//                    if (alphaPackets != null) {
//                        val frames2 = this@WebmDecoder.DecodeVideoClip2(alphaPackets) ?: return null
//                    }
//                } else {
//                    val colorPackets = track.Packets.map { it.Data[0] }
//                    val frames = this@WebmDecoder.DecodeVideoClip(colorPackets) ?: return null
//                }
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
//
//    @OptIn(ExperimentalForeignApi::class)
//    private fun ReadColorPacket(decoder: CPointer<Dav1dContext>, packet: UByteArray): UByteArray? {
//        // Y - яркость
//        // U, V - цветоразностные компоненты (chroma)
//        // U, V могут храниться в уменьшенном разрешении, потому что глаз слабее различает цвет, чем яркость
//        return this.ReadPacket(decoder, packet) { picture ->
//            val width = picture.p.w
//            val height = picture.p.h
//            val bpc = picture.p.bpc // 8/10/12
//            val layout = picture.p.layout
//            val hasChroma = layout != Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I400
//            val subX = if (layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420 || layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I422) 1 else 0
//            val subY = if (layout == Dav1dPixelLayout.DAV1D_PIXEL_LAYOUT_I420) 1 else 0
//            val yStride = picture.stride[0]
//            val uvStride = picture.stride[1]
//            val yDataPtr = picture.data[0]!!
//            val uDataPtr = picture.data[1]!!
//            val vDataPtr = picture.data[2]!!
//            val seq = picture.seq_hdr!!.pointed
//            val fullRange = seq.color_range.toUInt() != 0u
//            val (kr, kb) = if (seq.mtrx == DAV1D_MC_BT709) 0.2126f to 0.0722f else 0.299f to 0.114f
//            val kg = 1f - kr - kb
//            when (bpc) {
//                8 -> {
//                    val result = UByteArray(width * height * 3)
//                    //                var index = 0
//                    //                val yDataPtr = yDataPtr.reinterpret<UByteVar>()
//                    //                val uDataPtr = uDataPtr.reinterpret<UByteVar>()
//                    //                val vDataPtr = vDataPtr.reinterpret<UByteVar>()
//                    //                for (y in 0 until height) {
//                    //                    for (x in 0 until width) {
//                    //                    }
//                    //                }
//                    result
//                }
//                10 -> {
//                    val result = UByteArray(width * height * 3)
//                    //                var index = 0
//                    //                val yDataPtr = yDataPtr.reinterpret<UByteVar>()
//                    //                val uDataPtr = uDataPtr.reinterpret<UByteVar>()
//                    //                val vDataPtr = vDataPtr.reinterpret<UByteVar>()
//                    //                for (y in 0 until height) {
//                    //                    for (x in 0 until width) {
//                    //                    }
//                    //                }
//                    result
//                }
//                12 -> {
//                    val result = UByteArray(width * height * 3)
//                    //                var index = 0
//                    //                val yDataPtr = yDataPtr.reinterpret<UByteVar>()
//                    //                val uDataPtr = uDataPtr.reinterpret<UByteVar>()
//                    //                val vDataPtr = vDataPtr.reinterpret<UByteVar>()
//                    //                for (y in 0 until height) {
//                    //                    for (x in 0 until width) {
//                    //                    }
//                    //                }
//                    result
//                }
//                else -> {
//                    null
//                }
//            }
//        }
//    }
//
//    @OptIn(ExperimentalForeignApi::class)
//    private fun ReadAlphaPacket(decoder: CPointer<Dav1dContext>, packet: UByteArray): UByteArray? {
//        return this.ReadPacket(decoder, packet) { picture ->
//            val width = picture.p.w
//            val height = picture.p.h
//            val bpc = picture.p.bpc // 8/10/12
//            val stride = picture.stride[0]
//            val dataPtr = picture.data[0]!!
//            when (bpc) {
//                8 -> {
//                    val result = UByteArray(width * height)
//                    val dataPtr = dataPtr.reinterpret<UByteVar>()
//                    for (y in 0 until height) {
//                        for (x in 0 until width) {
//                            result[y * width + x] = dataPtr[y * stride + x]
//                        }
//                    }
//                    result
//                }
//                10 -> {
//                    val result = UByteArray(width * height)
//                    val dataPtr = dataPtr.reinterpret<UShortVar>()
//                    for (y in 0 until height) {
//                        for (x in 0 until width) {
//                            result[y * width + x] = (dataPtr[y * stride / 2 + x].toInt() shr 2).toUByte() // 10 bits to 8 bits
//                        }
//                    }
//                    result
//                }
//                12 -> {
//                    val result = UByteArray(width * height)
//                    val dataPtr = dataPtr.reinterpret<UShortVar>()
//                    for (y in 0 until height) {
//                        for (x in 0 until width) {
//                            result[y * width + x] = (dataPtr[y * stride / 2 + x].toInt() shr 4).toUByte() // 12 bits to 8 bits
//                        }
//                    }
//                    result
//                }
//                else -> {
//                    null
//                }
//            }
//        }
//    }
//
//    @OptIn(ExperimentalForeignApi::class)
//    private fun <TResult> ReadPacket(decoder: CPointer<Dav1dContext>, packet: UByteArray, selector: (Dav1dPicture) -> TResult?): TResult? {
//        memScoped {
//            val data = run {
//                val result = this.alloc<Dav1dData>()
//                if (dav1d_data_create(result.ptr, packet.size.toULong()) == null) return null
//                packet.usePinned { pinned ->
//                    memcpy(result.data, pinned.addressOf(0), result.sz)
//                }
//                result
//            }
//            val picture = this.alloc<Dav1dPicture>()
//            try {
//                if (dav1d_send_data(decoder, data.ptr) != 0) return null
//                if (dav1d_get_picture(decoder, picture.ptr) != 0) return null
//                try {
//                    return selector(picture)
//                } finally {
//                    dav1d_picture_unref(picture.ptr)
//                }
//            } finally {
//                dav1d_data_unref(data.ptr)
//            }
//        }
//    }

}
