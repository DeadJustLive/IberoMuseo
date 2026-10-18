// @pca:start
// @id(feature.shell.destination)
// @kind(component)
// @limit(lines: 80)
// @contract(routes: home, catalog, map, shipping, orders, settings, cart; titleRes, isTopLevel)
// @desc(Modelo de destinos de navegación: las cinco pestañas principales, las rutas secundarias y el título del encabezado)
// @pca:end
package cl.duoc.iberomuseos.features.shell.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.iberomuseos.R

/**
 * Destinos de navegación de IberoMuseos.
 *
 * [HOME], [CATALOG], [MAP], [SHIPPING] y [ORDERS] son las pestañas de la barra inferior
 * ([isTopLevel]). [SETTINGS] y [CART] son rutas secundarias que no ocupan pestaña: se alcanzan con
 * el engranaje y con el carrito del encabezado de marca, y su encabezado muestra una flecha atrás.
 * [titleRes] desacopla el texto del encabezado ([SETTINGS] usa "Configuración y Perfil") del label
 * corto de la pestaña ([labelRes]). Los íconos salen del set reducido de `material-icons-core`
 * (el set extendido se descarta por su peso).
 */
enum class Destination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    @param:StringRes val titleRes: Int = labelRes,
) {
    HOME(route = "home", labelRes = R.string.nav_home, icon = Icons.Filled.Home),
    CATALOG(route = "catalog", labelRes = R.string.nav_catalog, icon = Icons.Filled.Search),
    MAP(route = "map", labelRes = R.string.nav_map, icon = Icons.Filled.Place),
    SHIPPING(route = "shipping", labelRes = R.string.nav_shipping, icon = Icons.AutoMirrored.Filled.Send),
    ORDERS(route = "orders", labelRes = R.string.nav_orders, icon = Icons.AutoMirrored.Filled.List),
    SETTINGS(
        route = "settings",
        labelRes = R.string.nav_settings,
        icon = Icons.Filled.Settings,
        titleRes = R.string.settings_title,
    ),
    CART(route = "cart", labelRes = R.string.nav_cart, icon = Icons.Filled.ShoppingCart),
    ;

    /** `true` si el destino ocupa una pestaña en la barra inferior (excluye rutas secundarias). */
    val isTopLevel: Boolean get() = this in topLevelDestinations

    companion object {
        /** Destino inicial de la aplicación. */
        val startDestination: Destination = HOME

        /** Destinos que ocupan una pestaña en la barra inferior (excluye rutas secundarias). */
        val topLevelDestinations: List<Destination> = entries.filterNot { it == SETTINGS || it == CART }

        /** Devuelve el destino cuya ruta coincide, o `null` si todavía no hay ruta conocida. */
        fun fromRoute(route: String?): Destination? = entries.firstOrNull { it.route == route }
    }
}
