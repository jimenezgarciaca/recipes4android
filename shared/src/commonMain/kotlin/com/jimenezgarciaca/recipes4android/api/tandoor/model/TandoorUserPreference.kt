package com.jimenezgarciaca.recipes4android.api.tandoor.model

import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorUser
import kotlinx.serialization.Serializable

@Serializable
data class TandoorUserPreference(
    val user: TandoorUser,
    val default_unit: String? = null
)