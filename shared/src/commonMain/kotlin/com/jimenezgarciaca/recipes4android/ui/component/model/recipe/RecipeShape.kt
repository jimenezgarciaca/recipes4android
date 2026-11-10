package com.jimenezgarciaca.recipes4android.ui.component.model.recipe

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.APP_KEYWORD_FLAG_PREFIX
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.formatDuration
import kotlin.math.abs

private const val RECIPE_SHAPE_COUNT = 7

/**
 * Forma de Material 3 Expressive asociada de forma estable a una receta (por su id).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun recipeShapeFor(id: Int): Shape = when(abs(id) % RECIPE_SHAPE_COUNT) {
    0 -> MaterialShapes.Cookie9Sided.toShape()
    1 -> MaterialShapes.Clover4Leaf.toShape()
    2 -> MaterialShapes.Sunny.toShape()
    3 -> MaterialShapes.Arch.toShape()
    4 -> MaterialShapes.Cookie6Sided.toShape()
    5 -> MaterialShapes.Gem.toShape()
    else -> MaterialShapes.Square.toShape()
}

/**
 * Pareja de colores (contenedor, contenido) de la paleta dinámica asociada a una receta.
 * 3 colores y 7 formas: la combinación se repite cada 21 recetas consecutivas.
 */
@Composable
fun recipeColorsFor(id: Int): Pair<Color, Color> {
    val colorScheme = MaterialTheme.colorScheme
    return when(abs(id) % 3) {
        0 -> colorScheme.primaryContainer to colorScheme.onPrimaryContainer
        1 -> colorScheme.secondaryContainer to colorScheme.onSecondaryContainer
        else -> colorScheme.tertiaryContainer to colorScheme.onTertiaryContainer
    }
}

fun TandoorRecipeOverview.initial(): String =
    name.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "·"

/**
 * Línea secundaria de una receta: tiempo total y hasta [maxKeywords] palabras clave.
 */
@Composable
fun TandoorRecipeOverview.metaLine(maxKeywords: Int = 2): String {
    val totalTime = working_time + waiting_time
    val keywordLabels = keywords
        .map { it.label }
        .filterNot { it.startsWith(APP_KEYWORD_FLAG_PREFIX) }
        .take(maxKeywords)

    return buildList {
        if(totalTime > 0) add(totalTime.formatDuration())
        addAll(keywordLabels)
    }.joinToString(" · ")
}

/**
 * Inicial de la receta sobre su forma. Al pulsar, la forma gira y se encoge un poco.
 */
@Composable
fun RecipeShapeAvatar(
    recipeOverview: TandoorRecipeOverview,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    pressed: Boolean = false
) {
    val (containerColor, contentColor) = recipeColorsFor(recipeOverview.id)
    val shape = recipeShapeFor(recipeOverview.id)

    val rotation by animateFloatAsState(
        targetValue = if(pressed) 45f else 0f,
        label = "recipeShapeRotation"
    )
    val scale by animateFloatAsState(
        targetValue = if(pressed) 0.88f else 1f,
        label = "recipeShapeScale"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer {
                    rotationZ = rotation
                    scaleX = scale
                    scaleY = scale
                }
                .background(containerColor, shape)
        )

        Text(
            text = recipeOverview.initial(),
            color = contentColor,
            style = MaterialTheme.typography.titleMedium
        )
    }
}
