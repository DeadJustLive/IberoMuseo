// @pca:start
// @id(settings.preferencesgroup)
// @kind(component)
// @limit(lines: 135)
// @contract(composable: SettingsPreferencesGroup(notificationsEnabled, onNotificationsChange, onSyncCache, unitSystem, onUnitsClick, modifier, selectedLanguage, onLanguageChange))
// @relates(settings.group)
// @relates(settings.row)
// @relates(settings.models)
// @relates(core.theme)
// @desc(Grupo de preferencias: notificaciones, selector de idioma/escritura adaptativa, caché Room y selector de unidades)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.settings.model.SettingsLanguageOption
import cl.duoc.iberomuseos.features.settings.model.UnitSystem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsPreferencesGroup(
    notificationsEnabled: Boolean,
    onNotificationsChange: (Boolean) -> Unit,
    onSyncCache: () -> Unit,
    unitSystem: UnitSystem = UnitSystem.METRIC,
    onUnitsClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    selectedLanguage: SettingsLanguageOption = SettingsLanguageOption.ES,
    onLanguageChange: (SettingsLanguageOption) -> Unit = {},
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
            trailing = { Switch(checked = notificationsEnabled, onCheckedChange = null) },
        )
        SettingsDivider()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacing.xs)
                .semantics {
                    liveRegion = LiveRegionMode.Polite
                    stateDescription = "Idioma activo ${selectedLanguage.label}, tipografía ${selectedLanguage.scriptSystem}"
                },
        ) {
            SettingsRow(
                icon = Icons.Filled.Info,
                title = "Idioma y Escritura (ES / PT / EN / ZH)",
                description = "Sistema tipográfico activo: ${selectedLanguage.scriptSystem}",
                trailing = {
                    SettingsRowValue(
                        text = selectedLanguage.code,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.md),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xxs),
            ) {
                SettingsLanguageOption.entries.forEach { option ->
                    FilterChip(
                        selected = option == selectedLanguage,
                        onClick = { onLanguageChange(option) },
                        label = { Text("${option.label} (${option.code})", style = MaterialTheme.typography.labelMedium) },
                    )
                }
            }
        }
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
            onClick = onUnitsClick,
            trailing = { SettingsRowValue(text = unitSystem.label) },
        )
    }
}
