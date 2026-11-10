package com.jimenezgarciaca.recipes4android.api.tandoor.route

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorFood
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorPagedResponse

class TandoorFoodRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun list(
        query: String? = null,
        page: Int = 1,
        pageSize: Int? = null,
        updatedAt: String? = null,
    ): TandoorPagedResponse<TandoorFood> {
        val response = listPage<TandoorFood>(
            path = "food/",
            page = page,
            pageSize = pageSize,
            query = query,
            extraParams = listOf("updated_at" to updatedAt),
        )
        return response
    }
}
