package com.jimenezgarciaca.recipes4android.ui.layout

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import com.jimenezgarciaca.recipes4android.AppViewModel
import com.jimenezgarciaca.recipes4android.TestTagRepository
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestState
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeywordOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorUser
import com.jimenezgarciaca.recipes4android.ui.view.ViewParameters
import com.jimenezgarciaca.recipes4android.ui.view.recipe.details.ViewRecipeDetails
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.action_close
import com.jimenezgarciaca.recipes4android.resources.action_expand_less
import com.jimenezgarciaca.recipes4android.resources.expand_more
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRecipeListRecipeDetailPaneScaffold(
    modifier: Modifier = Modifier,
    vm: AppViewModel,
    key: String,
    topBar: @Composable (colors: TopAppBarColors) -> Unit,
    floatingActionButton: @Composable () -> Unit = {},
    onClickUser: (user: TandoorUser) -> Unit = {},
    onClickKeyword: (keyword: TandoorKeywordOverview) -> Unit = {},
    listContent: @Composable (pv: PaddingValues, selectedId: String?, supportsMultiplePages: Boolean, background: Color, select: (id: String?) -> Unit) -> Unit,
) {
    val focusManager = LocalFocusManager.current

    AppListDetailPaneScaffold(
        modifier = modifier,
        key = key,
        topBar = topBar,
        floatingActionButton = floatingActionButton,
        listContent = listContent
    ) { selectId, supportsMultiplePanes, expandDetailPane, toggleExpandedDetailPane, close, back ->
        LaunchedEffect(selectId) {
            // hide keyboard in search layout
            focusManager.clearFocus()

            TandoorRequestState().wrapRequest {
                if(vm.tandoorClient?.container?.recipeOverview?.containsKey(selectId.toInt()) == true) return@wrapRequest
                vm.tandoorClient?.container?.recipeOverview?.put(
                    selectId.toInt(),
                    vm.tandoorClient?.recipe?.retrieve(selectId.toInt())?.toOverview()
                )
            }
        }

        ViewRecipeDetails(
            p = ViewParameters(vm, back),

            navigationIcon = if(supportsMultiplePanes || expandDetailPane) {
                {
                    Row {
                        FilledIconButton(
                            modifier = Modifier.testTag(TestTagRepository.ACTION_CLOSE_RECIPE.name),
                            onClick = close,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            )
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                stringResource(Res.string.action_close)
                            )
                        }

                        FilledIconButton(
                            onClick = toggleExpandedDetailPane,
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer
                            )
                        ) {
                            when(expandDetailPane) {
                                true -> Icon(
                                    Icons.Rounded.FullscreenExit,
                                    stringResource(Res.string.action_expand_less)
                                )

                                else -> Icon(
                                    Icons.Rounded.Fullscreen,
                                    stringResource(Res.string.expand_more)
                                )
                            }
                        }
                    }
                }
            } else {
                null
            },

            recipeId = selectId.toInt(),
            client = vm.tandoorClient,

            onClickUser = { user ->
                back?.let { it() }
                onClickUser(user)
            },

            onClickKeyword = { keyword ->
                back?.let { it() }
                onClickKeyword(keyword)
            }
        )
    }
}