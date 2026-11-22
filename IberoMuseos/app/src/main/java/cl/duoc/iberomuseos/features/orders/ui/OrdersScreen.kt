// @pca:start
// @id(feature.orders.screen)
// @kind(component)
// @limit(lines: 235)
// @contract(composable: OrdersScreen(uiState, onOrderClick, onDismissDetail, onExploreCatalog, onRetry, onScenarioSelected, modifier)
// @relates(feature.orders.state)
// @relates(feature.orders.model)
// @relates(feature.orders.detaildialog)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Pantalla stateless de Mis Pedidos con tarjetas de estado, iconos SVG, barra de laboratorio, estados Empty/Loading/Error y detalle)
// @pca:end
package cl.duoc.iberomuseos.features.orders.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.accessibility.a11yHeader
import cl.duoc.iberomuseos.core.accessibility.a11yLiveAnnouncement
import cl.duoc.iberomuseos.core.accessibility.a11yMergedCard
import cl.duoc.iberomuseos.core.accessibility.formatSpokenClp
import cl.duoc.iberomuseos.core.i18n.appStrings
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.orders.model.OrderSummary
import cl.duoc.iberomuseos.features.orders.model.OrdersSortOrder
import cl.duoc.iberomuseos.features.orders.ui.components.OrderDetailDialog
import cl.duoc.iberomuseos.features.orders.ui.components.OrderStatusBadge
import cl.duoc.iberomuseos.features.orders.ui.components.formatOrderClp

@Composable
fun OrdersScreen(
    uiState: OrdersUiState,
    onOrderClick: (OrderSummary) -> Unit,
    onDismissDetail: () -> Unit,
    onExploreCatalog: () -> Unit,
    onRetry: () -> Unit,
    onScenarioSelected: (OrdersSimulationScenario) -> Unit = {},
    onSortOrderSelected: (OrdersSortOrder) -> Unit = {},
    onSyncClick: () -> Unit = {},
    showDevToolsToggle: Boolean = false,
    onConfirmReception: (Long) -> Unit = {},
    onCancelOrder: (Long) -> Unit = {},
    onDeleteOrder: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showDevScenarios by rememberSaveable { mutableStateOf(false) }
    val activeSort = (uiState as? OrdersUiState.Success)?.sortOrder ?: OrdersSortOrder.RECENT

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = spacing.md, end = spacing.xs, top = spacing.xs, bottom = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                AssistChip(
                    onClick = onSyncClick,
                    label = { Text(text = "Sincronizar", style = MaterialTheme.typography.labelSmall) },
                )
                if (showDevScenarios && showDevToolsToggle) {
                    OrdersSimulationScenario.entries.forEach { scenario ->
                        AssistChip(
                            onClick = { onScenarioSelected(scenario) },
                            label = { Text(text = scenario.label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                } else {
                    OrdersSortOrder.entries.forEach { orderOpt ->
                        FilterChip(
                            selected = activeSort == orderOpt,
                            onClick = { onSortOrderSelected(orderOpt) },
                            label = { Text(text = orderOpt.label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
            if (showDevToolsToggle) {
                IconButton(onClick = { showDevScenarios = !showDevScenarios }) {
                    Icon(
                        imageVector = MuseoIcons.BugDebug,
                        contentDescription = if (showDevScenarios) "Ocultar opciones de mockup" else "Mostrar opciones de mockup",
                        tint = if (showDevScenarios) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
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
                    OrderDetailDialog(
                        order = uiState.selectedOrder,
                        onDismiss = onDismissDetail,
                        onConfirmReception = onConfirmReception,
                        onCancelOrder = onCancelOrder,
                        onDeleteOrder = onDeleteOrder,
                    )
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
    val s = appStrings.orders
    val isRecent = order.code.startsWith("#SOL-") || order.dateLabel.contains("Hoy")
    val spoken = "${s.orderPrefix} ${order.code}, estado ${order.status.label}, courier ${order.courierLabel}, total ${formatSpokenClp(order.totalClp)}. ${s.tapToViewTracking}"
    Card(
        modifier = modifier
            .fillMaxWidth()
            .a11yMergedCard(spokenSummary = spoken, stateLabel = order.status.label, isButton = true)
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = if (isRecent) androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
    ) {
        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            if (isRecent) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = MaterialTheme.shapes.extraSmall,
                ) {
                    Text(
                        text = "TU COMPRA · NUEVO",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Icon(imageVector = MuseoIcons.OrdersReceipt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(text = "${s.orderPrefix} ${order.code}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
                OrderStatusBadge(status = order.status)
            }
            Text(text = order.dateLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Icon(imageVector = MuseoIcons.TruckShipping, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                Text(text = "Courier: ${order.courierLabel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = s.tapToViewTracking, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = "${formatOrderClp(order.totalClp)} CLP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun OrdersLoadingView(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(spacing.lg).a11yLiveAnnouncement(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically)) {
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(text = appStrings.orders.loadingOrders, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
private fun OrdersEmptyView(onExploreCatalog: () -> Unit, modifier: Modifier = Modifier) {
    val s = appStrings.orders
    Column(modifier = modifier.fillMaxSize().padding(spacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically)) {
        Icon(imageVector = MuseoIcons.OrdersReceipt, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
        Text(text = s.emptyOrdersTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.a11yHeader())
        Text(text = s.emptyOrdersSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Button(onClick = onExploreCatalog) {
            Icon(imageVector = MuseoIcons.Museum, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = s.goToCatalogButton)
        }
    }
}

@Composable
private fun OrdersErrorView(
    state: OrdersUiState.Error,
    onOrderClick: (OrderSummary) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings.orders
    Column(modifier = modifier.fillMaxSize().padding(spacing.md).a11yLiveAnnouncement(assertive = true), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Icon(imageVector = MuseoIcons.CloudOffline, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                    Text(text = s.offlineFallbackBanner, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.a11yHeader())
                }
                Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text(text = appStrings.home.retryButton) }
            }
        }
        state.cachedOrders.forEach { order ->
            OrderSummaryCard(order = order.copy(code = "${order.code} (Caché Room)"), onClick = { onOrderClick(order) })
        }
    }
}
