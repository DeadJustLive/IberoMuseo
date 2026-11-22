// @pca:start
// @id(feature.checkout.screen)
// @kind(component)
// @limit(lines: 215)
// @contract(composable: CheckoutScreen(uiState, onSelectMethod, onToggleSimulateError, onConfirmPayment, onRetryPayment, onBackToForm, onNavigateToOrders, onNavigateHome, modifier)
// @relates(feature.checkout.state)
// @relates(feature.checkout.stateviews)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Pantalla stateless de Pasarela de Pagos T16-01 con iconos vectoriales SVG, UUID EC-04 y simulador 504)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.accessibility.a11yHeader
import cl.duoc.iberomuseos.core.accessibility.a11yMergedCard
import cl.duoc.iberomuseos.core.i18n.appStrings
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.checkout.model.PaymentMethod
import cl.duoc.iberomuseos.features.checkout.ui.components.CheckoutConfirmedView
import cl.duoc.iberomuseos.features.checkout.ui.components.CheckoutErrorView
import cl.duoc.iberomuseos.features.checkout.ui.components.CheckoutGatewayWebView
import cl.duoc.iberomuseos.features.checkout.ui.components.CheckoutProcessingView
import cl.duoc.iberomuseos.features.checkout.ui.components.formatCheckoutClp
import cl.duoc.iberomuseos.features.shipping.model.CourierQuote
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus

@Composable
fun CheckoutScreen(
    uiState: CheckoutUiState,
    onSelectMethod: (PaymentMethod) -> Unit,
    onToggleSimulateError: (Boolean) -> Unit,
    onConfirmPayment: () -> Unit,
    onRetryPayment: () -> Unit,
    onBackToForm: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier,
    physicalWeightKg: Double = 2.85,
    courierQuotes: List<CourierQuote> = emptyList(),
    selectedCourierId: String = "starken",
    onSelectCourier: (String) -> Unit = {},
    onGatewaySuccess: () -> Unit = {},
    onGatewayError: (String) -> Unit = {},
) {
    val s = appStrings.checkout
    if (uiState is CheckoutUiState.GatewayWebView) {
        CheckoutGatewayWebView(
            state = uiState,
            onPaymentSuccess = onGatewaySuccess,
            onPaymentError = onGatewayError,
            onCancel = onBackToForm,
            modifier = modifier.fillMaxSize(),
        )
        return
    }
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Text(
            text = s.headerTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.a11yHeader(),
        )
        when (uiState) {
            is CheckoutUiState.Form -> CheckoutFormContent(
                state = uiState, physicalWeightKg = physicalWeightKg, courierQuotes = courierQuotes,
                selectedCourierId = selectedCourierId, onSelectCourier = onSelectCourier,
                onSelectMethod = onSelectMethod, onToggleSimulateError = onToggleSimulateError, onConfirmPayment = onConfirmPayment,
            )
            is CheckoutUiState.Processing -> CheckoutProcessingView(state = uiState)
            is CheckoutUiState.GatewayWebView -> Unit
            is CheckoutUiState.Confirmed -> CheckoutConfirmedView(state = uiState, onNavigateToOrders = onNavigateToOrders, onNavigateHome = onNavigateHome)
            is CheckoutUiState.PaymentError -> CheckoutErrorView(state = uiState, onRetry = onRetryPayment, onBackToForm = onBackToForm)
        }
    }
}

@Composable
private fun CheckoutFormContent(
    state: CheckoutUiState.Form,
    physicalWeightKg: Double,
    courierQuotes: List<CourierQuote>,
    selectedCourierId: String,
    onSelectCourier: (String) -> Unit,
    onSelectMethod: (PaymentMethod) -> Unit,
    onToggleSimulateError: (Boolean) -> Unit,
    onConfirmPayment: () -> Unit,
) {
    val s = appStrings.checkout
    val a11y = appStrings.a11y

    if (courierQuotes.isNotEmpty() && physicalWeightKg > 0.0) {
        Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text(
                text = "Despacho del Pedido (${"%.2f".format(physicalWeightKg)} kg físicos)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.a11yHeader(),
            )
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                courierQuotes.filter { it.status is CourierQuoteStatus.Available }.forEach { quote ->
                    val cost = (quote.status as CourierQuoteStatus.Available).totalClp
                    val isSelected = quote.id == selectedCourierId
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .a11yMergedCard(spokenSummary = "${quote.name}, ${formatCheckoutClp(cost)}", stateLabel = if (isSelected) a11y.selectedState else a11y.notSelectedState, isButton = true)
                            .clickable { onSelectCourier(quote.id) },
                    ) {
                        Row(modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = isSelected, onClick = { onSelectCourier(quote.id) })
                            Spacer(modifier = Modifier.width(spacing.xs))
                            Text(text = quote.name, style = MaterialTheme.typography.bodyMedium, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                            Text(text = formatCheckoutClp(cost), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Text(text = s.step1SelectMethod, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.a11yHeader())
        PaymentMethod.entries.forEach { method ->
            val selected = state.selectedMethod == method
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .a11yMergedCard(
                        spokenSummary = "${method.title}. ${method.subtitle}",
                        stateLabel = if (selected) a11y.selectedState else a11y.notSelectedState,
                        isButton = true,
                    )
                    .clickable { onSelectMethod(method) },
            ) {
                Row(modifier = Modifier.padding(spacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    RadioButton(selected = selected, onClick = { onSelectMethod(method) })
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = method.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        Text(text = method.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text(text = s.step2FinancialSummary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.a11yHeader())
            SummaryPriceRow(s.subtotalItemsLabel, formatCheckoutClp(state.itemsSubtotalClp))
            if (state.discountClp > 0) {
                SummaryPriceRow("Descuento ${state.discountBadge}", "-${formatCheckoutClp(state.discountClp)}")
            }
            SummaryPriceRow("Despacho (${state.courierName})", formatCheckoutClp(state.shippingCostClp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = s.totalFinalLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = formatCheckoutClp(state.totalClp), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Icon(imageVector = MuseoIcons.ShieldLock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                Text(text = "Idempotency-Key (EC-04): ${state.transactionUuid}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(modifier = Modifier.fillMaxWidth().padding(spacing.md), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Simular fallo/timeout de pasarela (HTTP 504)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "Laboratorio QA · Prueba de reintento seguro EC-04", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = state.simulateGatewayError, onCheckedChange = onToggleSimulateError)
        }
    }

    Button(onClick = onConfirmPayment, modifier = Modifier.fillMaxWidth()) {
        Icon(imageVector = MuseoIcons.ShieldLock, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = s.confirmAndPayButton)
    }
}

@Composable
private fun SummaryPriceRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}
