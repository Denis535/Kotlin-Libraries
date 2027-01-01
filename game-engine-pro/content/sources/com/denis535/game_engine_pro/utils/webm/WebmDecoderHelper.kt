package com.denis535.game_engine_pro.utils.webm

import cnames.structs.*
import kotlinx.cinterop.*
import libs.nestegg.*

@OptIn(ExperimentalForeignApi::class)
internal fun ReadVideoContainer(data: UByteArray): Pair<RawVideoTrack?, RawAudioTrack?> {
    data.usePinned { data ->
        val dataSize = data.get().size
        val data = data.addressOf(0)
        val reader = StableRef.create(DataReader(data, dataSize.toLong()))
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
                    if (nestegg_init(result.ptr, io, null, -1) != 0) error("Can not decode video and audio track")
                    result
                }
                try {
                    val videoTrack = ReadVideoTrack(decoder.value!!)
                    val audioTrack = ReadAudioTrack(decoder.value!!)
                    ReadPackets(decoder.value!!, videoTrack, audioTrack)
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
private fun ReadVideoTrack(decoder: CPointer<nestegg>): RawVideoTrack? {
    memScoped {
        val count = this.alloc<UIntVar>()
        if (nestegg_track_count(decoder, count.ptr) != 0) error("Can not read video track")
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
private fun ReadAudioTrack(decoder: CPointer<nestegg>): RawAudioTrack? {
    memScoped {
        val count = this.alloc<UIntVar>()
        if (nestegg_track_count(decoder, count.ptr) != 0) error("Can not read audio track")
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
private fun ReadVideoTrack(decoder: CPointer<nestegg>, track: UInt): RawVideoTrack {
    memScoped {
        val info = this.alloc<nestegg_video_params>()
        if (nestegg_track_video_params(decoder, track, info.ptr) != 0) error("Can not read video track")
        val width = info.width.toInt()
        val height = info.height.toInt()
        val hasAlpha = info.alpha_mode == 1u
        val matrix = info.matrix_coefficients
        val range = info.range
        val codec = ReadCodec(decoder, track)
        return RawVideoTrack(track, width, height, hasAlpha, matrix, range, codec)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadAudioTrack(decoder: CPointer<nestegg>, track: UInt): RawAudioTrack {
    memScoped {
        val info = this.alloc<nestegg_audio_params>()
        if (nestegg_track_audio_params(decoder, track, info.ptr) != 0) error("Can not read audio track")
        val channelCount = info.channels
        val fps = info.rate
        val codecDelay = info.codec_delay
        val seekPreroll = info.seek_preroll
        val codec = ReadCodec(decoder, track)
        return RawAudioTrack(track, channelCount, fps, codecDelay, seekPreroll, codec)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadCodec(decoder: CPointer<nestegg>, track: UInt): RawCodec {
    memScoped {
        val data = run {
            val result = mutableListOf<UByteArray>()
            val count = this.alloc<UIntVar>()
            if (nestegg_track_codec_data_count(decoder, track, count.ptr) != 0) error("Can not read codec")
            val data = this.alloc<CPointerVar<UByteVar>>()
            val dataSize = this.alloc<ULongVar>()
            for (i in 0u until count.value) {
                if (nestegg_track_codec_data(decoder, track, i, data.ptr, dataSize.ptr) != 0) error("Can not read codec")
                result += data.value!!.ReadUBytes(dataSize.value.toInt())
            }
            result
        }
        return RawCodec(data)
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadPackets(decoder: CPointer<nestegg>, videoTrack: RawVideoTrack?, audioTrack: RawAudioTrack?) {
    while (true) {
        memScoped {
            val packet = this.alloc<CPointerVar<nestegg_packet>>()
            val status = nestegg_read_packet(decoder, packet.ptr)
            if (status > 0) {
                try {
                    val track = this.alloc<UIntVar>()
                    if (nestegg_packet_track(packet.value, track.ptr) != 0) error("Can not read packets")
                    if (track.value == videoTrack?.ID) {
                        val timestamp = this.alloc<ULongVar>()
                        if (nestegg_packet_tstamp(packet.value, timestamp.ptr) != 0) error("Can not read packets")
                        val discardPadding = this.alloc<LongVar>()
                        if (nestegg_packet_discard_padding(packet.value, discardPadding.ptr) != 0) discardPadding.value = 0
                        val data = run {
                            val result = mutableListOf<UByteArray>()
                            val count = this.alloc<UIntVar>()
                            if (nestegg_packet_count(packet.value, count.ptr) != 0) error("Can not read packets")
                            val data = this.alloc<CPointerVar<UByteVar>>()
                            val dataSize = this.alloc<ULongVar>()
                            for (i in 0u until count.value) {
                                if (nestegg_packet_data(packet.value, i, data.ptr, dataSize.ptr) != 0) error("Can not read packets")
                                result += data.value!!.ReadUBytes(dataSize.value.toInt())
                            }
                            result
                        }
                        val additionalData = run {
                            val data = this.alloc<CPointerVar<UByteVar>>()
                            val dataSize = this.alloc<ULongVar>()
                            if (nestegg_packet_additional_data(packet.value, 1u, data.ptr, dataSize.ptr) == 0) {
                                data.value!!.ReadUBytes(dataSize.value.toInt())
                            } else {
                                null
                            }
                        }
                        videoTrack.Packets += RawPacket(timestamp.value, discardPadding.value, data, additionalData)
                    }
                    if (track.value == audioTrack?.ID) {
                        val timestamp = this.alloc<ULongVar>()
                        if (nestegg_packet_tstamp(packet.value, timestamp.ptr) != 0) error("Can not read packets")
                        val discardPadding = this.alloc<LongVar>()
                        if (nestegg_packet_discard_padding(packet.value, discardPadding.ptr) != 0) discardPadding.value = 0
                        val data = run {
                            val result = mutableListOf<UByteArray>()
                            val count = this.alloc<UIntVar>()
                            if (nestegg_packet_count(packet.value, count.ptr) != 0) error("Can not read packets")
                            val data = this.alloc<CPointerVar<UByteVar>>()
                            val dataSize = this.alloc<ULongVar>()
                            for (i in 0u until count.value) {
                                if (nestegg_packet_data(packet.value, i, data.ptr, dataSize.ptr) != 0) error("Can not read packets")
                                result += data.value!!.ReadUBytes(dataSize.value.toInt())
                            }
                            result
                        }
                        val additionalData = run {
                            val data = this.alloc<CPointerVar<UByteVar>>()
                            val dataSize = this.alloc<ULongVar>()
                            if (nestegg_packet_additional_data(packet.value, 1u, data.ptr, dataSize.ptr) == 0) {
                                data.value!!.ReadUBytes(dataSize.value.toInt())
                            } else {
                                null
                            }
                        }
                        audioTrack.Packets += RawPacket(timestamp.value, discardPadding.value, data, additionalData)
                    }
                } finally {
                    nestegg_free_packet(packet.value)
                }
            }
            if (status == 0) {
                break
            }
            if (status < 0) {
                error("Can not read packets")
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadCallback(buffer: COpaquePointer?, length: ULong, reader: COpaquePointer?): Long {
    val reader = reader!!.asStableRef<DataReader>().get()
    val count = minOf(length.toLong(), (reader.Size - reader.Pos))
    if (count > 0) {
        MemCopyTo(reader.Ptr.plus(reader.Pos)!!.reinterpret(), buffer!!.reinterpret(), count.toInt())
        reader.Pos += count
    }
    return count
}

@OptIn(ExperimentalForeignApi::class)
private fun SeekCallback(offset: Long, whence: Int, reader: COpaquePointer?): Int {
    val reader = reader!!.asStableRef<DataReader>().get()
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
private fun TellCallback(reader: COpaquePointer?): Long {
    val reader = reader!!.asStableRef<DataReader>().get()
    return reader.Pos
}

@OptIn(ExperimentalForeignApi::class)
private class DataReader(
    public val Ptr: CPointer<UByteVar>,
    public val Size: Long
) {
    public var Pos: Long = 0L
}

internal class RawVideoTrack(
    public val ID: UInt,
    public val Width: Int,
    public val Height: Int,
    public val HasAlpha: Boolean,
    public val Matrix: UInt,
    public val Range: UInt,
    public val Codec: RawCodec
) {
    public val Packets: MutableList<RawPacket> = mutableListOf()
}

internal class RawAudioTrack(
    public val ID: UInt,
    public val ChannelCount: UInt,
    public val Fps: Double,
    public val CodecDelay: ULong,
    public val SeekPreroll: ULong,
    public val Codec: RawCodec
) {
    public val Packets: MutableList<RawPacket> = mutableListOf()
}

internal class RawCodec(
    public val Data: List<UByteArray>
)

internal class RawPacket(
    public val TimestampNS: ULong,
    public val DiscardPaddingNS: Long,
    public val Data: List<UByteArray>,
    public val AdditionalData: UByteArray?
)

@OptIn(ExperimentalForeignApi::class)
private fun CPointer<UByteVar>.ReadUBytes(count: Int): UByteArray {
    return this.readBytes(count).asUByteArray()
}

@OptIn(ExperimentalForeignApi::class)
private fun MemCopyTo(
    source: CPointer<UByteVar>,
    destination: CPointer<UByteVar>,
    size: Int,
) {
    for (i in 0 until size) {
        destination[i] = source[i]
    }
}
