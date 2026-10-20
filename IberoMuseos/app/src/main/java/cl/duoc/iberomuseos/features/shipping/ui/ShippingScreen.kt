// @pca:start
// @id(feature.shipping.screen)
// @kind(component)
// @limit(lines: 200)
// @contract(composable: ShippingScreen(uiState, onDestinationChange, onWeightInputChange, onSelectCourier, onScenarioSelected, onShareQuote, onProceedToCheckout, onRetry, onUseCachedRates, modifier)
// @relates(feature.shipping.state)
// @relates(feature.shipping.model)
// @relates(feature.shipping.card)
// @relates(core.ui.icons)
// @relates(core.i18n.strings)
// @relates(core.accessibility)
// @relates(core.theme)
// @desc(Simulador Abierto y Guía Logística Iberoamericana en la pestaña Envíos, independiente de la Pasarela de Pago del Carrito)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.accessibility.a11yHeader
import cl.duoc.iberomuseos.core.accessibility.a11yLiveAnnouncement
import cl.duoc.iberomuseos.core.i18n.appStrings
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import cl.duoc.iberomuseos.features.shipping.ui.components.CourierQuoteCard

@Composable
fun ShippingScreen(
    uiState: ShippingUiState,
    onDestinationChange: (ShippingDestination) -> Unit,
    onWeightInputChange: (String) -> Unit,
    onSelectCourier: (String) -> Unit,
    onScenarioSelected: (ShippingLabScenario) -> Unit,
    onShareQuote: (ShippingUiState.Success) -> Unit,
    onProceedToCheckout: (courierName: String, shippingClp: Int) -> Unit = { _, _ -> },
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
    modifier: Modifier = Modifier,
) {
    val s = appStrings.shipping
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(spacing.md),
        verticalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        item(key = "logistics_guide") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        Icon(imageVector = MuseoIcons.TruckShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Simulador y Tarifario Logístico Iberoamericano",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.a11yHeader(),
                        )
                    }
                    Text(
                        text = "• Starken Nacional (CL): máx. 30 kg · Base $3.500 + $200/kg\n• Chilexpress Express (CL): máx. 15 kg · Base $4.200 + $350/kg\n• DHL Iberoamérica (Internacional): máx. 50 kg · Base $12.000 + $800/kg\n• Nota: El pago de pedidos se realiza directamente desde tu Carrito.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        item(key = "destinations") {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(text = s.destinationLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.a11yHeader())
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
                label = { Text(s.weightInputLabel) },
                suffix = { Text("kg") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        item(key = "capa8") {
            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(spacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Icon(imageVector = MuseoIcons.PhysicalPackage, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Text(text = s.capa8RuleBanner(state.weightKg), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSecondaryContainer)
                }
            }
        }
        if (state.isVirtualOnly) {
            item(key = "virtual_exempt") {
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth().a11yLiveAnnouncement()) {
                    Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            Icon(imageVector = MuseoIcons.VirtualCourse, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
                            Text(text = s.virtualExemptTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.a11yHeader())
                        }
                        Text(text = s.virtualExemptBody, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        } else {
            items(items = state.quotes, key = { it.id }) { quote ->
                CourierQuoteCard(quote = quote, isSelected = quote.id == state.selectedCourierId, onSelect = { onSelectCourier(quote.id) })
            }
            if (state.allRestricted) {
                item(key = "all_restricted") {
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth().a11yLiveAnnouncement(assertive = true)) {
                        Text(text = "Ningún courier disponible (EC-SHIP-05): Reduce el peso físico simulado (máx. 50 kg internacional / 30 kg nacional).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(spacing.sm))
                    }
                }
            }
        }
        item(key = "share_action") {
            Button(onClick = onShareQuote, modifier = Modifier.fillMaxWidth()) {
                Icon(imageVector = MuseoIcons.ShareNodes, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = s.shareQuoteButton)
            }
        }
    }
}

@Composable
private fun ShippingLoadingView(isDelayed: Boolean, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(spacing.lg).a11yLiveAnnouncement(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically)) {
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
    Column(modifier = modifier.fillMaxSize().padding(spacing.lg).a11yLiveAnnouncement(assertive = true), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.md, Alignment.CenterVertically)) {
        Icon(imageVector = MuseoIcons.WarningTriangle, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(44.dp))
        Text(text = "Error al consultar tarifas", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error, modifier = Modifier.a11yHeader())
        Text(text = message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text(text = appStrings.home.retryButton) }
        OutlinedButton(onClick = onUseCachedRates, modifier = Modifier.fillMaxWidth()) { Text(text = "Usar tarifas locales en caché") }
    }
}
