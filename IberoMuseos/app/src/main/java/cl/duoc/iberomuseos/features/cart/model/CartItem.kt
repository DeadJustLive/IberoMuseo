// @pca:start
// @id(feature.cart.model)
// @kind(model)
// @limit(lines: 85)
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

/** Totales agregados del carrito con soporte de despacho cotizado y beneficios por rol. */
data class CartTotals(
    val unitCount: Int,
    val subtotal: Double,
    val physicalWeightKg: Double,
    val total: Double,
    val shippingCost: Int = 0,
    val courierName: String = "",
    val discountPercentage: Int = 0,
    val discountAmount: Double = 0.0,
    val roleBadge: String = "",
)

/** Calcula los totales del pedido considerando peso de ítems físicos y descuentos por rol. */
fun List<CartItem>.toTotals(
    shippingCost: Int = 0,
    courierName: String = "",
    discountPercentage: Int = 0,
    roleBadge: String = "",
): CartTotals {
    val sub = sumOf { it.lineTotal }
    val physWeight = sumOf { if (it.isVirtual) 0.0 else it.lineWeightKg }
    val effectiveShipping = if (physWeight > 0.0) shippingCost else 0
    val discountAmount = if (discountPercentage > 0) sub * (discountPercentage / 100.0) else 0.0
    val finalTotal = (sub - discountAmount + effectiveShipping).coerceAtLeast(0.0)
    return CartTotals(
        unitCount = sumOf { it.quantity },
        subtotal = sub,
        physicalWeightKg = physWeight,
        total = finalTotal,
        shippingCost = effectiveShipping,
        courierName = if (physWeight > 0.0) courierName else "",
        discountPercentage = discountPercentage,
        discountAmount = discountAmount,
        roleBadge = roleBadge,
    )
}
