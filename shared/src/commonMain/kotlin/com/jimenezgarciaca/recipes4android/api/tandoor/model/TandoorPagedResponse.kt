package com.jimenezgarciaca.recipes4android.api.tandoor.model

import kotlinx.serialization.Serializable

@Serializable
data class TandoorPagedResponse<T>(
    val count: Int,
    val next: String?,
    val results: List<T>
)