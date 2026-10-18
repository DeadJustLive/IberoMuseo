// @pca:start
// @id(feature.map.data.dto)
// @kind(dto)
// @limit(lines: 60)
// @contract(gson: VirtualMuseumsDto, MuseumDto, toDomain())
// @relates(feature.map.data.source)
// @desc(DTOs Gson para parsing de virtual_museums.json)
// @pca:end
package cl.duoc.iberomuseos.features.map.data

import com.google.gson.annotations.SerializedName

/**
 * DTO raíz de virtual_museums.json (T05/T06).
 */
data class VirtualMuseumsDto(
    @SerializedName("museums") val museums: List<MuseumDto> = emptyList()
)

/**
 * DTO de un museo virtual.
 */
data class MuseumDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("name") val name: String = "",
    @SerializedName("city") val city: String = "",
    @SerializedName("country") val country: String = "",
    @SerializedName("countryCode") val countryCode: String = "",
    @SerializedName("typology") val typology: String = "",
    @SerializedName("latitude") val latitude: Double = 0.0,
    @SerializedName("longitude") val longitude: Double = 0.0,
    @SerializedName("description") val description: String = "",
    @SerializedName("virtualVisitUrl") val virtualVisitUrl: String? = null,
    @SerializedName("imageUrl") val imageUrl: String? = null,
)

/**
 * Mapea DTO -> dominio (T06).
 */
fun MuseumDto.toDomain(): cl.duoc.iberomuseos.features.map.model.VirtualMuseum =
    cl.duoc.iberomuseos.features.map.model.VirtualMuseum(
        id = id,
        name = name,
        city = city,
        country = country,
        countryCode = countryCode,
        typology = typology,
        latitude = latitude,
        longitude = longitude,
        description = description,
        virtualVisitUrl = virtualVisitUrl,
        imageUrl = imageUrl,
    )
