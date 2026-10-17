// @pca:start
// @id(app.entry)
// @kind(component)
// @limit(lines: 60)
// @desc(Clase Application de IberoMuseos: punto único de inicialización global)
// @pca:end
package cl.duoc.iberomuseos

import android.app.Application

/**
 * Clase Application de IberoMuseos.
 * Punto único de inicialización global; los tickets posteriores agregan aquí
 * los servicios transversales (manejo de errores, notificaciones, etc.).
 */
class MuseoApp : Application() {

    override fun onCreate() {
        super.onCreate()
    }
}
