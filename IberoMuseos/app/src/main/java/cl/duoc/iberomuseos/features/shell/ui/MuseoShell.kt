// @pca:start
// @id(feature.shell)
// @kind(component)
// @limit(lines: 175)
// @contract(composable: MuseoShell(modifier)
// @relates(feature.shell.destination)
// @relates(feature.shell.brandbar)
// @relates(feature.shell.navhost)
// @relates(feature.debug.dialog)
// @relates(feature.scanner.dialog)
// @relates(core.theme)
// @desc(Shell de navegación: encabezado de marca, TopAppBar contextual, barra inferior, banner Offline y modales QA Debug/Escáner)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.debug.ui.DebugSimulationDialog
import cl.duoc.iberomuseos.features.scanner.ui.BarcodeScannerDialog
import cl.duoc.iberomuseos.features.shell.navigation.Destination
import kotlinx.coroutines.launch

private const val SAMPLE_CART_ITEM_COUNT = 2

/**
 * Shell central de IberoMuseos: coordina barras de navegación, banner Offline y diálogos transversales.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuseoShell(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentDestination = Destination.fromRoute(currentRoute) ?: Destination.startDestination
    val isCustomTopBarRoute = currentRoute == Destination.MAP.route ||
        currentRoute?.startsWith(ROUTE_ITEM_DETAIL_PREFIX) == true

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDebugDialog by rememberSaveable { mutableStateOf(false) }
    var showScannerDialog by rememberSaveable { mutableStateOf(false) }
    var isOfflineSimulated by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Column {
                if (isOfflineSimulated) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "📡 Modo Offline simulado activo · Mostrando caché local Room SQLite (EC-01)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs),
                        )
                    }
                }
                when {
                    isCustomTopBarRoute -> Unit
                    currentDestination == Destination.HOME -> BrandTopBar(
                        cartCount = SAMPLE_CART_ITEM_COUNT,
                        onCartClick = { navController.navigateToDestination(Destination.CART) },
                        onSettingsClick = { navController.navigateToDestination(Destination.SETTINGS) },
                    )
                    !currentDestination.isTopLevel -> TopAppBar(
                        title = { Text(text = stringResource(currentDestination.titleRes)) },
                        navigationIcon = {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.nav_back))
                            }
                        },
                    )
                    else -> TopAppBar(
                        title = { Text(text = stringResource(currentDestination.titleRes)) },
                        actions = {
                            IconButton(onClick = { navController.navigateToDestination(Destination.SETTINGS) }) {
                                Icon(imageVector = Icons.Filled.Settings, contentDescription = stringResource(R.string.nav_settings))
                            }
                        },
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar {
                Destination.topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == currentDestination && currentRoute?.startsWith(ROUTE_ITEM_DETAIL_PREFIX) != true,
                        onClick = { navController.navigateToDestination(destination) },
                        icon = { Icon(imageVector = destination.icon, contentDescription = null) },
                        label = { Text(text = stringResource(destination.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        MuseoShellNavHost(
            navController = navController,
            onNavigateTo = { destination -> navController.navigateToDestination(destination) },
            onOpenDebugPanel = { showDebugDialog = true },
            onOpenScanner = { showScannerDialog = true },
            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
    }

    if (showDebugDialog) {
        DebugSimulationDialog(
            isOfflineSimulated = isOfflineSimulated,
            onToggleOffline = { isOfflineSimulated = it },
            onSimulationsExecuted = { _, summary -> scope.launch { snackbarHostState.showSnackbar(summary) } },
            onDismiss = { showDebugDialog = false },
        )
    }

    if (showScannerDialog) {
        BarcodeScannerDialog(
            onProductScanned = { itemId, ean13 ->
                navController.navigate("$ROUTE_ITEM_DETAIL_PREFIX/$itemId")
                scope.launch { snackbarHostState.showSnackbar("EAN-13 $ean13 leído · Abriendo ficha") }
            },
            onDismiss = { showScannerDialog = false },
        )
    }
}

private fun NavHostController.navigateToDestination(destination: Destination) {
    if (destination.isTopLevel) {
        navigate(destination.route) {
            popUpTo(graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    } else {
        navigate(destination.route) { launchSingleTop = true }
    }
}
