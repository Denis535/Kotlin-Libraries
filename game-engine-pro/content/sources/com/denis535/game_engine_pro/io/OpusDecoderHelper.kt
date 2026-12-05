package com.denis535.game_engine_pro.io

import cnames.structs.*
import com.denis535.game_engine_pro.audio.*
import kotlinx.cinterop.*
import platform.posix.*

@OptIn(ExperimentalForeignApi::class)
internal fun DecodeAudioClip(track: AudioTrackData, useStereo: Boolean): AudioClip? {
    memScoped {
        return null
    }
}
