package com.jimenezgarciaca.recipes4android.ui.route.main.subroute.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.SyncAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorRecipeQueryParametersSortOrder
import com.jimenezgarciaca.recipes4android.ui.component.search.rememberGlobalRecipeSearchState
import com.jimenezgarciaca.recipes4android.ui.layout.AppRecipeListRecipeDetailPaneScaffold
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters
import com.jimenezgarciaca.recipes4android.ui.view.home.search.HomeSearchTopBar
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.action_remove
import com.jimenezgarciaca.recipes4android.resources.common_sorting
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * Pantalla principal: buscador y listado de recetas.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteMainSubrouteHome(
    p: RouteParameters
) {
    val coroutineScope = rememberCoroutineScope()

    val homeSearchState by rememberGlobalRecipeSearchState(key = "RouteMainSubrouteHome/homeSearch")

    // búsqueda por palabra clave o autor solicitada desde otra pantalla
    p.vm.uiState.searchKeyword.WatchAndConsume {
        homeSearchState.openWithKeywordId(p.vm.tandoorClient!!, it)
    }

    p.vm.uiState.searchCreatedBy.WatchAndConsume {
        homeSearchState.openWithCreatedById(p.vm.tandoorClient!!, it)
    }

    val searchBarScrollBehavior = SearchBarDefaults.enterAlwaysSearchBarScrollBehavior()

    val homeScreenSorting by p.vm.settings.getHomeScreenSorting.collectAsState(initial = "")
    var showSortingSelectionDialog by rememberSaveable { mutableStateOf(false) }

    val wrap: @Composable (
        @Composable (
            pv: PaddingValues,
            supportsMultiplePages: Boolean,
            background: Color,

            onSelect: (String) -> Unit
        ) -> Unit
    ) -> Unit = {
        AppRecipeListRecipeDetailPaneScaffold(
            vm = p.vm,
            key = "RouteMainSubrouteHome",
            topBar = { colors ->
                HomeSearchTopBar(
                    vm = p.vm,
                    state = homeSearchState,
                    colors = colors,
                    scrollBehavior = searchBarScrollBehavior
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showSortingSelectionDialog = true }
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Sort,
                        stringResource(Res.string.common_sorting)
                    )
                }
            },
            onClickUser = {
                coroutineScope.launch {
                    delay(500)

                    homeSearchState.reopen {
                        homeSearchState.openWithCreatedBy(it)
                    }
                }
            },
            onClickKeyword = {
                coroutineScope.launch {
                    delay(500)

                    homeSearchState.reopen {
                        homeSearchState.openWithKeyword(p.vm.tandoorClient!!, it)
                    }
                }
            }
        ) { pv, _, supportsMultiplePanes, background, onSelect ->
            // apertura de una receta solicitada desde otra pantalla
            p.vm.uiState.viewRecipe.WatchAndConsume {
                onSelect(it.toString())
            }

            it(pv, supportsMultiplePanes, background, onSelect)
        }
    }

    HomeTraditionalLayout(
        p = p,
        searchBarScrollBehavior = searchBarScrollBehavior,
        homeSearchState = homeSearchState,
        onIsScrollingUpChanged = { },
        wrap = wrap
    )

    if(showSortingSelectionDialog) AlertDialog(
        modifier = Modifier.padding(top = 24.dp, bottom = 24.dp),
        onDismissRequest = {
            showSortingSelectionDialog = false
        },
        icon = {
            Icon(Icons.Rounded.SyncAlt, stringResource(Res.string.common_sorting))
        },
        title = {
            Text(text = stringResource(Res.string.common_sorting))
        },
        text = {
            Column(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .verticalScroll(rememberScrollState())
            ) {
                TandoorRecipeQueryParametersSortOrder.entries.forEach {
                    ListItem(
                        modifier = Modifier.clickable {
                            showSortingSelectionDialog = false
                            p.vm.settings.setHomeScreenSorting(it.name)
                        },
                        headlineContent = {
                            Text(text = it.itemLabel())
                        }
                    )
                }
            }
        },
        dismissButton = {
            if(homeScreenSorting.isNotBlank()) FilledTonalButton(onClick = {
                showSortingSelectionDialog = false
                p.vm.settings.setHomeScreenSorting("")
            }) {
                Text(text = stringResource(Res.string.action_remove))
            }
        },
        confirmButton = { }
    )
}
