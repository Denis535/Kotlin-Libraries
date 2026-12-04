package com.denis535.game_engine_pro.io

import com.denis535.game_engine_pro.video.*
import kotlinx.cinterop.*
import webp.*

public object WebpDecoder {

    @OptIn(ExperimentalForeignApi::class)
    public fun DecodeImage(data: UByteArray, useAlpha: Boolean = false): Image? {
        data.usePinned { data ->
            val dataPtr = data.addressOf(0)
            val dataSize = data.get().size.toULong()
            memScoped {
                val info = this.alloc<WebPBitstreamFeatures>()
                if (WebPGetFeatures(dataPtr, dataSize, info.ptr) != VP8_STATUS_OK) return null
                val width = info.width
                val height = info.height
                val hasAlpha = info.has_alpha != 0
                run {
                    val pixels = if (useAlpha && hasAlpha) {
                        WebPDecodeRGBA(dataPtr, dataSize, null, null) ?: return null
                    } else {
                        WebPDecodeRGB(dataPtr, dataSize, null, null) ?: return null
                    }
                    try {
                        if (useAlpha && hasAlpha) {
                            val pixels = pixels.readBytes(width * height * 4).asUByteArray()
                            return Image(width, height, true, pixels)
                        } else {
                            val pixels = pixels.readBytes(width * height * 3).asUByteArray()
                            return Image(width, height, false, pixels)
                        }
                    } finally {
                        WebPFree(pixels)
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun DecodeAnimatedImage(data: UByteArray, useAlpha: Boolean = false): AnimatedImage? {
        data.usePinned { data ->
            val dataPtr = data.addressOf(0)
            val dataSize = data.get().size.toULong()
            memScoped {
                val decoder = run {
                    val webpData = run {
                        val result = this.alloc<WebPData>()
                        result.bytes = dataPtr
                        result.size = dataSize
                        result
                    }
                    val options = run {
                        val result = this.alloc<WebPAnimDecoderOptions>()
                        if (WebPAnimDecoderOptionsInit(result.ptr) == 0) return null
                        result.color_mode = MODE_RGBA
                        result
                    }
                    WebPAnimDecoderNew(webpData.ptr, options.ptr) ?: return null
                }
                try {
                    val info = this.alloc<WebPBitstreamFeatures>()
                    if (WebPGetFeatures(dataPtr, dataSize, info.ptr) != VP8_STATUS_OK) return null
                    val width = info.width
                    val height = info.height
                    val hasAlpha = info.has_alpha != 0
                    run {
                        val frames = mutableListOf<AnimatedImage.Frame>()
                        var beginTimestampMS = 0
                        val endTimestampMS = this.alloc<IntVar>()
                        val pixels = this.alloc<CPointerVar<UByteVar>>()
                        while (WebPAnimDecoderHasMoreFrames(decoder) != 0) {
                            if (WebPAnimDecoderGetNext(decoder, pixels.ptr, endTimestampMS.ptr) == 0) return null
                            val pixels = pixels.value!!.readBytes(width * height * 4).asUByteArray().let {
                                if (useAlpha && hasAlpha) it else RgbaToRgb(it)
                            }
                            frames += AnimatedImage.Frame(beginTimestampMS, endTimestampMS.value, pixels)
                            beginTimestampMS = endTimestampMS.value
                        }
                        return AnimatedImage(width, height, useAlpha && hasAlpha, frames)
                    }
                } finally {
                    WebPAnimDecoderDelete(decoder)
                }
            }
        }
    }

}

private fun RgbaToRgb(rgba: UByteArray): UByteArray {
    val rgb = UByteArray(rgba.size / 4 * 3)
    for (i in 0 until rgba.size / 4) {
        rgb[i * 3] = rgba[i * 4]
        rgb[i * 3 + 1] = rgba[i * 4 + 1]
        rgb[i * 3 + 2] = rgba[i * 4 + 2]
    }
    return rgb
}
