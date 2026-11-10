package com.jimenezgarciaca.recipes4android.ui.route.main.subroute.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarScrollBehavior
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.APP_KEYWORD_FLAG_PREFIX
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestState
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestStateState
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeywordOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorRecipeQueryParameters
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorRecipeQueryParametersSortOrder
import com.jimenezgarciaca.recipes4android.handleTandoorRequestState
import com.jimenezgarciaca.recipes4android.reachedBottom
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.error_couldnt_connect_to_tandoor
import com.jimenezgarciaca.recipes4android.resources.home_filter_all
import com.jimenezgarciaca.recipes4android.resources.home_recent
import com.jimenezgarciaca.recipes4android.resources.home_search_empty
import com.jimenezgarciaca.recipes4android.ui.component.alert.LoadingErrorAlertPaneWrapper
import com.jimenezgarciaca.recipes4android.ui.component.loading.AnimatedContainedLoadingIndicator
import com.jimenezgarciaca.recipes4android.ui.component.loading.LazyListAnimatedContainedLoadingIndicator
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipeListRow
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipeListRowPosition
import com.jimenezgarciaca.recipes4android.ui.component.search.RECIPE_SEARCH_PAGING_SIZE
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters
import com.jimenezgarciaca.recipes4android.ui.state.ErrorLoadingSuccessState
import com.jimenezgarciaca.recipes4android.ui.state.foreverRememberMutableStateList
import com.jimenezgarciaca.recipes4android.ui.state.foreverRememberNotSavable
import com.jimenezgarciaca.recipes4android.ui.state.rememberErrorLoadingSuccessState
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val KEY = "RouteMainSubrouteHome"
private const val MAX_KEYWORD_CHIPS = 10

/**
 * Inicio: filtro por palabra clave, una receta sugerida al azar y la lista de recetas
 * en filas agrupadas, cada una con su forma.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeLayout(
    p: RouteParameters,

    searchBarScrollBehavior: SearchBarScrollBehavior,

    wrap: @Composable (
        @Composable (
            pv: PaddingValues,
            supportsMultiplePages: Boolean,
            background: Color,

            onSelect: (String) -> Unit
        ) -> Unit
    ) -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current

    var pageLoadingState by rememberErrorLoadingSuccessState()

    val listRequestState = remember { TandoorRequestState() }
    val extendedListRequestState = remember { TandoorRequestState() }
    val suggestionRequestState = remember { TandoorRequestState() }

    // el estado se conserva al cambiar de pestaña
    val resultIds = foreverRememberMutableStateList<Int>(key = "$KEY/resultIds")
    var loadedFor by foreverRememberNotSavable(key = "$KEY/loadedFor", initialValue = "")
    var currentPage by foreverRememberNotSavable(key = "$KEY/currentPage", initialValue = 1)
    var nextPageExists by foreverRememberNotSavable(key = "$KEY/nextPageExists", initialValue = true)

    var selectedKeywordId by foreverRememberNotSavable<Int?>(
        key = "$KEY/keyword",
        initialValue = null,
        includeNull = true
    )
    var keywordChips by foreverRememberNotSavable(
        key = "$KEY/keywordChips",
        initialValue = listOf<TandoorKeywordOverview>()
    )

    var suggestionId by foreverRememberNotSavable<Int?>(
        key = "$KEY/suggestion",
        initialValue = null,
        includeNull = true
    )
    var suggestionFor by foreverRememberNotSavable(key = "$KEY/suggestionFor", initialValue = "")
    var suggestionNonce by foreverRememberNotSavable(key = "$KEY/suggestionNonce", initialValue = 0)
    var suggestionTurns by remember { mutableStateOf(0) }

    val homeScreenSorting by p.vm.settings.getHomeScreenSorting.collectAsState(initial = "")
    val sortOrder = TandoorRecipeQueryParametersSortOrder.entries.firstOrNull { it.name == homeScreenSorting }

    fun queryParameters() = TandoorRecipeQueryParameters(
        new = if(sortOrder == null) true else null,
        sortOrder = sortOrder,
        keywords = selectedKeywordId?.let { listOf(it) }
    )

    val listKey = "$homeScreenSorting|$selectedKeywordId"

    // primera página
    LaunchedEffect(p.vm.tandoorClient, listKey) {
        val client = p.vm.tandoorClient ?: return@LaunchedEffect
        delay(100)

        if(resultIds.isNotEmpty() && loadedFor == listKey) {
            pageLoadingState = ErrorLoadingSuccessState.SUCCESS
            return@LaunchedEffect
        }

        resultIds.clear()
        pageLoadingState = ErrorLoadingSuccessState.LOADING
        currentPage = 1
        nextPageExists = true

        listRequestState.wrapRequest {
            client.recipe.list(
                parameters = queryParameters(),
                pageSize = RECIPE_SEARCH_PAGING_SIZE,
                page = currentPage
            )
        }?.let { response ->
            currentPage++
            nextPageExists = response.next != null

            response.results.forEach { if(it.id !in resultIds) resultIds.add(it.id) }
            loadedFor = listKey

            if(selectedKeywordId == null && keywordChips.isEmpty())
                keywordChips = response.results.mostFrequentKeywords(MAX_KEYWORD_CHIPS)

            pageLoadingState = ErrorLoadingSuccessState.SUCCESS
        }

        if(listRequestState.state == TandoorRequestStateState.ERROR)
            pageLoadingState = ErrorLoadingSuccessState.ERROR
    }

    // sugerencia al azar, dentro de la palabra clave elegida
    val suggestionKey = "$selectedKeywordId|$suggestionNonce"
    LaunchedEffect(p.vm.tandoorClient, suggestionKey) {
        val client = p.vm.tandoorClient ?: return@LaunchedEffect
        if(suggestionId != null && suggestionFor == suggestionKey) return@LaunchedEffect

        val previousId = suggestionId
        suggestionRequestState.wrapRequest {
            client.recipe.list(
                parameters = TandoorRecipeQueryParameters(
                    random = true,
                    keywords = selectedKeywordId?.let { listOf(it) }
                ),
                pageSize = 2,
                page = 1
            )
        }?.let { response ->
            // dos resultados para no repetir la misma receta al pedir otra
            suggestionId = response.results.firstOrNull { it.id != previousId }?.id
                ?: response.results.firstOrNull()?.id
            suggestionFor = suggestionKey
            suggestionTurns++
        }
    }

    val listState = rememberLazyListState()
    val reachedBottom by remember { derivedStateOf { listState.reachedBottom() } }

    var fetchNewItems by remember { mutableStateOf(false) }
    LaunchedEffect(reachedBottom) {
        if(reachedBottom) fetchNewItems = true
    }

    LaunchedEffect(fetchNewItems, nextPageExists) {
        while(fetchNewItems && nextPageExists) {
            if(listRequestState.state != TandoorRequestStateState.SUCCESS) {
                delay(500)
                continue
            }

            val client = p.vm.tandoorClient ?: break
            extendedListRequestState.wrapRequest {
                client.recipe.list(
                    parameters = queryParameters(),
                    pageSize = RECIPE_SEARCH_PAGING_SIZE,
                    page = currentPage
                )
            }?.let { response ->
                currentPage++
                nextPageExists = response.next != null
                response.results.forEach { if(it.id !in resultIds) resultIds.add(it.id) }

                if(!reachedBottom) fetchNewItems = false
            }

            hapticFeedback.handleTandoorRequestState(extendedListRequestState)

            delay(500)
        }
    }

    wrap { pv, supportsMultiplePanes, _, onSelect ->
        // con filtros visibles, un error al filtrar se muestra en la lista para poder
        // quitar el filtro; sin nada que mostrar, pantalla de error completa
        LoadingErrorAlertPaneWrapper(
            pv = pv,
            loadingState = if(keywordChips.isNotEmpty() && pageLoadingState == ErrorLoadingSuccessState.ERROR)
                ErrorLoadingSuccessState.SUCCESS
            else
                pageLoadingState
        ) {
            if(resultIds.isEmpty() && keywordChips.isEmpty() && pageLoadingState == ErrorLoadingSuccessState.LOADING) {
                Box(
                    Modifier
                        .padding(pv)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContainedLoadingIndicator(visible = true)
                }

                return@LoadingErrorAlertPaneWrapper
            }

            val rowColor = if(supportsMultiplePanes)
                MaterialTheme.colorScheme.surfaceContainerHigh
            else
                MaterialTheme.colorScheme.surfaceContainer

            val suggestion = suggestionId?.let { p.vm.tandoorClient?.container?.recipeOverview?.get(it) }

            LazyColumn(
                modifier = Modifier
                    .padding(pv)
                    .fillMaxSize()
                    .nestedScroll(searchBarScrollBehavior.nestedScrollConnection),
                state = listState,
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if(keywordChips.isNotEmpty()) item(key = "chips") {
                    KeywordChipRow(
                        modifier = Modifier.padding(top = 4.dp),
                        keywords = keywordChips,
                        selectedId = selectedKeywordId,
                        onSelect = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentTick)
                            selectedKeywordId = it
                        }
                    )
                }

                if(suggestion != null) item(key = "suggestion") {
                    HomeSuggestionCard(
                        modifier = Modifier
                            .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                            .animateItem(),
                        recipeOverview = suggestion,
                        turns = suggestionTurns,
                        onOpen = { onSelect(suggestion.id.toString()) },
                        onCook = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                            p.vm.navHostController?.navigate(
                                "recipe/${suggestion.id}/cook/${suggestion.servings.coerceAtLeast(1)}"
                            )
                        },
                        onShuffle = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.ContextClick)
                            suggestionNonce++
                        }
                    )
                }

                item(key = "header") {
                    Text(
                        text = sortOrder?.itemLabel() ?: stringResource(Res.string.home_recent),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)
                    )
                }

                items(resultIds.size, key = { resultIds[it] }) { index ->
                    val recipeOverview =
                        p.vm.tandoorClient?.container?.recipeOverview?.get(resultIds[index])
                            ?: return@items

                    RecipeListRow(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .animateItem(),
                        recipeOverview = recipeOverview,
                        position = RecipeListRowPosition.of(index, resultIds.size),
                        favorite = p.vm.favorites.isFavorite(recipeOverview),
                        containerColor = rowColor,
                        onClick = { onSelect(it.id.toString()) }
                    )
                }

                if(resultIds.isEmpty()) item(key = "status") {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if(pageLoadingState == ErrorLoadingSuccessState.LOADING) {
                            AnimatedContainedLoadingIndicator(visible = true)
                        } else {
                            Text(
                                text = stringResource(
                                    if(pageLoadingState == ErrorLoadingSuccessState.ERROR)
                                        Res.string.error_couldnt_connect_to_tandoor
                                    else
                                        Res.string.home_search_empty
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                LazyListAnimatedContainedLoadingIndicator(
                    nextPageExists = nextPageExists && resultIds.isNotEmpty(),
                    extendedRequestState = extendedListRequestState
                )
            }
        }
    }
}

@Composable
private fun KeywordChipRow(
    modifier: Modifier = Modifier,
    keywords: List<TandoorKeywordOverview>,
    selectedId: Int?,
    onSelect: (Int?) -> Unit
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all") {
            KeywordChip(
                label = stringResource(Res.string.home_filter_all),
                selected = selectedId == null,
                onClick = { onSelect(null) }
            )
        }

        items(keywords, key = { it.id }) { keyword ->
            KeywordChip(
                label = keyword.label,
                selected = selectedId == keyword.id,
                onClick = { onSelect(if(selectedId == keyword.id) null else keyword.id) }
            )
        }
    }
}

@Composable
private fun KeywordChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if(selected) {
            {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                )
            }
        } else null
    )
}

/**
 * Palabras clave más repetidas entre las recetas recibidas; se usan como filtros rápidos.
 */
private fun List<TandoorRecipeOverview>.mostFrequentKeywords(max: Int): List<TandoorKeywordOverview> =
    flatMap { it.keywords }
        .filterNot { it.label.startsWith(APP_KEYWORD_FLAG_PREFIX) }
        .groupBy { it.id }
        .values
        .sortedWith(
            compareByDescending<List<TandoorKeywordOverview>> { it.size }
                .thenBy { it.first().label.lowercase() }
        )
        .take(max)
        .map { it.first() }
