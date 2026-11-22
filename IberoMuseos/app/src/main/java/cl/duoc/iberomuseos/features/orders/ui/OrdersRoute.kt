// @pca:start
// @id(feature.orders.route)
// @kind(component)
// @limit(lines: 85)
// @contract(composable: OrdersRoute(onExploreCatalog, modifier, viewModel)
// @relates(feature.orders.viewmodel)
// @relates(feature.orders.state)
// @relates(feature.orders.screen)
// @desc(Route stateful de Mis Solicitudes que conecta OrdersViewModel con OrdersScreen)
// @pca:end
package cl.duoc.iberomuseos.features.orders.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.features.orders.viewmodel.OrdersViewModel

/**
 * Route stateful de Mis Solicitudes (`T17-01`).
 */
@Composable
fun OrdersRoute(
    onExploreCatalog: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: OrdersViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    OrdersScreen(
        uiState = uiState,
        onOrderClick = viewModel::selectOrder,
        onDismissDetail = viewModel::dismissDetail,
        onExploreCatalog = onExploreCatalog,
        onRetry = viewModel::retry,
        onScenarioSelected = viewModel::applyScenario,
        onSortOrderSelected = viewModel::setSortOrder,
        onSyncClick = viewModel::syncWithBackend,
        showDevToolsToggle = BuildConfig.DEBUG,
        onConfirmReception = { id -> viewModel.updateRemoteStatus(id, "ENTREGADO") },
        onCancelOrder = { id -> viewModel.updateRemoteStatus(id, "CANCELADO") },
        onDeleteOrder = viewModel::deleteRemoteOrder,
        modifier = modifier,
    )
}
