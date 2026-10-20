// @pca:start
// @id(feature.shipping.route)
// @kind(component)
// @limit(lines: 90)
// @contract(composable: ShippingRoute(onProceedToCheckout, modifier, viewModel)
// @relates(feature.shipping.viewmodel)
// @relates(feature.shipping.state)
// @relates(feature.shipping.screen)
// @desc(Route stateful del Cotizador de Envíos: conecta el ViewModel, lanza Intent.ACTION_SEND al compartir y navega al Checkout)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.ui

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.shipping.ui.components.formatShippingClp
import cl.duoc.iberomuseos.features.shipping.viewmodel.ShippingViewModel

/**
 * Route stateful del Cotizador de Envíos (`T13-01`).
 */
@Composable
fun ShippingRoute(
    onProceedToCheckout: (courierName: String, shippingClp: Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    viewModel: ShippingViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    ShippingScreen(
        uiState = uiState,
        onDestinationChange = viewModel::onDestinationChange,
        onWeightInputChange = viewModel::onWeightInputChange,
        onSelectCourier = viewModel::onSelectCourier,
        onScenarioSelected = viewModel::applyScenario,
        onShareQuote = { state ->
            val selected = state.selectedQuote
            val summary = if (selected != null) {
                "Cotización Museo de los Museos — Destino: ${state.destination.label}, Peso: ${state.weightKg} kg, Courier: ${selected.name} (${formatShippingClp(state.selectedShippingClp)} CLP)"
            } else {
                "Cotización Museo de los Museos — Destino: ${state.destination.label}, Peso: ${state.weightKg} kg"
            }
            try {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, summary)
                }
                context.startActivity(Intent.createChooser(intent, "Compartir cotización"))
            } catch (_: Throwable) {
                // Ignorar de forma segura si el dispositivo no tiene receptor de texto
            }
        },
        onProceedToCheckout = onProceedToCheckout,
        onRetry = viewModel::retry,
        onUseCachedRates = viewModel::useCachedRates,
        modifier = modifier,
    )
}
