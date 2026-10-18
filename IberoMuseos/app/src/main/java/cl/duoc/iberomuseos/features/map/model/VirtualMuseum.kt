// @pca:start
// @id(feature.map.model)
// @kind(model)
// @limit(lines: 70)
// @contract(domain: id, name, city, country, countryCode, typology, latitude, longitude, description, virtualVisitUrl, imageUrl)
// @relates(feature.map.data.source)
// @relates(feature.map.viewmodel)
// @desc(Dominio: museo virtual con coordenadas para osmdroid)
// @pca:end
package cl.duoc.iberomuseos.features.map.model

/**
 * Entidad de dominio para un museo virtual (T06).
 * Inmutable, determinista y libre de dependencias de Android/JSON.
 */
data class VirtualMuseum(
    val id: String,
    val name: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val typology: String,
    val latitude: Double,
    val longitude: Double,
    val description: String,
    val virtualVisitUrl: String?,
    val imageUrl: String?,
)
