// @pca:start
// @id(feature.map.data.source)
// @kind(data)
// @limit(lines: 90)
// @contract(source: getVirtualMuseums(): Result<List<VirtualMuseum>>)
// @relates(feature.map.model)
// @relates(feature.map.data.dto)
// @relates(data.assetreader)
// @relates(core.error)
// @relates(core.network.safecall)
// @desc(Fuente que lee assets/data/virtual_museums.json, parsea con Gson y mapea a dominio)
// @pca:end
package cl.duoc.iberomuseos.features.map.data

import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.error.ErrorMapper
import cl.duoc.iberomuseos.data.assets.JsonAssetReader
import cl.duoc.iberomuseos.features.map.model.VirtualMuseum
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Fuente de datos para museos virtuales (T06).
 * Lee `assets/data/virtual_museums.json` vía [JsonAssetReader] y devuelve [Result] con dominio.
 */
class AssetVirtualMuseumSource(
    private val reader: JsonAssetReader,
    private val gson: Gson = Gson(),
) {
    suspend fun getVirtualMuseums(): Result<List<VirtualMuseum>> = withContext(Dispatchers.IO) {
        try {
            val json = reader.readText("data/virtual_museums.json")
            val dto = gson.fromJson(json, VirtualMuseumsDto::class.java)
            val museums = dto?.museums?.map { it.toDomain() } ?: emptyList()
            Result.success(museums)
        } catch (error: Throwable) {
            val mapped = when (error) {
                is AppError -> error
                is JsonSyntaxException -> cl.duoc.iberomuseos.core.error.NetworkError.SerializationError
                else -> ErrorMapper.map(error)
            }
            Result.failure(mapped)
        }
    }
}
