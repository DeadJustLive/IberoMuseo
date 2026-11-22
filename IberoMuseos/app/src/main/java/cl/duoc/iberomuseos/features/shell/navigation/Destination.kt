// @pca:start
// @id(feature.shell.destination)
// @kind(component)
// @limit(lines: 80)
// @contract(routes: home, catalog, map, shipping, orders, settings, cart, favorites, checkout, podcast; titleRes, isTopLevel)
// @relates(core.ui.icons)
// @desc(Modelo de destinos de navegación con iconos vectoriales SVG: cinco pestañas principales y rutas secundarias)
// @pca:end
package cl.duoc.iberomuseos.features.shell.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons

/**
 * Destinos de navegación de IberoMuseos.
 *
 * [HOME], [CATALOG], [MAP], [CART] y [ORDERS] son las pestañas de la barra inferior
 * ([isTopLevel]) con iconos vectoriales SVG de `MuseoIcons`.
 */
enum class Destination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector = MuseoIcons.VirtualCourse,
    @param:StringRes val titleRes: Int = labelRes,
    val isTopLevel: Boolean = true,
) {
    HOME(route = "home", labelRes = R.string.nav_home, icon = MuseoIcons.Museum),
    CATALOG(route = "catalog", labelRes = R.string.nav_catalog, icon = MuseoIcons.BookPublication),
    MAP(route = "map", labelRes = R.string.nav_map, icon = MuseoIcons.Compass),
    CART(route = "cart", labelRes = R.string.nav_cart, icon = MuseoIcons.Cart, isTopLevel = true),
    ORDERS(route = "orders", labelRes = R.string.nav_orders, icon = MuseoIcons.OrdersReceipt, isTopLevel = false),
    SHIPPING(route = "shipping", labelRes = R.string.nav_shipping, icon = MuseoIcons.TruckShipping, isTopLevel = false),
    SETTINGS(
        route = "settings",
        labelRes = R.string.nav_settings,
        icon = Icons.Filled.Settings,
        titleRes = R.string.settings_title,
        isTopLevel = false,
    ),
    FAVORITES(route = "favorites", labelRes = R.string.nav_favorites, icon = Icons.Filled.Favorite, isTopLevel = false),
    MY_LIBRARY(route = "library", labelRes = R.string.nav_library, icon = MuseoIcons.VirtualCourse, isTopLevel = false),
    CHECKOUT(route = "checkout", labelRes = R.string.nav_checkout, icon = MuseoIcons.ShieldLock, isTopLevel = false),
    PODCAST(route = "podcast", labelRes = R.string.destination_podcast, icon = MuseoIcons.Podcast, isTopLevel = false),
    ADMIN_REQUESTS(route = "admin_requests", labelRes = R.string.nav_admin_requests, icon = MuseoIcons.ShieldLock, isTopLevel = false),
    ADMIN_CATALOG(route = "admin_catalog", labelRes = R.string.nav_admin_catalog, icon = MuseoIcons.BookPublication, isTopLevel = false),
    ;

    companion object {
        val startDestination: Destination = HOME
        val topLevelDestinations: List<Destination> = entries.filter { it.isTopLevel }
        fun fromRoute(route: String?): Destination? = entries.firstOrNull { it.route == route }
    }
}
