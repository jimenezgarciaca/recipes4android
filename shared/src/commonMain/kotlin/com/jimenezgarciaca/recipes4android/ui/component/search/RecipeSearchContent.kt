package com.jimenezgarciaca.recipes4android.ui.component.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DinnerDining
import androidx.compose.material.icons.rounded.NoMeals
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestStateState
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorRecipeQueryParameters
import com.jimenezgarciaca.recipes4android.foodToIdList
import com.jimenezgarciaca.recipes4android.handleTandoorRequestState
import com.jimenezgarciaca.recipes4android.keywordToIdList
import com.jimenezgarciaca.recipes4android.reachedBottom
import com.jimenezgarciaca.recipes4android.ui.TandoorRequestErrorHandler
import com.jimenezgarciaca.recipes4android.ui.component.alert.FullSizeAlertPane
import com.jimenezgarciaca.recipes4android.ui.component.loading.AnimatedContainedLoadingIndicator
import com.jimenezgarciaca.recipes4android.ui.component.loading.LazyListAnimatedContainedLoadingIndicator
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipeListRow
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipeListRowPosition
import com.jimenezgarciaca.recipes4android.ui.state.foreverRememberNotSavable
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.home_search_empty
import com.jimenezgarciaca.recipes4android.resources.home_search_empty_query
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

const val RECIPE_SEARCH_PAGING_SIZE = 36

@Composable
fun RecipeSearchContent(
    client: TandoorClient,
    state: RecipeSearchState,
    onClick: (recipe: TandoorRecipeOverview) -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current

    var firstUpdate by remember { mutableStateOf(true) }

    val additionalSearchSettingsChipRowState = state.additionalSearchSettingsChipRowState

    val searchLazyListState by foreverRememberNotSavable(
        key = "RecipeSearchContent/lazyList/${state.scrollSessionId}",
        initialValue = LazyListState()
    )

    // overwrite to defaults
    LaunchedEffect(state.defaultValuesApplied) {
        if(state.defaultValuesApplied) return@LaunchedEffect

        state.defaultValuesApplied = true
        firstUpdate = false

        additionalSearchSettingsChipRowState.new = state.defaultValues.new
        additionalSearchSettingsChipRowState.random = state.defaultValues.random
        additionalSearchSettingsChipRowState.minimumRating = state.defaultValues.minimumRating
        additionalSearchSettingsChipRowState.sortOrder = state.defaultValues.sortOrder

        additionalSearchSettingsChipRowState.selectedKeywords.clear()
        additionalSearchSettingsChipRowState.selectedKeywords.addAll(state.defaultValues.keywords)

        additionalSearchSettingsChipRowState.selectedFoods.clear()
        additionalSearchSettingsChipRowState.selectedFoods.addAll(state.defaultValues.foods)

        additionalSearchSettingsChipRowState.createdBy = state.defaultValues.createdBy

        additionalSearchSettingsChipRowState.update()
    }

    fun collectQueryParameters(): TandoorRecipeQueryParameters {
        return TandoorRecipeQueryParameters(
            query = state.query,
            new = additionalSearchSettingsChipRowState.new,
            random = additionalSearchSettingsChipRowState.random,
            keywords = additionalSearchSettingsChipRowState.selectedKeywords.keywordToIdList(),
            keywordsAnd = additionalSearchSettingsChipRowState.keywordsAnd,
            foods = additionalSearchSettingsChipRowState.selectedFoods.foodToIdList(),
            foodsAnd = additionalSearchSettingsChipRowState.foodsAnd,
            createdBy = additionalSearchSettingsChipRowState.createdBy,
            rating = additionalSearchSettingsChipRowState.minimumRating,
            sortOrder = additionalSearchSettingsChipRowState.sortOrder
        )
    }

    LaunchedEffect(state.query, additionalSearchSettingsChipRowState.updateState) {
        if(firstUpdate && !state.triggerInitialSearch) {
            firstUpdate = false
            return@LaunchedEffect
        }
        firstUpdate = false
        state.triggerInitialSearch = false

        delay(300)

        state.currentPage = 1

        val response = state.searchRequestState.wrapRequest {
            client.recipe.list(
                parameters = collectQueryParameters(),
                pageSize = RECIPE_SEARCH_PAGING_SIZE,
                page = state.currentPage
            )
        }

        if(response == null) {
            hapticFeedback.performHapticFeedback(HapticFeedbackType.Reject)
            return@LaunchedEffect
        }

        state.currentPage++

        state.nextPageExists = response.next != null

        state.searchResultIds.clear()
        response.results.map { it.id }.distinct().forEach { state.searchResultIds.add(it) }

        searchLazyListState.scrollToItem(0)
    }

    val reachedBottom by remember { derivedStateOf { searchLazyListState.reachedBottom() } }

    var fetchNewItems by remember { mutableStateOf(false) }
    LaunchedEffect(reachedBottom) {
        if(reachedBottom) {
            fetchNewItems = true
        }
    }

    LaunchedEffect(fetchNewItems, state.nextPageExists) {
        while(fetchNewItems && state.nextPageExists) {
            if(state.searchRequestState.state != TandoorRequestStateState.SUCCESS) {
                delay(500)
                continue
            }

            state.extendedSearchRequestState.wrapRequest {
                client.recipe.list(
                    parameters = collectQueryParameters(),
                    pageSize = RECIPE_SEARCH_PAGING_SIZE,
                    page = state.currentPage
                )
            }?.let {
                state.currentPage++

                state.nextPageExists = it.next != null
                it.results.forEach { recipe -> if(recipe.id !in state.searchResultIds) state.searchResultIds.add(recipe.id) }

                if(!reachedBottom) fetchNewItems = false
            }

            hapticFeedback.handleTandoorRequestState(state.extendedSearchRequestState)

            delay(500)
        }
    }

    Column(
        Modifier.fillMaxSize()
    ) {
        AdditionalSearchSettingsChipRow(
            client = client,
            state = additionalSearchSettingsChipRowState
        )

        HorizontalDivider()

        Box {
            if (state.searchResultIds.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    state = searchLazyListState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(state.searchResultIds.size, key = { state.searchResultIds[it] }) { index ->
                        val recipeOverview =
                            client.container.recipeOverview[state.searchResultIds[index]]
                                ?: return@items

                        RecipeListRow(
                            modifier = Modifier.animateItem(),
                            recipeOverview = recipeOverview,
                            position = RecipeListRowPosition.of(index, state.searchResultIds.size),
                            selected = state.initialSelectedId == recipeOverview.id,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) { ro -> onClick(ro) }
                    }

                    LazyListAnimatedContainedLoadingIndicator(
                        nextPageExists = state.nextPageExists,
                        extendedRequestState = state.extendedSearchRequestState
                    )
                }
            } else {
                when (state.searchRequestState.state) {
                    TandoorRequestStateState.SUCCESS -> {
                        FullSizeAlertPane(
                            imageVector = Icons.Rounded.NoMeals,
                            contentDescription = stringResource(Res.string.home_search_empty),
                            text = stringResource(Res.string.home_search_empty)
                        )
                    }

                    TandoorRequestStateState.IDLE -> FullSizeAlertPane(
                        imageVector = Icons.Rounded.DinnerDining,
                        contentDescription = stringResource(Res.string.home_search_empty_query),
                        text = stringResource(Res.string.home_search_empty_query)
                    )

                    else -> {}
                }
            }

            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContainedLoadingIndicator(
                    visible = state.searchRequestState.state == TandoorRequestStateState.LOADING
                )
            }
        }
    }

    TandoorRequestErrorHandler(state = state.searchRequestState)
    TandoorRequestErrorHandler(state = state.extendedSearchRequestState)
}
