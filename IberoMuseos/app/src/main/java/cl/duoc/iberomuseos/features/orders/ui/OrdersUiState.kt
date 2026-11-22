// @pca:start
// @id(feature.orders.state)
// @kind(model)
// @limit(lines: 60)
// @contract(states: Loading, Success(orders, selectedOrder, isOfflineFallback)
// @relates(feature.orders.model)
// @desc(Estados explícitos de UI para Mis Solicitudes incluyendo modal de detalle y respaldo offline Room)
// @pca:end
package cl.duoc.iberomuseos.features.orders.ui

import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import cl.duoc.iberomuseos.features.orders.model.OrdersSortOrder

/**
 * Estados de UI explícitos para Mis Solicitudes (`CONV-UI-02` / `T17-01`).
 */
sealed interface OrdersUiState {
    data object Loading : OrdersUiState

    data class Success(
        val orders: List<OrderSummary>,
        val selectedOrder: OrderSummary? = null,
        val isOfflineFallback: Boolean = false,
        val sortOrder: OrdersSortOrder = OrdersSortOrder.RECENT,
    ) : OrdersUiState

    data object Empty : OrdersUiState

    data class Error(
        val message: String,
        val cachedOrders: List<OrderSummary> = emptyList(),
    ) : OrdersUiState
}

/** Escenarios de simulación rápida en la pantalla de Mis Solicitudes. */
enum class OrdersSimulationScenario(val label: String) {
    LIST("Listado"),
    ADVANCE("Avanzar estado"),
    OFFLINE_ERROR("Error / Room"),
    EMPTY("Vacío"),
    LOADING("Cargando"),
}
