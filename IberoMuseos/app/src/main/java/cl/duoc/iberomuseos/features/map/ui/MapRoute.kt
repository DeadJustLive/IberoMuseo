// @pca:start
// @id(feature.map.route)
// @kind(component)
// @limit(lines: 80)
// @contract(composable: MapRoute(modifier, onNavigateToMuseumDetail, viewModel)
// @relates(feature.map.viewmodel)
// @relates(feature.map.screen)
// @relates(feature.map.detail.route)
// @desc(Route stateful de Map: conecta el ViewModel, filtra por país/búsqueda y maneja navegación a ficha de detalle)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.map.ui.detail.MuseumDetailRoute
import cl.duoc.iberomuseos.features.map.viewmodel.MapViewModel

/**
 * Stateful route de mapa (T06). Conecta ViewModel y permite ver ficha completa.
 */
@Composable
fun MapRoute(
    modifier: Modifier = Modifier,
    onNavigateToMuseumDetail: ((String) -> Unit)? = null,
    viewModel: MapViewModel = viewModel(factory = MapViewModel.Factory(LocalContext.current)),
) {
    var viewingDetailId by rememberSaveable { mutableStateOf<String?>(null) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val session by UserSessionStore.sessionFlow.collectAsStateWithLifecycle()
    val canManageMuseums = session.role == UserRole.INSTITUTION || session.role == UserRole.RESEARCHER

    if (viewingDetailId != null) {
        MuseumDetailRoute(
            museumId = viewingDetailId,
            onBack = { viewingDetailId = null },
            modifier = modifier,
        )
    } else {
        MapScreen(
            uiState = uiState,
            canManageMuseums = canManageMuseums,
            onSelectMuseum = { museum -> viewModel.selectMuseum(museum) },
            onSetFilterCountry = { country -> viewModel.setFilterCountry(country) },
            onSearchQueryChange = { query -> viewModel.setSearchQuery(query) },
            onToggleControlsExpanded = { viewModel.toggleControlsExpanded() },
            onOpenVirtualVisit = { viewModel.openVirtualVisit() },
            onShare = { viewModel.shareMuseum() },
            onCreateMuseum = { name, city, country, typology, lat, lon, description ->
                viewModel.createRemoteMuseum(name, city, country, typology, lat, lon, description)
            },
            onDeleteMuseum = { museumId -> viewModel.deleteRemoteMuseum(museumId) },
            onNavigateToDetail = { id ->
                if (onNavigateToMuseumDetail != null) {
                    onNavigateToMuseumDetail(id)
                } else {
                    viewingDetailId = id
                }
            },
            modifier = modifier,
        )
    }
}
