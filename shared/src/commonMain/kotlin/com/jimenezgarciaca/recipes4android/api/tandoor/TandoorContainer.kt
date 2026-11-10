package com.jimenezgarciaca.recipes4android.api.tandoor

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorFood
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeyword
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeywordOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorRecipeBook
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorRecipeBookEntry
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorUnit
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipe
import com.jimenezgarciaca.recipes4android.api.tandoor.model.recipe.TandoorRecipeOverview
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorServerSettings

class TandoorContainer(
    val client: TandoorClient
) {

    var serverSettings by mutableStateOf<TandoorServerSettings?>(null)

    val keywordOverview = mutableStateMapOf<Int, TandoorKeywordOverview?>()
    val keyword = mutableStateMapOf<Int, TandoorKeyword?>()
    val keywordByName = mutableStateMapOf<String, TandoorKeyword?>()

    val recipeBook = mutableStateMapOf<Int, TandoorRecipeBook>()
    val recipeBookEntry = mutableStateMapOf<Int, TandoorRecipeBookEntry>()

    val food = mutableStateMapOf<Int, TandoorFood?>()
    val foodByName = mutableStateMapOf<String, TandoorFood?>()

    val recipeOverview = mutableStateMapOf<Int, TandoorRecipeOverview?>()
    val recipe = mutableStateMapOf<Int, TandoorRecipe?>()

    val unit = mutableStateMapOf<Int, TandoorUnit?>()
    val unitByName = mutableStateMapOf<String, TandoorUnit?>()

}