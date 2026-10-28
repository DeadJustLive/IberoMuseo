// @pca:start
// @id(feature.shell.notifications.bottomsheet)
// @kind(component)
// @limit(lines: 195)
// @contract(composable: NotificationsBottomSheet(onDismiss, onNavigateToOrders, onNavigateToCatalog, modifier))
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Hoja inferior ModalBottomSheet con el centro de notificaciones recibidas, estado de pedidos y avisos patrimoniales)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing

data class InAppNotification(
    val id: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val isUnread: Boolean = true,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsBottomSheet(
    onDismiss: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateToCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val sampleNotifications = remember {
        mutableStateListOf(
            InAppNotification(
                id = "notif-1",
                title = "Solicitud Confirmada",
                body = "Tu solicitud de materiales y publicaciones ha sido procesada con éxito y persistida en Room SQLite.",
                timeAgo = "Hace 15 min",
                actionLabel = "Ver mis pedidos",
                onAction = { onDismiss(); onNavigateToOrders() }
            ),
            InAppNotification(
                id = "notif-2",
                title = "Entorno Offline Protegido",
                body = "IberoMuseos está lista para operar en Modo Avión. Catálogo y mapa disponibles localmente.",
                timeAgo = "Hoy, 10:30"
            ),
            InAppNotification(
                id = "notif-3",
                title = "Nuevo Curso Patrimonial",
                body = "Inscríbete en el Curso de Conservación y Museografía para investigadores.",
                timeAgo = "Ayer",
                actionLabel = "Explorar catálogo",
                onAction = { onDismiss(); onNavigateToCatalog() }
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md)
                .padding(bottom = spacing.xl),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Centro de Notificaciones",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (sampleNotifications.isNotEmpty()) {
                    TextButton(onClick = { sampleNotifications.clear() }) {
                        Text("Limpiar", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (sampleNotifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = spacing.xl),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No tienes notificaciones pendientes.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    items(sampleNotifications, key = { it.id }) { notif ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.isUnread) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            ),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier.padding(spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(spacing.xxs)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = notif.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = notif.timeAgo,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = notif.body,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                notif.actionLabel?.let { label ->
                                    TextButton(
                                        onClick = { notif.onAction?.invoke() },
                                        modifier = Modifier.align(Alignment.End)
                                    ) {
                                        Text(label, color = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
