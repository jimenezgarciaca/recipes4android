package com.jimenezgarciaca.recipes4android.ui.route.recipe

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.savedstate.read
import com.jimenezgarciaca.recipes4android.api.tandoor.rememberTandoorRequestState
import com.jimenezgarciaca.recipes4android.ui.TandoorRequestErrorHandler
import com.jimenezgarciaca.recipes4android.ui.component.alert.FullSizeAlertPane
import com.jimenezgarciaca.recipes4android.ui.component.buttons.BackButton
import com.jimenezgarciaca.recipes4android.ui.route.RouteParameters
import com.jimenezgarciaca.recipes4android.ui.view.ViewParameters
import com.jimenezgarciaca.recipes4android.ui.view.recipe.details.ViewRecipeDetails
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.recipe_not_found
import org.jetbrains.compose.resources.stringResource

@Composable
fun RouteRecipeView(
    p: RouteParameters
) {
    val recipeId = p.bse.arguments?.read { getString("recipeId") }
    if(recipeId == null) {
        FullSizeAlertPane(
            imageVector = Icons.Rounded.SearchOff,
            contentDescription = stringResource(Res.string.recipe_not_found),
            text = stringResource(Res.string.recipe_not_found)
        )

        return
    }

    val client = p.vm.tandoorClient ?: return

    // retrieve shared recipe
    val requestState = rememberTandoorRequestState()
    LaunchedEffect(recipeId) {
        requestState.wrapRequest {
            val recipe = client.recipe.retrieve(id = recipeId.toInt())
            client.container.recipe[recipe.id] = recipe
            client.container.recipeOverview[recipe.id] = recipe.toOverview()
        }
    }

    ViewRecipeDetails(
        p = ViewParameters(p.vm, p.onBack),

        navigationIcon = {
            BackButton(onBack = p.onBack, overlay = true)
        },

        recipeId = recipeId.toInt(),
        client = client,

        onClickUser = {
            p.vm.searchCreatedBy(id = it.id)
        },

        onClickKeyword = {
            p.vm.searchKeyword(id = it.id)
        }
    )

    TandoorRequestErrorHandler(requestState)
}