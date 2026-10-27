// @pca:start
// @id(feature.shell.brandbar)
// @kind(component)
// @limit(lines: 120)
// @contract(composable: BrandTopBar(cartCount, isOffline, onCartClick, onOfflineClick, onSettingsClick, modifier)
// @relates(core.ui.icons)
// @relates(core.i18n.strings)
// @relates(core.accessibility)
// @relates(core.theme)
// @desc(Encabezado de marca del Inicio y acciones de barra superior con soporte TalkBack, textos centralizados e icono Offline reactivo)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.accessibility.a11yHeader
import cl.duoc.iberomuseos.core.i18n.appStrings
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons

private val BRAND_LOGO_SIZE = 36.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandTopBar(
    cartCount: Int,
    onCartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onNotificationsClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    isOffline: Boolean = false,
    onOfflineClick: () -> Unit = {},
) {
    val s = appStrings
    TopAppBar(
        modifier = modifier,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Image(
                    painter = painterResource(R.drawable.logo_museo),
                    contentDescription = null,
                    modifier = Modifier.size(BRAND_LOGO_SIZE).clip(MaterialTheme.shapes.small),
                )
                Text(
                    text = s.home.brandName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.a11yHeader(),
                )
            }
        },
        actions = {
            ShellTopBarActions(
                cartCount = cartCount,
                isOffline = isOffline,
                showCartIcon = false,
                onCartClick = onCartClick,
                onOfflineClick = onOfflineClick,
                onSettingsClick = onSettingsClick,
                onNotificationsClick = onNotificationsClick,
            )
        },
    )
}

@Composable
fun ShellTopBarActions(
    cartCount: Int,
    isOffline: Boolean,
    showCartIcon: Boolean = false,
    onCartClick: () -> Unit = {},
    onOfflineClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onNotificationsClick: () -> Unit = {},
    unreadNotificationsCount: Int = 1,
) {
    val s = appStrings
    if (isOffline) {
        IconButton(onClick = onOfflineClick) {
            Icon(
                imageVector = MuseoIcons.CloudOffline,
                contentDescription = s.a11y.offlineActiveSpoken,
                tint = MaterialTheme.colorScheme.error,
            )
        }
    }
    IconButton(onClick = onNotificationsClick) {
        BadgedBox(badge = { if (unreadNotificationsCount > 0) Badge { Text(text = unreadNotificationsCount.toString()) } }) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Ver centro de notificaciones",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
    IconButton(onClick = onSettingsClick) {
        Icon(
            imageVector = Icons.Filled.Settings,
            contentDescription = s.settings.screenTitle,
        )
    }
}
