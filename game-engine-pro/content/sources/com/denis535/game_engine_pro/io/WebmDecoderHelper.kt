package com.denis535.game_engine_pro.io

import cnames.structs.*
import kotlinx.cinterop.*
import nestegg.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
internal fun FindVideoAndAudioTrack(data: UByteArray): Pair<VideoTrack?, AudioTrack?>? {
    data.usePinned { data ->
        val dataPtr = data.addressOf(0)
        val dataSize = data.get().size
        val reader = StableRef.create(DataReader(dataPtr, dataSize.toLong()))
        try {
            memScoped {
                val decoder = run {
                    val result = this.alloc<CPointerVar<nestegg>>()
                    val io = cValue<nestegg_io> {
                        this.read = staticCFunction(::ReadCallback)
                        this.seek = staticCFunction(::SeekCallback)
                        this.tell = staticCFunction(::TellCallback)
                        this.userdata = reader.asCPointer()
                    }
                    if (nestegg_init(result.ptr, io, null, -1) != 0) return null
                    result
                }
                try {
                    val videoTrack = FindVideoTrack(decoder.value!!)
                    val audioTrack = FindAudioTrack(decoder.value!!)
                    if (!ReadPackets(decoder.value!!, videoTrack, audioTrack)) return null
                    return Pair(videoTrack, audioTrack)
                } finally {
                    nestegg_destroy(decoder.value)
                }
            }
        } finally {
            reader.dispose()
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun FindVideoTrack(decoder: CPointer<nestegg>): VideoTrack? {
    memScoped {
        val count = this.alloc<UIntVar>()
        if (nestegg_track_count(decoder, count.ptr) != 0) return null
        for (i in 0u until count.value) {
            val type = nestegg_track_type(decoder, i)
            val codec = nestegg_track_codec_id(decoder, i)
            if (type == NESTEGG_TRACK_VIDEO) {
                if (codec == NESTEGG_CODEC_AV1) {
                    return ReadVideoTrack(decoder, i)
                }
            }
        }
    }
    return null
}

@OptIn(ExperimentalForeignApi::class)
private fun FindAudioTrack(decoder: CPointer<nestegg>): AudioTrack? {
    memScoped {
        val count = this.alloc<UIntVar>()
        if (nestegg_track_count(decoder, count.ptr) != 0) return null
        for (i in 0u until count.value) {
            val type = nestegg_track_type(decoder, i)
            val codec = nestegg_track_codec_id(decoder, i)
            if (type == NESTEGG_TRACK_AUDIO) {
                if (codec == NESTEGG_CODEC_OPUS) {
                    return ReadAudioTrack(decoder, i)
                }
            }
        }
    }
    return null
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadVideoTrack(decoder: CPointer<nestegg>, track: UInt): VideoTrack? {
    memScoped {
        val info = this.alloc<nestegg_video_params>()
        if (nestegg_track_video_params(decoder, track, info.ptr) != 0) return null
        val width = info.width
        val height = info.height
        val isAlpha = info.alpha_mode == 1u
        val codecData = ReadCodecData(decoder, track) ?: return null
        return VideoTrack(track, width, height, isAlpha, codecData)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadAudioTrack(decoder: CPointer<nestegg>, track: UInt): AudioTrack? {
    memScoped {
        val info = this.alloc<nestegg_audio_params>()
        if (nestegg_track_audio_params(decoder, track, info.ptr) != 0) return null
        val channelCount = info.channels
        val fps = info.rate
        val codecDelay = info.codec_delay
        val seekPreroll = info.seek_preroll
        val codecData = ReadCodecData(decoder, track) ?: return null
        return AudioTrack(track, channelCount, fps, codecDelay, seekPreroll, codecData)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadCodecData(decoder: CPointer<nestegg>, track: UInt): List<ByteArray>? {
    val result = mutableListOf<ByteArray>()
    memScoped {
        val count = this.alloc<UIntVar>()
        if (nestegg_track_codec_data_count(decoder, track, count.ptr) != 0) return null
        val ptr = this.alloc<CPointerVar<UByteVar>>()
        val size = this.alloc<ULongVar>()
        for (i in 0u until count.value) {
            if (nestegg_track_codec_data(decoder, track, i, ptr.ptr, size.ptr) != 0) return null
            result += ptr.value!!.readBytes(size.value.toInt())
        }
    }
    return result
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadPackets(decoder: CPointer<nestegg>, videoTrack: VideoTrack?, audioTrack: AudioTrack?): Boolean {
    while (true) {
        memScoped {
            val packet = this.alloc<CPointerVar<nestegg_packet>>()
            val status = nestegg_read_packet(decoder, packet.ptr)
            if (status > 0) {
                try {
                    val track = this.alloc<UIntVar>()
                    if (nestegg_packet_track(packet.value, track.ptr) != 0) return false
                    if (track.value == videoTrack?.Track) {
                        val timestamp = this.alloc<ULongVar>()
                        val duration = this.alloc<ULongVar>()
                        val count = this.alloc<UIntVar>()
                        val ptr = this.alloc<CPointerVar<UByteVar>>()
                        val size = this.alloc<ULongVar>()
                        if (nestegg_packet_tstamp(packet.value, timestamp.ptr) != 0) timestamp.value = 0UL
                        if (nestegg_packet_duration(packet.value, duration.ptr) != 0) duration.value = 0UL
                        if (nestegg_packet_count(packet.value, count.ptr) != 0) return false
                        val data = run {
                            val result = mutableListOf<UByteArray>()
                            for (i in 0u until count.value) {
                                if (nestegg_packet_data(packet.value, i, ptr.ptr, size.ptr) != 0) return false
                                result += ptr.value!!.readBytes(size.value.toInt()).asUByteArray()
                            }
                            result
                        }
                        val additionalData = run {
                            var result: UByteArray? = null
                            if (nestegg_packet_additional_data(packet.value, 1u, ptr.ptr, size.ptr) == 0) {
                                result = ptr.value!!.readBytes(size.value.toInt()).asUByteArray()
                            }
                            result
                        }
                        videoTrack.Packets += Packet(track.value, timestamp.value, duration.value, data, additionalData)
                    }
                    if (track.value == audioTrack?.Track) {
                        val timestamp = this.alloc<ULongVar>()
                        val duration = this.alloc<ULongVar>()
                        val count = this.alloc<UIntVar>()
                        val ptr = this.alloc<CPointerVar<UByteVar>>()
                        val size = this.alloc<ULongVar>()
                        if (nestegg_packet_tstamp(packet.value, timestamp.ptr) != 0) timestamp.value = 0UL
                        if (nestegg_packet_duration(packet.value, duration.ptr) != 0) duration.value = 0UL
                        if (nestegg_packet_count(packet.value, count.ptr) != 0) return false
                        val data = run {
                            val result = mutableListOf<UByteArray>()
                            for (i in 0u until count.value) {
                                if (nestegg_packet_data(packet.value, i, ptr.ptr, size.ptr) != 0) return false
                                result += ptr.value!!.readBytes(size.value.toInt()).asUByteArray()
                            }
                            result
                        }
                        val additionalData = run {
                            var result: UByteArray? = null
                            if (nestegg_packet_additional_data(packet.value, 1u, ptr.ptr, size.ptr) == 0) {
                                result = ptr.value!!.readBytes(size.value.toInt()).asUByteArray()
                            }
                            result
                        }
                        audioTrack.Packets += Packet(track.value, timestamp.value, duration.value, data, additionalData)
                    }
                } finally {
                    nestegg_free_packet(packet.value)
                }
            }
            if (status == 0) {
                break
            }
            if (status < 0) {
                return false
            }
        }
    }
    return true
}

@OptIn(ExperimentalForeignApi::class)
private class DataReader(val Ptr: CPointer<UByteVar>, val Size: Long) {
    public var Pos: Long = 0L
}

internal class VideoTrack(val Track: UInt, val Width: UInt, val Height: UInt, val IsAlpha: Boolean, val CodecData: List<ByteArray>) {
    public val Packets: MutableList<Packet> = mutableListOf()
}

internal class AudioTrack(val Track: UInt, val ChannelCount: UInt, val Fps: Double, val CodecDelay: ULong, val SeekPreroll: ULong, val CodecData: List<ByteArray>) {
    public val Packets: MutableList<Packet> = mutableListOf()
}

internal class Packet(val Track: UInt, val TimestampNS: ULong, val DurationNS: ULong, val Data: List<UByteArray>, val AdditionalData: UByteArray?)

@OptIn(ExperimentalForeignApi::class)
private fun ReadCallback(buffer: COpaquePointer?, length: ULong, userdata: COpaquePointer?): Long {
    val reader = userdata!!.asStableRef<DataReader>().get()
    if (reader.Pos + length.toLong() <= reader.Size) {
        memcpy(buffer, reader.Ptr + reader.Pos, length)
        reader.Pos += length.toLong()
        return 1
    } else {
        reader.Pos = reader.Size
        return 0
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun SeekCallback(offset: Long, whence: Int, userdata: COpaquePointer?): Int {
    val reader = userdata!!.asStableRef<DataReader>().get()
    val newPos = when (whence) {
        NESTEGG_SEEK_SET -> {
            offset
        }
        NESTEGG_SEEK_CUR -> {
            reader.Pos + offset
        }
        NESTEGG_SEEK_END -> {
            reader.Size + offset
        }
        else -> {
            return -1
        }
    }
    if (newPos >= 0 && newPos <= reader.Size) {
        reader.Pos = newPos
        return 0
    }
    return -1
}

@OptIn(ExperimentalForeignApi::class)
private fun TellCallback(userdata: COpaquePointer?): Long {
    val reader = userdata!!.asStableRef<DataReader>().get()
    return reader.Pos
}
