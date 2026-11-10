@file:OptIn(ExperimentalTime::class)

package com.jimenezgarciaca.recipes4android.ui.component.search

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorFood
import com.jimenezgarciaca.recipes4android.api.tandoor.model.TandoorKeyword
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorRecipeQueryParametersSortOrder
import com.jimenezgarciaca.recipes4android.api.tandoor.route.TandoorUser
import com.jimenezgarciaca.recipes4android.ui.component.search.chips.FoodSearchSettingChip
import com.jimenezgarciaca.recipes4android.ui.component.search.chips.KeywordSearchSettingChip
import com.jimenezgarciaca.recipes4android.ui.component.search.chips.MinimumRatingSearchSettingChip
import com.jimenezgarciaca.recipes4android.ui.component.search.chips.NewSearchSettingChip
import com.jimenezgarciaca.recipes4android.ui.component.search.chips.RandomSearchSettingChip
import com.jimenezgarciaca.recipes4android.ui.component.search.chips.SortingSearchSettingChip
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class AdditionalSearchSettingsChipRowState {

    var updateState by mutableLongStateOf(0L)
    fun update() {
        updateState = Clock.System.now().toEpochMilliseconds()
    }

    var sortOrder by mutableStateOf<TandoorRecipeQueryParametersSortOrder?>(null)

    val selectedKeywords = mutableStateListOf<TandoorKeyword>()
    val selectedFoods = mutableStateListOf<TandoorFood>()

    var keywordsAnd by mutableStateOf(true)
    var foodsAnd by mutableStateOf(true)

    var createdBy by mutableStateOf<TandoorUser?>(null)

    var minimumRating by mutableStateOf<Int?>(null)

    var random by mutableStateOf(false)
    var new by mutableStateOf(false)

    fun reset() {
        sortOrder = null
        selectedKeywords.clear()
        selectedFoods.clear()
        keywordsAnd = true
        foodsAnd = true
        createdBy = null
        minimumRating = null
        random = false
        new = false

        update()
    }

}

@Composable
fun AdditionalSearchSettingsChipRow(
    client: TandoorClient,
    state: AdditionalSearchSettingsChipRowState
) {
    val scrollState = rememberScrollState()

    Row(
        Modifier
            .horizontalScroll(scrollState)
            .padding(top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Spacer(Modifier.width(8.dp))

        SortingSearchSettingChip(state = state)

        Spacer(Modifier.width(8.dp))

        MinimumRatingSearchSettingChip(state = state)
        KeywordSearchSettingChip(client = client, state = state)
        FoodSearchSettingChip(state = state)
        NewSearchSettingChip(state = state)
        RandomSearchSettingChip(state = state)

        Spacer(Modifier.width(8.dp))
    }
}