package com.jimenezgarciaca.recipes4android.ui.component.model.recipe.step

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.material3.Icon
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.Icons
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorStep
import com.jimenezgarciaca.recipes4android.ui.theme.Typography
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_ingredients
import org.jetbrains.compose.resources.stringResource

@Composable
fun RecipeStepIndicatorFinishItem(
    selected: Boolean,
    width: Dp,
    bottomPadding: Dp,
    onClick: () -> Unit
) {
    RecipeStepIndicatorItem(
        {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "\uD83C\uDFC1",
                    style = Typography().headlineSmall
                )
            }
        },
        selected = selected,
        modifier = Modifier.width(width),
        bottomPadding = bottomPadding
    ) {
        onClick()
    }
}

@Composable
fun RecipeStepIndicatorIntItem(
    item: Int,
    selected: Boolean,
    width: Dp,
    bottomPadding: Dp,
    onClick: () -> Unit
) {
    RecipeStepIndicatorItem(
        {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = item.toString(),
                    style = Typography().headlineSmall
                )
            }
        },
        selected = selected,
        modifier = Modifier.width(width),
        bottomPadding = bottomPadding
    ) {
        onClick()
    }
}

@Composable
fun RecipeStepIndicatorTextItem(
    text: String,
    selected: Boolean,
    minWidth: Dp,
    maxWidth: Dp,
    bottomPadding: Dp,
    onClick: () -> Unit
) {
    RecipeStepIndicatorItem(
        {
            Box(
                modifier = Modifier.widthIn(
                    min = minWidth,
                    max = maxWidth
                ).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                    style = Typography().titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        selected = selected,
        modifier = Modifier.widthIn(
            min = minWidth,
            max = maxWidth
        ),
        bottomPadding = bottomPadding
    ) {
        onClick()
    }
}

@Composable
fun RecipeStepIndicatorItem(
    content: @Composable () -> Unit,
    selected: Boolean,
    modifier: Modifier,
    bottomPadding: Dp,
    onClick: () -> Unit
) {
    val backgroundColor =
        if(selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
    val contentColor =
        if(selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer

    Surface(
        modifier
            .height(48.dp + bottomPadding)
            .clickable { onClick() },
        color = backgroundColor,
        contentColor = contentColor
    ) {
        Box(
            Modifier.padding(bottom = bottomPadding)
        ) {
            Box(
                Modifier.height(48.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
fun RecipeStepIndicatorIngredientsItem(
    selected: Boolean,
    width: Dp,
    bottomPadding: Dp,
    onClick: () -> Unit
) {
    RecipeStepIndicatorItem(
        {
            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.List,
                    contentDescription = stringResource(Res.string.common_ingredients)
                )
            }
        },
        selected = selected,
        modifier = Modifier.width(width),
        bottomPadding = bottomPadding
    ) {
        onClick()
    }
}

/**
 * Indicador de páginas del modo cocina. Con [includeIngredientsIndicator], la página 0
 * es la de ingredientes y los pasos empiezan en la 1.
 */
@Composable
fun RecipeStepIndicator(
    steps: List<TandoorStep>,
    selected: Int,
    includeFinishIndicator: Boolean,
    bottomPadding: Dp,
    includeIngredientsIndicator: Boolean = false,
    onClick: (item: Int) -> Unit
) {
    val lazyRowState = rememberLazyListState()
    LaunchedEffect(selected) { lazyRowState.animateScrollToItem(selected) }

    val offset = if(includeIngredientsIndicator) 1 else 0
    val mCount = steps.size + offset + (if(includeFinishIndicator) 1 else 0)

    BoxWithConstraints {
        val minWidth = (this.maxWidth / mCount).coerceAtLeast(64.dp)
        val maxWidth = (this.maxWidth / 3).coerceAtMost(256.dp)

        LazyRow(
            Modifier
                .fillMaxWidth(),
            state = lazyRowState
        ) {
            if(includeIngredientsIndicator) item {
                RecipeStepIndicatorIngredientsItem(
                    selected = true,
                    width = minWidth,
                    bottomPadding = bottomPadding
                ) {
                    onClick(0)
                }
            }

            items(steps.size) {
                val step = steps[it]
                val page = it + offset

                if(step.name.isNotBlank()) {
                    RecipeStepIndicatorTextItem(
                        text = step.name,
                        selected = page <= selected,
                        minWidth = minWidth,
                        maxWidth = if(minWidth > maxWidth) minWidth else maxWidth,
                        bottomPadding = bottomPadding
                    ) {
                        onClick(page)
                    }
                } else {
                    RecipeStepIndicatorIntItem(
                        item = it + 1,
                        selected = page <= selected,
                        width = minWidth,
                        bottomPadding = bottomPadding
                    ) {
                        onClick(page)
                    }
                }
            }

            if(includeFinishIndicator) item {
                RecipeStepIndicatorFinishItem(
                    selected = selected == steps.size + offset,
                    width = minWidth,
                    bottomPadding = bottomPadding
                ) {
                    onClick(steps.size + offset)
                }
            }
        }
    }
}