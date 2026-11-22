// @pca:start
// @id(feature.orders.viewmodel)
// @kind(viewmodel)
// @limit(lines: 205)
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
import cl.duoc.iberomuseos.core.network.NetworkClient
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.UpdateOrderStatusRequestDto
import cl.duoc.iberomuseos.core.network.error.safeApiCall
import cl.duoc.iberomuseos.core.presentation.BaseViewModel
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.model.OrderLineItem
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import cl.duoc.iberomuseos.features.orders.model.OrdersSortOrder
import cl.duoc.iberomuseos.features.orders.ui.OrdersSimulationScenario
import cl.duoc.iberomuseos.features.orders.ui.OrdersUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de Mis Solicitudes (`T17-01`). Observa [OrdersSampleData.ordersFlow] para reflejar
 * en vivo las compras confirmadas y los avances de estado de `SIM-01`.
 */
class OrdersViewModel(
    private val backendApi: IberoMuseosApiService = NetworkClient.backendApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow<OrdersUiState>(OrdersUiState.Loading)
    val uiState: StateFlow<OrdersUiState> = _uiState.asStateFlow()
    private var currentSortOrder: OrdersSortOrder = OrdersSortOrder.RECENT

    init {
        viewModelScope.launch(exceptionHandler) {
            OrdersSampleData.ordersFlow.collect { orders ->
                val current = _uiState.value
                val currentSelectedId = (current as? OrdersUiState.Success)?.selectedOrder?.id
                val sorted = sortOrders(orders, currentSortOrder)
                val updatedSelected = sorted.firstOrNull { it.id == currentSelectedId }
                _uiState.value = if (sorted.isEmpty()) {
                    OrdersUiState.Empty
                } else {
                    OrdersUiState.Success(
                        orders = sorted,
                        selectedOrder = updatedSelected,
                        sortOrder = currentSortOrder,
                    )
                }
            }
        }
        syncWithBackend()
    }

    fun setSortOrder(sortOrder: OrdersSortOrder) {
        currentSortOrder = sortOrder
        val current = _uiState.value as? OrdersUiState.Success ?: return
        _uiState.value = current.copy(
            orders = sortOrders(OrdersSampleData.ordersFlow.value, sortOrder),
            sortOrder = sortOrder,
        )
    }

    private fun sortOrders(orders: List<OrderSummary>, sortOrder: OrdersSortOrder): List<OrderSummary> = when (sortOrder) {
        OrdersSortOrder.RECENT -> orders
        OrdersSortOrder.OLDEST -> orders.reversed()
        OrdersSortOrder.ASC -> orders.sortedBy { it.code }
        OrdersSortOrder.DESC -> orders.sortedByDescending { it.code }
        OrdersSortOrder.AMOUNT_DESC -> orders.sortedByDescending { it.totalClp }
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
                    message = "No pudimos actualizar los cambios de estado remotos. Tus pedidos guardados en Room siguen disponibles para consulta offline.",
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
        syncWithBackend()
    }

    fun syncWithBackend() {
        viewModelScope.launch(exceptionHandler) {
            val session = UserSessionStore.sessionFlow.value
            val callResult = safeApiCall(ioDispatcher) {
                if (!session.isGuest && session.userEmail.isNotBlank()) {
                    backendApi.getOrdersByEmail(session.userEmail)
                } else {
                    backendApi.getOrders()
                }
            }
            callResult.onSuccess { remoteOrders ->
                val mapped = remoteOrders.map { dto ->
                    val parsedItems = if (dto.itemsSummary.isNullOrBlank()) {
                        emptyList()
                    } else {
                        dto.itemsSummary.split(",").map { raw ->
                            OrderLineItem(
                                title = raw.trim(),
                                modalityLabel = dto.tipoEntrega,
                                priceClp = dto.subtotal.toInt(),
                            )
                        }
                    }
                    OrderSummary(
                        id = "remote-${dto.id}",
                        code = "#${dto.trackingCode}",
                        dateLabel = dto.fechaEntregaEstimada ?: "Sincronizado desde servidor",
                        status = when (dto.estado.uppercase()) {
                            "EN_PROCESO", "ENVIADO" -> cl.duoc.iberomuseos.features.orders.model.OrderStatus.IN_PROGRESS
                            "ENTREGADO" -> cl.duoc.iberomuseos.features.orders.model.OrderStatus.COMPLETED
                            else -> cl.duoc.iberomuseos.features.orders.model.OrderStatus.PENDING
                        },
                        courierLabel = dto.courierLabel ?: "Starken",
                        subtotalClp = dto.subtotal.toInt(),
                        shippingClp = dto.costoEnvio.toInt(),
                        totalClp = dto.total.toInt(),
                        items = parsedItems,
                        remoteId = dto.id,
                    )
                }
                OrdersSampleData.replaceWithRemote(mapped)
            }
        }
    }

    fun updateRemoteStatus(remoteOrderId: Long, newStatus: String) {
        viewModelScope.launch(exceptionHandler) {
            safeApiCall(ioDispatcher) { backendApi.updateOrderStatus(remoteOrderId, UpdateOrderStatusRequestDto(newStatus)) }
                .onSuccess {
                    dismissDetail()
                    syncWithBackend()
                }
        }
    }

    fun deleteRemoteOrder(remoteOrderId: Long) {
        viewModelScope.launch(exceptionHandler) {
            safeApiCall(ioDispatcher) { backendApi.deleteOrder(remoteOrderId) }
                .onSuccess {
                    dismissDetail()
                    syncWithBackend()
                }
        }
    }

    override fun handleErrorState(error: AppError) {
        _uiState.value = OrdersUiState.Error(
            message = error.userMessage,
            cachedOrders = OrdersSampleData.ordersFlow.value,
        )
    }
}
