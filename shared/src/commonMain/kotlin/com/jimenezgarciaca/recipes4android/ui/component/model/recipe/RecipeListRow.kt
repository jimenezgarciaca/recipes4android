package com.jimenezgarciaca.recipes4android.ui.component.model.recipe

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.recipe_is_favorite
import org.jetbrains.compose.resources.stringResource

/**
 * Posición de una fila dentro de un grupo: las esquinas exteriores del grupo son
 * grandes y las interiores pequeñas.
 */
enum class RecipeListRowPosition {
    SINGLE, TOP, MIDDLE, BOTTOM;

    companion object {
        fun of(index: Int, count: Int): RecipeListRowPosition = when {
            count <= 1 -> SINGLE
            index == 0 -> TOP
            index == count - 1 -> BOTTOM
            else -> MIDDLE
        }
    }
}

private val OUTER_CORNER = 20.dp
private val INNER_CORNER = 4.dp

private fun RecipeListRowPosition.shape() = when(this) {
    RecipeListRowPosition.SINGLE -> RoundedCornerShape(OUTER_CORNER)
    RecipeListRowPosition.TOP -> RoundedCornerShape(
        topStart = OUTER_CORNER,
        topEnd = OUTER_CORNER,
        bottomStart = INNER_CORNER,
        bottomEnd = INNER_CORNER
    )
    RecipeListRowPosition.MIDDLE -> RoundedCornerShape(INNER_CORNER)
    RecipeListRowPosition.BOTTOM -> RoundedCornerShape(
        topStart = INNER_CORNER,
        topEnd = INNER_CORNER,
        bottomStart = OUTER_CORNER,
        bottomEnd = OUTER_CORNER
    )
}

/**
 * Fila de receta: forma con la inicial, nombre, tiempo y palabras clave.
 */
@Composable
fun RecipeListRow(
    modifier: Modifier = Modifier,
    recipeOverview: TandoorRecipeOverview,
    position: RecipeListRowPosition,
    favorite: Boolean = false,
    selected: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    onClick: (recipeOverview: TandoorRecipeOverview) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    Surface(
        onClick = { onClick(recipeOverview) },
        modifier = modifier.fillMaxWidth(),
        shape = position.shape(),
        color = if(selected) MaterialTheme.colorScheme.surfaceContainerHighest else containerColor,
        interactionSource = interactionSource
    ) {
        Row(
            Modifier
                .heightIn(min = 72.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RecipeShapeAvatar(
                recipeOverview = recipeOverview,
                pressed = pressed
            )

            Column(Modifier.weight(1f)) {
                Text(
                    text = recipeOverview.name,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                val meta = recipeOverview.metaLine()
                if(meta.isNotEmpty()) Text(
                    text = meta,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if(favorite) Icon(
                imageVector = Icons.Rounded.Favorite,
                contentDescription = stringResource(Res.string.recipe_is_favorite),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
