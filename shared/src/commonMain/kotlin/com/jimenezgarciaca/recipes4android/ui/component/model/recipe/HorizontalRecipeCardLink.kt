package com.jimenezgarciaca.recipes4android.ui.component.model.recipe

import androidx.compose.material3.Card
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview

/**
 * Enlace compacto a una receta (p. ej. una receta usada como paso de otra).
 */
@Composable
fun HorizontalRecipeCardLink(
    modifier: Modifier = Modifier,
    recipeOverview: TandoorRecipeOverview,
    defaultColors: ListItemColors = ListItemDefaults.colors(),
    onClick: (recipeOverview: TandoorRecipeOverview) -> Unit
) {
    val description = recipeOverview.description?.takeIf { it.isNotBlank() }

    Card(
        modifier = modifier,
        onClick = { onClick(recipeOverview) }
    ) {
        ListItem(
            colors = defaultColors,
            headlineContent = {
                Text(
                    text = recipeOverview.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = if(description != null) {
                {
                    Text(
                        text = description,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else null
        )
    }
}
