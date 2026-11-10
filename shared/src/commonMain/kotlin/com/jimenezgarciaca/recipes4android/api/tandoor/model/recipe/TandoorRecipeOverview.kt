package com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe

import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeywordOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorUser
import com.jimenezgarciaca.recipes4android.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

@Serializable
class TandoorRecipeOverview(
    val id: Int,
    // lower than 128 characters
    val name: String,
    // lower than 512 characters
    val description: String? = null,
    // url to an image
    val image: String? = null,
    val keywords: List<TandoorKeywordOverview>,
    val working_time: Int,
    val waiting_time: Int,
    val created_by: TandoorUser? = null,
    val created_at: String,
    val updated_at: String,
    val internal: Boolean,
    val servings: Int,
    // lower or equal than 32 characters
    val servings_text: String,
    val rating: Double? = null,
    val last_cooked: String? = null,
    val new: Boolean? = false,
    val recent: String? = null
) {

    @Transient
    var client: TandoorClient? = null

    companion object {
        fun parse(client: TandoorClient, data: JsonObject): TandoorRecipeOverview {
            val obj = json.decodeFromJsonElement<TandoorRecipeOverview>(data)
            obj.client = client
            return obj
        }
    }

}