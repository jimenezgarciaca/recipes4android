package com.jimenezgarciaca.recipes4android

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestState
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestsError
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorRecipeBook
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.internal_favorites_recipe_book_description
import com.jimenezgarciaca.recipes4android.resources.internal_favorites_recipe_book_name
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

const val APP_FAVORITE_RECIPE_BOOK_DESCRIPTION_TAG = "#KTSHNFAV"

class FavoritesViewModel : ViewModel() {

    var client: TandoorClient? = null

    fun init(client: TandoorClient) {
        this.client = client
        viewModelScope.launch {
            TandoorRequestState()
                .wrapRequest { getFavoritesRecipeBook() }
        }
    }

    private suspend fun createNewFavoritesRecipeBook(): TandoorRecipeBook {
        return client!!.recipeBook.create(
            name = getString(Res.string.internal_favorites_recipe_book_name),
            description = getString(Res.string.internal_favorites_recipe_book_description) + " — " + APP_FAVORITE_RECIPE_BOOK_DESCRIPTION_TAG
        )
    }

    private var _favoritesBookId: Int? = null
    private suspend fun getFavoritesRecipeBook(): TandoorRecipeBook? {
        try {
            this.client?.container?.recipeBook?.get(_favoritesBookId)?.let {
                return it
            }

            val recipeBooks = client?.recipeBook?.listAll()?.results ?: throw Error("COULD_NOT_FETCH_BOOKS")

            var favoritesBook = recipeBooks.firstOrNull {
                it.description.endsWith(APP_FAVORITE_RECIPE_BOOK_DESCRIPTION_TAG)
            }
            if(favoritesBook == null) favoritesBook = createNewFavoritesRecipeBook()

            TandoorRequestState().wrapRequest { favoritesBook.listAllEntries() }
            _favoritesBookId = favoritesBook.id

            return favoritesBook
        } catch(e: TandoorRequestsError) {
            return null
        }
    }

    @Composable
    fun isFavorite(recipe: TandoorRecipeOverview) = isFavorite(recipeId = recipe.id)

    @Composable
    fun isFavorite(recipeId: Int): Boolean {
        return this.client?.container?.recipeBook?.get(_favoritesBookId)
            ?.entryByRecipeId?.containsKey(recipeId) ?: false
    }

    fun isFavorite(recipeId: Int, isComposable: Boolean = false): Boolean {
        return this.client?.container?.recipeBook?.get(_favoritesBookId)
            ?.entryByRecipeId?.containsKey(recipeId) ?: false
    }

    suspend fun addToFavorites(recipe: TandoorRecipeOverview) = addToFavorites(recipeId = recipe.id)
    suspend fun addToFavorites(recipeId: Int) {
        val favoritesBook = getFavoritesRecipeBook()
        favoritesBook?.createEntry(recipeId)
    }

    suspend fun removeFromFavorites(recipe: TandoorRecipeOverview) =
        removeFromFavorites(recipeId = recipe.id)

    suspend fun removeFromFavorites(recipeId: Int) {
        val favoritesBook = getFavoritesRecipeBook()
        favoritesBook?.entryByRecipeId?.get(recipeId)?.delete()
    }

    suspend fun toggleFavorite(recipe: TandoorRecipeOverview) = toggleFavorite(recipeId = recipe.id)
    suspend fun toggleFavorite(recipeId: Int) {
        if(isFavorite(recipeId = recipeId, false)) {
            removeFromFavorites(recipeId = recipeId)
        } else {
            addToFavorites(recipeId = recipeId)
        }
    }

    /**
     * Devuelve el libro de favoritas con sus entradas recargadas desde el servidor,
     * para reflejar cambios hechos desde otros dispositivos.
     */
    suspend fun refreshFavoritesRecipeBook(): TandoorRecipeBook? {
        val book = getFavoritesRecipeBook() ?: return null
        try {
            book.listAllEntries()
        } catch(_: TandoorRequestsError) {
        }
        return book
    }

    fun getFavoritesRecipeBookIdSync(): Int {
        return _favoritesBookId ?: -1
    }

    suspend fun getFavoritesRecipeBookId(): Int {
        return getFavoritesRecipeBook()?.id ?: -1
    }

}