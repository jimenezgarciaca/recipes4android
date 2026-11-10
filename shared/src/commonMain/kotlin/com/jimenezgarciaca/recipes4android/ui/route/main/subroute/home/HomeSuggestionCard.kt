package com.jimenezgarciaca.recipes4android.ui.route.main.subroute.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalDining
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.formatDuration
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.action_cook
import com.jimenezgarciaca.recipes4android.resources.home_suggestion_label
import com.jimenezgarciaca.recipes4android.resources.home_suggestion_other
import com.jimenezgarciaca.recipes4android.ui.component.model.recipe.recipeShapeFor
import org.jetbrains.compose.resources.stringResource

/**
 * Receta al azar destacada al principio del inicio. La forma de fondo depende de la
 * receta y gira cada vez que cambia la sugerencia ([turns]).
 */
@Composable
fun HomeSuggestionCard(
    modifier: Modifier = Modifier,
    recipeOverview: TandoorRecipeOverview,
    turns: Int,
    onOpen: () -> Unit,
    onCook: () -> Unit,
    onShuffle: () -> Unit
) {
    val rotation by animateFloatAsState(
        targetValue = turns * 60f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessVeryLow
        ),
        label = "suggestionShapeRotation"
    )

    val decorationShape = recipeShapeFor(recipeOverview.id)
    val decorationColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)

    Surface(
        onClick = onOpen,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    ) {
        Column(
            Modifier
                .drawBehind {
                    val side = 220.dp.toPx()
                    translate(
                        left = size.width - side + 60.dp.toPx(),
                        top = -50.dp.toPx()
                    ) {
                        rotate(degrees = rotation, pivot = Offset(side / 2f, side / 2f)) {
                            drawOutline(
                                outline = decorationShape.createOutline(
                                    Size(side, side),
                                    layoutDirection,
                                    this
                                ),
                                color = decorationColor
                            )
                        }
                    }
                }
                .padding(20.dp)
        ) {
            Text(
                text = stringResource(Res.string.home_suggestion_label),
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = recipeOverview.name,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 32.dp)
            )

            val totalTime = recipeOverview.working_time + recipeOverview.waiting_time
            val meta = buildList {
                if(totalTime > 0) add(totalTime.formatDuration())
                if(recipeOverview.servings > 0) add(
                    "${recipeOverview.servings} ${recipeOverview.servings_text}".trim()
                )
            }.joinToString(" · ")

            if(meta.isNotEmpty()) Text(
                text = meta,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 6.dp)
            )

            Spacer(Modifier.height(16.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onCook,
                    contentPadding = ButtonDefaults.ButtonWithIconContentPadding
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalDining,
                        contentDescription = null,
                        modifier = Modifier.size(ButtonDefaults.IconSize)
                    )
                    Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                    Text(stringResource(Res.string.action_cook))
                }

                OutlinedIconButton(onClick = onShuffle) {
                    Icon(
                        imageVector = Icons.Rounded.Shuffle,
                        contentDescription = stringResource(Res.string.home_suggestion_other)
                    )
                }
            }
        }
    }
}
