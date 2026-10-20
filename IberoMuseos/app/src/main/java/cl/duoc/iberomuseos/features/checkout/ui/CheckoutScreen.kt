// @pca:start
// @id(feature.checkout.screen)
// @kind(component)
// @limit(lines: 185)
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.checkout.model.PaymentMethod
import cl.duoc.iberomuseos.features.checkout.ui.components.CheckoutConfirmedView
import cl.duoc.iberomuseos.features.checkout.ui.components.CheckoutErrorView
import cl.duoc.iberomuseos.features.checkout.ui.components.CheckoutProcessingView
import cl.duoc.iberomuseos.features.checkout.ui.components.formatCheckoutClp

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
) {
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.md),
    ) {
        Text(text = "Pasarela de Pago", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        when (uiState) {
            is CheckoutUiState.Form -> CheckoutFormContent(
                state = uiState,
                onSelectMethod = onSelectMethod,
                onToggleSimulateError = onToggleSimulateError,
                onConfirmPayment = onConfirmPayment,
            )
            is CheckoutUiState.Processing -> CheckoutProcessingView(state = uiState)
            is CheckoutUiState.Confirmed -> CheckoutConfirmedView(
                state = uiState,
                onNavigateToOrders = onNavigateToOrders,
                onNavigateHome = onNavigateHome,
            )
            is CheckoutUiState.PaymentError -> CheckoutErrorView(
                state = uiState,
                onRetry = onRetryPayment,
                onBackToForm = onBackToForm,
            )
        }
    }
}

@Composable
private fun CheckoutFormContent(
    state: CheckoutUiState.Form,
    onSelectMethod: (PaymentMethod) -> Unit,
    onToggleSimulateError: (Boolean) -> Unit,
    onConfirmPayment: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Text(text = "1. Selecciona Medio de Pago", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        PaymentMethod.entries.forEach { method ->
            val selected = state.selectedMethod == method
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth().clickable { onSelectMethod(method) },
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
            Text(text = "2. Resumen Financiero", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            SummaryPriceRow("Subtotal ítems", formatCheckoutClp(state.itemsSubtotalClp))
            SummaryPriceRow("Despacho (${state.courierName})", formatCheckoutClp(state.shippingCostClp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Total Final a Pagar", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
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
        Text(text = "Pagar y Confirmar Pedido")
    }
}

@Composable
private fun SummaryPriceRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}
