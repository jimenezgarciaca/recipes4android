package com.jimenezgarciaca.recipes4android.ui.view.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Copyright
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.launchWebsiteHandler
import com.jimenezgarciaca.recipes4android.platformDetails
import com.jimenezgarciaca.recipes4android.ui.component.buttons.BackButton
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsListItem
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsListItemPosition
import com.jimenezgarciaca.recipes4android.ui.view.ViewParameters
import com.jimenezgarciaca.recipes4android.shared.BuildConfig
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.about_based_on_description
import com.jimenezgarciaca.recipes4android.resources.about_based_on_label
import com.jimenezgarciaca.recipes4android.resources.app_name
import com.jimenezgarciaca.recipes4android.resources.common_version
import com.jimenezgarciaca.recipes4android.resources.github_mark
import com.jimenezgarciaca.recipes4android.resources.settings_section_about_label
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ViewSettingsAbout(
    p: ViewParameters
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(state = rememberTopAppBarState())

    val launchWebsite = launchWebsiteHandler()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = { BackButton(p.back) },
                title = { Text(stringResource(Res.string.settings_section_about_label)) },
                scrollBehavior = scrollBehavior
            )
        }
    ) { pv ->
        Column(
            modifier = Modifier
                .padding(pv)
        ) {
            LazyColumn(
                modifier = Modifier
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
            ) {
                item {
                    SettingsListItem(
                        position = SettingsListItemPosition.TOP,
                        label = { Text(stringResource(Res.string.app_name)) },
                        description = { Text("${stringResource(Res.string.common_version)} ${platformDetails.packageExtendedVersion}") },
                        icon = Icons.Rounded.Restaurant,
                        contentDescription = stringResource(Res.string.app_name)
                    )
                }

                item {
                    SettingsListItem(
                        position = SettingsListItemPosition.BETWEEN,
                        label = { Text("GitHub") },
                        description = { Text(BuildConfig.ABOUT_GITHUB) },
                        icon = vectorResource(Res.drawable.github_mark),
                        contentDescription = "GitHub",
                        onClick = {
                            launchWebsite(BuildConfig.ABOUT_GITHUB)
                        }
                    )
                }

                item {
                    SettingsListItem(
                        position = SettingsListItemPosition.BOTTOM,
                        label = { Text(stringResource(Res.string.about_based_on_label)) },
                        description = { Text(stringResource(Res.string.about_based_on_description)) },
                        icon = Icons.Rounded.Copyright,
                        contentDescription = stringResource(Res.string.about_based_on_label),
                        onClick = {
                            launchWebsite(BuildConfig.ABOUT_UPSTREAM)
                        }
                    )
                }
            }
        }
    }
}