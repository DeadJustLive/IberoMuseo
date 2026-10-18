// @pca:start
// @id(feature.map.route)
// @kind(component)
// @limit(lines: 90)
// @contract(composable: MapRoute(modifier))
// @relates(feature.map.viewmodel)
// @relates(feature.map.screen)
// @desc(Stateful wrapper para Map: carga JSON, gestiona selección, abre URL/compartir)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.map.viewmodel.MapViewModel

/**
 * Stateful route de mapa (T06).
 */
@Composable
fun MapRoute(
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = viewModel(factory = MapViewModel.Factory(LocalContext.current)),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.loadMuseums()
    }

    MapScreen(
        uiState = uiState,
        onSelectMuseum = { museum -> viewModel.selectMuseum(museum) },
        onSetFilterCountry = { country -> viewModel.setFilterCountry(country) },
        onOpenVirtualVisit = { viewModel.openVirtualVisit() },
        onShare = { viewModel.shareMuseum() },
        modifier = modifier,
    )
}
