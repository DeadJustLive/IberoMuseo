// @pca:start
// @id(core.notification.helper)
// @kind(service)
// @limit(lines: 110)
// @contract(service: MuseoNotificationHelper(createChannels, notifyOfflineMode, cancelOfflineNotification, notifyOrderAdvance)
// @desc(Gestor de notificaciones locales NotificationManager para alerta de modo Offline y avance de pedidos)
// @pca:end
package cl.duoc.iberomuseos.core.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat

/**
 * Gestor de notificaciones del sistema Android (Req #5 / US-15).
 * Publica aviso de modo Offline cuando se pierde conexión y lo retira automáticamente al reconectar.
 */
object MuseoNotificationHelper {
    private const val CHANNEL_OFFLINE_ID = "ibero_offline_status"
    private const val CHANNEL_ORDERS_ID = "ibero_orders_status"
    private const val NOTIFICATION_OFFLINE_ID = 1001
    private const val NOTIFICATION_ORDER_ID = 1002

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val offlineChannel = NotificationChannel(
            CHANNEL_OFFLINE_ID,
            "Estado de Conexión Offline",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Avisos cuando la aplicación opera en modo sin conexión con caché Room local"
        }
        val ordersChannel = NotificationChannel(
            CHANNEL_ORDERS_ID,
            "Actualizaciones de Pedidos",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Notificaciones de avance de estado de pedidos museológicos"
        }
        nm.createNotificationChannel(offlineChannel)
        nm.createNotificationChannel(ordersChannel)
    }

    fun notifyOfflineMode(context: Context) {
        createChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val notification = NotificationCompat.Builder(context, CHANNEL_OFFLINE_ID)
            .setSmallIcon(android.R.drawable.stat_notify_sync_noanim)
            .setContentTitle("IberoMuseos · Modo sin conexión activo")
            .setContentText("Navegando con catálogo, favoritos y datos locales resguardados en Room.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(true)
            .build()
        runCatching { nm.notify(NOTIFICATION_OFFLINE_ID, notification) }
    }

    fun cancelOfflineNotification(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        runCatching { nm.cancel(NOTIFICATION_OFFLINE_ID) }
    }

    fun notifyOrderAdvance(context: Context, summary: String) {
        createChannels(context)
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val notification = NotificationCompat.Builder(context, CHANNEL_ORDERS_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Actualización de Pedido IberoMuseos")
            .setContentText(summary)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()
        runCatching { nm.notify(NOTIFICATION_ORDER_ID, notification) }
    }
}
