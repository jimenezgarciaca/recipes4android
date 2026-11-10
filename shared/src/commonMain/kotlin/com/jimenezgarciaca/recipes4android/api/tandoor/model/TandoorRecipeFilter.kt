package com.jimenezgarciaca.recipes4android.api.tandoor.model

import kotlinx.serialization.Serializable

@Serializable
data class TandoorRecipeFilter(
    val id: Int,
    val name: String
)