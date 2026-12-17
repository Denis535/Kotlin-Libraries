package com.denis535.game_engine_pro.utils.json

import kotlinx.serialization.json.*

public object JsonDecoder {

    public fun Decode(data: UByteArray): JsonElement {
        return Json.parseToJsonElement(data.asByteArray().decodeToString())
    }

    public fun Decode(data: ByteArray): JsonElement {
        return Json.parseToJsonElement(data.decodeToString())
    }

}
