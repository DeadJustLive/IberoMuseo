// @pca:start
// @id(feature.shell.destination)
// @kind(component)
// @limit(lines: 80)
// @contract(routes: home, catalog, map, shipping, orders, settings)
// @desc(Modelo de destinos de navegación: las cinco pestañas principales y la ruta secundaria de Ajustes)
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
import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.iberomuseos.R

/**
 * Destinos de navegación de IberoMuseos.
 *
 * [HOME], [CATALOG], [MAP], [SHIPPING] y [ORDERS] son las pestañas de la barra inferior;
 * [SETTINGS] es una ruta secundaria que se alcanza con el engranaje del `TopAppBar` y no
 * ocupa pestaña. Los íconos salen del set reducido de `material-icons-core` (el set extendido
 * se descarta por su peso).
 */
enum class Destination(
    val route: String,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector,
) {
    HOME(route = "home", labelRes = R.string.nav_home, icon = Icons.Filled.Home),
    CATALOG(route = "catalog", labelRes = R.string.nav_catalog, icon = Icons.Filled.Search),
    MAP(route = "map", labelRes = R.string.nav_map, icon = Icons.Filled.Place),
    SHIPPING(route = "shipping", labelRes = R.string.nav_shipping, icon = Icons.AutoMirrored.Filled.Send),
    ORDERS(route = "orders", labelRes = R.string.nav_orders, icon = Icons.AutoMirrored.Filled.List),
    SETTINGS(route = "settings", labelRes = R.string.nav_settings, icon = Icons.Filled.Settings),
    ;

    companion object {
        /** Destino inicial de la aplicación. */
        val startDestination: Destination = HOME

        /** Destinos que ocupan una pestaña en la barra inferior. */
        val topLevelDestinations: List<Destination> = entries.filterNot { it == SETTINGS }

        /** Devuelve el destino cuya ruta coincide, o `null` si todavía no hay ruta conocida. */
        fun fromRoute(route: String?): Destination? = entries.firstOrNull { it.route == route }
    }
}
