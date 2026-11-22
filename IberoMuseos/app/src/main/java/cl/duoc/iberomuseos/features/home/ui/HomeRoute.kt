// @pca:start
// @id(home.route)
// @kind(component)
// @limit(lines: 85)
// @contract(composable: HomeRoute(onNavigateTo, modifier, onOpenItemDetail, onNavigateToCategory, viewModel))
// @relates(home.viewmodel)
// @relates(home.screen)
// @relates(home.sampledata)
// @relates(feature.catalog.model)
// @relates(core.theme)
// @desc(Composable stateful del Home: conecta el ViewModel, observa su estado y delega en HomeScreen)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.admin.ui.AdminRequestsUiState
import cl.duoc.iberomuseos.features.admin.viewmodel.AdminRequestsViewModel
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.home.viewmodel.HomeViewModel
import cl.duoc.iberomuseos.features.shell.navigation.Destination

@Composable
fun HomeRoute(
    onNavigateTo: (Destination) -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToCategory: (CatalogCategory) -> Unit = {},
    onOpenItemDetail: (String) -> Unit = { onNavigateTo(Destination.CATALOG) },
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(LocalContext.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val recentlyViewed by HomeSampleData.recentlyViewedFlow.collectAsStateWithLifecycle()
    val session by UserSessionStore.sessionFlow.collectAsStateWithLifecycle()

    var adminUiState: AdminRequestsUiState? = null
    var onRefreshAdminToken: () -> Unit = {}
    if (session.isAdmin) {
        val adminVm: AdminRequestsViewModel = viewModel()
        val isOffline by ConnectivityObserver.isOfflineFlow.collectAsStateWithLifecycle()
        LaunchedEffect(session.userEmail, session.authToken, isOffline) {
            adminVm.verifyAndLoad()
        }
        adminUiState = adminVm.uiState.collectAsStateWithLifecycle().value
        onRefreshAdminToken = adminVm::refreshToken
    }

    HomeScreen(
        uiState = uiState,
        onNavigateTo = onNavigateTo,
        onRetry = viewModel::loadHome,
        modifier = modifier,
        recentlyViewed = recentlyViewed,
        onOpenItemDetail = onOpenItemDetail,
        onNavigateToCategory = onNavigateToCategory,
        isAdmin = session.isAdmin,
        adminUiState = adminUiState,
        onRefreshAdminToken = onRefreshAdminToken,
    )
}
