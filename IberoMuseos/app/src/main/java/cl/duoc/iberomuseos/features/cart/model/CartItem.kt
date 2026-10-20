// @pca:start
// @id(feature.cart.model)
// @kind(model)
// @limit(lines: 70)
// @contract(models: CartItem, CartTotals, List<CartItem>.toTotals()
// @relates(feature.cart.state)
// @relates(feature.cart.data.repo)
// @relates(feature.cart.sampledata)
// @desc(Modelos de dominio del Carrito: línea de ítem con cantidad, modalidad y peso, más los totales agregados del pedido)
// @pca:end
package cl.duoc.iberomuseos.features.cart.model

/**
 * Línea del carrito. [weightKg] es el peso **unitario** en kilos; los ítems virtuales
 * (cursos) declaran 0.0 y no generan costo de despacho (regla de negocio Capa 8).
 * [type] reutiliza los identificadores de pestaña del catálogo (COURSES / MATERIALS / PUBLICATIONS).
 */
data class CartItem(
    val id: String,
    val catalogItemId: String,
    val type: String,
    val title: String,
    val meta: String,
    val unitPrice: Double,
    val quantity: Int,
    val weightKg: Double,
    val isVirtual: Boolean,
    val thumbnailGlyph: String,
) {
    /** Subtotal de la línea (precio unitario × cantidad). */
    val lineTotal: Double get() = unitPrice * quantity

    /** Peso de la línea (peso unitario × cantidad); 0.0 en ítems virtuales. */
    val lineWeightKg: Double get() = weightKg * quantity
}

/** Totales agregados del carrito. El envío se cotiza recién en T16, por eso [total] == [subtotal]. */
data class CartTotals(
    val unitCount: Int,
    val subtotal: Double,
    val physicalWeightKg: Double,
    val total: Double,
)

/** Calcula los totales del pedido; el peso considera sólo los ítems físicos (Capa 8). */
fun List<CartItem>.toTotals(): CartTotals = CartTotals(
    unitCount = sumOf { it.quantity },
    subtotal = sumOf { it.lineTotal },
    physicalWeightKg = sumOf { if (it.isVirtual) 0.0 else it.lineWeightKg },
    total = sumOf { it.lineTotal },
)
