// @pca:start
// @id(feature.shipping.screen)
// @kind(component)
// @limit(lines: 185)
// @contract(composable: ShippingScreen(uiState, onDestinationChange, onWeightInputChange, onSelectCourier, onScenarioSelected, onShareQuote, onProceedToCheckout, onRetry, onUseCachedRates, modifier)
// @relates(feature.shipping.state)
// @relates(feature.shipping.model)
// @relates(feature.shipping.card)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Pantalla stateless del Cotizador de Envíos con iconos vectoriales SVG: destino, peso, regla Capa 8, couriers y paso al pago)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import cl.duoc.iberomuseos.features.shipping.ui.components.CourierQuoteCard
import cl.duoc.iberomuseos.features.shipping.ui.components.formatShippingClp

@Composable
fun ShippingScreen(
    uiState: ShippingUiState,
    onDestinationChange: (ShippingDestination) -> Unit,
    onWeightInputChange: (String) -> Unit,
    onSelectCourier: (String) -> Unit,
    onScenarioSelected: (ShippingLabScenario) -> Unit,
    onShareQuote: (ShippingUiState.Success) -> Unit,
    onProceedToCheckout: (courierName: String, shippingClp: Int) -> Unit,
    onRetry: () -> Unit,
    onUseCachedRates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = spacing.md, vertical = spacing.xs),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            ShippingLabScenario.entries.forEach { scenario ->
                AssistChip(onClick = { onScenarioSelected(scenario) }, label = { Text(text = scenario.label, style = MaterialTheme.typography.labelSmall) })
            }
        }
        when (uiState) {
            is ShippingUiState.Loading -> ShippingLoadingView(isDelayed = uiState.isDelayed)
            ShippingUiState.Empty -> ShippingLoadingView(isDelayed = false)
            is ShippingUiState.Error -> ShippingErrorView(message = uiState.message, onRetry = onRetry, onUseCachedRates = onUseCachedRates)
            is ShippingUiState.Success -> ShippingSuccessContent(
                state = uiState,
                onDestinationChange = onDestinationChange,
                onWeightInputChange = onWeightInputChange,
                onSelectCourier = onSelectCourier,
                onShareQuote = { onShareQuote(uiState) },
                onProceedToCheckout = onProceedToCheckout,
            )
        }
    }
}

@Composable
private fun ShippingSuccessContent(
    state: ShippingUiState.Success,
    onDestinationChange: (ShippingDestination) -> Unit,
    onWeightInputChange: (String) -> Unit,
    onSelectCourier: (String) -> Unit,
    onShareQuote: () -> Unit,
    onProceedToCheckout: (courierName: String, shippingClp: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        item(key = "destinations") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(text = "Destino (Iberoamérica)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    ShippingDestination.entries.forEach { dest ->
                        FilterChip(selected = dest == state.destination, onClick = { onDestinationChange(dest) }, label = { Text(text = dest.label) })
                    }
                }
            }
        }
        item(key = "weight") {
            OutlinedTextField(
                value = state.weightInput,
                onValueChange = onWeightInputChange,
                label = { Text("Peso físico total (kg)") },
                suffix = { Text("kg") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "capa8") {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(spacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Icon(imageVector = MuseoIcons.PhysicalPackage, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                    Text(text = "Regla Capa 8: Solo los libros y materiales físicos suman peso (${state.weightKg} kg). Los cursos virtuales pesan 0.0 kg y están exentos de flete.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
        if (state.isVirtualOnly) {
            item(key = "virtual_exempt") {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Icon(imageVector = MuseoIcons.VirtualCourse, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                            Text(text = "Exento de Envío (EC-SHIP-01 · 0.0 kg)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Text(text = "Tu pedido contiene únicamente Cursos Virtuales (0.0 kg). No requiere selección de courier ni genera cobro de despacho ($0 CLP).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Button(onClick = { onProceedToCheckout("Exento · Modalidad Digital (0 kg)", 0) }, modifier = Modifier.fillMaxWidth()) { Text(text = "Pasar directo al pago ($0 Envío)") }
                    }
                }
            }
        } else {
            items(items = state.quotes, key = { it.id }) { quote ->
                CourierQuoteCard(quote = quote, isSelected = quote.id == state.selectedCourierId, onSelect = { onSelectCourier(quote.id) })
            }
            if (state.allRestricted) {
                item(key = "all_restricted") {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Ningún courier disponible (EC-SHIP-05): Reduce el peso físico en tu carrito (máx. 50 kg internacional / 30 kg nacional) para habilitar el despacho.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(spacing.sm))
                    }
                }
            }
            item(key = "actions") {
                val selected = state.selectedQuote
                val costClp = state.selectedShippingClp
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Button(onClick = { if (selected != null) onProceedToCheckout(selected.name, costClp) }, enabled = selected != null, modifier = Modifier.fillMaxWidth()) {
                        val label = if (selected != null) "Continuar a pasarela de pago (${formatShippingClp(costClp)} CLP)" else "Continuar al pago (Sin courier viable)"
                        Text(text = label)
                    }
                    OutlinedButton(onClick = onShareQuote, modifier = Modifier.fillMaxWidth()) {
                        Icon(imageVector = MuseoIcons.ShareNodes, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Compartir cotización")
                    }
                }
            }
        }
    }
}

@Composable
private fun ShippingLoadingView(isDelayed: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(spacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically)) {
        if (isDelayed) {
            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Consultando tarifas de couriers... El servicio presenta demora al validar cobertura internacional.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(spacing.sm))
            }
        }
        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        Text(text = "Verificando Starken, Chilexpress y DHL...", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
    }
}

@Composable
private fun ShippingErrorView(message: String, onRetry: () -> Unit, onUseCachedRates: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(spacing.lg), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically)) {
        Icon(imageVector = MuseoIcons.WarningTriangle, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(44.dp))
        Text(text = "Error al consultar tarifas", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error)
        Text(text = message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text(text = "Reintentar cálculo") }
        OutlinedButton(onClick = onUseCachedRates, modifier = Modifier.fillMaxWidth()) { Text(text = "Usar tarifas locales en caché") }
    }
}
