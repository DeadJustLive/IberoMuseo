// @pca:start
// @id(feature.shipping.previews)
// @kind(preview)
// @limit(lines: 100)
// @contract(previews: ShippingScreen(Mixed, VirtualExempt, Exceeded60Kg, DelayedLoading, Error)
// @relates(feature.shipping.screen)
// @relates(feature.shipping.state)
// @relates(feature.shipping.viewmodel)
// @relates(feature.shipping.model)
// @relates(core.theme)
// @desc(Previews de Android Studio para los estados y casos límite del Cotizador de Envíos)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.ui

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import cl.duoc.iberomuseos.features.shipping.viewmodel.ShippingViewModel

@Preview(name = "Shipping - Comparativa 18 kg", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ShippingMixedPreview() {
    IberoMuseosTheme {
        Surface {
            ShippingScreen(
                uiState = ShippingViewModel.buildSuccessState(ShippingDestination.CHILE, "18.0"),
                onDestinationChange = {},
                onWeightInputChange = {},
                onSelectCourier = {},
                onScenarioSelected = {},
                onShareQuote = {},
                onProceedToCheckout = { _, _ -> },
                onRetry = {},
                onUseCachedRates = {},
            )
        }
    }
}

@Preview(name = "Shipping - EC-SHIP-01 (0 kg)", showBackground = true, widthDp = 390, heightDp = 700)
@Composable
private fun ShippingVirtualExemptPreview() {
    IberoMuseosTheme {
        Surface {
            ShippingScreen(
                uiState = ShippingViewModel.buildSuccessState(ShippingDestination.CHILE, "0.0"),
                onDestinationChange = {},
                onWeightInputChange = {},
                onSelectCourier = {},
                onScenarioSelected = {},
                onShareQuote = {},
                onProceedToCheckout = { _, _ -> },
                onRetry = {},
                onUseCachedRates = {},
            )
        }
    }
}

@Preview(name = "Shipping - EC-SHIP-05 (60 kg)", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ShippingAllRestrictedPreview() {
    IberoMuseosTheme {
        Surface {
            ShippingScreen(
                uiState = ShippingViewModel.buildSuccessState(ShippingDestination.MEXICO, "60.0"),
                onDestinationChange = {},
                onWeightInputChange = {},
                onSelectCourier = {},
                onScenarioSelected = {},
                onShareQuote = {},
                onProceedToCheckout = { _, _ -> },
                onRetry = {},
                onUseCachedRates = {},
            )
        }
    }
}

@Preview(name = "Shipping - Error API", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun ShippingErrorPreview() {
    IberoMuseosTheme {
        Surface {
            ShippingScreen(
                uiState = ShippingUiState.Error("Timeout al consultar tarifas remotas."),
                onDestinationChange = {},
                onWeightInputChange = {},
                onSelectCourier = {},
                onScenarioSelected = {},
                onShareQuote = {},
                onProceedToCheckout = { _, _ -> },
                onRetry = {},
                onUseCachedRates = {},
            )
        }
    }
}
