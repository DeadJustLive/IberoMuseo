// @pca:start
// @id(feature.shell.offline.dialog)
// @kind(component)
// @limit(lines: 60)
// @contract(composable: OfflineAlertDialog(onDismiss))
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Modal de alerta que avisa al usuario de la pérdida de conexión o Modo Avión activo)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons

/**
 * Modal de alerta para notificar el paso a modo Offline o Modo Avión activo.
 * Reemplaza el banner rojo invasivo dejando la nube de la TopBar como indicador visual.
 */
@Composable
fun OfflineAlertDialog(
    onDismiss: () -> Unit,
) {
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
            Text(
                text = "Modo Sin Conexión",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Text(
                text = "Se ha detectado la pérdida de conexión a Internet o Modo Avión activo.\n\nLa aplicación continúa operando de forma autónoma con el catálogo, favoritos, carrito y pedidos respaldados en SQLite local.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Entendido")
            }
        },
    )
}
