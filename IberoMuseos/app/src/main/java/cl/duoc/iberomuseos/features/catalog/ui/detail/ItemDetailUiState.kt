// @pca:start
// @id(feature.catalog.detail.state)
// @kind(model)
// @limit(lines: 65)
// @contract(states: Loading, Success, Error)
// @relates(feature.catalog.detail.viewmodel)
// @relates(feature.catalog.detail.route)
// @relates(feature.catalog.model)
// @desc(UiState del detalle de ítem con peso físico, cantidad, especificaciones 2x2 y feedback de adición al carrito)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail

import cl.duoc.iberomuseos.features.catalog.model.formatBadgeWeight
import cl.duoc.iberomuseos.features.catalog.model.formatClpPrice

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
        val isProcessing: Boolean = false,
        val unitPrice: Double = 45000.0,
        val weightKg: Double = 0.0,
        val quantity: Int = 1,
        val specs: List<Pair<String, String>> = emptyList(),
        val addedFeedback: String? = null,
        val foreignPricesLabel: String? = null,
    ) : ItemDetailUiState {
        val isVirtual: Boolean get() = weightKg <= 0.0
        val totalWeightKg: Double get() = weightKg * quantity
        val modalityBannerLabel: String
            get() = if (isVirtual) {
                "MODALIDAD VIRTUAL · 0.0 KG"
            } else {
                "PRODUCTO FÍSICO · ${formatBadgeWeight(weightKg).uppercase()}"
            }
        val subtotalLabel: String
            get() = formatClpPrice(unitPrice * quantity)
    }

    data class Error(val message: String) : ItemDetailUiState
}
