package com.jimenezgarciaca.recipes4android.api.tandoor.route

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.getObject
import kotlinx.serialization.json.JsonObject

class TandoorStepRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun getRaw(
        id: Int
    ): JsonObject {
        return client.getObject("/step/${id}/")
    }

}