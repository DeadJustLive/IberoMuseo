// @pca:start
// @id(feature.orders.sampledata)
// @kind(util)
// @limit(lines: 150)
// @contract(data: ordersFlow: StateFlow<List<OrderSummary>>, addOrder(order)
// @relates(feature.orders.model)
// @desc(Estado reactivo compartido de pedidos con 3 órdenes iniciales sin emojis y mutaciones para Checkout y simulaciones Debug)
// @pca:end
package cl.duoc.iberomuseos.features.orders.data

import cl.duoc.iberomuseos.data.local.OrderEntity
import cl.duoc.iberomuseos.data.local.OrderLocalDao
import cl.duoc.iberomuseos.features.orders.model.OrderLineItem
import cl.duoc.iberomuseos.features.orders.model.OrderStatus
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Fuente reactiva en memoria de pedidos (`US-07`). Comparte estado con `CheckoutViewModel`
 * (al confirmar un pago) y con el panel de simulaciones Debug (`SIM-01`).
 */
object OrdersSampleData {

    val initialOrders: List<OrderSummary> = listOf(
        OrderSummary(
            id = "order-2026-05", code = "#2026-05", dateLabel = "20 Oct 2026 · 4 ítems",
            status = OrderStatus.PENDING, courierLabel = "Starken Nacional (2.85 kg)",
            subtotalClp = 119500, shippingClp = 4070, totalClp = 123570,
            items = listOf(
                OrderLineItem("Curso: Museología y Curaduría", "Virtual · 0 kg", 45000),
                OrderLineItem("Guía de Conservación Preventiva", "Físico · 0.45 kg", 18500),
                OrderLineItem("Papel Japón Libre de Ácido (x2)", "Físico · 2.4 kg", 56000),
            ),
        ),
        OrderSummary(
            id = "order-2026-04", code = "#2026-04", dateLabel = "18 Oct 2026 · 2 ítems",
            status = OrderStatus.IN_PROGRESS, courierLabel = "DHL Express · Destino: México (1.5 kg)",
            subtotalClp = 49000, shippingClp = 19500, totalClp = 68500,
            items = listOf(
                OrderLineItem("Curso: Curaduría Digital", "Virtual · 0 kg", 35000),
                OrderLineItem("Catálogo Patrimonial Iberoamericano", "Físico · 1.5 kg", 14000),
            ),
        ),
        OrderSummary(
            id = "order-2026-03", code = "#2026-03", dateLabel = "10 Oct 2026 · 1 curso virtual",
            status = OrderStatus.COMPLETED, courierLabel = "Exento de envío (0.0 kg · Modalidad Digital)",
            subtotalClp = 45000, shippingClp = 0, totalClp = 45000,
            items = listOf(OrderLineItem("Curso: Museografía Contemporánea", "Virtual · 0 kg", 45000)),
        ),
    )

    private val _ordersFlow = MutableStateFlow(initialOrders)
    val ordersFlow: StateFlow<List<OrderSummary>> = _ordersFlow.asStateFlow()

    private var orderDao: OrderLocalDao? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun attachOrderDao(dao: OrderLocalDao) {
        orderDao = dao
        scope.launch {
            dao.observeOrders().collect { cached ->
                if (cached.isNotEmpty()) {
                    val domainOrders = cached.map { it.toDomain() }
                    _ordersFlow.update { current ->
                        val cachedMap = domainOrders.associateBy { it.id }
                        val updatedCurrent = current.map { cachedMap[it.id] ?: it }
                        val existingIds = updatedCurrent.map { it.id }.toSet()
                        val newFromRoom = domainOrders.filterNot { it.id in existingIds }
                        val combined = newFromRoom + updatedCurrent
                        val recentOrder = combined.find { it.code.startsWith("#SOL-") || it.dateLabel.contains("Hoy") }
                        if (recentOrder != null && combined.firstOrNull()?.id != recentOrder.id) {
                            listOf(recentOrder) + combined.filterNot { it.id == recentOrder.id }
                        } else combined
                    }
                }
            }
        }
    }

    /** Registra o actualiza un pedido confirmado desde la pasarela de pagos. */
    fun addOrder(order: OrderSummary) {
        _ordersFlow.update { current -> listOf(order) + current.filterNot { it.code == order.code || it.id == order.id } }
        scope.launch { orderDao?.upsertAll(listOf(order.toEntity())) }
    }

    /** Avanza secuencialmente el estado de los pedidos activos (`SIM-01`). */
    fun advanceOrderStatuses() {
        _ordersFlow.update { current ->
            val updated = current.map { it.copy(status = it.status.next()) }
            scope.launch { orderDao?.upsertAll(updated.map { it.toEntity() }) }
            updated
        }
    }

    /** Reemplaza la lista en memoria y caché Room con pedidos reales sincronizados desde el backend. */
    fun replaceWithRemote(remoteOrders: List<OrderSummary>) {
        _ordersFlow.value = remoteOrders
        scope.launch {
            if (remoteOrders.isNotEmpty()) {
                orderDao?.upsertAll(remoteOrders.map { it.toEntity() })
            }
        }
    }

    /** Restaura los 3 pedidos iniciales de laboratorio. */
    fun resetOrders() {
        _ordersFlow.value = initialOrders
    }

    private fun serializeItems(items: List<OrderLineItem>): String =
        items.joinToString(";;") { "${it.title}::${it.modalityLabel}::${it.priceClp}" }

    private fun deserializeItems(raw: String, subtotal: Int): List<OrderLineItem> {
        if (raw.isBlank()) return listOf(OrderLineItem("Pedido Confirmado", "Patrimonio & Catálogo", subtotal))
        val parsed = raw.split(";;").mapNotNull { p ->
            val t = p.split("::")
            if (t.size >= 3) OrderLineItem(t[0], t[1], t[2].toIntOrNull() ?: 0) else null
        }
        return parsed.ifEmpty { listOf(OrderLineItem("Pedido Confirmado", "Patrimonio & Catálogo", subtotal)) }
    }

    private fun OrderEntity.toDomain(): OrderSummary = OrderSummary(
        id = id, code = code, dateLabel = dateLabel,
        status = when (statusName.uppercase()) {
            "COMPLETED", "ENTREGADO", "COMPLETADA" -> OrderStatus.COMPLETED
            "IN_PROGRESS", "EN_CURSO", "EN_TRANSITO", "EN_TRÁNSITO", "EN PROCESO" -> OrderStatus.IN_PROGRESS
            else -> OrderStatus.PENDING
        },
        courierLabel = courierLabel, subtotalClp = subtotalClp, shippingClp = shippingClp,
        totalClp = totalClp, items = deserializeItems(itemsSummary, subtotalClp),
    )

    private fun OrderSummary.toEntity(): OrderEntity = OrderEntity(
        id = id, code = code, dateLabel = dateLabel, statusName = status.name,
        courierLabel = courierLabel, subtotalClp = subtotalClp, shippingClp = shippingClp, totalClp = totalClp,
        itemsSummary = serializeItems(items),
    )
}
