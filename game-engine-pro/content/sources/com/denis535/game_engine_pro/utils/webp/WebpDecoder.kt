package com.denis535.game_engine_pro.utils.webp

import com.denis535.game_engine_pro.content.video.image.AnimatedImage
import com.denis535.game_engine_pro.content.video.image.Frame
import com.denis535.game_engine_pro.content.video.image.Image
import kotlinx.cinterop.*
import libs.webp.*

public object WebpDecoder {

    @OptIn(ExperimentalForeignApi::class)
    public fun DecodeImage(data: UByteArray, useAlpha: Boolean = false): Image {
        data.usePinned { data ->
            val dataSize = data.get().size.toULong()
            val data = data.addressOf(0)
            memScoped {
                val info = this.alloc<WebPBitstreamFeatures>()
                if (WebPGetFeatures(data, dataSize, info.ptr) != VP8_STATUS_OK) error("Can not decode image")
                val width = info.width
                val height = info.height
                val hasAlpha = info.has_alpha != 0
                run {
                    val pixels = if (useAlpha && hasAlpha) {
                        WebPDecodeRGBA(data, dataSize, null, null) ?: error("Can not decode image")
                    } else {
                        WebPDecodeRGB(data, dataSize, null, null) ?: error("Can not decode image")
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
    public fun DecodeAnimatedImage(data: UByteArray, useAlpha: Boolean = false): AnimatedImage {
        data.usePinned { data ->
            val dataSize = data.get().size.toULong()
            val data = data.addressOf(0)
            memScoped {
                val decoder = run {
                    val webpData = run {
                        val result = this.alloc<WebPData>()
                        result.bytes = data
                        result.size = dataSize
                        result
                    }
                    val options = run {
                        val result = this.alloc<WebPAnimDecoderOptions>()
                        if (WebPAnimDecoderOptionsInit(result.ptr) == 0) error("Can not decode image")
                        result.color_mode = MODE_RGBA
                        result
                    }
                    WebPAnimDecoderNew(webpData.ptr, options.ptr) ?: error("Can not decode image")
                }
                try {
                    val info = this.alloc<WebPBitstreamFeatures>()
                    if (WebPGetFeatures(data, dataSize, info.ptr) != VP8_STATUS_OK) error("Can not decode image")
                    val width = info.width
                    val height = info.height
                    val hasAlpha = info.has_alpha != 0
                    run {
                        val frames = mutableListOf<Frame>()
                        var beginTimestampMS = 0
                        val endTimestampMS = this.alloc<IntVar>()
                        val pixels = this.alloc<CPointerVar<UByteVar>>()
                        while (WebPAnimDecoderHasMoreFrames(decoder) != 0) {
                            if (WebPAnimDecoderGetNext(decoder, pixels.ptr, endTimestampMS.ptr) == 0) error("Can not decode image")
                            val pixels = pixels.value!!.readBytes(width * height * 4).asUByteArray().let {
                                if (useAlpha && hasAlpha) it else RgbaToRgb(it)
                            }
                            frames += Frame(beginTimestampMS, endTimestampMS.value, pixels)
                            beginTimestampMS = endTimestampMS.value
                        }
                        if (useAlpha && hasAlpha) {
                            return AnimatedImage(width, height, true, frames)
                        } else {
                            return AnimatedImage(width, height, false, frames)
                        }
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
