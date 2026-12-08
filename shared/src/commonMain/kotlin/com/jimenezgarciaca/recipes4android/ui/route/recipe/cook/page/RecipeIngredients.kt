package com.jimenezgarciaca.recipes4android.ui.route.recipe.cook.page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorIngredient
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipe
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_ingredients
import com.jimenezgarciaca.recipes4android.ui.component.model.ingredient.IngredientsList
import com.jimenezgarciaca.recipes4android.ui.component.model.ingredient.SendToShoppingButton
import org.jetbrains.compose.resources.stringResource

/**
 * Primera página del modo cocina (a la izquierda del paso 1): todos los ingredientes,
 * ajustados a las raciones elegidas, con casillas para ir marcándolos.
 *
 * Las casillas son las mismas que en cada paso: marcar aquí también marca allí.
 */
@Composable
fun RouteRecipeCookPageIngredients(
    topPadding: Dp,
    recipe: TandoorRecipe,
    ingredients: List<TandoorIngredient>,
    servings: Int,
    servingsFactor: Double,
    showFractionalValues: Boolean
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = topPadding, start = 16.dp, end = 16.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(Res.string.common_ingredients),
                style = MaterialTheme.typography.displaySmall
            )

            Text(
                text = "$servings ${recipe.servings_text}".trim(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            IngredientsList(
                list = ingredients,
                factor = servingsFactor,
                colors = ListItemDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ),
                enableTickingOff = true,
                showFractionalValues = showFractionalValues,
                onNotEnoughSpace = { },
                onOpenRecipe = { }
            )

            if(ingredients.isNotEmpty()) SendToShoppingButton(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 16.dp),
                ingredients = ingredients,
                scale = servingsFactor
            )
        }
    }
}
