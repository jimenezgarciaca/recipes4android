package com.jimenezgarciaca.recipes4android.api.tandoor.route

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.getArray
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorUserPreference
import com.jimenezgarciaca.recipes4android.json

class TandoorUserPreferenceRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun fetch(userId: Long? = null): TandoorUserPreference {
        val response = json.decodeFromString<TandoorUserPreference>(
            client.getArray("/user-preference/${if(userId != null) "$userId/" else ""}")[0]
                .toString()
        )

        return response
    }

}