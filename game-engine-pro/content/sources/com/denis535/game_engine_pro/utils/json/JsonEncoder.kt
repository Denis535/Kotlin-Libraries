package com.denis535.game_engine_pro.utils.json

import kotlinx.serialization.json.*

public object JsonEncoder {

    public fun Encode(json: JsonElement): UByteArray {
        return Json.encodeToString(JsonElement.serializer(), json).encodeToByteArray().asUByteArray()
    }

}
