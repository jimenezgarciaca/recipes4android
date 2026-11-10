package com.jimenezgarciaca.recipes4android.api.tandoor.route

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.getObject
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeyword
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorPagedResponse
import com.jimenezgarciaca.recipes4android.json
import kotlinx.serialization.Serializable

private const val PATH = "keyword/"

@Serializable
data class TandoorKeywordRouteListResponse(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<TandoorKeyword>
)

class TandoorKeywordRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun list(
        query: String? = null,
        page: Int = 1,
        pageSize: Int?,
        updatedAt: String? = null
    ): TandoorPagedResponse<TandoorKeyword> {
        val response = listPage<TandoorKeyword>(
            path = PATH,
            page = page,
            pageSize = pageSize,
            query = query,
            extraParams = listOf("updated_at" to updatedAt)
        )

        // populate with client and store
        response.results.forEach { cache(it) }
        return response
    }

    suspend fun listAll(
        updatedAt: String? = null,
        onPageReceived: (suspend (List<TandoorKeyword>) -> Boolean)? = null,
        ): TandoorPagedResponse<TandoorKeyword> = listAllPages<TandoorKeyword>(
        path = "food/",
        pageSize = 200,
        extraParams = listOf("updated_at" to updatedAt),
    ) { page ->
        page.forEach { cache(it) }
        onPageReceived?.invoke(page) ?: false
    }


    suspend fun retrieve(
        id: Int
    ): TandoorKeyword {
        val response = json.decodeFromString<TandoorKeyword>(
            client.getObject("/keyword/${id}/").toString()
        )

        // populate with client and store
        cache(response)
        return response
    }

    private fun cache(keyword: TandoorKeyword) {
        client.container.keyword[keyword.id] = keyword
        client.container.keywordByName[keyword.name.lowercase()] = keyword
    }

}