// @pca:start
// @id(feature.catalog.detail.route)
// @kind(component)
// @limit(lines: 60)
// @relates(feature.catalog.detail.state)
// @relates(feature.catalog.detail.viewmodel)
// @relates(feature.catalog.detail.screen)
// @desc(Route stateful del detalle de ítem: conecta el ViewModel con la Screen stateless)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.catalog.viewmodel.ItemDetailViewModel

@Composable
fun ItemDetailRoute(
    viewModel: ItemDetailViewModel = viewModel(),
    onBack: () -> Unit = {},
    onAddToCart: (id: String, type: String) -> Unit = { _, _ -> }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val success = uiState as? ItemDetailUiState.Success

    ItemDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleFavorite = viewModel::onToggleFavorite,
        onAddToCart = { success?.let { onAddToCart(it.id, it.type) } },
        onRetry = viewModel::retry
    )
}
