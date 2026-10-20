// @pca:start
// @id(feature.shell.destination)
// @kind(component)
// @limit(lines: 80)
// @contract(routes: home, catalog, map, shipping, orders, settings, cart, favorites, checkout; titleRes, isTopLevel)
// @desc(Modelo de destinos de navegación: las cinco pestañas principales, las rutas secundarias y el título del encabezado)
// @pca:end
package cl.duoc.iberomuseos.features.shell.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Favorite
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
 * ([isTopLevel]). [SETTINGS], [CART], [FAVORITES] y [CHECKOUT] son rutas secundarias que no ocupan
 * pestaña y su encabezado muestra una flecha atrás.
 */
enum class Destination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
    @param:StringRes val titleRes: Int = labelRes,
    val isTopLevel: Boolean = true,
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
        isTopLevel = false,
    ),
    CART(route = "cart", labelRes = R.string.nav_cart, icon = Icons.Filled.ShoppingCart, isTopLevel = false),
    FAVORITES(route = "favorites", labelRes = R.string.nav_favorites, icon = Icons.Filled.Favorite, isTopLevel = false),
    CHECKOUT(route = "checkout", labelRes = R.string.nav_checkout, icon = Icons.Filled.ShoppingCart, isTopLevel = false),
    ;

    companion object {
        /** Destino inicial de la aplicación. */
        val startDestination: Destination = HOME

        /** Destinos que ocupan una pestaña en la barra inferior (excluye rutas secundarias). */
        val topLevelDestinations: List<Destination> = entries.filter { it.isTopLevel }

        /** Devuelve el destino cuya ruta coincide, o `null` si todavía no hay ruta conocida. */
        fun fromRoute(route: String?): Destination? = entries.firstOrNull { it.route == route }
    }
}
