// @pca:start
// @id(feature.shell)
// @kind(component)
// @limit(lines: lines: 190)
// @contract(composable: MuseoShell(modifier)
// @relates(feature.shell.destination)
// @relates(feature.shell.brandbar)
// @relates(feature.shell.navhost)
// @relates(core.network.connectivity)
// @relates(core.notification.helper)
// @relates(data.local.sync)
// @relates(core.ui.icons)
// @relates(feature.debug.dialog)
// @relates(feature.scanner.dialog)
// @relates(core.theme)
// @desc(Shell central con reinicio directo de pestañas, icono Offline junto al carrito, notificacion Offline, FAB exclusivo en Catalogo y modales QA)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.core.notification.MuseoNotificationHelper
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.data.local.MuseoDatabase
import cl.duoc.iberomuseos.data.local.OfflineFirstSyncManager
import cl.duoc.iberomuseos.features.debug.ui.DebugSimulationDialog
import cl.duoc.iberomuseos.features.scanner.ui.BarcodeScannerDialog
import cl.duoc.iberomuseos.features.shell.navigation.Destination
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuseoShell(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val currentDestination = Destination.fromRoute(currentRoute) ?: Destination.startDestination
    val isCustomTopBarRoute = currentRoute == Destination.MAP.route || currentRoute?.startsWith(ROUTE_ITEM_DETAIL_PREFIX) == true

    val isOffline by ConnectivityObserver.isOfflineFlow.collectAsStateWithLifecycle()
    val cartCount by CartSessionStore.totalCountFlow.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showDebugDialog by rememberSaveable { mutableStateOf(false) }
    var showScannerDialog by rememberSaveable { mutableStateOf(false) }
    var catalogResetTrigger by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(isOffline) {
        if (isOffline) MuseoNotificationHelper.notifyOfflineMode(context) else MuseoNotificationHelper.cancelOfflineNotification(context)
        OfflineFirstSyncManager.syncCatalogIfNeeded(MuseoDatabase.getInstance(context).catalogDao(), isOffline = isOffline)
    }

    val navigateToDestination: (Destination) -> Unit = { destination ->
        if (destination == Destination.CATALOG) catalogResetTrigger++
        navController.navigateToRootOrSecondary(destination)
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButtonPosition = FabPosition.Center,
        floatingActionButton = {
            if (currentRoute == Destination.CATALOG.route && cartCount > 0) {
                ExtendedFloatingActionButton(
                    onClick = { navigateToDestination(Destination.CART) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(imageVector = MuseoIcons.Cart, contentDescription = null, modifier = Modifier.size(20.dp)) },
                    text = { Text(text = "Ver carrito ($cartCount)") },
                )
            }
        },
        topBar = {
            Column {
                if (isOffline) {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Icon(imageVector = MuseoIcons.CloudOffline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(16.dp))
                            Text(text = "Modo sin conexión activo · Operando con base de datos Room local", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
                when {
                    isCustomTopBarRoute -> Unit
                    currentDestination == Destination.HOME -> BrandTopBar(
                        cartCount = cartCount,
                        isOffline = isOffline,
                        onCartClick = { navigateToDestination(Destination.CART) },
                        onOfflineClick = { scope.launch { snackbarHostState.showSnackbar("Modo Offline activo · Datos resguardados en Room") } },
                        onSettingsClick = { navigateToDestination(Destination.SETTINGS) },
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
                            ShellTopBarActions(
                                cartCount = cartCount,
                                isOffline = isOffline,
                                showCartIcon = currentDestination == Destination.CATALOG,
                                onCartClick = { navigateToDestination(Destination.CART) },
                                onOfflineClick = { scope.launch { snackbarHostState.showSnackbar("Modo Offline activo · Datos resguardados en Room") } },
                                onSettingsClick = { navigateToDestination(Destination.SETTINGS) },
                            )
                        },
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar {
                Destination.topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == currentDestination && currentRoute == destination.route,
                        onClick = { navigateToDestination(destination) },
                        icon = { Icon(imageVector = destination.icon, contentDescription = null) },
                        label = { Text(text = stringResource(destination.labelRes)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        MuseoShellNavHost(
            navController = navController,
            catalogResetTrigger = catalogResetTrigger,
            onNavigateTo = navigateToDestination,
            onOpenDebugPanel = { showDebugDialog = true },
            onOpenScanner = { showScannerDialog = true },
            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
    }

    if (showDebugDialog) {
        DebugSimulationDialog(
            isOfflineSimulated = isOffline,
            onToggleOffline = { ConnectivityObserver.setSimulatedOffline(it) },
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

private fun NavHostController.navigateToRootOrSecondary(destination: Destination) {
    if (destination.isTopLevel) {
        navigate(destination.route) {
            popUpTo(graph.findStartDestination().id) { saveState = false; inclusive = false }
            launchSingleTop = true
            restoreState = false
        }
    } else {
        navigate(destination.route) { launchSingleTop = true }
    }
}
