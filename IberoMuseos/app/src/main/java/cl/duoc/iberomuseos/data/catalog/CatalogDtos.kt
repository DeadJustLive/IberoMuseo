// @pca:start
// @id(data.catalog.dto)
// @kind(model)
// @limit(lines: 95)
// @contract(dtos: CatalogDataDto, CatalogMetadataDto, CatalogItemDto, toDomain())
// @relates(data.catalog.model)
// @desc(DTOs Gson del asset de catálogo y su mapeo validado hacia el modelo de dominio)
// @pca:end
package cl.duoc.iberomuseos.data.catalog

import cl.duoc.iberomuseos.core.error.AppError

/**
 * DTOs Gson que reflejan `assets/data/catalog_data.json` (T05).
 *
 * Los campos son anulables porque Gson rellena con `null` lo que falte; la traducción a dominio
 * valida lo mínimo imprescindible. Las claves desconocidas se ignoran por defecto.
 */
data class CatalogDataDto(
    val metadata: CatalogMetadataDto? = null,
    val items: List<CatalogItemDto>? = null,
)

/** Envoltorio de cumplimiento normativo (`RNF-03`) que encabeza el asset sintético. */
data class CatalogMetadataDto(
    val schemaVersion: String? = null,
    val synthetic: Boolean? = null,
    val generatedFor: String? = null,
    val compliance: List<String>? = null,
    val notice: String? = null,
    val lastUpdated: String? = null,
)

/** Un ítem tal como viaja en el JSON, antes de validarse y convertirse a [CatalogItem]. */
data class CatalogItemDto(
    val id: String? = null,
    val name: String? = null,
    val description: String? = null,
    val category: String? = null,
    val modality: String? = null,
    val price: Int? = null,
    val weightKg: Double? = null,
    val imageUrl: String? = null,
    val barcode: String? = null,
    val meta: String? = null,
    val isFeatured: Boolean? = null,
)

/**
 * Convierte el [CatalogItemDto] a [CatalogItem].
 *
 * Falla temprano (`CONV-ERR-03`) si falta un campo esencial o si `category`/`modality` no calzan con
 * su enum, con un mensaje que dice **qué** campo y **dónde** falló (`CONV-ERR-04`).
 */
fun CatalogItemDto.toDomain(): CatalogItem {
    val itemId = requireNotNull(id) { "Ítem de catálogo sin 'id'" }
    val rawCategory = requireNotNull(category) { "Ítem '$itemId' sin 'category'" }
    val rawModality = requireNotNull(modality) { "Ítem '$itemId' sin 'modality'" }
    return CatalogItem(
        id = itemId,
        name = requireNotNull(name) { "Ítem '$itemId' sin 'name'" },
        description = description.orEmpty(),
        category = parseCategory(rawCategory, itemId),
        modality = parseModality(rawModality, itemId),
        price = price ?: 0,
        weightKg = weightKg ?: 0.0,
        imageUrl = imageUrl.orEmpty(),
        barcode = barcode.orEmpty(),
        meta = meta.orEmpty(),
        isFeatured = isFeatured ?: false,
    )
}

private fun parseCategory(raw: String, itemId: String): CatalogCategory =
    CatalogCategory.entries.firstOrNull { it.name == raw }
        ?: throw AppError.Database.ReadError(
            IllegalArgumentException("Categoría '$raw' no reconocida en el ítem '$itemId' del catálogo"),
        )

private fun parseModality(raw: String, itemId: String): ItemModality =
    ItemModality.entries.firstOrNull { it.name == raw }
        ?: throw AppError.Database.ReadError(
            IllegalArgumentException("Modalidad '$raw' no reconocida en el ítem '$itemId' del catálogo"),
        )
