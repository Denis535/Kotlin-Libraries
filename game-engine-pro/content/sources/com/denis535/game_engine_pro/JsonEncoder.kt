package com.denis535.game_engine_pro

import kotlinx.serialization.json.JsonElement

public object JsonEncoder {

    public fun Encode(json: JsonElement): UByteArray {
        return json.toString().encodeToByteArray().asUByteArray()
    }

}
