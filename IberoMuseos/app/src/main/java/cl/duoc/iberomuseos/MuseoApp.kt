// @pca:start
// @id(app.entry)
// @kind(component)
// @limit(lines: 60)
// @relates(core.error.crashhandler)
// @relates(core.network.connectivity)
// @relates(core.notification.helper)
// @relates(data.local.sync)
// @relates(data.local.session)
// @relates(core.i18n.language)
// @desc(Clase Application de IberoMuseos: inicializa CrashHandler, ConnectivityObserver, canales de notificacion, sesion persistente y Room OfflineFirstSyncManager)
// @pca:end
package cl.duoc.iberomuseos

import android.app.Application
import cl.duoc.iberomuseos.core.error.GlobalCrashHandler
import cl.duoc.iberomuseos.core.i18n.AppLanguage
import cl.duoc.iberomuseos.core.i18n.LanguageManager
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.core.notification.MuseoNotificationHelper
import cl.duoc.iberomuseos.data.local.OfflineFirstSyncManager
import cl.duoc.iberomuseos.data.local.UserSessionStore
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.request.crossfade
import org.osmdroid.config.Configuration

/**
 * Clase Application de IberoMuseos.
 * Inicializa la red de seguridad anti-crash, el observador de conectividad, canales de notificación,
 * configuración segura de osmdroid offline, sesión/preferencias persistentes y Room Offline-First.
 */
class MuseoApp : Application(), SingletonImageLoader.Factory {

    override fun onCreate() {
        super.onCreate()
        Thread.setDefaultUncaughtExceptionHandler(GlobalCrashHandler())
        Configuration.getInstance().userAgentValue = packageName
        UserSessionStore.init(this)
        val savedLang = UserSessionStore.preferencesFlow.value.languageCode
        AppLanguage.entries.firstOrNull { it.code == savedLang }?.let(LanguageManager::setLanguage)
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
