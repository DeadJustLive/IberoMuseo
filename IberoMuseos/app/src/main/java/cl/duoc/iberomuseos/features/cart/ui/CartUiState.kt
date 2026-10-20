// @pca:start
// @id(feature.cart.state)
// @kind(model)
// @limit(lines: 50)
// @contract(states: Loading, Success(items, totals, isProcessing)
// @relates(feature.cart.model)
// @relates(feature.cart.route)
// @relates(feature.cart.viewmodel)
// @desc(UiState del feature Carrito con los cuatro estados explícitos, la variante isProcessing del CTA y el evento de snackbar)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui

import cl.duoc.iberomuseos.features.cart.model.CartItem
import cl.duoc.iberomuseos.features.cart.model.CartTotals

/** Estados UI explícitos para la pantalla de Carrito (CONV-UI-02 / UDF). */
sealed interface CartUiState {
    data object Loading : CartUiState

    /**
     * [isProcessing] deshabilita el CTA crítico "Continuar a cotización" mientras se confirma
     * la acción (CMP-EVT-01); los steppers también se bloquean para evitar dobles toques.
     */
    data class Success(
        val items: List<CartItem>,
        val totals: CartTotals,
        val isProcessing: Boolean = false,
    ) : CartUiState

    data object Empty : CartUiState

    data class Error(val message: String) : CartUiState
}

/**
 * Eventos one-shot del carrito (fuera del UiState para no re-mostrar el snackbar
 * en recomposiciones). La Route los consume con `LaunchedEffect`.
 */
sealed interface CartEvent {
    data class ItemRemoved(val title: String) : CartEvent
}
