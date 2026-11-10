package com.jimenezgarciaca.recipes4android.ui.view.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Web
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.jimenezgarciaca.recipes4android.api.tandoor.TandoorRequestState
import com.jimenezgarciaca.recipes4android.closeAppHandler
import com.jimenezgarciaca.recipes4android.launchWebsiteHandler
import com.jimenezgarciaca.recipes4android.ui.component.buttons.BackButton
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsListItem
import com.jimenezgarciaca.recipes4android.ui.component.settings.SettingsListItemPosition
import com.jimenezgarciaca.recipes4android.ui.dialog.version.TandoorServerVersionCompatibilityDialog
import com.jimenezgarciaca.recipes4android.ui.view.ViewParameters
import com.jimenezgarciaca.recipes4android.utils.ClientCertificateData
import com.jimenezgarciaca.recipes4android.utils.rememberClientCertificateSelector
import com.jimenezgarciaca.recipes4android.version.TandoorServerVersionCompatibility
import com.jimenezgarciaca.recipes4android.resources.Res
import com.jimenezgarciaca.recipes4android.resources.action_sign_out
import com.jimenezgarciaca.recipes4android.resources.action_sign_out_description
import com.jimenezgarciaca.recipes4android.resources.common_account
import com.jimenezgarciaca.recipes4android.resources.common_instance_url
import com.jimenezgarciaca.recipes4android.resources.common_unknown
import com.jimenezgarciaca.recipes4android.resources.common_version
import com.jimenezgarciaca.recipes4android.resources.action_abort
import com.jimenezgarciaca.recipes4android.resources.action_remove
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_label
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_mtls_description_none
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_mtls_description_pkcs12
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_mtls_label
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_mtls_remove
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_mtls_remove_dialog_description
import com.jimenezgarciaca.recipes4android.resources.settings_section_server_mtls_remove_dialog_title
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

    // certificado de cliente (mTLS)
    val credentials = p.vm.tandoorClient?.credentials
    val mtlsCertificateAlias = credentials?.mtlsCertificateAlias
    val mtlsCertificateData = credentials?.mtlsCertificateData
    val isMtlsConfigured = mtlsCertificateAlias != null || mtlsCertificateData != null
    var showMtlsRemoveDialog by remember { mutableStateOf(false) }
    val certificateSelector = rememberClientCertificateSelector()

    fun applyMtlsCert(data: ClientCertificateData) {
        val creds = p.vm.tandoorClient?.credentials ?: return
        p.vm.updateCredentials(
            creds.copy(
                mtlsCertificateAlias = data.alias,
                mtlsCertificateData = data.pkcs12DataBase64,
                mtlsCertificatePassword = data.pkcs12Password,
            )
        )
    }

    fun removeMtlsCert() {
        val creds = p.vm.tandoorClient?.credentials ?: return
        p.vm.updateCredentials(
            creds.copy(
                mtlsCertificateAlias = null,
                mtlsCertificateData = null,
                mtlsCertificatePassword = null,
            )
        )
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

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = { BackButton(p.back) },
                title = { Text(stringResource(Res.string.settings_section_server_label)) },
                scrollBehavior = scrollBehavior
            )
        }
    ) {
        LazyColumn(
            modifier = Modifier
                .padding(it)
                .nestedScroll(scrollBehavior.nestedScrollConnection),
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
                            position = if(isMtlsConfigured) SettingsListItemPosition.TOP else SettingsListItemPosition.SINGULAR,
                            label = { Text(stringResource(Res.string.settings_section_server_mtls_label)) },
                            description = {
                                Text(
                                    when {
                                        mtlsCertificateAlias != null -> mtlsCertificateAlias
                                        mtlsCertificateData != null -> stringResource(Res.string.settings_section_server_mtls_description_pkcs12)
                                        else -> stringResource(Res.string.settings_section_server_mtls_description_none)
                                    }
                                )
                            },
                            icon = Icons.Rounded.Security,
                            contentDescription = stringResource(Res.string.settings_section_server_mtls_label)
                        ) {
                            certificateSelector.selectCertificate { data ->
                                if(data != null) applyMtlsCert(data)
                            }
                        }
                    }

                    if(isMtlsConfigured) item {
                        SettingsListItem(
                            position = SettingsListItemPosition.BOTTOM,
                            label = { Text(stringResource(Res.string.settings_section_server_mtls_remove)) },
                            icon = Icons.Rounded.Delete,
                            contentDescription = stringResource(Res.string.settings_section_server_mtls_remove)
                        ) {
                            showMtlsRemoveDialog = true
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

        TandoorServerVersionCompatibilityDialog(
            vm = p.vm,
            shown = showVersionCompatibilityBottomSheet,
            autoDisplay = false
        ) {
            showVersionCompatibilityBottomSheet = false
        }

        if(showMtlsRemoveDialog) AlertDialog(
            onDismissRequest = { showMtlsRemoveDialog = false },
            icon = { Icon(Icons.Rounded.Delete, null) },
            title = { Text(stringResource(Res.string.settings_section_server_mtls_remove_dialog_title)) },
            text = { Text(stringResource(Res.string.settings_section_server_mtls_remove_dialog_description)) },
            confirmButton = {
                Button(onClick = {
                    showMtlsRemoveDialog = false
                    removeMtlsCert()
                }) { Text(stringResource(Res.string.action_remove)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    showMtlsRemoveDialog = false
                }) { Text(stringResource(Res.string.action_abort)) }
            }
        )
    }
}