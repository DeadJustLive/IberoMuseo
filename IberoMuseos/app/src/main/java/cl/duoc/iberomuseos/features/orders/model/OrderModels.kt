// @pca:start
// @id(feature.orders.model)
// @kind(model)
// @limit(lines: 75)
// @contract(models: OrderStatus, OrderLineItem, OrderSummary)
// @desc(Modelos de dominio de Solicitudes: estados de trazabilidad, líneas adquiridas y resumen financiero)
// @pca:end
package cl.duoc.iberomuseos.features.orders.model

/**
 * Estados secuenciales de trazabilidad de una solicitud (US-07):
 * `Pendiente (1) → En proceso (2) → Completada (3)`.
 */
enum class OrderStatus(val label: String, val stepIndex: Int) {
    PENDING(label = "Pendiente", stepIndex = 1),
    IN_PROGRESS(label = "En proceso", stepIndex = 2),
    COMPLETED(label = "Completada", stepIndex = 3),
    ;

    /** Avanza al siguiente estado de trazabilidad (o permanece en [COMPLETED]). */
    fun next(): OrderStatus = when (this) {
        PENDING -> IN_PROGRESS
        IN_PROGRESS -> COMPLETED
        COMPLETED -> COMPLETED
    }
}

/** Ítem adquirido dentro de una solicitud confirmada. */
data class OrderLineItem(
    val title: String,
    val modalityLabel: String,
    val priceClp: Int,
)

/** Opciones reales de ordenamiento y filtrado cronológico para Mis Solicitudes. */
enum class OrdersSortOrder(val label: String) {
    RECENT("Recientes"),
    OLDEST("Antigüedad"),
    ASC("Ascendente"),
    DESC("Descendente"),
    AMOUNT_DESC("Mayor monto"),
}

/** Resumen completo de una solicitud y su trazabilidad de despacho. */
data class OrderSummary(
    val id: String,
    val code: String,
    val dateLabel: String,
    val status: OrderStatus,
    val courierLabel: String,
    val subtotalClp: Int,
    val shippingClp: Int,
    val totalClp: Int,
    val items: List<OrderLineItem>,
    val remoteId: Long? = null,
)
