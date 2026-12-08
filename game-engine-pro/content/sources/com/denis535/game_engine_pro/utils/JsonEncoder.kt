package com.denis535.game_engine_pro.utils

import kotlinx.serialization.json.*

public object JsonEncoder {

    public fun Encode(json: JsonElement): UByteArray {
        return json.toString().encodeToByteArray().asUByteArray()
    }

}
