// @pca:start
// @id(feature.catalog.model)
// @kind(model)
// @limit(lines: 95)
// @contract(models: CatalogCategory, CatalogProduct, CatalogCourse, CatalogMaterial, CatalogPublication, formatClpPrice, formatBadgeWeight)
// @relates(feature.catalog.state)
// @relates(feature.catalog.sampledata)
// @relates(feature.catalog.route)
// @desc(Modelos de dominio del Catálogo con 4 categorías museográficas, peso en kg, subtítulo y ficha técnica 2x2)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.model

/** Las 4 categorías del Catálogo con fotografías reales de arte y museos. */
enum class CatalogCategory(
    val title: String,
    val shortTitle: String,
    val imageUrl: String
) {
    COURSES("Cursos y Programas", "Cursos", "https://images.unsplash.com/photo-1518998053901-5348d3961a04?auto=format&fit=crop&w=800&q=80"),
    PUBLICATIONS("Publicaciones Museológicas", "Publicaciones", "https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&w=800&q=80"),
    MERCH("Merchandising", "Merch", "https://images.unsplash.com/photo-1544816155-12df9643f363?auto=format&fit=crop&w=800&q=80"),
    MATERIALS("Materiales de Conservación", "Conservación", "https://images.unsplash.com/photo-1513519245088-0e12902e5a38?auto=format&fit=crop&w=800&q=80")
}

/** Modelo unificado de producto o curso del catálogo con peso y especificaciones 2x2. */
data class CatalogProduct(
    val id: String,
    val category: CatalogCategory,
    val title: String,
    val subtitle: String,
    val description: String,
    val price: Double,
    val weightKg: Double,
    val imageUrl: String,
    val specs: List<Pair<String, String>> = emptyList()
) {
    val isVirtual: Boolean get() = weightKg <= 0.0
    val modalityBadge: String
        get() = if (isVirtual) "Virtual · 0 kg" else "Físico · ${formatBadgeWeight(weightKg)}"
}

data class CatalogCourse(
    val id: String,
    val title: String,
    val description: String,
    val instructor: String,
    val durationHours: Int,
    val level: String,
    val price: Double,
    val imageUrl: String,
    val weightKg: Double = 0.0,
    val subtitle: String = "$durationHours horas · Certificado",
    val specs: List<Pair<String, String>> = emptyList()
)

data class CatalogMaterial(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val stock: Int,
    val price: Double,
    val imageUrl: String,
    val weightKg: Double = 1.2,
    val subtitle: String = "$category · $stock uds.",
    val specs: List<Pair<String, String>> = emptyList()
)

data class CatalogPublication(
    val id: String,
    val title: String,
    val description: String,
    val author: String,
    val isbn: String,
    val price: Double,
    val imageUrl: String,
    val weightKg: Double = 0.45,
    val subtitle: String = "Tapa dura · $author",
    val specs: List<Pair<String, String>> = emptyList()
)

fun formatClpPrice(value: Double): String {
    val grouped = value.toLong().toString().reversed().chunked(3).joinToString(".").reversed()
    return "\$$grouped"
}

fun formatBadgeWeight(weightKg: Double): String {
    val rounded = kotlin.math.round(weightKg * 100.0) / 100.0
    return "$rounded kg"
}
