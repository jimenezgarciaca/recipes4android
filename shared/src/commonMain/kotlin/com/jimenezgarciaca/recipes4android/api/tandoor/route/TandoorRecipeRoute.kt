package com.jimenezgarciaca.recipes4android.api.tandoor.route

import androidx.compose.runtime.Composable
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.getObject
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorPagedResponse
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipe
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.toTFString
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_name
import com.jimenezgarciaca.recipes4android.resources.common_review
import com.jimenezgarciaca.recipes4android.resources.recipe_sorting_cooking_frequency
import com.jimenezgarciaca.recipes4android.resources.recipe_sorting_creation_date
import com.jimenezgarciaca.recipes4android.resources.recipe_sorting_last_cooked
import com.jimenezgarciaca.recipes4android.resources.recipe_sorting_last_viewed
import com.jimenezgarciaca.recipes4android.resources.recipe_sorting_relevance
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Serializable
enum class TandoorRecipeQueryParametersSortOrder(
    val id: String,
    val label: StringResource,
    private val symbol: String
) {
    RELEVANCE("score", Res.string.recipe_sorting_relevance, "1-9"),
    NEGATIVE_RELEVANCE("-score", Res.string.recipe_sorting_relevance, "9-1"),
    NAME("name", Res.string.common_name, "A-z"),
    NEGATIVE_NAME("-name", Res.string.common_name, "Z-a"),
    LAST_COOKED("lastcooked", Res.string.recipe_sorting_last_cooked, "↑"),
    NEGATIVE_LAST_COOKED("-lastcooked", Res.string.recipe_sorting_last_cooked, "↓"),
    RATING("rating", Res.string.common_review, "1-5"),
    NEGATIVE_RATING("-rating", Res.string.common_review, "5-1"),
    TIMES_COOKED("favorite", Res.string.recipe_sorting_cooking_frequency, "x-X"),
    NEGATIVE_TIMES_COOKED("-favorite", Res.string.recipe_sorting_cooking_frequency, "X-x"),
    DATE_CREATED("created_at", Res.string.recipe_sorting_creation_date, "↑"),
    NEGATIVE_DATE_CREATED("-created_at", Res.string.recipe_sorting_creation_date, "↓"),
    LAST_VIEWED("lastviewed", Res.string.recipe_sorting_last_viewed, "↑"),
    NEGATIVE_LAST_VIEWED("-lastviewed", Res.string.recipe_sorting_last_viewed, "↓");

    @Composable
    fun itemLabel(): String {
        return "${stringResource(this.label)} (${this.symbol})"
    }
}

@Serializable
data class TandoorRecipeQueryParameters(
    val query: String? = null,
    val new: Boolean? = null,
    val random: Boolean? = null,
    // filtros de colección: keywords=1&keywords=2 (o keywords_and=… si se exigen todas)
    val keywords: List<Int>? = null,
    val keywordsAnd: Boolean = false,
    val foods: List<Int>? = null,
    val foodsAnd: Boolean = false,
    val createdBy: TandoorUser? = null,
    val rating: Int? = null,
    var sortOrder: TandoorRecipeQueryParametersSortOrder? = null
)

class TandoorRecipeRoute(client: TandoorClient) : TandoorBaseRoute(client) {

    suspend fun retrieve(
        id: Int,
        cached: Boolean = false
    ): TandoorRecipe {
        if(cached) client.container.recipe[id]?.let { return it }

        val recipe = TandoorRecipe.parse(
            this.client,
            client.getObject("/recipe/${id}/").toString()
        )

        client.container.recipe[recipe.id] = recipe
        client.container.recipeOverview[recipe.id] = recipe.toOverview()
        return recipe
    }

    suspend fun list(
        parameters: TandoorRecipeQueryParameters,
        page: Int = 1,
        pageSize: Int? = null
    ): TandoorPagedResponse<TandoorRecipeOverview> {
        val response = listPage<TandoorRecipeOverview>(
            path = "recipe/",
            page = page,
            pageSize = pageSize,
            query = parameters.query,
            extraParams = buildExtraParams(parameters)
        )

        // populate with client and store
        response.results.forEach { cache(it) }

        return response
    }

    private fun buildExtraParams(parameters: TandoorRecipeQueryParameters): List<Pair<String, String?>> = buildList {
        parameters.new?.let { add("new" to it.toTFString()) }
        parameters.random?.let { add("random" to it.toTFString()) }
        parameters.rating?.let { add("rating" to it.toString()) }
        parameters.createdBy?.let { add("createdby" to it.id.toString()) }
        parameters.sortOrder?.let { add("sort_order" to it.id) }

        val keywordsParam = if(parameters.keywordsAnd) "keywords_and" else "keywords"
        parameters.keywords?.forEach { add(keywordsParam to it.toString()) }

        val foodsParam = if(parameters.foodsAnd) "foods_and" else "foods"
        parameters.foods?.forEach { add(foodsParam to it.toString()) }
    }

    private fun cache(recipe: TandoorRecipeOverview) {
        recipe.client = client
        client.container.recipeOverview[recipe.id] = recipe
    }

}