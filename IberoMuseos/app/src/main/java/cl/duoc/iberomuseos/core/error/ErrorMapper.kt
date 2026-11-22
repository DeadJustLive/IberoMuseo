// @pca:start
// @id(core.error.mapper)
// @kind(util)
// @limit(lines: 46)
// @contract(mapper: map(throwable)
// @relates(core.error)
// @relates(core.network.error)
// @desc(Fuente única que traduce cualquier Throwable a un AppError tipado de forma idempotente)
// @pca:end
package cl.duoc.iberomuseos.core.error

import cl.duoc.iberomuseos.core.error.NetworkError
import com.google.gson.JsonSyntaxException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.json.JSONObject
import retrofit2.HttpException

/**
 * Traduce cualquier [Throwable] a un [AppError] tipado (T04 / `KOT-ERR-02`).
 *
 * Es la **única fuente de verdad** del mapeo: `SafeApiCall`, `BaseViewModel` y
 * `GlobalCrashHandler` delegan aquí en lugar de repetir ramas de `catch`.
 *
 * Es **idempotente**: si la excepción ya es un [AppError], se devuelve tal cual para no perder el
 * tipo ni envolverlo dos veces.
 */
object ErrorMapper {

    fun map(throwable: Throwable): AppError = when (throwable) {
        is AppError -> throwable
        is UnknownHostException -> NetworkError.NoInternet
        is SocketTimeoutException -> NetworkError.Timeout
        is HttpException -> NetworkError.ServerError(throwable.code(), extractServerMessage(throwable))
        is JsonSyntaxException -> NetworkError.SerializationError
        is IOException -> NetworkError.NoInternet
        is android.database.sqlite.SQLiteException -> AppError.Database.ReadError(throwable)
        else -> AppError.Unknown(throwable)
    }

    private fun extractServerMessage(ex: HttpException): String? = runCatching {
        val raw = ex.response()?.errorBody()?.string()?.trim().orEmpty()
        if (raw.isEmpty()) return null
        val json = JSONObject(raw)
        json.optString("mensaje").takeIf { it.isNotBlank() }
            ?: json.optString("message").takeIf { it.isNotBlank() }
            ?: json.optString("error").takeIf { it.isNotBlank() }
    }.getOrNull()
}
