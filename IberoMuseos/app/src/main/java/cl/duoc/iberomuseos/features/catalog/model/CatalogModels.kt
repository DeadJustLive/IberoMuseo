// @pca:start
// @id(feature.catalog.model)
// @kind(model)
// @limit(lines: 60)
// @relates(feature.catalog.state)
// @relates(feature.catalog.sampledata)
// @relates(feature.catalog.route)
// @desc(Modelos de dominio puros del Catálogo (cursos, materiales, publicaciones))
// @pca:end
package cl.duoc.iberomuseos.features.catalog.model

data class CatalogCourse(
    val id: String,
    val title: String,
    val description: String,
    val instructor: String,
    val durationHours: Int,
    val level: String,
    val price: Double,
    val imageUrl: String
)

data class CatalogMaterial(
    val id: String,
    val title: String,
    val description: String,
    val category: String,
    val stock: Int,
    val price: Double,
    val imageUrl: String
)

data class CatalogPublication(
    val id: String,
    val title: String,
    val description: String,
    val author: String,
    val isbn: String,
    val price: Double,
    val imageUrl: String
)
