package com.denis535.game_engine_pro.io

import com.denis535.game_engine_pro.audio.*
import com.denis535.game_engine_pro.video.*

public object WebmDecoder {

    // webm (av1 + opus)
    public fun DecodeVideoAndAudioClip(data: UByteArray, useAlpha: Boolean = false, useStereo: Boolean = false): Pair<VideoClip?, AudioClip?>? {
        val result = FindVideoAndAudioTrack(data) ?: return null
        val videoTrack = result.first
        val audioTrack = result.second
        val videoClip = videoTrack?.let { track ->
            DecodeVideoClip(track, useAlpha)
        }
        val audioClip = audioTrack?.let { track ->
            DecodeAudioClip(track, useStereo)
        }
        return Pair(videoClip, audioClip)
    }

}
