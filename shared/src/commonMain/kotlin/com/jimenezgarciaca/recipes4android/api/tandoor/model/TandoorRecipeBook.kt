package com.jimenezgarciaca.recipes4android.api.tandoor.model

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.delete
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorPagedResponse
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.postObject
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorRecipeQueryParameters
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorUser
import com.jimenezgarciaca.recipes4android.json
import com.jimenezgarciaca.recipes4android.removeIf
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject

@Serializable
class TandoorRecipeBook(
    val id: Int,
    val name: String,
    val description: String,
    val order: Int = 0,
    val filter: TandoorRecipeFilter? = null,
    val shared: List<TandoorUser> = listOf()
) {

    @Transient
    private var client: TandoorClient? = null

    @Transient
    val entries = mutableStateListOf<TandoorRecipeBookEntry>()

    @Transient
    val filterEntries = mutableStateListOf<TandoorRecipeOverview>()

    val entryByRecipeId: Map<Int, TandoorRecipeBookEntry> by derivedStateOf {
        entries.associateBy { it.recipe }
    }

    suspend fun listAllEntries(): List<TandoorRecipeBookEntry>? {
        if(client == null) return null
        return client!!.recipeBook.listAllEntries(
            bookId = id
        )
    }

    suspend fun listFilterEntries(
        page: Int
    ): TandoorPagedResponse<TandoorRecipeOverview> {
        val recipes = client!!.recipe.list(
            page = page,
            parameters = TandoorRecipeQueryParameters(
                filter = filter!!.id
            )
        )

        filterEntries.clear()
        filterEntries.addAll(recipes.results)

        return recipes
    }

    suspend fun createEntry(recipeId: Int): TandoorRecipeBookEntry {
        val data = buildJsonObject {
            put("book", JsonPrimitive(id))
            put("recipe", JsonPrimitive(recipeId))
            put("order", JsonPrimitive(0))
        }

        val response = json.decodeFromString<TandoorRecipeBookEntry>(
            client!!.postObject("/recipe-book-entry/", data).toString()
        )

        response.populate(this, client)
        return response
    }

    companion object {
        fun parse(client: TandoorClient, data: String): TandoorRecipeBook {
            val obj = json.decodeFromString<TandoorRecipeBook>(data)
            obj.client = client
            return obj
        }
    }

    fun populate(client: TandoorClient) {
        this.client = client
        client.container.recipeBook[id] = this
    }

}

@Serializable
class TandoorRecipeBookEntry(
    val id: Int,
    val book: Int,
    var book_content: TandoorRecipeBook,
    val recipe: Int,
    var recipe_content: TandoorRecipeOverview
) {

    @Transient
    private var client: TandoorClient? = null

    suspend fun delete(): String {
        // remove from entry lists
        client?.container?.recipeBook?.get(book)?.let { book ->
            book.entries.removeIf { it.id == id }
        }

        return client?.delete("/recipe-book-entry/${id}/")?.status?.value?.toString() ?: "unknown"
    }

    fun populate(book: TandoorRecipeBook?, client: TandoorClient?) {
        val entry = this
        this.client = client

        client?.container?.recipeOverview?.get(recipe)?.let { recipe_content = it }
        client?.container?.recipeBookEntry?.put(id, this)

        book?.apply {
            book_content = this
            if(entries.none { it.id == entry.id}) {
                entries.add(entry)
            }
        }

        recipe_content.client = client
    }

}