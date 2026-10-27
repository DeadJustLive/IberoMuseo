// @pca:start
// @id(home.activeordercard)
// @kind(component)
// @limit(lines: 175)
// @contract(composable: ActiveOrderCard(order, onClick, modifier), OrdersAccessCard(onClick, modifier))
// @relates(home.models)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Tarjetas de trazabilidad del pedido activo y acceso a pedidos con estado, barra de progreso y semántica TalkBack)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.home.model.ActiveOrderSummary

/**
 * Widget de trazabilidad del Home: muestra el pedido activo con su estado y su barra de
 * progreso. Toda la tarjeta navega al destino de pedidos con lectura unificada para TalkBack.
 */
@Composable
fun ActiveOrderCard(
    order: ActiveOrderSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spokenDesc = "${order.title}, estado ${order.status}, progreso ${(order.progress * 100).toInt()} por ciento. ${order.detail}"
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClickLabel = stringResource(R.string.home_active_order_action)) { onClick() }
            .semantics(mergeDescendants = true) { contentDescription = spokenDesc },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(spacing.xxs),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = order.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        StatusBadge(status = order.status)
                    }
                    Text(
                        text = order.detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
            LinearProgressIndicator(
                progress = { order.progress },
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
        )
    }
}

@Composable
fun OrdersAccessCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClickLabel = "Abrir mis pedidos y solicitudes") { onClick() }
            .semantics(mergeDescendants = true) {
                contentDescription = "Mis Pedidos y Solicitudes. Historial y trazabilidad de despachos. Toca para ver detalles."
            },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Icon(
                imageVector = MuseoIcons.OrdersReceipt,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mis Pedidos y Solicitudes",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Revisa el estado de tus compras y comprobantes",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
