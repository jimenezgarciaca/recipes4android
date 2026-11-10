package com.jimenezgarciaca.recipes4android.ui.route.main.subroute.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SearchBarScrollBehavior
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestState
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestStateState
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorRecipeQueryParameters
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorRecipeQueryParametersSortOrder
import com.jimenezgarciaca.recipes4android.handleTandoorRequestState
import com.jimenezgarciaca.recipes4android.isScrollingUp
import com.jimenezgarciaca.recipes4android.reachedBottom
import com.jimenezgarciaca.recipes4android.ui.component.alert.LoadingErrorAlertPaneWrapper
import com.jimenezgarciaca.recipes4android.ui.component.loading.AnimatedContainedLoadingIndicator
import com.jimenezgarciaca.recipes4android.ui.component.loading.LazyStaggeredGridAnimatedContainedLoadingIndicator
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.RecipeNoteCard
import com.jimenezgarciaca.recipes4android.ui.component.search.RECIPE_SEARCH_PAGING_SIZE
import com.jimenezgarciaca.recipes4android.ui.component.search.RecipeSearchState
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters
import com.jimenezgarciaca.recipes4android.ui.state.ErrorLoadingSuccessState
import com.jimenezgarciaca.recipes4android.ui.state.foreverRememberMutableStateList
import com.jimenezgarciaca.recipes4android.ui.state.foreverRememberNotSavable
import com.jimenezgarciaca.recipes4android.ui.state.rememberErrorLoadingSuccessState
import kotlinx.coroutines.delay

/**
 * Galería de recetas: rejilla escalonada de tarjetas de texto, al estilo de Keep.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTraditionalLayout(
    p: RouteParameters,

    searchBarScrollBehavior: SearchBarScrollBehavior,
    homeSearchState: RecipeSearchState,

    onIsScrollingUpChanged: (isScrollingUp: Boolean) -> Unit,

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

    val resultIds = foreverRememberMutableStateList<Int>(key = "RouteMainSubrouteList/resultIds")
    var currentPage by foreverRememberNotSavable(
        key = "RouteMainSubrouteList/currentPage",
        initialValue = 1
    )
    var nextPageExists by foreverRememberNotSavable(
        key = "RouteMainSubrouteList/nextPageExists",
        initialValue = true
    )

    val homeScreenSorting by p.vm.settings.getHomeScreenSorting.collectAsState(initial = "")
    var queryParameters by remember { mutableStateOf(TandoorRecipeQueryParameters(new = true)) }

    LaunchedEffect(homeScreenSorting) {
        resultIds.clear()
        pageLoadingState = ErrorLoadingSuccessState.LOADING

        queryParameters = try {
            TandoorRecipeQueryParameters(
                sortOrder = TandoorRecipeQueryParametersSortOrder.valueOf(homeScreenSorting)
            )
        } catch(e: Exception) {
            TandoorRecipeQueryParameters(
                new = true
            )
        }
    }

    LaunchedEffect(p.vm.tandoorClient, homeScreenSorting) {
        if(p.vm.tandoorClient == null) return@LaunchedEffect
        delay(100)

        if(resultIds.size > 0) {
            pageLoadingState = ErrorLoadingSuccessState.SUCCESS
            return@LaunchedEffect
        }

        currentPage = 1

        listRequestState.wrapRequest {
            p.vm.tandoorClient!!.recipe.list(
                parameters = queryParameters,
                pageSize = RECIPE_SEARCH_PAGING_SIZE,
                page = currentPage
            )
        }?.let {
            currentPage++

            nextPageExists = it.next != null

            resultIds.clear()
            it.results.forEach { recipe -> resultIds.add(recipe.id) }

            pageLoadingState = ErrorLoadingSuccessState.SUCCESS
        }

        if(listRequestState.state == TandoorRequestStateState.ERROR)
            pageLoadingState = ErrorLoadingSuccessState.ERROR
    }

    val gridState = rememberLazyStaggeredGridState()
    val reachedBottom by remember { derivedStateOf { gridState.reachedBottom() } }

    var fetchNewItems by remember { mutableStateOf(false) }
    LaunchedEffect(reachedBottom) {
        if(reachedBottom) {
            fetchNewItems = true
        }
    }

    LaunchedEffect(fetchNewItems, nextPageExists) {
        while(fetchNewItems && nextPageExists) {
            if(listRequestState.state != TandoorRequestStateState.SUCCESS) {
                delay(500)
                continue
            }

            extendedListRequestState.wrapRequest {
                p.vm.tandoorClient!!.recipe.list(
                    parameters = queryParameters,
                    pageSize = RECIPE_SEARCH_PAGING_SIZE,
                    page = currentPage
                )
            }?.let {
                currentPage++

                nextPageExists = it.next != null
                it.results.forEach { recipe -> resultIds.add(recipe.id) }

                if(!reachedBottom) fetchNewItems = false
            }

            hapticFeedback.handleTandoorRequestState(extendedListRequestState)

            delay(500)
        }
    }

    val isScrollingUp = gridState.isScrollingUp()
    LaunchedEffect(isScrollingUp) { onIsScrollingUpChanged(isScrollingUp) }

    wrap { pv, _, _, onSelect ->
        LoadingErrorAlertPaneWrapper(
            pv = pv,
            loadingState = pageLoadingState
        ) {
            if(resultIds.isEmpty() && pageLoadingState == ErrorLoadingSuccessState.LOADING) {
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

            LazyVerticalStaggeredGrid(
                modifier = Modifier
                    .padding(pv)
                    .fillMaxSize()
                    .nestedScroll(searchBarScrollBehavior.nestedScrollConnection),
                state = gridState,
                columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 88.dp),
                verticalItemSpacing = 8.dp,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(resultIds.size) {
                    val recipeOverview =
                        p.vm.tandoorClient?.container?.recipeOverview?.get(resultIds[it])
                            ?: return@items

                    RecipeNoteCard(
                        recipeOverview = recipeOverview,
                        onClick = { recipe -> onSelect(recipe.id.toString()) }
                    )
                }

                LazyStaggeredGridAnimatedContainedLoadingIndicator(
                    nextPageExists = nextPageExists,
                    extendedRequestState = extendedListRequestState
                )
            }
        }
    }
}
