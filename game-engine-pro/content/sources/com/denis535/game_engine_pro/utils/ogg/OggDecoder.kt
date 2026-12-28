package com.denis535.game_engine_pro.utils.ogg

import cnames.structs.*
import com.denis535.game_engine_pro.content.audio.clip.AudioClip
import com.denis535.game_engine_pro.content.audio.clip.AudioTrack
import kotlinx.cinterop.*
import libs.opusfile.*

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
                            val audioTrack = this@OggDecoder.ReadAudioTrack_Stereo(decoder, frameCount.toInt())
                            return AudioClip(audioTrack)
                        } else {
                            val audioTrack = this@OggDecoder.ReadAudioTrack_Mono(decoder, frameCount.toInt())
                            return AudioClip(audioTrack)
                        }
                    }
                } finally {
                    op_free(decoder)
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ReadAudioTrack_Mono(decoder: CPointer<OggOpusFile>, frameCount: Int): AudioTrack {
        memScoped {
            val buffer = this.allocArray<ShortVar>(5760 * 2)
            val frames = ShortArray(frameCount)
            var index = 0
            while (true) {
                val count = op_read_stereo(decoder, buffer, 2 * 5760)
                if (count < 0) error("Can not read audio track")
                if (count == 0) break
                for (i in 0 until count) {
                    frames[index++] = ((buffer[i * 2] + buffer[i * 2 + 1]) / 2).toShort()
                }
            }
            return AudioTrack(false, 48000, frames)
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    private fun ReadAudioTrack_Stereo(decoder: CPointer<OggOpusFile>, frameCount: Int): AudioTrack {
        memScoped {
            val buffer = this.allocArray<ShortVar>(5760 * 2)
            val frames = ShortArray(frameCount * 2)
            var index = 0
            while (true) {
                val count = op_read_stereo(decoder, buffer, 2 * 5760)
                if (count < 0) error("Can not read audio track")
                if (count == 0) break
                for (i in 0 until count) {
                    frames[index++] = buffer[i * 2]
                    frames[index++] = buffer[i * 2 + 1]
                }
            }
            return AudioTrack(true, 48000, frames)
        }
    }

}
