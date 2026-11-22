// @pca:start
// @id(core.network.error)
// @kind(model)
// @limit(lines: 49)
// @contract(errors: NoInternet, Timeout, ServerError(code)
// @relates(core.error)
// @desc(Errores tipados de red y API que heredan de AppError con su mensaje al usuario)
// @pca:end
package cl.duoc.iberomuseos.core.error

import cl.duoc.iberomuseos.core.error.AppError

/**
 * Errores específicos de red/API (T04 / `KOT-ERR-02`). Heredan de [AppError], por lo que son
 * [Throwable] reutilizables en `Result.failure` y en el mapeo centralizado de `ErrorMapper`.
 */
sealed class NetworkError(message: String? = null, cause: Throwable? = null) : AppError(message, cause) {

    /** No hay conectividad o el host no se pudo resolver. */
    data object NoInternet : NetworkError() {
        override val userMessage: String = "Sin conexión a internet. Mostrando contenido local."
    }

    /** La petición excedió el tiempo de espera. */
    data object Timeout : NetworkError() {
        override val userMessage: String = "El servidor tardó demasiado en responder. Inténtalo más tarde."
    }

    /** El servidor respondió con un código HTTP de error (4xx/5xx). */
    class ServerError(val code: Int, val serverMessage: String? = null) : NetworkError() {
        override val userMessage: String = when {
            !serverMessage.isNullOrBlank() -> "$serverMessage (Error $code)."
            code == 400 -> "Datos inválidos enviados al servidor (Error 400)."
            code == 401 -> "Correo o contraseña incorrectos, o cuenta no registrada (Error 401)."
            code == 403 -> "No tienes permisos para realizar esta acción (Error 403)."
            code == 404 -> "Recurso o usuario no encontrado en el servidor (Error 404)."
            code == 409 -> "Este correo ya se encuentra registrado (Error 409)."
            else -> "Servicio no disponible temporalmente (Error $code)."
        }
    }

    /** La respuesta no se pudo interpretar (JSON inválido o inesperado). */
    data object SerializationError : NetworkError() {
        override val userMessage: String = "Error al procesar la respuesta del servidor."
    }

    /** Fallo de red no clasificado. Conserva la causa para su diagnóstico. */
    class Unknown(cause: Throwable? = null) : NetworkError(cause = cause) {
        override val userMessage: String = "Ocurrió un error inesperado al conectar con el servidor."
    }
}
