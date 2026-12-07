package com.denis535.game_engine_pro.io

import cnames.structs.*
import com.denis535.game_engine_pro.audio.*
import kotlin.experimental.*
import kotlin.math.*
import kotlinx.cinterop.*
import opus.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
internal fun DecodeAudioClip(track: AudioTrack, useStereo: Boolean): AudioClip {
    val codec = run {
        val result = ReadCodec(track.Codec)
        require(result.Version and 0xF0 == 0) { "Can not decode audio clip" }
        require(result.ChannelCount == 1 || result.ChannelCount == 2) { "Can not decode audio clip" }
        require(result.ChannelMappingFamily == 0) { "Can not decode audio clip" }
        result
    }
    val decoder = run {
        memScoped {
            if (useStereo && codec.ChannelCount >= 2) {
                val error = this.alloc<IntVar>()
                opus_decoder_create(48000, 2, error.ptr) ?: error("Can not decode audio clip")
            } else {
                val error = this.alloc<IntVar>()
                opus_decoder_create(48000, 1, error.ptr) ?: error("Can not decode audio clip")
            }
        }
    }
    try {
        if (useStereo && codec.ChannelCount >= 2) {
            val frames = ReadFramesStereo(decoder, track.Packets, codec.PreSkip)
            if (codec.OutputGain != 0) {
                val gain = 10.0.pow(codec.OutputGain / 256.0 / 20.0).toFloat()
                for (i in frames.indices) {
                    frames[i] = (frames[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            return AudioClip(true, 48000, frames)
        } else {
            val frames = ReadFramesMono(decoder, track.Packets, codec.PreSkip)
            if (codec.OutputGain != 0) {
                val gain = 10.0.pow(codec.OutputGain / 256.0 / 20.0).toFloat()
                for (i in frames.indices) {
                    frames[i] = (frames[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            return AudioClip(false, 48000, frames)
        }
    } finally {
        opus_decoder_destroy(decoder)
    }
}

private fun ReadCodec(codec: RawCodec): Codec {
    fun ReadUInt(b0: UByte): UInt {
        return b0.toUInt()
    }

    fun ReadUInt(b0: UByte, b1: UByte): UInt {
        return b0.toUInt() or (b1.toUInt() shl 8)
    }

    fun ReadUInt(b0: UByte, b1: UByte, b2: UByte, b3: UByte): UInt {
        return b0.toUInt() or
                (b1.toUInt() shl 8) or
                (b2.toUInt() shl 16) or
                (b3.toUInt() shl 24)
    }

    fun ReadInt(b0: UByte): Int {
        return ReadUInt(b0).toByte().toInt()
    }

    fun ReadInt(b0: UByte, b1: UByte): Int {
        return ReadUInt(b0, b1).toShort().toInt()
    }

    fun ReadInt(b0: UByte, b1: UByte, b2: UByte, b3: UByte): Int {
        return ReadUInt(b0, b1, b2, b3).toInt()
    }

    val data = codec.Data.firstOrNull()
    require(data != null) { "Can not read codec" }
    require(data.size >= 19) { "Can not read codec" }
    require(data.asByteArray().decodeToString(0, 8) == "OpusHead") { "Can not read codec" }
    val version = ReadUInt(data[8])
    val channelCount = ReadUInt(data[9])
    val preSkip = ReadUInt(data[10], data[11])
    val inputSampleRate = ReadUInt(data[12], data[13], data[14], data[15])
    val outputGain = ReadInt(data[16], data[17])
    val channelMappingFamily = ReadUInt(data[18])
    return Codec(
        Version = version.toInt(),
        ChannelCount = channelCount.toInt(),
        PreSkip = preSkip.toInt(),
        InputSampleRate = inputSampleRate.toInt(),
        OutputGain = outputGain,
        ChannelMappingFamily = channelMappingFamily.toInt()
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadFramesMono(decoder: CPointer<OpusDecoder>, packets: List<RawPacket>, preSkip: Int): ShortArray {
    memScoped {
        val buffer = this.allocArray<ShortVar>(5760)
        val chunks = mutableListOf<ShortArray>()
        for (packet in packets) {
            for (data in packet.Data) {
                if (!data.isEmpty()) {
                    data.usePinned { data ->
                        val count = opus_decode(decoder, data.addressOf(0), data.get().size, buffer, 5760, 0)
                        if (count < 0) error("Can not read frames")
                        if (count > 0) {
                            val chunk = ShortArray(count)
                            chunk.usePinned { chunk ->
                                memcpy(chunk.addressOf(0), buffer, (count * 2).toULong())
                            }
                            chunks += chunk
                        }
                    }
                }
            }
        }
        return run {
            val result = ShortArray(chunks.sumOf { it.size } - preSkip)
            var preSkip = preSkip
            var index = 0
            for (chunk in chunks) {
                if (preSkip >= chunk.size) {
                    preSkip -= chunk.size
                } else if (preSkip > 0) {
                    chunk.copyInto(result, index, preSkip, chunk.size)
                    index += chunk.size - preSkip
                    preSkip = 0
                } else {
                    chunk.copyInto(result, index, 0, chunk.size)
                    index += chunk.size
                }
            }
            result
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadFramesStereo(decoder: CPointer<OpusDecoder>, packets: List<RawPacket>, preSkip: Int): ShortArray {
    memScoped {
        val buffer = this.allocArray<ShortVar>(5760 * 2)
        val chunks = mutableListOf<ShortArray>()
        for (packet in packets) {
            for (data in packet.Data) {
                if (!data.isEmpty()) {
                    data.usePinned { data ->
                        val count = opus_decode(decoder, data.addressOf(0), data.get().size, buffer, 5760, 0)
                        if (count < 0) error("Can not read frames")
                        if (count > 0) {
                            val chunk = ShortArray(count * 2)
                            chunk.usePinned { chunk ->
                                memcpy(chunk.addressOf(0), buffer, (count * 4).toULong())
                            }
                            chunks += chunk
                        }
                    }
                }
            }
        }
        return run {
            val result = ShortArray(chunks.sumOf { it.size } - preSkip * 2)
            var preSkip = preSkip * 2
            var index = 0
            for (chunk in chunks) {
                if (preSkip >= chunk.size) {
                    preSkip -= chunk.size
                } else if (preSkip > 0) {
                    chunk.copyInto(result, index, preSkip, chunk.size)
                    index += chunk.size - preSkip
                    preSkip = 0
                } else {
                    chunk.copyInto(result, index, 0, chunk.size)
                    index += chunk.size
                }
            }
            result
        }
    }
}

private data class Codec(
    public val Version: Int,
    public val ChannelCount: Int,
    public val PreSkip: Int,
    public val InputSampleRate: Int,
    public val OutputGain: Int,
    public val ChannelMappingFamily: Int
)
