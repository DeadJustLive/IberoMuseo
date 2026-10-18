// @pca:start
// @id(settings.accountgroup)
// @kind(component)
// @limit(lines: 115)
// @contract(composable: SettingsAccountGroup(onNavigateTo, modifier))
// @relates(settings.group)
// @relates(settings.row)
// @relates(feature.shell.destination)
// @desc(Grupo Gestión de Cuenta: datos personales informativos, mis solicitudes y favoritos con navegación)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.features.shell.navigation.Destination

/**
 * Grupo "Gestión de Cuenta": datos personales (informativo por ahora, sin ripple), historial de
 * solicitudes y favoritos. Las dos últimas filas navegan a [Destination.ORDERS] y
 * [Destination.CATALOG] a través de [onNavigateTo].
 */
@Composable
fun SettingsAccountGroup(
    onNavigateTo: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsGroup(
        title = stringResource(R.string.settings_group_account),
        modifier = modifier,
    ) {
        SettingsRow(
            icon = Icons.Filled.Person,
            title = stringResource(R.string.settings_personal_data),
            description = stringResource(R.string.settings_personal_data_desc),
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.AutoMirrored.Filled.List,
            title = stringResource(R.string.settings_orders),
            description = stringResource(R.string.settings_orders_desc),
            onClick = { onNavigateTo(Destination.ORDERS) },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Filled.Favorite,
            title = stringResource(R.string.settings_wishlist),
            description = stringResource(R.string.settings_wishlist_desc),
            onClick = { onNavigateTo(Destination.CATALOG) },
        )
    }
}
