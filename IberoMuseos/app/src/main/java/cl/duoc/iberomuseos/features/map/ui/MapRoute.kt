// @pca:start
// @id(feature.map.route)
// @kind(component)
// @limit(lines: 60)
// @contract(composable: MapRoute(modifier))
// @relates(feature.map.viewmodel)
// @relates(feature.map.screen)
// @desc(Route stateful de Map: conecta el ViewModel (carga en init) y delega en MapScreen)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.map.viewmodel.MapViewModel

/**
 * Stateful route de mapa (T06). El ViewModel carga los museos en su `init`;
 * aquí solo se observa el estado y se delega en [MapScreen].
 */
@Composable
fun MapRoute(
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = viewModel(factory = MapViewModel.Factory(LocalContext.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MapScreen(
        uiState = uiState,
        onSelectMuseum = { museum -> viewModel.selectMuseum(museum) },
        onSetFilterCountry = { country -> viewModel.setFilterCountry(country) },
        onOpenVirtualVisit = { viewModel.openVirtualVisit() },
        onShare = { viewModel.shareMuseum() },
        modifier = modifier,
    )
}
