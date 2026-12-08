package com.jimenezgarciaca.recipes4android.api.tandoor.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

@Serializable
data class TandoorFood(
    val id: Int,
    val name: String,
    val plural_name: String? = null,
    val description: String? = null,
    val url: String? = null,
    val recipe: TandoorFoodRecipe? = null,
    val full_name: String? = null,
    val open_data_slug: String? = null,
    // marcado en Tandoor para no incluirlo en listas de la compra (sal, agua...)
    val ignore_shopping: Boolean = false
)

@Serializable
data class TandoorFoodProperty(
    val id: Long,
    val name: String = "",
    val description: String? = "",
    val unit: String? = "",
    val order: Long = 0L,
    val food_values: JsonObject? = null,
    val total_value: Double = 0.0,
)

@Serializable
data class TandoorFoodRecipe(
    val id: Int,
    val name: String = "",
    val url: String? = null
)