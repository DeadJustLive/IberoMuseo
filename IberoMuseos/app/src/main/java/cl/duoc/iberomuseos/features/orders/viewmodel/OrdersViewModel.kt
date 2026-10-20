// @pca:start
// @id(feature.orders.viewmodel)
// @kind(viewmodel)
// @limit(lines: 120)
// @contract(viewmodel: uiState: StateFlow<OrdersUiState>, selectOrder(order)
// @relates(feature.orders.model)
// @relates(feature.orders.sampledata)
// @relates(feature.orders.state)
// @relates(core.presentation.baseviewmodel)
// @relates(core.error)
// @desc(ViewModel de Mis Solicitudes que observa OrdersSampleData, abre detalle de trazabilidad y simula estados de laboratorio)
// @pca:end
package cl.duoc.iberomuseos.features.orders.viewmodel

import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.presentation.BaseViewModel
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import cl.duoc.iberomuseos.features.orders.ui.OrdersSimulationScenario
import cl.duoc.iberomuseos.features.orders.ui.OrdersUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de Mis Solicitudes (`T17-01`). Observa [OrdersSampleData.ordersFlow] para reflejar
 * en vivo las compras confirmadas y los avances de estado de `SIM-01`.
 */
class OrdersViewModel : BaseViewModel() {

    private val _uiState = MutableStateFlow<OrdersUiState>(OrdersUiState.Loading)
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch(exceptionHandler) {
            OrdersSampleData.ordersFlow.collect { orders ->
                val current = _uiState.value
                val currentSelectedId = (current as? OrdersUiState.Success)?.selectedOrder?.id
                val updatedSelected = orders.firstOrNull { it.id == currentSelectedId }
                _uiState.value = if (orders.isEmpty()) {
                    OrdersUiState.Empty
                } else {
                    OrdersUiState.Success(
                        orders = orders,
                        selectedOrder = updatedSelected,
                    )
                }
            }
        }
    }

    fun selectOrder(order: OrderSummary) {
        val current = _uiState.value as? OrdersUiState.Success ?: return
        _uiState.value = current.copy(selectedOrder = order)
    }

    fun dismissDetail() {
        val current = _uiState.value as? OrdersUiState.Success ?: return
        _uiState.value = current.copy(selectedOrder = null)
    }

    fun applyScenario(scenario: OrdersSimulationScenario) {
        when (scenario) {
            OrdersSimulationScenario.LIST -> {
                OrdersSampleData.resetOrders()
                _uiState.value = OrdersUiState.Success(orders = OrdersSampleData.ordersFlow.value)
            }
            OrdersSimulationScenario.ADVANCE -> {
                OrdersSampleData.advanceOrderStatuses()
            }
            OrdersSimulationScenario.OFFLINE_ERROR -> {
                _uiState.value = OrdersUiState.Error(
                    message = "No pudimos actualizar los cambios de estado remotos. Tus solicitudes guardadas en Room siguen disponibles para consulta offline.",
                    cachedOrders = OrdersSampleData.ordersFlow.value.take(1),
                )
            }
            OrdersSimulationScenario.EMPTY -> {
                _uiState.value = OrdersUiState.Empty
            }
            OrdersSimulationScenario.LOADING -> {
                viewModelScope.launch(exceptionHandler) {
                    _uiState.value = OrdersUiState.Loading
                    delay(900L)
                    _uiState.value = OrdersUiState.Success(orders = OrdersSampleData.ordersFlow.value)
                }
            }
        }
    }

    fun retry() {
        applyScenario(OrdersSimulationScenario.LIST)
    }

    override fun handleErrorState(error: AppError) {
        _uiState.value = OrdersUiState.Error(
            message = error.userMessage,
            cachedOrders = OrdersSampleData.ordersFlow.value,
        )
    }
}
