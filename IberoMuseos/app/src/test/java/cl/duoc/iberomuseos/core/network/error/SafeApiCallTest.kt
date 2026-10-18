// @pca:start
// @id(test.network.safecall)
// @kind(test)
// @limit(lines: 55)
// @contract(tests: éxito, UnknownHostException y propagación sin envolver de un AppError)
// @relates(core.network.safecall)
// @relates(core.network.error)
// @desc(Pruebas JVM de la función safeApiCall y su mapeo de errores)
// @pca:end
package cl.duoc.iberomuseos.core.network.error

import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.error.NetworkError
import java.net.UnknownHostException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Pruebas JVM de la función `safeApiCall` (T04). Usan [Dispatchers.Unconfined] para resolver la
 * llamada de forma determinista sin un dispatcher de pruebas.
 */
class SafeApiCallTest {

    @Test
    fun `un bloque exitoso devuelve success con su valor`() = runBlocking {
        val result = safeApiCall(dispatcher = Dispatchers.Unconfined) { 42 }
        assertTrue("El resultado debía ser exitoso", result.isSuccess)
        assertEquals(42, result.getOrNull())
    }

    @Test
    fun `UnknownHostException devuelve failure con NetworkError NoInternet`() = runBlocking {
        val result = safeApiCall<Int>(dispatcher = Dispatchers.Unconfined) {
            throw UnknownHostException("sin red")
        }
        assertTrue("El resultado debía ser un failure", result.isFailure)
        assertEquals(NetworkError.NoInternet, result.exceptionOrNull())
    }

    @Test
    fun `un AppError de dominio se propaga sin envolver`() = runBlocking {
        val result = safeApiCall<Int>(dispatcher = Dispatchers.Unconfined) {
            throw AppError.Domain.EmptyCart
        }
        assertEquals("El AppError no debe reenvolverse", AppError.Domain.EmptyCart, result.exceptionOrNull())
    }
}
