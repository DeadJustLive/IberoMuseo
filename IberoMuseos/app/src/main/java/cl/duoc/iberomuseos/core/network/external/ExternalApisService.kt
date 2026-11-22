package cl.duoc.iberomuseos.core.network.external

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

data class ExchangeRateResponseDto(
    val result: String = "",
    @SerializedName("base_code") val baseCode: String = "CLP",
    val rates: Map<String, Double> = emptyMap(),
)

data class ArticArtworkDto(
    val id: Long = 0L,
    val title: String = "",
    @SerializedName("artist_display") val artistDisplay: String? = null,
    @SerializedName("date_display") val dateDisplay: String? = null,
    @SerializedName("image_id") val imageId: String? = null,
    @SerializedName("medium_display") val mediumDisplay: String? = null,
    @SerializedName("place_of_origin") val placeOfOrigin: String? = null,
    @SerializedName("department_title") val departmentTitle: String? = null,
    val dimensions: String? = null,
    @SerializedName("credit_line") val creditLine: String? = null,
) {
    fun buildThumbnailUrl(): String? =
        imageId?.takeIf { it.isNotBlank() }?.let {
            "https://www.artic.edu/iiif/2/$it/full/400,/0/default.jpg"
        }

    fun buildFullImageUrl(): String? =
        imageId?.takeIf { it.isNotBlank() }?.let {
            "https://www.artic.edu/iiif/2/$it/full/843,/0/default.jpg"
        }
}

data class ArticArtworksResponseDto(
    val data: List<ArticArtworkDto> = emptyList(),
)

/** API externa #1: Tipos de cambio CLP -> USD/EUR (ExchangeRate-API). */
interface ExchangeRateApiService {
    @GET("v6/latest/CLP")
    suspend fun getClpRates(): ExchangeRateResponseDto
}

/** API externa #2: Obras patrimoniales abiertas (Art Institute of Chicago API). */
interface ArticMuseumApiService {
    @GET("artworks?fields=id,title,artist_display,date_display,image_id,medium_display,place_of_origin,department_title,dimensions,credit_line&limit=5")
    suspend fun getFeaturedArtworks(): ArticArtworksResponseDto
}
