// @pca:start
// @id(app.entry)
// @kind(component)
// @limit(lines: 60)
// @relates(core.error.crashhandler)
// @relates(core.network.connectivity)
// @relates(core.notification.helper)
// @relates(data.local.sync)
// @desc(Clase Application de IberoMuseos: inicializa CrashHandler, ConnectivityObserver, canales de notificacion y Room OfflineFirstSyncManager)
// @pca:end
package cl.duoc.iberomuseos

import android.app.Application
import cl.duoc.iberomuseos.core.error.GlobalCrashHandler
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.core.notification.MuseoNotificationHelper
import cl.duoc.iberomuseos.data.local.OfflineFirstSyncManager
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import org.osmdroid.config.Configuration

/**
 * Clase Application de IberoMuseos.
 * Inicializa la red de seguridad anti-crash, el observador de conectividad, canales de notificación,
 * configuración segura de osmdroid offline y la base de datos local Room Offline-First.
 */
class MuseoApp : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        Thread.setDefaultUncaughtExceptionHandler(GlobalCrashHandler())
        Configuration.getInstance().userAgentValue = packageName
        ConnectivityObserver.init(this)
        MuseoNotificationHelper.createChannels(this)
        OfflineFirstSyncManager.init(this)
    }

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .crossfade(true)
            .build()
    }
}
