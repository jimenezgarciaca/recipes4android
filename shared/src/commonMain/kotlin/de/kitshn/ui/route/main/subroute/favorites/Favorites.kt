package de.kitshn.ui.route.main.subroute.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import de.kitshn.api.tandoor.model.TandoorRecipeBook
import de.kitshn.ui.component.alert.FullSizeAlertPane
import de.kitshn.ui.component.alert.LoadingErrorAlertPaneWrapper
import de.kitshn.ui.component.model.recipe.RecipeCard
import de.kitshn.ui.layout.KitshnRecipeListRecipeDetailPaneScaffold
import de.kitshn.ui.route.RouteParameters
import de.kitshn.ui.state.ErrorLoadingSuccessState
import de.kitshn.ui.state.rememberErrorLoadingSuccessState
import kitshn.shared.generated.resources.Res
import kitshn.shared.generated.resources.common_favorites
import kitshn.shared.generated.resources.recipe_book_empty
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.stringResource

/**
 * Recetas favoritas. Se guardan en un libro de recetas del servidor Tandoor
 * (el mismo que utiliza kitshn), por lo que se sincronizan con la web.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteMainSubrouteFavorites(
    p: RouteParameters
) {
    var loadingState by rememberErrorLoadingSuccessState()
    var book by remember { mutableStateOf<TandoorRecipeBook?>(null) }

    LaunchedEffect(p.vm.tandoorClient) {
        if(p.vm.tandoorClient == null) return@LaunchedEffect

        loadingState = ErrorLoadingSuccessState.LOADING
        book = try {
            p.vm.favorites.refreshFavoritesRecipeBook()
        } catch(e: CancellationException) {
            throw e
        } catch(_: Throwable) {
            null
        }

        loadingState = when(book) {
            null -> ErrorLoadingSuccessState.ERROR
            else -> ErrorLoadingSuccessState.SUCCESS
        }
    }

    KitshnRecipeListRecipeDetailPaneScaffold(
        vm = p.vm,
        key = "RouteMainSubrouteFavorites",
        topBar = { colors ->
            CenterAlignedTopAppBar(
                title = { Text(stringResource(Res.string.common_favorites)) },
                colors = colors
            )
        },
        onClickUser = { p.vm.searchCreatedBy(it.id) },
        onClickKeyword = { p.vm.searchKeyword(it.id) }
    ) { pv, _, _, _, onSelect ->
        LoadingErrorAlertPaneWrapper(
            pv = pv,
            loadingState = loadingState
        ) {
            // las más recientes primero
            val entries = book?.entries?.reversed() ?: listOf()

            if(entries.isEmpty()) {
                FullSizeAlertPane(
                    modifier = Modifier.fillMaxSize(),
                    imageVector = Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(Res.string.recipe_book_empty),
                    text = stringResource(Res.string.recipe_book_empty)
                )
            } else {
                LazyVerticalGrid(
                    modifier = Modifier.fillMaxSize(),
                    columns = GridCells.Adaptive(minSize = 250.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries.size, key = { entries[it].id }) { index ->
                        val entry = entries[index]
                        val recipeOverview =
                            p.vm.tandoorClient?.container?.recipeOverview?.get(entry.recipe)
                                ?: entry.recipe_content

                        RecipeCard(
                            Modifier
                                .height(300.dp)
                                .fillMaxWidth(),
                            alternateCoverSize = true,
                            fillChipRow = true,
                            recipeOverview = recipeOverview,
                            onClickKeyword = { p.vm.searchKeyword(it.id) },
                            onClick = { onSelect(it.id.toString()) }
                        )
                    }
                }
            }
        }
    }
}
