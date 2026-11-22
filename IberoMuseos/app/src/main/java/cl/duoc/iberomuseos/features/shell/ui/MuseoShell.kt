// @pca:start
// @id(feature.shell)
// @kind(component)
// @limit(lines: 295)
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
// @relates(feature.shell.offline.dialog)
// @relates(core.theme)
// @desc(Shell central con reinicio directo de pestañas, icono Offline junto al carrito, notificacion Offline, FAB exclusivo en Catalogo y modales QA)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import cl.duoc.iberomuseos.features.shell.ui.components.NotificationsBottomSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuseoShell(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit = {},
) {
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
    var showOfflineDialog by rememberSaveable { mutableStateOf(false) }
    var showNotificationsSheet by rememberSaveable { mutableStateOf(false) }
    var hasShownOfflineAlert by rememberSaveable { mutableStateOf(false) }
    var catalogResetTrigger by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(isOffline) {
        if (isOffline) {
            MuseoNotificationHelper.notifyOfflineMode(context)
            if (!hasShownOfflineAlert) {
                showOfflineDialog = true
                hasShownOfflineAlert = true
            }
        } else {
            MuseoNotificationHelper.cancelOfflineNotification(context)
            hasShownOfflineAlert = false
            showOfflineDialog = false
        }
        OfflineFirstSyncManager.syncCatalogIfNeeded(MuseoDatabase.getInstance(context).catalogDao(), isOffline = isOffline)
    }

    LaunchedEffect(Unit) {
        ConnectivityObserver.connectionRestoredFlow.collect {
            snackbarHostState.showSnackbar("✓ Conexión a Internet reestablecida. Catálogo sincronizado.")
        }
    }

    val navigateToDestination: (Destination) -> Unit = { destination ->
        if (destination == Destination.CATALOG && currentDestination == Destination.CATALOG && currentRoute == Destination.CATALOG.route) {
            catalogResetTrigger++
        }
        navController.navigateToRootOrSecondary(destination)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
            when {
                isCustomTopBarRoute -> Unit
                currentDestination == Destination.HOME -> BrandTopBar(
                    cartCount = cartCount,
                    isOffline = isOffline,
                    onCartClick = { navigateToDestination(Destination.CART) },
                    onOfflineClick = { showOfflineDialog = true },
                    onSettingsClick = { navigateToDestination(Destination.SETTINGS) },
                    onNotificationsClick = { showNotificationsSheet = true },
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
                            onOfflineClick = { showOfflineDialog = true },
                            onSettingsClick = { navigateToDestination(Destination.SETTINGS) },
                            onNotificationsClick = { showNotificationsSheet = true },
                        )
                    },
                )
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

                // 1. HOME
                NavigationBarItem(
                    selected = currentDestination == Destination.HOME && currentRoute == Destination.HOME.route,
                    onClick = { navigateToDestination(Destination.HOME) },
                    icon = { Icon(imageVector = Destination.HOME.icon, contentDescription = null) },
                    label = { Text(text = Destination.HOME.localizedLabel(shellStr)) },
                    colors = navColors,
                )

                // 2. CATALOG
                NavigationBarItem(
                    selected = currentDestination == Destination.CATALOG && currentRoute == Destination.CATALOG.route,
                    onClick = { navigateToDestination(Destination.CATALOG) },
                    icon = { Icon(imageVector = Destination.CATALOG.icon, contentDescription = null) },
                    label = { Text(text = Destination.CATALOG.localizedLabel(shellStr)) },
                    colors = navColors,
                )

                // 3. ELEVATED CENTER SCANNER (QR & BARCODE)
                NavigationBarItem(
                    selected = showScannerDialog,
                    onClick = { showScannerDialog = true },
                    icon = {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            shadowElevation = 4.dp,
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = MuseoIcons.BarcodeScanner,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                    },
                    label = { Text(text = "Escanear") },
                    colors = navColors,
                )

                // 4. MAP
                NavigationBarItem(
                    selected = currentDestination == Destination.MAP && currentRoute == Destination.MAP.route,
                    onClick = { navigateToDestination(Destination.MAP) },
                    icon = { Icon(imageVector = Destination.MAP.icon, contentDescription = null) },
                    label = { Text(text = Destination.MAP.localizedLabel(shellStr)) },
                    colors = navColors,
                )

                // 5. CART
                NavigationBarItem(
                    selected = currentDestination == Destination.CART && currentRoute == Destination.CART.route,
                    onClick = { navigateToDestination(Destination.CART) },
                    icon = {
                        if (cartCount > 0) {
                            BadgedBox(badge = { Badge { Text(text = cartCount.toString()) } }) {
                                Icon(imageVector = Destination.CART.icon, contentDescription = null)
                            }
                        } else {
                            Icon(imageVector = Destination.CART.icon, contentDescription = null)
                        }
                    },
                    label = { Text(text = Destination.CART.localizedLabel(shellStr)) },
                    colors = navColors,
                )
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
            onLogout = onLogout,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
        )
    }

    SnackbarHost(
        hostState = snackbarHostState,
        modifier = Modifier
            .align(Alignment.TopCenter)
            .statusBarsPadding()
            .padding(top = 70.dp, start = spacing.md, end = spacing.md),
    ) { snackbarData ->
        Snackbar(
            snackbarData = snackbarData,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            shape = MaterialTheme.shapes.medium,
        )
    }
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
    if (showOfflineDialog) {
        OfflineAlertDialog(onDismiss = { showOfflineDialog = false })
    }
    if (showNotificationsSheet) {
        NotificationsBottomSheet(
            onDismiss = { showNotificationsSheet = false },
            onNavigateToOrders = { navigateToDestination(Destination.ORDERS) },
            onNavigateToCatalog = { navigateToDestination(Destination.CATALOG) },
        )
    }
}

private fun Destination.localizedLabel(s: ShellStrings): String = when (this) {
    Destination.HOME -> s.navHome; Destination.CATALOG -> s.navCatalog; Destination.MAP -> s.navMap
    Destination.SHIPPING -> s.navShipping; Destination.ORDERS -> s.navOrders; Destination.CART -> s.titleCart
    Destination.FAVORITES -> s.titleFavorites; Destination.CHECKOUT -> s.titleCheckout; Destination.SETTINGS -> s.titleSettings
    Destination.PODCAST -> "Podcast Patrimonial"; Destination.MY_LIBRARY -> "Mis Cursos y Compras"
    Destination.ADMIN_REQUESTS -> "Solicitudes de Rol"
    Destination.ADMIN_CATALOG -> "Gestión de Catálogo"
}

private fun NavHostController.navigateToRootOrSecondary(destination: Destination) {
    if (destination.isTopLevel) {
        navigate(destination.route) {
            popUpTo(graph.findStartDestination().id) { saveState = false; inclusive = false }
            launchSingleTop = true; restoreState = false
        }
    } else {
        navigate(destination.route) { launchSingleTop = true }
    }
}
