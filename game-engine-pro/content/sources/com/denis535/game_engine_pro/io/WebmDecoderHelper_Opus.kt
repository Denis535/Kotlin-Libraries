package com.denis535.game_engine_pro.io

import com.denis535.game_engine_pro.audio.*
import kotlinx.cinterop.*

@OptIn(ExperimentalForeignApi::class)
internal fun DecodeAudioClip(track: RawAudioTrack, useStereo: Boolean): AudioClip {
    memScoped {
        error("Can not decode audio clip")
    }
}
