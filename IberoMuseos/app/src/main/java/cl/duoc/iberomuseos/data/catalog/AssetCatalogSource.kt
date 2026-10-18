// @pca:start
// @id(data.catalog.source)
// @kind(service)
// @limit(lines: 70)
// @contract(source: loadItems(): Result<List<CatalogItem>>, loadFeaturedItem(): Result<CatalogItem>)
// @relates(data.assetreader)
// @relates(data.catalog.dto)
// @relates(data.catalog.model)
// @desc(Fuente mínima del catálogo desde el asset sintético, lista para ser sustituida por Retrofit y Room en T08)
// @pca:end
package cl.duoc.iberomuseos.data.catalog

import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.error.ErrorMapper
import cl.duoc.iberomuseos.data.assets.JsonAssetReader
import com.google.gson.Gson

/**
 * Fuente del catálogo basada en el asset sintético `assets/data/catalog_data.json` (T05).
 *
 * Es una capa mínima que T08 reemplazará por el repositorio Retrofit + Room detrás de la misma
 * idea. Nunca lanza: devuelve `Result.failure` con un [AppError] tipado.
 */
class AssetCatalogSource(
    private val reader: JsonAssetReader,
    private val json: Gson,
) {

    /** Carga y valida la lista completa de ítems del catálogo. */
    suspend fun loadItems(): Result<List<CatalogItem>> =
        try {
            val data = json.fromJson(reader.readText(CATALOG_ASSET_PATH), CatalogDataDto::class.java)
                ?: throw AppError.Database.ReadError(
                    IllegalStateException("El asset de catálogo no contiene un JSON de objeto"),
                )
            Result.success(data.items.orEmpty().map { it.toDomain() })
        } catch (error: AppError) {
            Result.failure(error)
        } catch (error: Throwable) {
            Result.failure(ErrorMapper.map(error))
        }

    /** Devuelve el único ítem destacado; falla con un mensaje claro si no existe ninguno. */
    suspend fun loadFeaturedItem(): Result<CatalogItem> {
        val items = loadItems().getOrElse { return Result.failure(it) }
        val featured = items.firstOrNull { it.isFeatured }
        return if (featured != null) {
            Result.success(featured)
        } else {
            Result.failure(
                AppError.Database.ReadError(
                    IllegalStateException("El catálogo no contiene ningún ítem destacado"),
                ),
            )
        }
    }

    private companion object {
        const val CATALOG_ASSET_PATH = "data/catalog_data.json"
    }
}
