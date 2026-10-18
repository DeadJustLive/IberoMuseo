// @pca:start
// @id(feature.shell)
// @kind(component)
// @limit(lines: 140)
// @contract(composable: MuseoShell(modifier))
// @relates(feature.shell.destination)
// @relates(feature.shell.placeholder)
// @relates(feature.shell.brandbar)
// @relates(home.route)
// @relates(core.theme)
// @desc(Shell de navegación: encabezado de marca o título según el destino, barra inferior de cinco pestañas y NavHost con el Home real y placeholders)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.features.home.ui.HomeRoute
import cl.duoc.iberomuseos.features.shell.navigation.Destination

/** Conteo del carrito para el badge del encabezado. Se mantiene en 0 (badge oculto) hasta que
 *  T14/T15 conecten el carrito real de Room; no debe mostrar un valor ficticio. */
private const val SAMPLE_CART_ITEM_COUNT = 0

/**
 * Shell central de IberoMuseos: en Inicio muestra el encabezado de marca y en los demás destinos
 * el `TopAppBar` de título. Expone la barra inferior con las cinco pestañas y las rutas
 * secundarias de Ajustes y Carrito. El Home ya monta su pantalla real ([HomeRoute]); el resto
 * sigue en [PlaceholderScreen] hasta sus tickets.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuseoShell(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = Destination.fromRoute(backStackEntry?.destination?.route)
        ?: Destination.startDestination

    Scaffold(
        modifier = modifier,
        topBar = {
            if (currentDestination == Destination.HOME) {
                BrandTopBar(
                    cartCount = SAMPLE_CART_ITEM_COUNT,
                    onCartClick = { navController.navigate(Destination.CART.route) },
                    onSettingsClick = { navController.navigate(Destination.SETTINGS.route) },
                )
            } else {
                TopAppBar(
                    title = { Text(text = stringResource(currentDestination.labelRes)) },
                    actions = {
                        IconButton(onClick = { navController.navigate(Destination.SETTINGS.route) }) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = stringResource(R.string.nav_settings),
                            )
                        }
                    },
                )
            }
        },
        bottomBar = {
            NavigationBar {
                Destination.topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == currentDestination,
                        onClick = { navController.navigateToTab(destination) },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                // Decorativo: el label adyacente ya anuncia la pestaña.
                                contentDescription = null,
                            )
                        },
                        label = { Text(text = stringResource(destination.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.startDestination.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Destination.HOME.route) {
                HomeRoute(onNavigateTo = { destination -> navController.navigateToTab(destination) })
            }
            Destination.entries
                .filterNot { it == Destination.HOME }
                .forEach { destination ->
                    composable(destination.route) {
                        PlaceholderScreen(title = stringResource(destination.labelRes))
                    }
                }
        }
    }
}

/**
 * Navega a [destination] como pestaña: no duplica entradas en el backstack y conserva el estado
 * de cada pestaña al alternar entre ellas.
 */
private fun NavHostController.navigateToTab(destination: Destination) {
    navigate(destination.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
