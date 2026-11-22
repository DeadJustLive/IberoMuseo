// @pca:start
// @id(feature.admin.catalog.route)
// @kind(component)
// @limit(lines: 65)
// @contract(composable: AdminCatalogRoute(onCatalogMutated, modifier, viewModel))
// @relates(feature.admin.catalog.viewmodel, feature.admin.catalog.screen, core.network.connectivity)
// @desc(Route stateful del CRUD administrativo de catálogo conectado a conectividad y verificación online)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.features.admin.viewmodel.AdminCatalogViewModel

@Composable
fun AdminCatalogRoute(
    onCatalogMutated: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AdminCatalogViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isOffline by ConnectivityObserver.isOfflineFlow.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(isOffline) {
        viewModel.verifyAndLoad()
    }

    AdminCatalogScreen(
        uiState = uiState,
        onSaveProduct = { id, req, uri ->
            viewModel.saveProduct(id, req, uri, context)
            onCatalogMutated()
        },
        onDeleteProduct = { id, name ->
            viewModel.deleteProduct(id, name)
            onCatalogMutated()
        },
        onRefreshToken = viewModel::verifyAndLoad,
        onRetry = viewModel::verifyAndLoad,
        modifier = modifier,
    )
}
