// @pca:start
// @id(feature.catalog.detail.route)
// @kind(component)
// @limit(lines: 70)
// @contract(composable: ItemDetailRoute(itemId, viewModel, onBack, onAddToCart, modifier)
// @relates(feature.catalog.detail.state)
// @relates(feature.catalog.detail.viewmodel)
// @relates(feature.catalog.detail.screen)
// @desc(Route stateful del detalle de ítem: acepta itemId opcional, conecta ItemDetailViewModel y notifica adición al carrito)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.catalog.viewmodel.ItemDetailViewModel

@Composable
fun ItemDetailRoute(
    modifier: Modifier = Modifier,
    itemId: String? = null,
    viewModel: ItemDetailViewModel = viewModel(),
    onBack: () -> Unit = {},
    onAddToCart: (id: String, type: String) -> Unit = { _, _ -> }
) {
    LaunchedEffect(itemId) {
        viewModel.loadItem(itemId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val success = uiState as? ItemDetailUiState.Success

    ItemDetailScreen(
        modifier = modifier,
        uiState = uiState,
        onBack = onBack,
        onToggleFavorite = viewModel::onToggleFavorite,
        onDecrementQty = viewModel::onDecrementQty,
        onIncrementQty = viewModel::onIncrementQty,
        onAddToCart = {
            viewModel.onAddToCartFeedback()
            success?.let { onAddToCart(it.id, it.type) }
        },
        onRetry = viewModel::retry
    )
}
