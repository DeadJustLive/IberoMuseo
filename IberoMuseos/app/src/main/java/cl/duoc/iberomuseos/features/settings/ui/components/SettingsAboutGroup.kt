// @pca:start
// @id(settings.aboutgroup)
// @kind(component)
// @limit(lines: 110)
// @contract(composable: SettingsAboutGroup(buildLabel, appVersion, onPrivacyClick, onAboutClick, modifier))
// @relates(settings.group)
// @relates(settings.row)
// @desc(Grupo Acerca de la Aplicación: privacidad normativa y versión del sistema con modales interactivos)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cl.duoc.iberomuseos.R

/**
 * Grupo "Acerca de la Aplicación": sello de cumplimiento normativo (Leyes N.º 21.719 y N.º 19.628)
 * y versión del sistema con su etiqueta de laboratorio.
 */
@Composable
fun SettingsAboutGroup(
    buildLabel: String,
    appVersion: String,
    onPrivacyClick: () -> Unit = {},
    onAboutClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SettingsGroup(
        title = stringResource(R.string.settings_group_about),
        modifier = modifier,
    ) {
        SettingsRow(
            icon = Icons.Filled.Lock,
            title = stringResource(R.string.settings_privacy),
            description = stringResource(R.string.settings_privacy_desc),
            onClick = onPrivacyClick,
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Filled.Info,
            title = stringResource(R.string.settings_version),
            description = stringResource(R.string.settings_version_desc, buildLabel),
            onClick = onAboutClick,
            trailing = {
                SettingsRowValue(text = stringResource(R.string.settings_version_value, appVersion))
            },
        )
    }
}
