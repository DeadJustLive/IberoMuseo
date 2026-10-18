// @pca:start
// @id(settings.screen)
// @kind(component)
// @limit(lines: 180)
// @contract(composable: SettingsScreen(uiState, actions, showResetDialog, modifier))
// @relates(settings.uistate)
// @relates(settings.profilecard)
// @relates(settings.accountgroup)
// @relates(settings.preferencesgroup)
// @relates(settings.debugcard)
// @relates(settings.aboutgroup)
// @relates(settings.resetdialog)
// @relates(settings.group)
// @relates(feature.shell.destination)
// @relates(core.theme)
// @desc(Pantalla stateless de Configuración y Perfil: perfil, cuenta, preferencias, debug, legal, reset y pie)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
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
import cl.duoc.iberomuseos.features.settings.ui.components.ResetDataDialog
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsAboutGroup
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsAccountGroup
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsDebugCard
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsGroup
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsPreferencesGroup
import cl.duoc.iberomuseos.features.settings.ui.components.SettingsProfileCard
import cl.duoc.iberomuseos.features.shell.navigation.Destination

/**
 * Reúne los callbacks de [SettingsScreen] para que su firma no crezca con una lambda por acción.
 * Todos los eventos suben al Route, que es quien conoce al ViewModel y la navegación.
 */
data class SettingsActions(
    val onNotificationsChange: (Boolean) -> Unit,
    val onNavigateTo: (Destination) -> Unit,
    val onEditProfile: () -> Unit,
    val onSyncCache: () -> Unit,
    val onOpenDebugPanel: () -> Unit,
    val onResetRequest: () -> Unit,
    val onResetConfirm: () -> Unit,
    val onResetDismiss: () -> Unit,
)

/**
 * Pantalla de Configuración y Perfil stateless (UDF): renderiza [uiState] y emite eventos por
 * [actions] sin conocer al ViewModel. No monta `Scaffold` ni barras —los aporta el Shell, que
 * inyecta su padding por [modifier]— y usa `LazyColumn` para el scroll.
 *
 * El estado efímero del diálogo ([showResetDialog]) vive en el Route, de modo que este composable
 * es 100 % previsualizable. El botón de reset solo pide confirmación; purgar los datos locales es
 * responsabilidad de T14/T15.
 */
@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    actions: SettingsActions,
    showResetDialog: Boolean,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        item(key = "profile") {
            SettingsProfileCard(
                profile = uiState.profile,
                onEditProfile = actions.onEditProfile,
            )
        }
        item(key = "account") {
            SettingsAccountGroup(onNavigateTo = actions.onNavigateTo)
        }
        item(key = "preferences") {
            SettingsPreferencesGroup(
                notificationsEnabled = uiState.notificationsEnabled,
                onNotificationsChange = actions.onNotificationsChange,
                onSyncCache = actions.onSyncCache,
            )
        }
        if (uiState.isDebugBuild) {
            item(key = "debug") {
                SettingsGroup(title = stringResource(R.string.settings_group_debug)) {
                    SettingsDebugCard(onOpenDebugPanel = actions.onOpenDebugPanel)
                }
            }
        }
        item(key = "about") {
            SettingsAboutGroup(
                buildLabel = uiState.buildLabel,
                appVersion = uiState.appVersion,
            )
        }
        item(key = "reset") {
            OutlinedButton(
                onClick = actions.onResetRequest,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(text = stringResource(R.string.settings_reset))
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

    if (showResetDialog) {
        ResetDataDialog(onConfirm = actions.onResetConfirm, onDismiss = actions.onResetDismiss)
    }
}

/** Línea del pie legal: centrada y en el tono más tenue del tema. */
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
