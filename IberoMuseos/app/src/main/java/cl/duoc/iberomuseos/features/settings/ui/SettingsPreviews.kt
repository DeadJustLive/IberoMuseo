// @pca:start
// @id(settings.previews)
// @kind(preview)
// @limit(lines: 70)
// @contract(previews: SettingsScreen(build release, build debug, diálogo de reset))
// @relates(settings.screen)
// @relates(settings.uistate)
// @relates(settings.sampledata)
// @relates(core.theme)
// @desc(Previews de Android Studio de la pantalla de Ajustes en build release, build debug y con el diálogo de reset)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.settings.data.SettingsSampleData

private val sampleActions = SettingsActions(
    onNotificationsChange = {},
    onNavigateTo = {},
    onEditProfile = {},
    onSyncCache = {},
    onOpenDebugPanel = {},
    onResetRequest = {},
    onResetConfirm = {},
    onResetDismiss = {},
)

private val debugState = SettingsUiState(
    profile = SettingsSampleData.profile,
    notificationsEnabled = SettingsSampleData.NOTIFICATIONS_ENABLED_DEFAULT,
    isDebugBuild = true,
    appVersion = "1.0.0",
    buildLabel = SettingsSampleData.BUILD_LABEL,
)

private val releaseState = debugState.copy(isDebugBuild = false)

@Preview(name = "Ajustes · build release", showBackground = true, heightDp = 1100)
@Composable
private fun SettingsReleasePreview() {
    IberoMuseosTheme {
        SettingsScreen(uiState = releaseState, actions = sampleActions, showResetDialog = false)
    }
}

@Preview(name = "Ajustes · build debug", showBackground = true, heightDp = 1200)
@Composable
private fun SettingsDebugPreview() {
    IberoMuseosTheme {
        SettingsScreen(uiState = debugState, actions = sampleActions, showResetDialog = false)
    }
}

@Preview(name = "Ajustes · diálogo de reset", showBackground = true, heightDp = 1200)
@Composable
private fun SettingsResetDialogPreview() {
    IberoMuseosTheme {
        SettingsScreen(uiState = debugState, actions = sampleActions, showResetDialog = true)
    }
}
