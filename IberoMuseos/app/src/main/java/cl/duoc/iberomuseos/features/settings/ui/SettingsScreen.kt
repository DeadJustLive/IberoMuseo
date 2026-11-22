// @pca:start
// @id(settings.screen)
// @kind(component)
// @limit(lines: 235)
// @contract(composable: SettingsScreen(uiState, actions, showResetDialog, activeDialog, onDismissDialog, modifier)
// @relates(settings.uistate)
// @relates(settings.profilecard)
// @relates(settings.accountgroup)
// @relates(settings.preferencesgroup)
// @relates(settings.debugcard)
// @relates(settings.aboutgroup)
// @relates(settings.resetdialog)
// @relates(settings.logoutdialog)
// @relates(settings.editprofiledialog)
// @relates(settings.personaldatadialog)
// @relates(settings.synccachedialog)
// @relates(settings.unitsdialog)
// @relates(settings.privacydialog)
// @relates(settings.aboutdialog)
// @relates(settings.group)
// @relates(settings.row)
// @relates(feature.shell.destination)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Pantalla stateless de Ajustes: perfil, cuenta, preferencias, debug, legal, reseteo y modales funcionales)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.settings.model.BackendDiagnosticsState
import cl.duoc.iberomuseos.features.settings.model.SettingsActiveDialog
import cl.duoc.iberomuseos.features.settings.model.SettingsLanguageOption
import cl.duoc.iberomuseos.features.settings.model.UnitSystem
import cl.duoc.iberomuseos.features.settings.ui.components.AboutAppDialog
import cl.duoc.iberomuseos.features.settings.ui.components.BackendDiagnosticsDialog
import cl.duoc.iberomuseos.features.settings.ui.components.EditProfileDialog
import cl.duoc.iberomuseos.features.settings.ui.components.LogoutConfirmDialog
import cl.duoc.iberomuseos.features.settings.ui.components.PersonalDataDialog
import cl.duoc.iberomuseos.features.settings.ui.components.PrivacyPolicyDialog
import cl.duoc.iberomuseos.features.settings.ui.components.ResetDataDialog
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsAboutGroup
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsAccountGroup
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsDebugCard
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsGroup
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsPreferencesGroup
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsProfileCard
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsRow
import cl.duoc.iberomuseos.features.settings.ui.components.SyncCacheDialog
import cl.duoc.iberomuseos.features.settings.ui.components.UnitsDialog
import cl.duoc.iberomuseos.features.shell.navigation.Destination

data class SettingsActions(
    val onNotificationsChange: (Boolean) -> Unit,
    val onNavigateTo: (Destination) -> Unit,
    val onEditProfile: () -> Unit,
    val onPersonalData: () -> Unit = {},
    val onSyncCache: () -> Unit,
    val onUnitsClick: () -> Unit = {},
    val onPrivacyClick: () -> Unit = {},
    val onAboutClick: () -> Unit = {},
    val onOpenDebugPanel: () -> Unit,
    val onOpenBackendDiagnostics: () -> Unit = {},
    val onRefreshBackendDiagnostics: () -> Unit = {},
    val onResetRequest: () -> Unit,
    val onResetConfirm: () -> Unit,
    val onResetDismiss: () -> Unit,
    val onLogoutRequest: () -> Unit = {},
    val onLogoutConfirm: () -> Unit = {},
    val onLanguageChange: (SettingsLanguageOption) -> Unit = {},
    val onSaveProfile: (name: String, role: String, email: String, phone: String) -> Unit = { _, _, _, _ -> },
    val onSavePersonalData: (street: String, number: String, city: String, region: String, phone: String) -> Unit = { _, _, _, _, _ -> },
    val onSelectUnitSystem: (UnitSystem) -> Unit = {},
)

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    actions: SettingsActions,
    backendDiagnostics: BackendDiagnosticsState = BackendDiagnosticsState(),
    showResetDialog: Boolean = false,
    activeDialog: SettingsActiveDialog? = if (showResetDialog) SettingsActiveDialog.RESET_DATA else null,
    onDismissDialog: () -> Unit = actions.onResetDismiss,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item(key = "profile") {
            SettingsProfileCard(profile = uiState.profile, onEditProfile = actions.onEditProfile)
        }
        item(key = "account") {
            SettingsAccountGroup(
                onNavigateTo = actions.onNavigateTo,
                onPersonalDataClick = actions.onPersonalData,
            )
        }
        item(key = "preferences") {
            SettingsPreferencesGroup(
                notificationsEnabled = uiState.notificationsEnabled,
                onNotificationsChange = actions.onNotificationsChange,
                onSyncCache = actions.onSyncCache,
                unitSystem = uiState.unitSystem,
                onUnitsClick = actions.onUnitsClick,
                selectedLanguage = uiState.selectedLanguage,
                onLanguageChange = actions.onLanguageChange,
            )
        }
        item(key = "shipping") {
            SettingsGroup(title = "Herramientas Docentes") {
                SettingsRow(
                    icon = MuseoIcons.TruckShipping,
                    title = "Calculadora de Fletes (Modo Libre / Docente)",
                    description = "Simulador de envíos independiente Starken, Chilexpress y DHL (Rúbrica US-11..13)",
                    onClick = { actions.onNavigateTo(Destination.SHIPPING) },
                )
            }
        }
        item(key = "connectivity") {
            SettingsGroup(title = "Conectividad y Base de Datos") {
                SettingsRow(
                    icon = MuseoIcons.Refresh,
                    title = "Estado de Backend y Base de Datos",
                    description = "Prueba conexión real con Gateway (${backendDiagnostics.gatewayUrl}), microservicios y BD",
                    onClick = actions.onOpenBackendDiagnostics,
                )
            }
        }
        if (uiState.isDebugBuild) {
            item(key = "debug") {
                SettingsGroup(title = stringResource(R.string.settings_group_debug)) {
                    SettingsDebugCard(
                        onOpenDebugPanel = actions.onOpenDebugPanel,
                        onOpenBackendDiagnostics = actions.onOpenBackendDiagnostics,
                    )
                }
            }
        }
        item(key = "about") {
            SettingsAboutGroup(
                buildLabel = uiState.buildLabel,
                appVersion = uiState.appVersion,
                onPrivacyClick = actions.onPrivacyClick,
                onAboutClick = actions.onAboutClick,
            )
        }
        item(key = "reset") {
            OutlinedButton(
                onClick = actions.onResetRequest,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Text(text = stringResource(R.string.settings_reset))
            }
        }
        item(key = "logout") {
            OutlinedButton(
                onClick = actions.onLogoutRequest,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            ) {
                Icon(
                    imageVector = MuseoIcons.Logout,
                    contentDescription = null,
                    modifier = Modifier.padding(end = spacing.xs),
                )
                Text(text = stringResource(R.string.settings_logout))
            }
        }
        item(key = "footer") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FooterNote(text = stringResource(R.string.settings_footer_org))
                FooterNote(text = stringResource(R.string.settings_footer_legal))
            }
        }
    }

    when (activeDialog) {
        SettingsActiveDialog.EDIT_PROFILE -> EditProfileDialog(
            profile = uiState.profile,
            onSave = actions.onSaveProfile,
            onDismiss = onDismissDialog,
        )
        SettingsActiveDialog.PERSONAL_DATA -> PersonalDataDialog(
            data = uiState.shippingData,
            onSave = actions.onSavePersonalData,
            onDismiss = onDismissDialog,
        )
        SettingsActiveDialog.SYNC_CACHE -> SyncCacheDialog(onDismiss = onDismissDialog)
        SettingsActiveDialog.UNITS -> UnitsDialog(
            selectedUnit = uiState.unitSystem,
            onSelectUnit = actions.onSelectUnitSystem,
            onDismiss = onDismissDialog,
        )
        SettingsActiveDialog.PRIVACY -> PrivacyPolicyDialog(onDismiss = onDismissDialog)
        SettingsActiveDialog.ABOUT -> AboutAppDialog(
            appVersion = uiState.appVersion,
            buildLabel = uiState.buildLabel,
            isDebug = uiState.isDebugBuild,
            onDismiss = onDismissDialog,
        )
        SettingsActiveDialog.RESET_DATA -> ResetDataDialog(
            onConfirm = actions.onResetConfirm,
            onDismiss = actions.onResetDismiss,
        )
        SettingsActiveDialog.LOGOUT -> LogoutConfirmDialog(
            onConfirm = actions.onLogoutConfirm,
            onDismiss = onDismissDialog,
        )
        SettingsActiveDialog.BACKEND_DIAGNOSTICS -> BackendDiagnosticsDialog(
            state = backendDiagnostics,
            onRefresh = actions.onRefreshBackendDiagnostics,
            onDismiss = onDismissDialog,
        )
        null -> Unit
    }
}

@Composable
private fun FooterNote(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.outline,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}
