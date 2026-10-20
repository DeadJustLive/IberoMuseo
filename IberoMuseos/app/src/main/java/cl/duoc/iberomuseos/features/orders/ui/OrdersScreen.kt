// @pca:start
// @id(feature.orders.screen)
// @kind(component)
// @limit(lines: 185)
// @contract(composable: OrdersScreen(uiState, onOrderClick, onDismissDetail, onExploreCatalog, onRetry, onScenarioSelected, modifier)
// @relates(feature.orders.state)
// @relates(feature.orders.model)
// @relates(feature.orders.detaildialog)
// @relates(core.theme)
// @desc(Pantalla stateless de Mis Solicitudes con tarjetas de estado, barra de laboratorio, estados Empty/Loading/Error y detalle)
// @pca:end
package cl.duoc.iberomuseos.features.orders.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import cl.duoc.iberomuseos.features.orders.ui.components.OrderDetailDialog
import cl.duoc.iberomuseos.features.orders.ui.components.OrderStatusBadge
import cl.duoc.iberomuseos.features.orders.ui.components.formatOrderClp

/**
 * Pantalla stateless de Mis Solicitudes y Trazabilidad (`US-07` / `T17-01`).
 */
@Composable
fun OrdersScreen(
    uiState: OrdersUiState,
    onOrderClick: (OrderSummary) -> Unit,
    onDismissDetail: () -> Unit,
    onExploreCatalog: () -> Unit,
    onRetry: () -> Unit,
    onScenarioSelected: (OrdersSimulationScenario) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = spacing.md, vertical = spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            OrdersSimulationScenario.entries.forEach { scenario ->
                AssistChip(
                    onClick = { onScenarioSelected(scenario) },
                    label = { Text(text = scenario.label, style = MaterialTheme.typography.labelSmall) },
                )
            }
        }

        when (uiState) {
            OrdersUiState.Loading -> OrdersLoadingView()
            OrdersUiState.Empty -> OrdersEmptyView(onExploreCatalog = onExploreCatalog)
            is OrdersUiState.Error -> OrdersErrorView(state = uiState, onOrderClick = onOrderClick, onRetry = onRetry)
            is OrdersUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    items(items = uiState.orders, key = { it.id }) { order ->
                        OrderSummaryCard(order = order, onClick = { onOrderClick(order) })
                    }
                }
                if (uiState.selectedOrder != null) {
                    OrderDetailDialog(order = uiState.selectedOrder, onDismiss = onDismissDetail)
                }
            }
        }
    }
}

@Composable
fun OrderSummaryCard(
    order: OrderSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Solicitud ${order.code}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                OrderStatusBadge(status = order.status)
            }
            Text(text = "📅 ${order.dateLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "🚚 Courier: ${order.courierLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Toca para ver trazabilidad", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "${formatOrderClp(order.totalClp)} CLP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun OrdersLoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically),
    ) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(text = "Sincronizando historial de solicitudes desde Room...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun OrdersEmptyView(onExploreCatalog: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically),
    ) {
        Text(text = "📭", style = MaterialTheme.typography.displaySmall)
        Text(text = "Aún no tienes solicitudes registradas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
        Text(text = "Cuando adquieras cursos virtuales o materiales de conservación, podrás seguir su trazabilidad aquí.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Button(onClick = onExploreCatalog) { Text(text = "🏛️ Ir al Catálogo") }
    }
}

@Composable
private fun OrdersErrorView(
    state: OrdersUiState.Error,
    onOrderClick: (OrderSummary) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Text(text = "📡 Sin conexión con API · Mostrando respaldo local (Room SQLite)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text(text = "🔄 Reintentar sincronización") }
            }
        }
        state.cachedOrders.forEach { order ->
            OrderSummaryCard(order = order.copy(code = "${order.code} (Caché Room)"), onClick = { onOrderClick(order) })
        }
    }
}
