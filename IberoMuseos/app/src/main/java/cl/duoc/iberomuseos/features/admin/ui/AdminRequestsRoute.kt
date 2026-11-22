// @pca:start
// @id(feature.admin.route)
// @kind(component)
// @limit(lines: 55)
// @contract(composable: AdminRequestsRoute(modifier, viewModel))
// @relates(feature.admin.viewmodel, feature.admin.screen, core.network.connectivity)
// @desc(Route stateful de la bandeja administrativa de roles con verificación de sesión online)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.features.admin.model.RoleRequestStatus
import cl.duoc.iberomuseos.features.admin.viewmodel.AdminRequestsViewModel

@Composable
fun AdminRequestsRoute(
    modifier: Modifier = Modifier,
    viewModel: AdminRequestsViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isOffline by ConnectivityObserver.isOfflineFlow.collectAsStateWithLifecycle()

    LaunchedEffect(isOffline) {
        viewModel.verifyAndLoad()
    }

    AdminRequestsScreen(
        uiState = uiState,
        onApprove = { id, reason -> viewModel.decideRequest(id, RoleRequestStatus.APPROVED, reason) },
        onReject = { id, reason -> viewModel.decideRequest(id, RoleRequestStatus.REJECTED, reason) },
        onRefreshToken = viewModel::refreshToken,
        onRetry = viewModel::verifyAndLoad,
        modifier = modifier,
    )
}
