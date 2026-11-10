package com.jimenezgarciaca.recipes4android.ui.route.main.subroute.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorRecipeBook
import com.jimenezgarciaca.recipes4android.ui.component.alert.FullSizeAlertPane
import com.jimenezgarciaca.recipes4android.ui.component.alert.LoadingErrorAlertPaneWrapper
import com.jimenezgarciaca.recipes4android.ui.component.loading.AnimatedContainedLoadingIndicator
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipeListRow
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipeListRowPosition
import com.jimenezgarciaca.recipes4android.ui.layout.AppRecipeListRecipeDetailPaneScaffold
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters
import com.jimenezgarciaca.recipes4android.ui.state.ErrorLoadingSuccessState
import com.jimenezgarciaca.recipes4android.ui.state.rememberErrorLoadingSuccessState
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_favorites
import com.jimenezgarciaca.recipes4android.resources.recipe_book_empty
import kotlinx.coroutines.CancellationException
import org.jetbrains.compose.resources.stringResource

/**
 * Recetas favoritas. Se guardan en un libro de recetas del servidor Tandoor,
 * por lo que se sincronizan con la web.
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

    AppRecipeListRecipeDetailPaneScaffold(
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
    ) { pv, selectedId, supportsMultiplePanes, _, onSelect ->
        LoadingErrorAlertPaneWrapper(
            pv = pv,
            loadingState = loadingState
        ) {
            // las más recientes primero
            val entries = book?.entries?.reversed() ?: listOf()

            when {
                loadingState == ErrorLoadingSuccessState.LOADING && entries.isEmpty() -> Box(
                    Modifier
                        .padding(pv)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContainedLoadingIndicator(visible = true)
                }

                entries.isEmpty() -> FullSizeAlertPane(
                    modifier = Modifier
                        .padding(pv)
                        .fillMaxSize(),
                    imageVector = Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(Res.string.recipe_book_empty),
                    text = stringResource(Res.string.recipe_book_empty)
                )

                else -> LazyColumn(
                    modifier = Modifier
                        .padding(pv)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(entries.size, key = { entries[it].id }) { index ->
                        val entry = entries[index]
                        val recipeOverview =
                            p.vm.tandoorClient?.container?.recipeOverview?.get(entry.recipe)
                                ?: entry.recipe_content

                        RecipeListRow(
                            modifier = Modifier.animateItem(),
                            recipeOverview = recipeOverview,
                            position = RecipeListRowPosition.of(index, entries.size),
                            selected = supportsMultiplePanes && selectedId == recipeOverview.id.toString(),
                            containerColor = if(supportsMultiplePanes)
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            else
                                MaterialTheme.colorScheme.surfaceContainer,
                            onClick = { onSelect(it.id.toString()) }
                        )
                    }
                }
            }
        }
    }
}
