package com.denis535.game_engine_pro.utils.webm

import com.denis535.game_engine_pro.content.video.clip.VideoClip

public object WebmDecoder {

    // webm (av1 + opus)
    public fun DecodeVideoClip(data: UByteArray, useAlpha: Boolean = false, useStereo: Boolean = false): VideoClip {
        val (videoTrack, audioTrack) = ReadVideoContainer(data)
        run {
            val videoTrack = if (videoTrack != null) DecodeVideoTrack(videoTrack, useAlpha) else error("Can not decode video clip")
            val audioTrack = if (audioTrack != null) DecodeAudioTrack(audioTrack, useStereo) else null
            return VideoClip(videoTrack, audioTrack)
        }
    }

}
