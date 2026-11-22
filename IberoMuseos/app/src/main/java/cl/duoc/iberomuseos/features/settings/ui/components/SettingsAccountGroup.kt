// @pca:start
// @id(settings.accountgroup)
// @kind(component)
// @limit(lines: 115)
// @contract(composable: SettingsAccountGroup(onNavigateTo, onPersonalDataClick, modifier)
// @relates(settings.group)
// @relates(settings.row)
// @relates(feature.shell.destination)
// @desc(Grupo Gestión de Cuenta: datos personales con modal, mis pedidos y favoritos con navegación)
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
 * Grupo "Gestión de Cuenta": datos personales, historial de pedidos y favoritos.
 */
@Composable
fun SettingsAccountGroup(
    onNavigateTo: (Destination) -> Unit,
    onPersonalDataClick: () -> Unit = {},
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
            onClick = onPersonalDataClick,
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.AutoMirrored.Filled.List,
            title = "Mis Pedidos",
            description = "Historial y trazabilidad de tus pedidos registrados",
            onClick = { onNavigateTo(Destination.ORDERS) },
        )
        SettingsDivider()
        SettingsRow(
            icon = cl.duoc.iberomuseos.core.ui.icons.MuseoIcons.VirtualCourse,
            title = "Mis Cursos y Adquisiciones",
            description = "Accede a tus cursos virtuales y productos comprados",
            onClick = { onNavigateTo(Destination.MY_LIBRARY) },
        )
        SettingsDivider()
        SettingsRow(
            icon = Icons.Filled.Favorite,
            title = stringResource(R.string.settings_wishlist),
            description = stringResource(R.string.settings_wishlist_desc),
            onClick = { onNavigateTo(Destination.FAVORITES) },
        )
    }
}
