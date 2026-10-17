// @pca:start
// @id(feature.shell)
// @kind(component)
// @limit(lines: 140)
// @contract(composable: MuseoShell(modifier))
// @relates(feature.shell.destination)
// @relates(feature.shell.placeholder)
// @relates(core.theme)
// @desc(Shell de navegación: TopAppBar con engranaje, barra inferior de cinco destinos y NavHost de placeholders)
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
import cl.duoc.iberomuseos.features.shell.navigation.Destination

/**
 * Shell central de IberoMuseos: titula el destino actual, expone la barra de navegación inferior
 * con las cinco pestañas y ofrece la ruta secundaria de Ajustes mediante un engranaje.
 * Cada ruta monta por ahora un [PlaceholderScreen]; las pantallas reales llegan en sus tickets.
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
            Destination.entries.forEach { destination ->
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
