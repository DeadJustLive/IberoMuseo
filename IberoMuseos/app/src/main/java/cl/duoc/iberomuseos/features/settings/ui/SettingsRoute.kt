// @pca:start
// @id(settings.route)
// @kind(component)
// @limit(lines: 95)
// @contract(composable: SettingsRoute(onNavigateTo, onOpenDebugPanel, onLogout, modifier, viewModel)
// @relates(settings.viewmodel)
// @relates(settings.screen)
// @relates(settings.models)
// @relates(feature.shell.destination)
// @relates(data.local.session)
// @desc(Composable stateful de Ajustes: conecta el ViewModel, gobierna modales reactivos y delega en SettingsScreen)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.settings.model.SettingsActiveDialog
import cl.duoc.iberomuseos.features.settings.viewmodel.SettingsViewModel
import cl.duoc.iberomuseos.features.shell.navigation.Destination

@Composable
fun SettingsRoute(
    onNavigateTo: (Destination) -> Unit,
    onOpenDebugPanel: () -> Unit,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(),
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backendDiagnostics by viewModel.backendDiagnostics.collectAsStateWithLifecycle()
    val session by UserSessionStore.sessionFlow.collectAsStateWithLifecycle()
    var activeDialog by rememberSaveable { mutableStateOf<SettingsActiveDialog?>(null) }

    androidx.compose.runtime.LaunchedEffect(session) {
        viewModel.syncSession(session)
    }

    SettingsScreen(
        uiState = uiState,
        backendDiagnostics = backendDiagnostics,
        actions = SettingsActions(
            onNotificationsChange = viewModel::onNotificationsChange,
            onNavigateTo = onNavigateTo,
            onEditProfile = { activeDialog = SettingsActiveDialog.EDIT_PROFILE },
            onPersonalData = { activeDialog = SettingsActiveDialog.PERSONAL_DATA },
            onSyncCache = { activeDialog = SettingsActiveDialog.SYNC_CACHE },
            onUnitsClick = { activeDialog = SettingsActiveDialog.UNITS },
            onPrivacyClick = { activeDialog = SettingsActiveDialog.PRIVACY },
            onAboutClick = { activeDialog = SettingsActiveDialog.ABOUT },
            onOpenDebugPanel = onOpenDebugPanel,
            onOpenBackendDiagnostics = {
                activeDialog = SettingsActiveDialog.BACKEND_DIAGNOSTICS
                viewModel.checkBackendConnectivity()
            },
            onRefreshBackendDiagnostics = viewModel::checkBackendConnectivity,
            onResetRequest = { activeDialog = SettingsActiveDialog.RESET_DATA },
            onResetConfirm = {
                viewModel.resetData(context) {
                    activeDialog = null
                }
            },
            onResetDismiss = { activeDialog = null },
            onLogoutRequest = { activeDialog = SettingsActiveDialog.LOGOUT },
            onLogoutConfirm = {
                activeDialog = null
                UserSessionStore.clearSession()
                onLogout()
            },
            onLanguageChange = viewModel::onLanguageChange,
            onSaveProfile = { name, role, email, phone ->
                viewModel.updateProfile(name, role, email, phone)
                activeDialog = null
            },
            onSavePersonalData = { street, number, city, region, phone ->
                viewModel.updateShippingData(street, number, city, region, phone)
                activeDialog = null
            },
            onSelectUnitSystem = { unit ->
                viewModel.updateUnitSystem(unit)
                activeDialog = null
            },
        ),
        activeDialog = activeDialog,
        onDismissDialog = { activeDialog = null },
        modifier = modifier,
    )
}
