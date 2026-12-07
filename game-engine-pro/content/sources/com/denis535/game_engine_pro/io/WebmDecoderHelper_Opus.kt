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
        val data = track.CodecData.firstOrNull()
        require(data != null) { "Can not decode audio clip" }
        val result = ReadCodec(data)
        require(result.Version == 1) { "Can not decode audio clip" }
        require(result.FramesPerSecond == 48000) { "Can not decode audio clip" }
        require(result.MappingFamily == 0) { "Can not decode audio clip" }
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
            if (codec.OutputGainQ8 != 0) {
                val gain = 10.0.pow(codec.OutputGainQ8 / 256.0 / 20.0).toFloat()
                for (i in frames.indices) {
                    frames[i] = (frames[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            return AudioClip(true, 48000, frames)
        } else {
            val frames = ReadFramesMono(decoder, track.Packets, codec.PreSkip)
            if (codec.OutputGainQ8 != 0) {
                val gain = 10.0.pow(codec.OutputGainQ8 / 256.0 / 20.0).toFloat()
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

@OptIn(ExperimentalNativeApi::class)
private fun ReadCodec(data: UByteArray): Codec {
    require(data.size >= 19) { "Can not decode audio clip" }
    require(data.asByteArray().decodeToString(0, 8) == "OpusHead") { "Can not decode audio clip" }
    val version = data[8].toInt()
    val channelCount = data[9].toInt() and 0xFF
    val preSkip = data.asByteArray().getShortAt(10).toInt() and 0xFFFF
    val framesPerSecond = data.asByteArray().getIntAt(12)
    val outputGainQ8 = data.asByteArray().getShortAt(16).toInt() // знаковый Short -> Int
    val mappingFamily = data[18].toInt() and 0xFF
    return Codec(
        Version = version,
        ChannelCount = channelCount,
        PreSkip = preSkip,
        FramesPerSecond = framesPerSecond,
        OutputGainQ8 = outputGainQ8,
        MappingFamily = mappingFamily
    )
}

@OptIn(ExperimentalForeignApi::class)
private fun ReadFramesMono(decoder: CPointer<OpusDecoder>, packets: List<Packet>, preSkip: Int): ShortArray {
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
private fun ReadFramesStereo(decoder: CPointer<OpusDecoder>, packets: List<Packet>, preSkip: Int): ShortArray {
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
    public val FramesPerSecond: Int,
    public val OutputGainQ8: Int,
    public val MappingFamily: Int
)
