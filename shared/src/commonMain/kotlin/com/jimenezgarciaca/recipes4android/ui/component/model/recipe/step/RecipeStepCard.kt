package com.jimenezgarciaca.recipes4android.ui.component.model.recipe.step

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorStep
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipe
import com.jimenezgarciaca.recipes4android.formatDuration
import com.jimenezgarciaca.recipes4android.ui.component.MarkdownRichTextWithTimerDetection
import com.jimenezgarciaca.recipes4android.ui.component.model.ingredient.IngredientsList
import com.jimenezgarciaca.recipes4android.ui.layout.ResponsiveSideBySideLayout
import com.jimenezgarciaca.recipes4android.ui.modifier.loadingPlaceHolder
import com.jimenezgarciaca.recipes4android.ui.state.ErrorLoadingSuccessState
import com.jimenezgarciaca.recipes4android.ui.theme.Typography
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_minute_min
import com.jimenezgarciaca.recipes4android.resources.common_step
import com.jimenezgarciaca.recipes4android.resources.lorem_ipsum_medium
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecipeStepCard(
    modifier: Modifier = Modifier,
    columnModifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null,
    colors: CardColors = CardDefaults.cardColors(),
    recipe: TandoorRecipe? = null,
    step: TandoorStep? = null,
    stepIndex: Int = 0,
    hideIngredients: Boolean = false,
    servingsFactor: Double,
    loadingState: ErrorLoadingSuccessState = ErrorLoadingSuccessState.SUCCESS,
    appendAction: @Composable () -> Unit = {},
    enableTickingOff: Boolean = false,
    showFractionalValues: Boolean,
    onClickRecipeLink: (recipe: TandoorRecipe) -> Unit,
    onOpenRecipeId: (recipeId: Int) -> Unit,
    onStartTimer: (fromSeconds: Int, toSeconds: Int, timerName: String) -> Unit
) {
    var showIngredientsTable by remember { mutableStateOf(false) }
    LaunchedEffect(step, hideIngredients) {
        if(step == null) return@LaunchedEffect
        showIngredientsTable = (step.ingredients.isNotEmpty()) &&
                (step.show_ingredients_table) &&
                (!hideIngredients)
    }

    Card(
        modifier = modifier,
        interactionSource = interactionSource,
        colors = colors,
        onClick = { }
    ) {
        val stepName = (step?.name ?: "").ifBlank {
            stringResource(
                Res.string.common_step,
                stepIndex + 1
            )
        }

        @Composable
        fun StepHeader() {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    modifier = Modifier
                        .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                        .loadingPlaceHolder(loadingState)
                        .weight(1f, false),
                    text = stepName,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = Typography().titleLarge
                )

                Row {
                    if(step != null && step.time > 0) AssistChip(
                        modifier = Modifier.padding(top = 8.dp, end = 16.dp),
                        onClick = {
                            onStartTimer(step.time * 60, step.time * 60, stepName)
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Rounded.Timer,
                                stringResource(Res.string.common_minute_min)
                            )
                        },
                        label = { Text(step.time.formatDuration()) }
                    )

                    appendAction()
                }
            }
        }

        @Composable
        fun Instructions() {
            MarkdownRichTextWithTimerDetection(
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .loadingPlaceHolder(loadingState),
                timerName = stepName,
                markdown = step?.instructionsWithTemplating(servingsFactor, showFractionalValues)
                    ?: stringResource(Res.string.lorem_ipsum_medium),
                onStartTimer = { fromSeconds, toSeconds, timerName ->
                    onStartTimer(fromSeconds, toSeconds, timerName)
                }
            )
        }

        Column(
            columnModifier
        ) {
            StepHeader()

            if(showIngredientsTable && step != null) {
                var disableSideBySideLayout by remember { mutableStateOf(false) }

                // ingredientes del paso antes que sus instrucciones (a la izquierda en
                // pantallas anchas, encima en el móvil)
                ResponsiveSideBySideLayout(
                    leftMinWidth = 300.dp,
                    leftMaxWidth = 500.dp,
                    rightMinWidth = 300.dp,
                    disable = disableSideBySideLayout,
                    leftLayout = {
                        Box(
                            Modifier.padding(8.dp)
                        ) {
                            IngredientsList(
                                list = step.ingredients,
                                factor = servingsFactor,
                                colors = ListItemDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                                ),
                                onNotEnoughSpace = {
                                    disableSideBySideLayout = true
                                },
                                enableTickingOff = enableTickingOff,
                                showFractionalValues = showFractionalValues,
                                onOpenRecipe = {
                                    onOpenRecipeId(it.id)
                                }
                            )
                        }
                    },
                    rightLayout = {
                        Instructions()
                    }
                )
            } else {
                Instructions()
            }

            if(step?.step_recipe != null) {
                RecipeStepRecipeLink(
                    modifier = Modifier.padding(16.dp),
                    step = step,
                    onClick = onClickRecipeLink
                )
            }
        }
    }
}