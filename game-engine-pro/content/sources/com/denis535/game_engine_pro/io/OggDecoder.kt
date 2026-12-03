package com.denis535.game_engine_pro.io

import com.denis535.game_engine_pro.audio.*
import kotlinx.cinterop.*
import opusfile.*

public object OggDecoder {

    // ogg (opus)
    @OptIn(ExperimentalForeignApi::class)
    public fun DecodeAudioClip(data: UByteArray, useStereo: Boolean = false): AudioClip? {
        data.usePinned { data ->
            val dataPtr = data.addressOf(0)
            val dataSize = data.get().size
            memScoped {
                val error = this.alloc<IntVar>()
                val decoder = op_open_memory(dataPtr, dataSize.toULong(), error.ptr) ?: return null
                try {
                    val frameCount = op_pcm_total(decoder, -1)
                    if (frameCount <= 0) return null
                    val channelCount = op_channel_count(decoder, -1) // mono, stereo, etc
                    if (channelCount <= 0) return null
                    val useStereo = useStereo && channelCount >= 2
                    if (useStereo) {
                        val buffer = this.allocArray<ShortVar>(5760 * 2)
                        val frames = UShortArray(frameCount.toInt() * 2)
                        var index = 0
                        while (true) {
                            val count = op_read_stereo(decoder, buffer, 2 * 5760)
                            if (count == 0) break
                            if (count < 0) return null
                            for (i in 0 until count) {
                                frames[index++] = buffer[i * 2].toUShort()
                                frames[index++] = buffer[i * 2 + 1].toUShort()
                            }
                        }
                        return AudioClip(true, 48000, frames)
                    } else {
                        val buffer = this.allocArray<ShortVar>(5760 * 2)
                        val frames = UShortArray(frameCount.toInt())
                        var index = 0
                        while (true) {
                            val count = op_read_stereo(decoder, buffer, 2 * 5760)
                            if (count == 0) break
                            if (count < 0) return null
                            for (i in 0 until count) {
                                frames[index++] = ((buffer[i * 2] + buffer[i * 2 + 1]) / 2).toUShort()
                            }
                        }
                        return AudioClip(false, 48000, frames)
                    }
                } finally {
                    op_free(decoder)
                }
            }
        }
    }

}
