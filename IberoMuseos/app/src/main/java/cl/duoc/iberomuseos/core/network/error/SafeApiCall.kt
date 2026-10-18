// @pca:start
// @id(core.network.safecall)
// @kind(util)
// @limit(lines: 45)
// @contract(safeApiCall(dispatcher, apiCall): Result<T>)
// @relates(core.network.error)
// @relates(core.error.mapper)
// @desc(Función segura que ejecuta una llamada de red y delega el mapeo de errores en ErrorMapper)
// @pca:end
package cl.duoc.iberomuseos.core.network.error

import cl.duoc.iberomuseos.core.error.ErrorMapper
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Ejecuta una llamada de red [apiCall] en [dispatcher] y encapsula el resultado en un `Result<T>`
 * tipado (T04 / `KOT-ERR-02`).
 *
 * El mapeo de excepciones se delega por completo en [ErrorMapper] para no duplicar la lógica; el
 * error llega al llamador como `failure` y nunca se traga en silencio (`CONV-ERR-01`).
 *
 * [CancellationException] se vuelve a lanzar: la cancelación de una corrutina no es un error de
 * dominio y no debe convertirse en `failure`.
 */
suspend fun <T> safeApiCall(
    dispatcher: CoroutineDispatcher = Dispatchers.IO,
    apiCall: suspend () -> T,
): Result<T> = withContext(dispatcher) {
    try {
        Result.success(apiCall())
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (error: Throwable) {
        Result.failure(ErrorMapper.map(error))
    }
}
