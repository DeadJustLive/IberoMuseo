// @pca:start
// @id(feature.shell)
// @kind(component)
// @limit(lines: 190)
// @contract(composable: MuseoShell(modifier)
// @relates(feature.shell.destination)
// @relates(feature.shell.brandbar)
// @relates(feature.shell.navhost)
// @relates(core.network.connectivity)
// @relates(core.notification.helper)
// @relates(data.local.sync)
// @relates(core.ui.icons)
// @relates(core.i18n.strings)
// @relates(core.accessibility)
// @relates(feature.debug.dialog)
// @relates(feature.scanner.dialog)
// @relates(core.theme)
// @desc(Shell central con barra inferior River Styx / New Cork, textos multi-idioma, anuncios TalkBack, FAB centrado en Catálogo y modales QA)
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import cl.duoc.iberomuseos.core.accessibility.a11yHeader
import cl.duoc.iberomuseos.core.accessibility.a11yLiveAnnouncement
import cl.duoc.iberomuseos.core.i18n.ShellStrings
import cl.duoc.iberomuseos.core.i18n.appStrings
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
    val shellStr = appStrings.shell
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
                    text = { Text(text = shellStr.viewCartFab(cartCount)) },
                )
            }
        },
        topBar = {
            Column {
                if (isOffline) {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth().a11yLiveAnnouncement(assertive = true)) {
                        Row(modifier = Modifier.padding(horizontal = spacing.md, vertical = spacing.xs), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Icon(imageVector = MuseoIcons.CloudOffline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(16.dp))
                            Text(text = shellStr.offlineBanner, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
                when {
                    isCustomTopBarRoute -> Unit
                    currentDestination == Destination.HOME -> BrandTopBar(
                        cartCount = cartCount,
                        isOffline = isOffline,
                        onCartClick = { navigateToDestination(Destination.CART) },
                        onOfflineClick = { scope.launch { snackbarHostState.showSnackbar(shellStr.offlineSnackbar) } },
                        onSettingsClick = { navigateToDestination(Destination.SETTINGS) },
                    )
                    !currentDestination.isTopLevel -> TopAppBar(
                        title = { Text(text = currentDestination.localizedLabel(shellStr), modifier = Modifier.a11yHeader()) },
                        navigationIcon = {
                            IconButton(onClick = { navController.navigateUp() }) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = shellStr.navBack)
                            }
                        },
                    )
                    else -> TopAppBar(
                        title = { Text(text = currentDestination.localizedLabel(shellStr), modifier = Modifier.a11yHeader()) },
                        actions = {
                            ShellTopBarActions(
                                cartCount = cartCount,
                                isOffline = isOffline,
                                showCartIcon = currentDestination == Destination.CATALOG,
                                onCartClick = { navigateToDestination(Destination.CART) },
                                onOfflineClick = { scope.launch { snackbarHostState.showSnackbar(shellStr.offlineSnackbar) } },
                                onSettingsClick = { navigateToDestination(Destination.SETTINGS) },
                            )
                        },
                    )
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.scrim) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Destination.topLevelDestinations.forEach { destination ->
                    NavigationBarItem(
                        selected = destination == currentDestination && currentRoute == destination.route,
                        onClick = { navigateToDestination(destination) },
                        icon = { Icon(imageVector = destination.icon, contentDescription = null) },
                        label = { Text(text = destination.localizedLabel(shellStr)) },
                        colors = navColors,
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

private fun Destination.localizedLabel(s: ShellStrings): String = when (this) {
    Destination.HOME -> s.navHome
    Destination.CATALOG -> s.navCatalog
    Destination.MAP -> s.navMap
    Destination.SHIPPING -> s.navShipping
    Destination.ORDERS -> s.navOrders
    Destination.CART -> s.titleCart
    Destination.FAVORITES -> s.titleFavorites
    Destination.CHECKOUT -> s.titleCheckout
    Destination.SETTINGS -> s.titleSettings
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
