package com.denis535.game_engine_pro.io

import cnames.structs.*
import com.denis535.game_engine_pro.audio.*
import kotlin.math.*
import kotlinx.cinterop.*
import opus.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
internal fun DecodeAudioClip(track: RawAudioTrack, useStereo: Boolean): AudioClip {
    val codec = track.CodecData.firstOrNull() ?: error("Can not decode audio clip")
    val magic = "OpusHead"
    for (i in magic.indices) {
        if (codec[i] != magic[i].code.toByte()) error("Can not decode audio clip")
    }
    val version = codec[8].toInt().also {
        if (it != 1) error("Can not decode audio clip")
    }
    val channelCount = codec[9].toInt() and 0xFF
    val preSkip = (codec[10].toInt() and 0xFF) or ((codec[11].toInt() and 0xFF) shl 8)
    val framesPerSecond = (codec[12].toInt() and 0xFF) or
            ((codec[13].toInt() and 0xFF) shl 8) or
            ((codec[14].toInt() and 0xFF) shl 16) or
            ((codec[15].toInt() and 0xFF) shl 24)
    val outputGainQ8 = (codec[16].toInt() and 0xFF) or
            (codec[17].toInt() shl 8)
    val mappingFamily = (codec[18].toInt() and 0xFF).also {
        if (it != 0) error("Can not decode audio clip")
    }
    val decoder = run {
        memScoped {
            if (useStereo && channelCount >= 2) {
                val error = this.alloc<IntVar>()
                opus_decoder_create(48000, 2, error.ptr) ?: error("Can not decode audio clip")
            } else {
                val error = this.alloc<IntVar>()
                opus_decoder_create(48000, 1, error.ptr) ?: error("Can not decode audio clip")
            }
        }
    }
    try {
        if (useStereo && channelCount >= 2) {
            val frames = ReadFramesStereo(decoder, track.Packets, preSkip)
            if (outputGainQ8 != 0) {
                val gain = 10.0.pow(outputGainQ8 / 256.0 / 20.0).toFloat()
                for (i in frames.indices) {
                    frames[i] = (frames[i] * gain).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            return AudioClip(true, 48000, frames)
        } else {
            val frames = ReadFramesMono(decoder, track.Packets, preSkip)
            if (outputGainQ8 != 0) {
                val gain = 10.0.pow(outputGainQ8 / 256.0 / 20.0).toFloat()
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
