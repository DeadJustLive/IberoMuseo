// @pca:start
// @id(feature.checkout.stateviews)
// @kind(component)
// @limit(lines: 175)
// @contract(composable: CheckoutProcessingView, CheckoutConfirmedView, CheckoutErrorView, formatCheckoutClp)
// @relates(feature.checkout.state)
// @relates(core.ui.icons)
// @relates(core.ui.lottie.success)
// @relates(core.theme)
// @desc(Vistas stateless con iconos vectoriales SVG para los estados Processing, Confirmed y PaymentError de T16-01)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.components.LottieOrderSuccessAnimation
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.checkout.ui.CheckoutUiState

@Composable
fun CheckoutProcessingView(
    state: CheckoutUiState.Processing,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.md),
        ) {
            CircularProgressIndicator(modifier = Modifier.size(44.dp), color = MaterialTheme.colorScheme.primary)
            Text(text = "Procesando Transacción", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Text(text = "UUID: ${state.transactionUuid}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary)
            Button(onClick = {}, enabled = false, modifier = Modifier.fillMaxWidth()) { Text(text = "Procesando pago...") }
        }
    }
}

@Composable
fun CheckoutConfirmedView(
    state: CheckoutUiState.Confirmed,
    onNavigateToOrders: () -> Unit,
    onNavigateHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            LottieOrderSuccessAnimation(modifier = Modifier.size(64.dp))
            Text(text = "¡Pedido Confirmado!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Text(text = "Código de pedido ${state.orderCode} registrado exitosamente.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Text(text = "${formatCheckoutClp(state.totalClp)} · ${state.courierName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(text = "Medio: ${state.paymentMethod.title}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = onNavigateToOrders, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = MuseoIcons.OrdersReceipt, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Ver en Mis Pedidos")
            }
            OutlinedButton(onClick = onNavigateHome, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = MuseoIcons.Museum, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Volver al Inicio")
            }
        }
    }
}

@Composable
fun CheckoutErrorView(
    state: CheckoutUiState.PaymentError,
    onRetry: () -> Unit,
    onBackToForm: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Icon(imageVector = MuseoIcons.WarningTriangle, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(44.dp))
            Text(text = "Fallo en la Pasarela de Pago", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            Text(text = "Código: ${state.errorCode}", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = MuseoIcons.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Reintentar pago")
            }
            OutlinedButton(onClick = onBackToForm, modifier = Modifier.fillMaxWidth()) { Text(text = "Cambiar medio de pago") }
        }
    }
}

fun formatCheckoutClp(amount: Int): String =
    "$" + amount.toString().reversed().chunked(3).joinToString(".").reversed() + " CLP"
