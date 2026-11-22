// @pca:start
// @id(feature.orders.detaildialog)
// @kind(component)
// @limit(lines: 195)
// @contract(composable: OrderDetailDialog(order, onDismiss, modifier)
// @relates(feature.orders.model)
// @relates(core.theme)
// @desc(ModalBottomSheet de detalle de pedido con línea de tiempo de trazabilidad, ítems adquiridos y desglose financiero)
// @pca:end
package cl.duoc.iberomuseos.features.orders.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.orders.model.OrderStatus
import cl.duoc.iberomuseos.features.orders.model.OrderSummary

private val STEP_DOT_SIZE = 26.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDetailDialog(
    order: OrderSummary,
    onDismiss: () -> Unit,
    onConfirmReception: (Long) -> Unit = {},
    onCancelOrder: (Long) -> Unit = {},
    onDeleteOrder: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        OrderDetailContent(
            order = order,
            onDismiss = onDismiss,
            onConfirmReception = onConfirmReception,
            onCancelOrder = onCancelOrder,
            onDeleteOrder = onDeleteOrder,
        )
    }
}

@Composable
fun OrderDetailContent(
    order: OrderSummary,
    onDismiss: () -> Unit,
    onConfirmReception: (Long) -> Unit = {},
    onCancelOrder: (Long) -> Unit = {},
    onDeleteOrder: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(text = "Pedido ${order.code}", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                Text(text = order.dateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            OrderStatusBadge(status = order.status)
        }

        OrderTraceabilityTimeline(currentStatus = order.status)

        Text(text = "Ítems Adquiridos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
        order.items.forEach { item ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = item.modalityLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(text = formatOrderClp(item.priceClp), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "Subtotal Ítems", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "${formatOrderClp(order.subtotalClp)} CLP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "Flete (${order.courierLabel})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "${formatOrderClp(order.shippingClp)} CLP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = "Total Pagado", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = "${formatOrderClp(order.totalClp)} CLP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        val remoteId = order.remoteId
        if (remoteId != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Button(
                onClick = { onConfirmReception(remoteId) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Confirmar recepción")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                OutlinedButton(
                    onClick = { onCancelOrder(remoteId) },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(text = "Cancelar solicitud")
                }
                TextButton(
                    onClick = { onDeleteOrder(remoteId) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Text(text = "Eliminar del historial")
                }
            }
        }
        OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) { Text(text = "Cerrar detalle") }
    }
}

@Composable
fun OrderTraceabilityTimeline(currentStatus: OrderStatus, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(modifier = Modifier.fillMaxWidth().padding(spacing.sm), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            OrderStatus.entries.forEachIndexed { index, step ->
                val isDone = step.stepIndex < currentStatus.stepIndex || currentStatus == OrderStatus.COMPLETED
                val isActive = step == currentStatus && currentStatus != OrderStatus.COMPLETED
                val dotBg = if (isDone || isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                val dotFg = if (isDone || isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Box(modifier = Modifier.size(STEP_DOT_SIZE).clip(CircleShape).background(dotBg), contentAlignment = Alignment.Center) {
                        Text(text = step.stepIndex.toString(), style = MaterialTheme.typography.labelSmall, color = dotFg)
                    }
                    Text(text = step.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
                if (index < OrderStatus.entries.lastIndex) {
                    Text(text = "—", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun OrderStatusBadge(status: OrderStatus, modifier: Modifier = Modifier) {
    val container = when (status) {
        OrderStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
        OrderStatus.IN_PROGRESS -> MaterialTheme.colorScheme.primaryContainer
        OrderStatus.COMPLETED -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val content = when (status) {
        OrderStatus.PENDING -> MaterialTheme.colorScheme.onSecondaryContainer
        OrderStatus.IN_PROGRESS -> MaterialTheme.colorScheme.onPrimaryContainer
        OrderStatus.COMPLETED -> MaterialTheme.colorScheme.onTertiaryContainer
    }
    Surface(modifier = modifier, color = container, shape = MaterialTheme.shapes.small) {
        Text(text = status.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = content, modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs))
    }
}

fun formatOrderClp(amount: Int): String {
    val grouped = amount.toString().reversed().chunked(3).joinToString(".").reversed()
    return "$$grouped"
}
