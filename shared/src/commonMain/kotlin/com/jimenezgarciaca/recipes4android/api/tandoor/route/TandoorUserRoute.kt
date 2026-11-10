package com.jimenezgarciaca.recipes4android.api.tandoor.route

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.getArray
import com.jimenezgarciaca.recipes4android.json
import kotlinx.serialization.Serializable

@Serializable
data class TandoorUser(
    val id: Int,
    val username: String = "",
    val first_name: String? = "",
    val last_name: String? = "",
    val display_name: String = ""
)

class TandoorUserRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun getUsers(): List<TandoorUser> {
        return json.decodeFromString<List<TandoorUser>>(
            client.getArray("/user/").toString()
        )
    }

    suspend fun get(): TandoorUser? {
        val userPreference = client.userPreference.fetch()
        val user = getUsers().find { it.id == userPreference.user.id }
        return user
    }

}