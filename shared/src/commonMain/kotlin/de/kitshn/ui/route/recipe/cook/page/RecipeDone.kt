package de.kitshn.ui.route.recipe.cook.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import de.kitshn.api.tandoor.model.recipe.TandoorRecipe
import de.kitshn.ui.theme.Typography
import kitshn.shared.generated.resources.Res
import kitshn.shared.generated.resources.recipe_cook_done_title
import org.jetbrains.compose.resources.stringResource

/**
 * Última página del modo cocina. Solo informativa: no registra nada en el servidor.
 */
@Composable
fun RouteRecipeCookPageDone(
    topPadding: Dp,
    recipe: TandoorRecipe,
    servings: Int
) {
    Box(
        Modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = topPadding, bottom = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AsyncImage(
                model = recipe.loadThumbnail(),
                contentDescription = recipe.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(24.dp))
            )

            Text(
                text = stringResource(Res.string.recipe_cook_done_title),
                modifier = Modifier.padding(16.dp),
                style = Typography().displaySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}
