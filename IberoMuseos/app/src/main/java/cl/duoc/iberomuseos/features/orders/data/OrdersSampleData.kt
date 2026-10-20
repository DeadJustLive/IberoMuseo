// @pca:start
// @id(feature.orders.sampledata)
// @kind(util)
// @limit(lines: 110)
// @contract(data: ordersFlow: StateFlow<List<OrderSummary>>, addOrder(order)
// @relates(feature.orders.model)
// @desc(Estado reactivo compartido de solicitudes con 3 órdenes iniciales y mutaciones para Checkout y simulaciones Debug)
// @pca:end
package cl.duoc.iberomuseos.features.orders.data

import cl.duoc.iberomuseos.features.orders.model.OrderLineItem
import cl.duoc.iberomuseos.features.orders.model.OrderStatus
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Fuente reactiva en memoria de solicitudes (`US-07`). Comparte estado con `CheckoutViewModel`
 * (al confirmar un pago) y con el panel de simulaciones Debug (`SIM-01`).
 */
object OrdersSampleData {

    val initialOrders: List<OrderSummary> = listOf(
        OrderSummary(
            id = "order-2026-05",
            code = "#2026-05",
            dateLabel = "20 Oct 2026 · 4 ítems (1 curso virtual + 3 físicos)",
            status = OrderStatus.PENDING,
            courierLabel = "Starken Nacional (2.85 kg)",
            subtotalClp = 119500,
            shippingClp = 4070,
            totalClp = 123570,
            items = listOf(
                OrderLineItem("Curso: Museología y Curaduría", "💻 Virtual · 0 kg", 45000),
                OrderLineItem("Guía de Conservación Preventiva", "📕 Físico · 0.45 kg", 18500),
                OrderLineItem("Papel Japón Libre de Ácido (×2)", "📦 Físico · 2.4 kg", 56000),
            ),
        ),
        OrderSummary(
            id = "order-2026-04",
            code = "#2026-04",
            dateLabel = "18 Oct 2026 · 2 ítems",
            status = OrderStatus.IN_PROGRESS,
            courierLabel = "DHL Express · Destino: México (1.5 kg)",
            subtotalClp = 49000,
            shippingClp = 19500,
            totalClp = 68500,
            items = listOf(
                OrderLineItem("Curso: Curaduría Digital", "💻 Virtual · 0 kg", 35000),
                OrderLineItem("Catálogo Patrimonial Iberoamericano", "📕 Físico · 1.5 kg", 14000),
            ),
        ),
        OrderSummary(
            id = "order-2026-03",
            code = "#2026-03",
            dateLabel = "10 Oct 2026 · 1 curso virtual",
            status = OrderStatus.COMPLETED,
            courierLabel = "Exento de envío (0.0 kg · Modalidad Digital)",
            subtotalClp = 45000,
            shippingClp = 0,
            totalClp = 45000,
            items = listOf(
                OrderLineItem("Curso: Museografía Contemporánea", "💻 Virtual · 0 kg", 45000),
            ),
        ),
    )

    private val _ordersFlow = MutableStateFlow(initialOrders)
    val ordersFlow: StateFlow<List<OrderSummary>> = _ordersFlow.asStateFlow()

    /** Registra o actualiza una solicitud confirmada desde la pasarela de pagos. */
    fun addOrder(order: OrderSummary) {
        _ordersFlow.update { current ->
            listOf(order) + current.filterNot { it.code == order.code }
        }
    }

    /** Avanza secuencialmente el estado de las solicitudes activas (`SIM-01`). */
    fun advanceOrderStatuses() {
        _ordersFlow.update { current ->
            current.map { order -> order.copy(status = order.status.next()) }
        }
    }

    /** Restaura las 3 solicitudes iniciales de laboratorio. */
    fun resetOrders() {
        _ordersFlow.value = initialOrders
    }
}
