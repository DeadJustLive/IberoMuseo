// @pca:start
// @id(app.entry)
// @kind(component)
// @limit(lines: 30)
// @relates(core.error.crashhandler)
// @desc(Clase Application de IberoMuseos: registra la red de seguridad anti-crash global)
// @pca:end
package cl.duoc.iberomuseos

import android.app.Application
import cl.duoc.iberomuseos.core.error.GlobalCrashHandler

/**
 * Clase Application de IberoMuseos.
 * Punto único de inicialización global. Registra la red de seguridad anti-crash
 * ([GlobalCrashHandler]); los tickets posteriores agregan aquí el resto de los servicios
 * transversales (notificaciones, etc.).
 */
class MuseoApp : Application() {

    override fun onCreate() {
        super.onCreate()
        // RNF-01: ninguna excepción no controlada debe cerrar la app; el handler la registra y mapea.
        Thread.setDefaultUncaughtExceptionHandler(GlobalCrashHandler())
    }
}
