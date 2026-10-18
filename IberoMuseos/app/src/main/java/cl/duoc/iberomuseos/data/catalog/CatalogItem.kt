// @pca:start
// @id(data.catalog.model)
// @kind(model)
// @limit(lines: 48)
// @contract(models: CatalogItem, CatalogCategory, ItemModality)
// @desc(Modelo de dominio inmutable del ítem de catálogo con sus enums de categoría y modalidad)
// @pca:end
package cl.duoc.iberomuseos.data.catalog

/**
 * Modelo de dominio inmutable de un ítem de catálogo (T05).
 *
 * Es la representación limpia que consumirá la UI: sin anotaciones de serialización ni detalles de
 * la fuente de datos. El precio va en CLP sin decimales.
 */
data class CatalogItem(
    val id: String,
    val name: String,
    val description: String,
    val category: CatalogCategory,
    val modality: ItemModality,
    val price: Int,
    val weightKg: Double,
    val imageUrl: String,
    val barcode: String,
    val meta: String,
    val isFeatured: Boolean,
)

/** Categorías del catálogo, alineadas con el modal de filtro del mockup. */
enum class CatalogCategory {
    CURSOS,
    PUBLICACIONES,
    MERCHANDISING,
    CONSERVACION,
}

/** Modalidad de un ítem: virtual (sin peso) o física (con peso de despacho). */
enum class ItemModality {
    VIRTUAL,
    FISICO,
}
