// @pca:start
// @id(settings.route)
// @kind(component)
// @limit(lines: 80)
// @contract(composable: SettingsRoute(onNavigateTo, onOpenDebugPanel, modifier, viewModel)
// @relates(settings.viewmodel)
// @relates(settings.screen)
// @relates(feature.shell.destination)
// @desc(Composable stateful de Ajustes: conecta el ViewModel, gobierna el diálogo de reset y delega en SettingsScreen)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.settings.viewmodel.SettingsViewModel
import cl.duoc.iberomuseos.features.shell.navigation.Destination

@Composable
fun SettingsRoute(
    onNavigateTo: (Destination) -> Unit,
    onOpenDebugPanel: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showResetDialog by rememberSaveable { mutableStateOf(false) }

    SettingsScreen(
        uiState = uiState,
        actions = SettingsActions(
            onNotificationsChange = viewModel::onNotificationsChange,
            onNavigateTo = onNavigateTo,
            onEditProfile = { /* TODO(T-SETTINGS-02): edición del perfil sintético */ },
            onSyncCache = { /* TODO(T08): forzar sincronización de Room */ },
            onOpenDebugPanel = onOpenDebugPanel,
            onResetRequest = { showResetDialog = true },
            onResetConfirm = { showResetDialog = false /* TODO(T14/T15): purgar datos locales */ },
            onResetDismiss = { showResetDialog = false },
            onLanguageChange = viewModel::onLanguageChange,
        ),
        showResetDialog = showResetDialog,
        modifier = modifier,
    )
}
