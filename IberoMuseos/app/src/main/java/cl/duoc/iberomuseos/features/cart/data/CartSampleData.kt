// @pca:start
// @id(feature.cart.sampledata)
// @kind(util)
// @limit(lines: 80)
// @contract(data: items)
// @relates(feature.cart.model)
// @relates(feature.cart.data.inmemory)
// @relates(feature.cart.viewmodel)
// @desc(Datos sintéticos del carrito: mezcla de curso virtual y productos físicos con pesos, alineada con los ítems del catálogo)
// @pca:end
package cl.duoc.iberomuseos.features.cart.data

import cl.duoc.iberomuseos.features.cart.model.CartItem

/**
 * Carrito de muestra con la mezcla que ejercita la regla de negocio Capa 8:
 * un curso virtual (0 kg, sin despacho) junto a productos físicos con peso real.
 * Los `catalogItemId` apuntan a ítems de `CatalogSampleData` para la coherencia del MVP.
 */
object CartSampleData {

    val items: List<CartItem> = listOf(
        CartItem(
            id = "cart-line-001",
            catalogItemId = "course-001",
            type = "COURSES",
            title = "Museología y Curaduría",
            meta = "40 horas · Intermedio",
            unitPrice = 150000.0,
            quantity = 1,
            weightKg = 0.0,
            isVirtual = true,
            thumbnailGlyph = "🎓",
        ),
        CartItem(
            id = "cart-line-002",
            catalogItemId = "material-002",
            type = "MATERIALS",
            title = "Kits de Higiene Museal",
            meta = "Mantenimiento · Stock 30",
            unitPrice = 18500.0,
            quantity = 2,
            weightKg = 0.45,
            isVirtual = false,
            thumbnailGlyph = "🧴",
        ),
        CartItem(
            id = "cart-line-003",
            catalogItemId = "publication-002",
            type = "PUBLICATIONS",
            title = "Patrimonio Iberoamericano",
            meta = "Red IberoMuseos · ISBN 978-956-123-457-7",
            unitPrice = 18500.0,
            quantity = 1,
            weightKg = 0.35,
            isVirtual = false,
            thumbnailGlyph = "📕",
        ),
    )
}
