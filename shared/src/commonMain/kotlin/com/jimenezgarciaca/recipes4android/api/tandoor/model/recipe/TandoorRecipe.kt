package com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jimenezgarciaca.recipes4android.APP_KEYWORD_FLAG__HIDE_INGREDIENT_ALLOCATION_ACTION_CHIP
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorFoodProperty
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeyword
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorStep
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorUser
import com.jimenezgarciaca.recipes4android.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

@Serializable
class TandoorRecipe(
    var id: Int,
    // lower than 128 characters
    val name: String,
    // lower than 512 characters
    val description: String? = null,
    // url to an image
    val image: String? = null,
    val keywords: List<TandoorKeyword>,
    @SerialName("steps")
    val stepsRaw: JsonArray,
    val working_time: Int,
    val waiting_time: Int,
    val created_by: TandoorUser? = null,
    val created_at: String,
    val updated_at: String,
    val source_url: String? = null,
    val internal: Boolean,
    val show_ingredient_overview: Boolean = true,
    val properties: List<TandoorRecipeProperty>,
    @SerialName("food_properties")
    val foodPropertiesRaw: JsonObject,
    val servings: Int,
    // lower or equal than 32 characters
    val servings_text: String,
    val file_path: String = "",
    val private: Boolean = false,
    val rating: Double? = null,
    val last_cooked: String? = null,
    val new: Boolean = false,
    val recent: String? = null
) {

    var destroyed = false

    private var hideIngredientAllocationWarning by mutableStateOf(false)

    @Transient
    var steps = mutableListOf<TandoorStep>()

    @Transient
    var food_properties = mutableListOf<TandoorFoodProperty>()

    init {
        steps = json.decodeFromJsonElement(stepsRaw)
        hideIngredientAllocationWarning =
            keywords.firstOrNull { it.name == APP_KEYWORD_FLAG__HIDE_INGREDIENT_ALLOCATION_ACTION_CHIP } != null

        foodPropertiesRaw.values.forEach {
            food_properties.add(json.decodeFromJsonElement(it))
        }
    }

    @Transient
    var client: TandoorClient? = null

    suspend fun fetchSteps(): TandoorRecipe {
        val newRecipe = client!!.recipe.retrieve(id = id)
        steps.clear()
        steps.addAll(newRecipe.steps)
        return this
    }

    fun sortSteps(): List<TandoorStep> {
        if(steps.firstOrNull { it.order != 0 } == null) return steps

        return steps.toMutableList().apply {
            sortBy { it.order }
        }
    }

    fun toOverview(): TandoorRecipeOverview {
        val overview = json.decodeFromString<TandoorRecipeOverview>(json.encodeToString(this))
        overview.client = client
        return overview
    }

    fun getRelevantFoodProperties(): List<TandoorFoodProperty> {
        return food_properties.toMutableList().filter {
            (it.food_values?.size ?: 0) != 0
                    && it.total_value > 0.0
        }
    }

    fun getRelevantRecipeProperties(): List<TandoorRecipeProperty> {
        return properties.toMutableList().filter {
            it.property_amount > 0.0
        }
    }

    companion object {
        fun parse(client: TandoorClient, data: String): TandoorRecipe {
            val obj = json.decodeFromString<TandoorRecipe>(data)
            obj.client = client

            obj.steps.forEach { it.client = client }

            return obj
        }
    }

}