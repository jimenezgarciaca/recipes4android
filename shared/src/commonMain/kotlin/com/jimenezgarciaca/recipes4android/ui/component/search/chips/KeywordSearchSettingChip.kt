package com.jimenezgarciaca.recipes4android.ui.component.search.chips

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorClient
import com.jimenezgarciaca.recipes4android.ui.component.search.AdditionalSearchSettingsChipRowState
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsSwitchListItem
import com.jimenezgarciaca.recipes4android.ui.dialog.select.SelectMultipleKeywordsDialog
import com.jimenezgarciaca.recipes4android.ui.dialog.select.rememberSelectMultipleKeywordsDialogState
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.common_tags
import com.jimenezgarciaca.recipes4android.resources.search_keyword_including_all_description
import com.jimenezgarciaca.recipes4android.resources.search_keyword_including_all_label
import org.jetbrains.compose.resources.stringResource

@Composable
fun KeywordSearchSettingChip(
    client: TandoorClient,
    state: AdditionalSearchSettingsChipRowState
) {
    val selected = state.selectedKeywords.size > 0

    val dialogState = rememberSelectMultipleKeywordsDialogState()
    SelectMultipleKeywordsDialog(
        client = client,
        prepend = {
            SettingsSwitchListItem(
                modifier = Modifier.padding(bottom = 16.dp),
                label = {
                    Text(text = stringResource(Res.string.search_keyword_including_all_label))
                },
                description = {
                    Text(text = stringResource(Res.string.search_keyword_including_all_description))
                },
                icon = Icons.Rounded.AllInclusive,
                checked = state.keywordsAnd,
                contentDescription = ""
            ) {
                state.keywordsAnd = it
            }
        },
        hideKeywordCreation = true,
        state = dialogState
    ) {
        state.selectedKeywords.clear()
        state.selectedKeywords.addAll(it)

        state.update()
    }

    FilterChip(
        selected = selected,
        onClick = {
            dialogState.open(
                state.selectedKeywords
            )
        },
        label = {
            Text(stringResource(Res.string.common_tags) + if(selected) " (${state.selectedKeywords.size})" else "")
        }
    )
}