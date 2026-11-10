package com.jimenezgarciaca.recipes4android

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestsError
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorRecipeBook
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.favorites_book_unavailable
import com.jimenezgarciaca.recipes4android.resources.internal_favorites_recipe_book_description
import com.jimenezgarciaca.recipes4android.resources.internal_favorites_recipe_book_name
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.getString

/** Marca del libro de favoritas en su descripción; se conserva la de kitshn por compatibilidad. */
const val APP_FAVORITE_RECIPE_BOOK_DESCRIPTION_TAG = "#KTSHNFAV"

/**
 * Favoritas guardadas en un libro de recetas del servidor (se crea la primera vez).
 */
class FavoritesViewModel : ViewModel() {

    var client: TandoorClient? = null

    // estado observable: al conocerse el libro, las pantallas que preguntan por
    // favoritas se recomponen
    private var favoritesBookId by mutableStateOf<Int?>(null)

    // evita que dos búsquedas simultáneas del libro creen dos libros de favoritas
    private val bookMutex = Mutex()

    fun init(client: TandoorClient) {
        this.client = client
        favoritesBookId = null

        viewModelScope.launch { getFavoritesRecipeBook() }
    }

    private suspend fun getFavoritesRecipeBook(): TandoorRecipeBook? = bookMutex.withLock {
        val client = client ?: return@withLock null
        client.container.recipeBook[favoritesBookId]?.let { return@withLock it }

        try {
            val favoritesBook = client.recipeBook.listAll().results.firstOrNull {
                it.description.endsWith(APP_FAVORITE_RECIPE_BOOK_DESCRIPTION_TAG)
            } ?: client.recipeBook.create(
                name = getString(Res.string.internal_favorites_recipe_book_name),
                description = getString(Res.string.internal_favorites_recipe_book_description) +
                        " — " + APP_FAVORITE_RECIPE_BOOK_DESCRIPTION_TAG
            )

            try {
                favoritesBook.listAllEntries()
            } catch(_: TandoorRequestsError) {
            }

            favoritesBookId = favoritesBook.id
            favoritesBook
        } catch(_: TandoorRequestsError) {
            null
        }
    }

    private suspend fun requireFavoritesRecipeBook(): TandoorRecipeBook =
        getFavoritesRecipeBook() ?: throw TandoorRequestsError(
            throwable = null,
            response = null,
            overrideMessage = getString(Res.string.favorites_book_unavailable)
        )

    /** Lee estado observable: usado en composición, se recompone al cambiar. */
    fun isFavorite(recipe: TandoorRecipeOverview) = isFavorite(recipeId = recipe.id)

    fun isFavorite(recipeId: Int): Boolean =
        client?.container?.recipeBook?.get(favoritesBookId)
            ?.entryByRecipeId?.containsKey(recipeId) ?: false

    suspend fun toggleFavorite(recipe: TandoorRecipeOverview) {
        val favoritesBook = requireFavoritesRecipeBook()
        val entry = favoritesBook.entryByRecipeId[recipe.id]

        if(entry != null) {
            entry.delete()
        } else {
            favoritesBook.createEntry(recipe.id)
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

}
