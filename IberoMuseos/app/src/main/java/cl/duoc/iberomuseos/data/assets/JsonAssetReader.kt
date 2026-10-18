// @pca:start
// @id(data.assetreader)
// @kind(service)
// @limit(lines: 48)
// @contract(reader: readText(assetPath))
// @relates(core.error)
// @desc(Contrato e implementación de lectura de assets JSON fuera del hilo principal con AppError ante fallo)
// @pca:end
package cl.duoc.iberomuseos.data.assets

import android.content.Context
import cl.duoc.iberomuseos.core.error.AppError
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Contrato de lectura de assets JSON (T05). Se define como interfaz para poder inyectar un doble
 * en pruebas JVM sin depender del SDK de Android.
 */
interface JsonAssetReader {

    /** Devuelve el contenido UTF-8 del asset [assetPath] o lanza [AppError.Database.ReadError]. */
    suspend fun readText(assetPath: String): String
}

/**
 * Implementación real de [JsonAssetReader] sobre `Context.assets` (T05).
 *
 * Lee siempre fuera del hilo principal ([Dispatchers.IO]). Si el asset no existe o falla la
 * lectura ([IOException]), lanza [AppError.Database.ReadError] conservando la causa.
 */
class AndroidJsonAssetReader(private val context: Context) : JsonAssetReader {

    override suspend fun readText(assetPath: String): String = withContext(Dispatchers.IO) {
        try {
            context.assets.open(assetPath).bufferedReader().use { reader -> reader.readText() }
        } catch (error: IOException) {
            throw AppError.Database.ReadError(error)
        }
    }
}
