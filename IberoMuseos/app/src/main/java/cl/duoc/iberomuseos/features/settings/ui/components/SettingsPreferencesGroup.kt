// @pca:start
// @id(settings.preferencesgroup)
// @kind(component)
// @limit(lines: 130)
// @contract(composable: SettingsPreferencesGroup(notificationsEnabled, onNotificationsChange, onSyncCache, modifier))
// @relates(settings.group)
// @relates(settings.row)
// @relates(core.theme)
// @desc(Grupo de preferencias: switch de notificaciones, sincronización de Room y sistema de medidas)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import cl.duoc.iberomuseos.R

/**
 * Grupo "Preferencias": notificaciones (switch funcional en memoria), sincronización del caché
 * local de Room y el sistema de medidas (informativo).
 *
 * La fila del switch usa `Modifier.toggleable` con `role = Role.Switch` y un [Switch] con
 * `onCheckedChange = null`: toda la fila conmuta la preferencia y el control solo la representa.
 */
@Composable
fun SettingsPreferencesGroup(
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    onSyncCache: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsGroup(
        title = stringResource(R.string.settings_group_preferences),
        modifier = modifier,
    ) {
        SettingsRow(
            icon = Icons.Filled.Notifications,
            title = stringResource(R.string.settings_notifications),
            description = stringResource(R.string.settings_notifications_desc),
            modifier = Modifier.toggleable(
                value = notificationsEnabled,
                role = Role.Switch,
                onValueChange = onNotificationsChange,
            ),
            trailing = {
                Switch(checked = notificationsEnabled, onCheckedChange = null)
            },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Filled.Refresh,
            title = stringResource(R.string.settings_storage),
            description = stringResource(R.string.settings_storage_desc),
            onClick = onSyncCache,
            trailing = {
                SettingsRowValue(
                    text = stringResource(R.string.settings_storage_sync),
                    color = MaterialTheme.colorScheme.primary,
                )
            },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Filled.Build,
            title = stringResource(R.string.settings_units),
            description = stringResource(R.string.settings_units_desc),
            trailing = { SettingsRowValue(text = stringResource(R.string.settings_units_value)) },
        )
    }
}
