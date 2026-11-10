package com.jimenezgarciaca.recipes4android.api.tandoor.route

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.getObject
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorPagedResponse
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorUnit
import com.jimenezgarciaca.recipes4android.json

class TandoorUnitRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun retrieve(remoteId: Int): TandoorUnit =
        json.decodeFromString<TandoorUnit>(
            client.getObject("/unit/${remoteId}/").toString()
        )

    suspend fun list(
        query: String? = null,
        page: Int = 1,
        pageSize: Int? = null,
        updatedAt: String? = null,
    ): TandoorPagedResponse<TandoorUnit> {
        val response = listPage<TandoorUnit>(
            path = "unit/",
            page = page,
            pageSize = pageSize,
            query = query,
            extraParams = listOf("updated_at" to updatedAt),
        )
        response.results.forEach { cache(it) }
        return response
    }

    suspend fun listAll(
        updatedAt: String? = null,
        onPageReceived: (suspend (List<TandoorUnit>) -> Boolean)? = null,
    ): TandoorPagedResponse<TandoorUnit> = listAllPages<TandoorUnit>(
        path = "unit/",
        pageSize = 200,
        extraParams = listOf("updated_at" to updatedAt),
    ) { page ->
        page.forEach { cache(it) }
        onPageReceived?.invoke(page) ?: false
    }

    private fun cache(unit: TandoorUnit) {
        client.container.unit[unit.id] = unit
        client.container.unitByName[unit.name.lowercase()] = unit
    }
}
