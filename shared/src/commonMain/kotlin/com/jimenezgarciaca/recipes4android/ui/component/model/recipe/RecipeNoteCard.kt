package com.jimenezgarciaca.recipes4android.ui.component.model.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.APP_KEYWORD_FLAG_PREFIX
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.formatDuration
import kotlin.math.abs

/**
 * Tarjeta de receta al estilo de una nota de Keep: solo texto, con un color de la
 * paleta dinámica (Material You) asignado de forma estable según la receta.
 */
@Composable
fun RecipeNoteCard(
    modifier: Modifier = Modifier,
    recipeOverview: TandoorRecipeOverview,
    selected: Boolean = false,
    onClick: (recipeOverview: TandoorRecipeOverview) -> Unit
) {
    val (containerColor, contentColor) = noteColors(recipeOverview.id)

    Card(
        modifier = modifier.fillMaxWidth(),
        onClick = { onClick(recipeOverview) },
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        border = if(selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = recipeOverview.name,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            val description = recipeOverview.description.orEmpty().trim()
            if(description.isNotEmpty()) Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 8,
                overflow = TextOverflow.Ellipsis
            )

            val totalTime = recipeOverview.working_time + recipeOverview.waiting_time
            val keywords = recipeOverview.keywords
                .map { it.label }
                .filterNot { it.startsWith(APP_KEYWORD_FLAG_PREFIX) }
                .take(3)

            val meta = buildList {
                if(totalTime > 0) add(totalTime.formatDuration())
                addAll(keywords)
            }

            if(meta.isNotEmpty()) Text(
                text = meta.joinToString(" · "),
                style = MaterialTheme.typography.labelMedium,
                color = LocalContentColor.current.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun noteColors(id: Int): Pair<Color, Color> {
    val colorScheme = MaterialTheme.colorScheme
    return when(abs(id) % 4) {
        0 -> colorScheme.surfaceContainerHigh to colorScheme.onSurface
        1 -> colorScheme.primaryContainer to colorScheme.onPrimaryContainer
        2 -> colorScheme.secondaryContainer to colorScheme.onSecondaryContainer
        else -> colorScheme.tertiaryContainer to colorScheme.onTertiaryContainer
    }
}
