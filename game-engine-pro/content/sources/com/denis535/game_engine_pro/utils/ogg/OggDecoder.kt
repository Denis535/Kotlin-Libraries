package com.denis535.game_engine_pro.utils.ogg

import cnames.structs.*
import com.denis535.game_engine_pro.audio.*
import kotlinx.cinterop.*
import kotlinx.cinterop.get
import opusfile.*

public object OggDecoder {

    // ogg (opus)
    @OptIn(ExperimentalForeignApi::class)
    public fun DecodeAudioClip(data: UByteArray, useStereo: Boolean = false): AudioClip {
        data.usePinned { data ->
            val dataSize = data.get().size
            val data = data.addressOf(0)
            memScoped {
                val decoder = run {
                    val error = this.alloc<IntVar>()
                    op_open_memory(data, dataSize.toULong(), error.ptr) ?: error("Can not decode audio clip")
                }
                try {
                    val frameCount = op_pcm_total(decoder, -1)
                    val channelCount = op_channel_count(decoder, -1) // mono, stereo, etc
                    if (frameCount <= 0) error("Can not decode audio clip")
                    if (channelCount <= 0) error("Can not decode audio clip")
                    run {
                        if (useStereo && channelCount >= 2) {
                            val frames = this@OggDecoder.ReadFramesStereo(decoder, frameCount.toInt())
                            return AudioClip(true, 48000, frames)
                        } else {
                            val frames = this@OggDecoder.ReadFramesMono(decoder, frameCount.toInt())
                            return AudioClip(false, 48000, frames)
                        }
                    }
                } finally {
                    op_free(decoder)
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ReadFramesMono(decoder: CPointer<OggOpusFile>, frameCount: Int): ShortArray {
        memScoped {
            val buffer = this.allocArray<ShortVar>(5760 * 2)
            val frames = ShortArray(frameCount)
            var index = 0
            while (true) {
                val count = op_read_stereo(decoder, buffer, 2 * 5760)
                if (count < 0) error("Can not read frames")
                if (count == 0) break
                for (i in 0 until count) {
                    frames[index++] = ((buffer[i * 2] + buffer[i * 2 + 1]) / 2).toShort()
                }
            }
            return frames
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ReadFramesStereo(decoder: CPointer<OggOpusFile>, frameCount: Int): ShortArray {
        memScoped {
            val buffer = this.allocArray<ShortVar>(5760 * 2)
            val frames = ShortArray(frameCount * 2)
            var index = 0
            while (true) {
                val count = op_read_stereo(decoder, buffer, 2 * 5760)
                if (count < 0) error("Can not read frames")
                if (count == 0) break
                for (i in 0 until count) {
                    frames[index++] = buffer[i * 2]
                    frames[index++] = buffer[i * 2 + 1]
                }
            }
            return frames
        }
    }

}
