// @pca:start
// @id(feature.shell.offline.dialog)
// @kind(component)
// @limit(lines: 95)
// @contract(composable: OfflineAlertDialog(onDismiss))
// @relates(core.ui.icons)
// @relates(core.theme)
// @relates(core.network.connectivity)
// @desc(Modal de alerta que avisa al usuario de la pérdida de conexión o Modo Avión activo con auto-reintento)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons

/**
 * Modal de alerta para notificar el paso a modo Offline o Modo Avión activo.
 * Muestra el estado del auto-reintento con opción de forzar reconexión o continuar offline.
 */
@Composable
fun OfflineAlertDialog(onDismiss: () -> Unit) {
    val attempt by ConnectivityObserver.reconnectAttemptFlow.collectAsStateWithLifecycle()

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = MuseoIcons.CloudOffline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(36.dp),
            )
        },
        title = {
            Text(text = "Modo Sin Conexión", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Text(
                    text = "Se ha detectado la pérdida de conexión a Internet o Modo Avión activo.\n\nLa aplicación continúa operando de forma autónoma con el catálogo, favoritos, carrito y pedidos respaldados en SQLite local.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                        val retryMsg = if (attempt > 0) "Reintentando conexión automáticamente... (Intento #$attempt)" else "Reintentando conexión automáticamente..."
                        Text(text = retryMsg, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { ConnectivityObserver.triggerManualReconnect() }) { Text("Reintentar ahora") }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Operar sin conexión") }
        },
    )
}
