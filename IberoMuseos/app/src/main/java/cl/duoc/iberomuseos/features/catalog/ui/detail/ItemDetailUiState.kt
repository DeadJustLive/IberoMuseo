// @pca:start
// @id(feature.catalog.detail.state)
// @kind(model)
// @limit(lines: 40)
// @relates(feature.catalog.detail.viewmodel)
// @relates(feature.catalog.detail.route)
// @desc(UiState del detalle de ítem con estados explícitos Loading/Success/Error)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail

/** Estados UI explícitos del detalle de ítem (CONV-UI-02). */
sealed interface ItemDetailUiState {
    data object Loading : ItemDetailUiState

    data class Success(
        val id: String,
        val type: String,
        val title: String,
        val description: String,
        val priceLabel: String,
        val imageUrl: String,
        val isFavorite: Boolean,
        val isProcessing: Boolean = false
    ) : ItemDetailUiState

    data class Error(val message: String) : ItemDetailUiState
}
