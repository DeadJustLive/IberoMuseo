// @pca:start
// @id(core.error)
// @kind(model)
// @limit(lines: 76)
// @contract(errors: Database(ReadError, WriteError), Domain(InvalidWeight, EmptyCart, UnsupportedZone), Unknown(cause); val userMessage)
// @desc(Jerarquía sellada de errores de la app (datos locales, dominio e inesperados) con mensaje al usuario en español)
// @pca:end
package cl.duoc.iberomuseos.core.error

/**
 * Jerarquía sellada de errores de la aplicación (T04 / `KOT-ERR-02`).
 *
 * Hereda de [Exception] para que cada error sea un [Throwable] real y pueda viajar por
 * `Result.failure` y `CoroutineExceptionHandler`. Cada nodo expone [userMessage], el texto en
 * español que ve el usuario; los detalles técnicos viajan como `cause` (sin datos sensibles).
 *
 * Nodos:
 * - [Database]: fallos de **datos locales** — Room/SQLite **y** lectura de `assets`.
 * - [Domain]: violaciones de reglas de negocio/validación (peso, carrito, zona).
 * - [Unknown]: cualquier fallo inesperado no clasificado.
 */
sealed class AppError(
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message, cause) {

    /** Mensaje legible para el usuario, en español y sin datos sensibles. */
    abstract val userMessage: String

    /** Errores de la fuente de datos local: Room/SQLite o lectura de `assets`. */
    sealed class Database(cause: Throwable? = null) : AppError(cause = cause) {

        /** No se pudo leer la información local (consulta fallida o asset ilegible). */
        class ReadError(cause: Throwable? = null) : Database(cause = cause) {
            override val userMessage: String = "Error al cargar la información local."
        }

        /** No se pudieron persistir los cambios en la base local. */
        class WriteError(cause: Throwable? = null) : Database(cause = cause) {
            override val userMessage: String = "No se pudieron guardar los cambios localmente."
        }
    }

    /** Errores de dominio: entradas inválidas o reglas de negocio incumplidas. */
    sealed class Domain : AppError() {

        /** Peso de despacho no positivo. */
        class InvalidWeight(val weight: Double) : Domain() {
            override val userMessage: String = "El peso del despacho debe ser mayor a 0 kg."
        }

        /** Intento de continuar una compra sin ítems. */
        data object EmptyCart : Domain() {
            override val userMessage: String = "El carrito está vacío. Agrega ítems antes de continuar."
        }

        /** El courier elegido no cubre la zona del destino. */
        class UnsupportedZone(val courier: String) : Domain() {
            override val userMessage: String = "El courier seleccionado no despacha a esta zona."
        }
    }

    /** Fallo inesperado no clasificado. Conserva la causa para su diagnóstico. */
    class Unknown(cause: Throwable? = null) : AppError(cause = cause) {
        override val userMessage: String = "Ocurrió un error inesperado. Vuelve a intentarlo."
    }
}
