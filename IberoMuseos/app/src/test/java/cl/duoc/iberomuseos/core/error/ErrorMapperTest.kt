// @pca:start
// @id(test.error.mapper)
// @kind(test)
// @limit(lines: 82)
// @contract(tests: idempotencia, UnknownHost/IOException/SocketTimeout/HttpException/JsonSyntax/IllegalState)
// @relates(core.error.mapper)
// @relates(core.error)
// @relates(core.network.error)
// @desc(Pruebas JVM del mapeo centralizado de errores)
// @pca:end
package cl.duoc.iberomuseos.core.error

import cl.duoc.iberomuseos.core.error.NetworkError
import com.google.gson.JsonSyntaxException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

/**
 * Pruebas JVM del mapeo centralizado de errores (T04). No requieren emulador.
 *
 * La rama `android.database.sqlite.SQLiteException` no se prueba aquí: es una clase del SDK de
 * Android sin comportamiento real en la JVM, por lo que se omite deliberadamente.
 */
class ErrorMapperTest {

    @Test
    fun `un AppError vuelve sin cambios (idempotencia)`() {
        val original: AppError = AppError.Domain.EmptyCart
        assertSame("El mapper no debe envolver un error que ya es AppError", original, ErrorMapper.map(original))
    }

    @Test
    fun `UnknownHostException se mapea a NetworkError NoInternet`() {
        assertEquals(NetworkError.NoInternet, ErrorMapper.map(UnknownHostException("sin DNS")))
    }

    @Test
    fun `IOException se mapea a NetworkError NoInternet`() {
        assertEquals(NetworkError.NoInternet, ErrorMapper.map(IOException("caída de socket")))
    }

    @Test
    fun `SocketTimeoutException se mapea a NetworkError Timeout`() {
        assertEquals(NetworkError.Timeout, ErrorMapper.map(SocketTimeoutException("agotado")))
    }

    @Test
    fun `HttpException se mapea a NetworkError ServerError con su codigo`() {
        val response = Response.error<Any>(404, "{}".toResponseBody("application/json".toMediaType()))
        val mapped = ErrorMapper.map(HttpException(response))
        assertTrue("Se esperaba NetworkError.ServerError", mapped is NetworkError.ServerError)
        assertEquals(404, (mapped as NetworkError.ServerError).code)
    }

    @Test
    fun `JsonSyntaxException se mapea a NetworkError SerializationError`() {
        assertEquals(NetworkError.SerializationError, ErrorMapper.map(JsonSyntaxException("json roto")))
    }

    @Test
    fun `IllegalStateException se mapea a AppError Unknown`() {
        assertTrue("Se esperaba AppError.Unknown", ErrorMapper.map(IllegalStateException("inesperado")) is AppError.Unknown)
    }
}
