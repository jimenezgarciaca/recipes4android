package com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe

import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorStep
import kotlinx.serialization.Serializable

@Serializable
data class TandoorStepRecipeData(
    val id: Int,
    val name: String,
    val steps: List<TandoorStep>
)