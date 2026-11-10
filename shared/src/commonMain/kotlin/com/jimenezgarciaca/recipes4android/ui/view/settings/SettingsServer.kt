package com.jimenezgarciaca.recipes4android.ui.view.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.dp
import com.jimenezgarciaca.recipes4android.BackHandler
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestState
import com.jimenezgarciaca.recipes4android.closeAppHandler
import com.jimenezgarciaca.recipes4android.launchWebsiteHandler
import com.jimenezgarciaca.recipes4android.ui.component.buttons.BackButton
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsListItem
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsListItemPosition
import com.jimenezgarciaca.recipes4android.ui.dialog.version.TandoorServerVersionCompatibilityDialog
import com.jimenezgarciaca.recipes4android.ui.view.ViewParameters
import com.jimenezgarciaca.recipes4android.version.TandoorServerVersionCompatibility
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.action_sign_out
import com.jimenezgarciaca.recipes4android.resources.action_sign_out_description
import com.jimenezgarciaca.recipes4android.resources.common_account
import com.jimenezgarciaca.recipes4android.resources.common_instance_url
import com.jimenezgarciaca.recipes4android.resources.common_unknown
import com.jimenezgarciaca.recipes4android.resources.common_version
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_advanced_description
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_advanced_label
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_label
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ViewSettingsServer(
    p: ViewParameters
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(state = rememberTopAppBarState())
    val coroutineScope = rememberCoroutineScope()

    val launchWebsiteHandler = launchWebsiteHandler()
    val closeAppHandler = closeAppHandler()

    val serverVersion = p.vm.tandoorClient?.container?.serverSettings?.version
    val compatibilityState =
        TandoorServerVersionCompatibility.getCompatibilityStateOfVersion(serverVersion ?: "")

    var showVersionCompatibilityBottomSheet by remember { mutableStateOf(false) }

    var showAdvancedSettings by remember { mutableStateOf(false) }

    val navigateBack: (() -> Unit)? = if (showAdvancedSettings) {
        { showAdvancedSettings = false }
    } else {
        p.back
    }

    LaunchedEffect(p.vm.tandoorClient) {
        TandoorRequestState().wrapRequest {
            val user = p.vm.tandoorClient?.user?.get()
            if (user != null) p.vm.uiState.userDisplayName = user.display_name
        }
        TandoorRequestState().wrapRequest {
            p.vm.tandoorClient?.serverSettings?.current()
        }
    }

    BackHandler(showAdvancedSettings) {
        showAdvancedSettings = false
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = { BackButton(navigateBack) },
                title = {
                    Text(
                        stringResource(
                            if (showAdvancedSettings) {
                                Res.string.settings_section_server_advanced_label
                            } else {
                                Res.string.settings_section_server_label
                            }
                        )
                    )
                },
                scrollBehavior = scrollBehavior
            )
        }
    ) {
        AnimatedContent(
            targetState = showAdvancedSettings,
            modifier = Modifier
                .padding(it)
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            transitionSpec = {
                if (targetState) {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left) + fadeIn() togetherWith
                            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left) + fadeOut()
                } else {
                    slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right) + fadeIn() togetherWith
                            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right) + fadeOut()
                }.using(SizeTransform(clip = false))
            },
            label = "server-settings-content"
        ) {
            if (it) {
                SettingsServerAdvancedContent(p)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)
                ) {
                    item {
                        SettingsListItem(
                            position = SettingsListItemPosition.TOP,
                            label = { Text(stringResource(Res.string.common_account)) },
                            description = {
                                Text(
                                    p.vm.uiState.userDisplayName.ifBlank {
                                        stringResource(Res.string.common_unknown)
                                    }
                                )
                            },
                            icon = Icons.Rounded.AccountCircle,
                            enabled = p.vm.uiState.userDisplayName.isNotBlank(),
                            contentDescription = stringResource(Res.string.common_account)
                        )
                    }

                    item {
                        SettingsListItem(
                            position = SettingsListItemPosition.BETWEEN,
                            label = { Text(stringResource(Res.string.common_instance_url)) },
                            description = {
                                Text(
                                    p.vm.tandoorClient?.credentials?.instanceUrl
                                        ?: stringResource(Res.string.common_unknown)
                                )
                            },
                            icon = Icons.Rounded.Web,
                            contentDescription = stringResource(Res.string.common_instance_url)
                        )
                    }

                    item {
                        SettingsListItem(
                            position = SettingsListItemPosition.BOTTOM,
                            label = { Text(stringResource(Res.string.common_version)) },
                            description = {
                                Text(
                                    serverVersion ?: stringResource(Res.string.common_unknown)
                                )
                            },
                            icon = Icons.Rounded.Numbers,
                            trailingContent = {
                                Icon(
                                    modifier = Modifier
                                        .padding(4.dp),
                                    imageVector = compatibilityState.icon,
                                    contentDescription = compatibilityState.label.toString(),
                                    tint = compatibilityState.iconTint()
                                )
                            },
                            containerColor = compatibilityState.tint().copy(alpha = 0.1f),
                            enabled = serverVersion != null,
                            contentDescription = stringResource(Res.string.common_version),
                        ) {
                            coroutineScope.launch {
                                showVersionCompatibilityBottomSheet = true
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(16.dp))
                    }

                    item {
                        SettingsListItem(
                            position = SettingsListItemPosition.SINGULAR,
                            label = { Text(stringResource(Res.string.settings_section_server_advanced_label)) },
                            description = { Text(stringResource(Res.string.settings_section_server_advanced_description)) },
                            icon = Icons.Rounded.Tune,
                            trailingContent = {
                                Icon(
                                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    null
                                )
                            },
                            contentDescription = stringResource(Res.string.settings_section_server_advanced_label)
                        ) {
                            showAdvancedSettings = true
                        }
                    }

                    item {
                        Spacer(Modifier.height(16.dp))
                    }

                    item {
                        SettingsListItem(
                            position = SettingsListItemPosition.SINGULAR,
                            label = { Text(stringResource(Res.string.action_sign_out)) },
                            description = { Text(stringResource(Res.string.action_sign_out_description)) },
                            icon = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = stringResource(Res.string.action_sign_out)
                        ) {
                            p.vm.signOut()
                            closeAppHandler()
                        }
                    }

                }
            }
        }

        TandoorServerVersionCompatibilityDialog(
            vm = p.vm,
            shown = showVersionCompatibilityBottomSheet,
            autoDisplay = false
        ) {
            showVersionCompatibilityBottomSheet = false
        }

    }
}