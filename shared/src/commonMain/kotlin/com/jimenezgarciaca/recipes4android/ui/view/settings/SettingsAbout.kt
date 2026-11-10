package com.jimenezgarciaca.recipes4android.ui.view.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Copyright
import androidx.compose.material3.Badge
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import com.mikepenz.aboutlibraries.ui.compose.produceLibraries
import com.mikepenz.aboutlibraries.ui.compose.util.author
import com.jimenezgarciaca.recipes4android.launchWebsiteHandler
import com.jimenezgarciaca.recipes4android.platformDetails
import com.jimenezgarciaca.recipes4android.ui.component.buttons.BackButton
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsListItem
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsListItemPosition
import com.jimenezgarciaca.recipes4android.ui.dialog.AboutLibraryBottomSheet
import com.jimenezgarciaca.recipes4android.ui.dialog.rememberAboutLibraryBottomSheetState
import com.jimenezgarciaca.recipes4android.ui.theme.Typography
import com.jimenezgarciaca.recipes4android.ui.view.ViewParameters
import com.jimenezgarciaca.recipes4android.shared.BuildConfig
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.about_licenses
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
    val uriHandler = LocalUriHandler.current

    val libs by produceLibraries {
        Res.readBytes("files/aboutlibraries.json").decodeToString()
    }

    val aboutLibraryBottomSheetState = rememberAboutLibraryBottomSheetState()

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
                        position = SettingsListItemPosition.SINGULAR,
                        label = { Text(stringResource(Res.string.app_name)) },
                        description = { Text("${stringResource(Res.string.common_version)} ${platformDetails.packageExtendedVersion}") },
                        icon = Icons.Rounded.Restaurant,
                        contentDescription = stringResource(Res.string.app_name)
                    )
                }

                item {
                    Spacer(Modifier.height(16.dp))
                }

                item {
                    SettingsListItem(
                        position = SettingsListItemPosition.TOP,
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

                item {
                    Spacer(Modifier.height(16.dp))
                }

                item {
                    SettingsListItem(
                        position = SettingsListItemPosition.TOP,
                        label = { Text(stringResource(Res.string.about_licenses)) },
                        icon = Icons.Rounded.Description,
                        contentDescription = stringResource(Res.string.about_licenses)
                    )
                }

                items(libs?.libraries?.size ?: 0) {
                    val library = libs!!.libraries[it]

                    SettingsListItem(
                        position = when(it) {
                            (libs?.libraries?.size ?: 0) - 1 -> SettingsListItemPosition.BOTTOM
                            else -> SettingsListItemPosition.BETWEEN
                        },
                        overlineContent = { Text(library.author) },
                        label = { Text(library.name) },
                        description = {
                            FlowRow(
                                Modifier.padding(top = 8.dp)
                            ) {
                                library.licenses.forEach {
                                    Badge(
                                        containerColor = if(library.openSource)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.tertiaryContainer,
                                        contentColor = if(library.openSource)
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        else
                                            MaterialTheme.colorScheme.onTertiaryContainer
                                    ) {
                                        Text(
                                            text = it.name
                                        )
                                    }
                                }
                            }
                        },
                        trailingContent = {
                            Text(
                                library.artifactVersion ?: "",
                                style = Typography().labelMedium
                            )
                        },
                        contentDescription = library.name,
                        onClick = { aboutLibraryBottomSheetState.open(library) }
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }

    AboutLibraryBottomSheet(state = aboutLibraryBottomSheetState)
}