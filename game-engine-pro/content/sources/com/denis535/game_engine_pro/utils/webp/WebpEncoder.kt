package com.denis535.game_engine_pro.utils.webp

import com.denis535.game_engine_pro.content.video.image.*
import kotlinx.cinterop.*
import libs.webp.*

public object WebpEncoder {

    @OptIn(ExperimentalForeignApi::class)
    public fun EncodeImage(image: Image, lossless: Boolean = false, quality: Float = 80f): UByteArray {
        val width = image.Width
        val height = image.Height
        val stride = if (image.HasAlpha) {
            image.Width * 4
        } else {
            image.Width * 3
        }
        val hasAlpha = image.HasAlpha
        val pixels = image.Pixels
        memScoped {
            pixels.usePinned { pixels ->
                val pixels = pixels.addressOf(0)
                val data = this.alloc<CPointerVar<UByteVar>>()
                try {
                    val dataSize = if (lossless) {
                        if (hasAlpha) {
                            WebPEncodeLosslessRGBA(pixels, width, height, stride, data.ptr)
                        } else {
                            WebPEncodeLosslessRGB(pixels, width, height, stride, data.ptr)
                        }
                    } else {
                        if (hasAlpha) {
                            WebPEncodeRGBA(pixels, width, height, stride, quality.coerceIn(0f, 100f), data.ptr)
                        } else {
                            WebPEncodeRGB(pixels, width, height, stride, quality.coerceIn(0f, 100f), data.ptr)
                        }
                    }
                    if (dataSize > 0UL) {
                        return data.value!!.ReadUBytes(dataSize.toInt())
                    }
                    error("Can not encode image")
                } finally {
                    WebPFree(data.value)
                }
            }
        }
    }

    @OptIn(ExperimentalForeignApi::class)
    public fun EncodeAnimatedImage(image: AnimatedImage, lossless: Boolean = false, quality: Float = 80f): UByteArray {
        val width = image.Width
        val height = image.Height
        val stride = if (image.HasAlpha) {
            image.Width * 4
        } else {
            image.Width * 3
        }
        val hasAlpha = image.HasAlpha
        val frames = image.Frames
        memScoped {
            val encoder = run {
                val options = run {
                    val result = this.alloc<WebPAnimEncoderOptions>()
                    if (WebPAnimEncoderOptionsInit(result.ptr) == 0) error("Can not encode image")
                    result.anim_params.loop_count = 0
                    result
                }
                WebPAnimEncoderNew(width, height, options.ptr) ?: error("Can not encode image")
            }
            val output = run {
                val result = this.alloc<WebPData>()
                WebPDataInit(result.ptr)
                result
            }
            try {
                val picture = run {
                    val result = this.alloc<WebPPicture>()
                    if (WebPPictureInit(result.ptr) == 0) error("Can not encode image")
                    result.width = width
                    result.height = height
                    result.use_argb = 1
                    result
                }
                val config = run {
                    val result = this.alloc<WebPConfig>()
                    if (WebPConfigInit(result.ptr) == 0) error("Can not encode image")
                    result.lossless = if (lossless) 1 else 0
                    result.quality = quality.coerceIn(0f, 100f)
                    if (WebPValidateConfig(result.ptr) == 0) error("Can not encode image")
                    result
                }
                for (frame in frames) {
                    frame.Pixels.usePinned { pixels ->
                        val pixels = pixels.addressOf(0)
                        if (hasAlpha) {
                            if (WebPPictureImportRGBA(picture.ptr, pixels, stride) == 0) error("Can not encode image")
                        } else {
                            if (WebPPictureImportRGB(picture.ptr, pixels, stride) == 0) error("Can not encode image")
                        }
                        try {
                            if (WebPAnimEncoderAdd(encoder, picture.ptr, frame.BeginTimestampMS, config.ptr) == 0) error("Can not encode image")
                        } finally {
                            WebPPictureFree(picture.ptr)
                        }
                    }
                }
                if (WebPAnimEncoderAdd(encoder, null, frames.last().EndTimestampMS, null) == 0) error("Can not encode image")
                if (WebPAnimEncoderAssemble(encoder, output.ptr) == 0) error("Can not encode image")
                if (output.size > 0UL) {
                    return output.bytes!!.ReadUBytes(output.size.toInt())
                }
                error("Can not encode image")
            } finally {
                WebPDataClear(output.ptr)
                WebPAnimEncoderDelete(encoder)
            }
        }
    }

}

@OptIn(ExperimentalForeignApi::class)
private fun CPointer<UByteVar>.ReadUBytes(count: Int): UByteArray {
    return this.readBytes(count).asUByteArray()
}
