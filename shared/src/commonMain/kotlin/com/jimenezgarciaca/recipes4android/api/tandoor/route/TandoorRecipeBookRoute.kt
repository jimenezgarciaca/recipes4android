package com.jimenezgarciaca.recipes4android.api.tandoor.route

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorPagedResponse
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorRecipeBook
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorRecipeBookEntry
import com.jimenezgarciaca.recipes4android.api.tandoor.postObject
import com.jimenezgarciaca.recipes4android.json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement

private const val PATH = "recipe-book/"
private const val ENTRY_PATH = "recipe-book-entry/"

class TandoorRecipeBookRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun create(
        name: String = "",
        description: String = "",
        shared: List<TandoorUser> = listOf()
    ): TandoorRecipeBook {
        val data = buildJsonObject {
            put("name", JsonPrimitive(name))
            put("description", JsonPrimitive(description))
            put("order", JsonPrimitive(0))
            put("filter", JsonNull)
            put("shared", json.encodeToJsonElement(shared))
        }

        val recipeBook = TandoorRecipeBook.parse(
            this.client,
            client.postObject("/${PATH}", data).toString()
        )

        recipeBook.populate(client = client)
        return recipeBook
    }

    suspend fun listAll(
        query: String? = null,
        onPageReceived: (suspend (List<TandoorRecipeBook>) -> Boolean)? = null,
    ): TandoorPagedResponse<TandoorRecipeBook> = listAllPages<TandoorRecipeBook>(
        path = PATH,
        pageSize = 50,
        query = query
    ) { page ->
        page.forEach { it.populate(client) }
        onPageReceived?.invoke(page) ?: false
    }

    suspend fun listAllEntries(
        bookId: Int
    ): List<TandoorRecipeBookEntry> {
        val response = listAllPages<TandoorRecipeBookEntry>(
            path = ENTRY_PATH,
            pageSize = 50,
            extraParams = listOf("book" to bookId.toString())
        ) { page ->
            client.container.recipeBook[bookId]?.let { book ->
                page.forEach { it.populate(book, client) }
            }
            false
        }

        val entries = response.results

        client.container.recipeBook[bookId]?.let { book ->
            book.entries.clear()

            entries.forEach {
                book.entries.add(it)
            }
        }

        return entries
    }

}