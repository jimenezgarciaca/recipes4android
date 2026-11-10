package com.jimenezgarciaca.recipes4android.api.tandoor.route

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.getObject
import com.jimenezgarciaca.recipes4android.json
import com.jimenezgarciaca.recipes4android.saveBreadcrumb
import kotlinx.serialization.Serializable

@Serializable
data class TandoorServerSettings(
    val version: String
)

class TandoorServerSettingsRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun current(): TandoorServerSettings {
        val response = json.decodeFromString<TandoorServerSettings>(
            client.getObject("/server-settings/current/").toString()
        )

        saveBreadcrumb("serverVersion", response.version)

        client.container.serverSettings = response
        return response
    }

}