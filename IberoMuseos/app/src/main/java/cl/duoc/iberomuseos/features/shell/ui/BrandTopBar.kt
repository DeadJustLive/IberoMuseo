// @pca:start
// @id(feature.shell.brandbar)
// @kind(component)
// @limit(lines: 110)
// @contract(composable: BrandTopBar(cartCount, onCartClick, onSettingsClick, modifier))
// @relates(core.theme)
// @desc(Encabezado de marca del Inicio con logo, nombre, carrito con badge y acceso a Ajustes)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing

private val BRAND_LOGO_SIZE = 36.dp

/**
 * Encabezado de marca del destino Inicio: logo + nombre + acceso al carrito (con badge de cantidad)
 * y a Ajustes. Sustituye al `TopAppBar` genérico de título solo en el Home. El badge se oculta
 * cuando [cartCount] es 0.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandTopBar(
    cartCount: Int,
    onCartClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    TopAppBar(
        modifier = modifier,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_museo),
                    contentDescription = stringResource(R.string.home_logo_content_description),
                    modifier = Modifier
                        .size(BRAND_LOGO_SIZE)
                        .clip(MaterialTheme.shapes.small),
                )
                Text(
                    text = stringResource(R.string.home_brand_name),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        },
        actions = {
            CartButton(count = cartCount, onClick = onCartClick)
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.home_settings_content_description),
                )
            }
        },
    )
}

/** Ícono de carrito con badge de cantidad. La descripción de accesibilidad anuncia la cantidad. */
@Composable
private fun CartButton(count: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        BadgedBox(
            badge = {
                if (count > 0) {
                    Badge { Text(text = count.toString()) }
                }
            },
        ) {
            Icon(
                imageVector = Icons.Filled.ShoppingCart,
                contentDescription = if (count > 0) {
                    pluralStringResource(R.plurals.home_cart_items, count, count)
                } else {
                    stringResource(R.string.home_cart_content_description)
                },
            )
        }
    }
}
