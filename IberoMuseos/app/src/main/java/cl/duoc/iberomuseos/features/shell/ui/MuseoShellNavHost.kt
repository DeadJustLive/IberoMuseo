// @pca:start
// @id(feature.shell.navhost)
// @kind(component)
// @limit(lines: 225)
// @contract(composable: MuseoShellNavHost(navController, catalogResetTrigger, onNavigateTo, onOpenDebugPanel, onOpenScanner, onShowMessage, modifier))
// @relates(feature.shell.destination)
// @relates(data.local.sync)
// @relates(feature.catalog.sampledata)
// @relates(home.sampledata)
// @relates(home.models)
// @relates(home.route)
// @relates(feature.catalog.route)
// @relates(feature.catalog.detail.route)
// @relates(feature.catalog.favorites.route)
// @relates(feature.podcast.route)
// @relates(feature.map.route)
// @relates(feature.shipping.route)
// @relates(feature.checkout.route)
// @relates(feature.orders.route)
// @relates(feature.cart.route)
// @relates(settings.route)
// @desc(NavHost del Shell central conectado con CartSessionStore Room, reinicio de Catalogo y todas las rutas de la app)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.admin.ui.AdminCatalogRoute
import cl.duoc.iberomuseos.features.admin.ui.AdminRequestsRoute

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.features.cart.ui.CartRoute
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.ui.CatalogRoute
import cl.duoc.iberomuseos.features.catalog.ui.detail.ItemDetailRoute
import cl.duoc.iberomuseos.features.catalog.ui.favorites.FavoritesRoute
import cl.duoc.iberomuseos.features.checkout.ui.CheckoutRoute
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.home.model.RecentItemKind
import cl.duoc.iberomuseos.features.home.model.RecentlyViewedItem
import cl.duoc.iberomuseos.features.home.ui.HomeRoute
import cl.duoc.iberomuseos.features.library.ui.MyLibraryRoute
import cl.duoc.iberomuseos.features.map.ui.MapRoute
import cl.duoc.iberomuseos.features.orders.ui.OrdersRoute
import cl.duoc.iberomuseos.features.podcast.ui.PodcastRoute
import cl.duoc.iberomuseos.features.settings.ui.SettingsRoute
import cl.duoc.iberomuseos.features.shell.navigation.Destination
import cl.duoc.iberomuseos.features.shipping.ui.ShippingRoute

const val ROUTE_ITEM_DETAIL_PREFIX = "item_detail"
private const val ROUTE_ITEM_DETAIL_PATTERN = "$ROUTE_ITEM_DETAIL_PREFIX/{itemId}"

@Composable
fun MuseoShellNavHost(
    navController: NavHostController,
    catalogResetTrigger: Int,
    onNavigateTo: (Destination) -> Unit,
    onOpenDebugPanel: () -> Unit,
    onOpenScanner: () -> Unit,
    onShowMessage: (String) -> Unit,
    onLogout: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedCourier by rememberSaveable { mutableStateOf("Starken Nacional") }
    var selectedShippingCost by rememberSaveable { mutableIntStateOf(4070) }
    var targetCatalogCategory by remember { mutableStateOf<CatalogCategory?>(null) }

    val handleAddProductToCart: (String) -> Unit = { itemId ->
        val product = CatalogSampleData.findProductById(itemId)
        CartSessionStore.addCatalogItem(
            catalogItemId = product.id,
            title = product.title,
            unitPrice = product.price,
            weightKg = product.weightKg,
            isVirtual = product.isVirtual,
            type = product.category.name,
            meta = product.subtitle,
        )
        onShowMessage("«${product.title}» añadido al carrito")
    }

    NavHost(
        navController = navController,
        startDestination = Destination.startDestination.route,
        enterTransition = { fadeIn(tween(260)) + slideInHorizontally(tween(260)) { it / 6 } },
        exitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { -it / 6 } },
        popEnterTransition = { fadeIn(tween(260)) + slideInHorizontally(tween(260)) { -it / 6 } },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 6 } },
        modifier = modifier,
    ) {
        composable(Destination.HOME.route) {
            HomeRoute(
                onNavigateTo = onNavigateTo,
                onNavigateToCategory = { category ->
                    targetCatalogCategory = category
                    onNavigateTo(Destination.CATALOG)
                },
                onOpenItemDetail = { itemId -> navController.navigate("$ROUTE_ITEM_DETAIL_PREFIX/$itemId") },
            )
        }
        composable(Destination.CATALOG.route) {
            CatalogRoute(
                resetTrigger = catalogResetTrigger,
                targetCategory = targetCatalogCategory,
                onTargetCategoryConsumed = { targetCatalogCategory = null },
                onItemClick = { itemId -> navController.navigate("$ROUTE_ITEM_DETAIL_PREFIX/$itemId") },
                onAddToCart = handleAddProductToCart,
                onOpenFavorites = { onNavigateTo(Destination.FAVORITES) },
                onOpenScanner = onOpenScanner,
            )
        }
        composable(Destination.MAP.route) {
            MapRoute()
        }
        composable(Destination.PODCAST.route) {
            PodcastRoute(onBack = { navController.navigateUp() })
        }
        composable(Destination.SHIPPING.route) {
            ShippingRoute()
        }
        composable(Destination.ORDERS.route) {
            OrdersRoute(onExploreCatalog = { onNavigateTo(Destination.CATALOG) })
        }
        composable(Destination.CART.route) {
            CartRoute(
                onContinueToShipping = { courier, cost ->
                    selectedCourier = courier
                    selectedShippingCost = cost
                    onNavigateTo(Destination.CHECKOUT)
                },
                onExploreCatalog = { onNavigateTo(Destination.CATALOG) },
            )
        }
        composable(Destination.SETTINGS.route) {
            SettingsRoute(
                onNavigateTo = onNavigateTo,
                onOpenDebugPanel = onOpenDebugPanel,
                onLogout = onLogout,
            )
        }
        composable(Destination.FAVORITES.route) {
            FavoritesRoute(
                onItemClick = { itemId -> navController.navigate("$ROUTE_ITEM_DETAIL_PREFIX/$itemId") },
                onAddToCart = handleAddProductToCart,
                onExploreCatalog = { onNavigateTo(Destination.CATALOG) },
            )
        }
        composable(Destination.MY_LIBRARY.route) {
            MyLibraryRoute(
                onOpenOrders = { onNavigateTo(Destination.ORDERS) },
                onExploreCatalog = { onNavigateTo(Destination.CATALOG) },
            )
        }
        composable(Destination.ADMIN_REQUESTS.route) {
            val session by UserSessionStore.sessionFlow.collectAsStateWithLifecycle()
            if (session.isAdmin) {
                AdminRequestsRoute()
            } else {
                LaunchedEffect(Unit) { onNavigateTo(Destination.HOME) }
            }
        }
        composable(Destination.ADMIN_CATALOG.route) {
            val session by UserSessionStore.sessionFlow.collectAsStateWithLifecycle()
            if (session.isAdmin) {
                AdminCatalogRoute()
            } else {
                LaunchedEffect(Unit) { onNavigateTo(Destination.HOME) }
            }
        }
        composable(Destination.CHECKOUT.route) {
            CheckoutRoute(
                courierName = selectedCourier,
                shippingCostClp = selectedShippingCost,
                onNavigateToOrders = { onNavigateTo(Destination.ORDERS) },
                onNavigateHome = { onNavigateTo(Destination.HOME) },
                onNavigateToCart = { onNavigateTo(Destination.CART) },
            )
        }
        composable(
            route = ROUTE_ITEM_DETAIL_PATTERN,
            arguments = listOf(navArgument("itemId") { type = NavType.StringType }),
        ) { entry ->
            val itemId = entry.arguments?.getString("itemId")
            LaunchedEffect(itemId) {
                if (itemId != null) {
                    val product = CatalogSampleData.findProductById(itemId)
                    HomeSampleData.recordViewed(
                        RecentlyViewedItem(
                            id = product.id,
                            kind = if (product.category == CatalogCategory.COURSES) RecentItemKind.COURSE else RecentItemKind.PRODUCT,
                            title = product.title,
                            subtitle = product.subtitle,
                            imageUrl = product.imageUrl,
                        )
                    )
                }
            }
            ItemDetailRoute(
                itemId = itemId,
                onBack = { navController.navigateUp() },
                onAddToCart = { id, _ -> handleAddProductToCart(id) },
            )
        }
    }
}
