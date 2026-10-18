// @pca:start
// @id(core.error.crashhandler)
// @kind(service)
// @limit(lines: 51)
// @contract(handler: lastHandledError, uncaughtException(thread, throwable))
// @relates(core.error)
// @relates(core.error.mapper)
// @desc(Red de seguridad global anti-crash que mapea, registra y conserva la última excepción no controlada)
// @pca:end
package cl.duoc.iberomuseos.core.error

import android.util.Log
import java.util.concurrent.atomic.AtomicReference

/**
 * Red de seguridad global de la aplicación (T04 / `KOT-ERR-02`).
 *
 * Captura cualquier excepción no controlada de un hilo, la mapea con [ErrorMapper], la registra en
 * nivel error y **no cierra la app** (RNF-01 anti-crash): el hilo muere, pero el proceso continúa.
 *
 * Trade-off explícito: se sacrifica el crash nativo (y su informe al sistema) por el requisito
 * anti-crash del proyecto. Para no fallar en silencio (`CONV-ERR-01`), el fallo siempre se registra
 * con `Log.e` incluyendo el [AppError.userMessage], y queda accesible en [lastHandledError] como
 * enganche para los paneles de depuración (T19/T20).
 */
class GlobalCrashHandler : Thread.UncaughtExceptionHandler {

    /** Último error capturado, si lo hubo. Enganche previsto para los tickets T19/T20. */
    val lastHandledError: AtomicReference<AppError?> = AtomicReference(null)

    override fun uncaughtException(thread: Thread, throwable: Throwable) {
        val error = ErrorMapper.map(throwable)
        lastHandledError.set(error)
        Log.e(
            TAG,
            "Excepción no capturada en el hilo '${thread.name}': ${error.userMessage}",
            throwable,
        )
    }

    private companion object {
        const val TAG = "IberoMuseos"
    }
}
