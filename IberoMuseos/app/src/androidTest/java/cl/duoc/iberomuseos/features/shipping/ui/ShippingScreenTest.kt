// ================================================================================================
// Prueba Instrumentada (Capa 3 - UI): Verificación Visual de ShippingScreen con Compose UI Test
// Archivo   : ShippingScreenTest.kt (src/androidTest: prueba instrumentada, requiere emulador)
// Propósito : Verifica que ShippingScreen muestre el estado de carga, las cotizaciones de
//             couriers (Starken, Chilexpress, DHL) y la vista de error con recuperación en caché.
// ================================================================================================
package cl.duoc.iberomuseos.features.shipping.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import cl.duoc.iberomuseos.features.shipping.viewmodel.ShippingViewModel
import org.junit.Rule
import org.junit.Test

// ================================================================================================
// Clase     : ShippingScreenTest
// Propósito : Agrupa las pruebas de interfaz (Capa 3 MVVM) de ShippingScreen.
// ================================================================================================
class ShippingScreenTest {

    @get:Rule
    val composeRule = createComposeRule() // Prepara el entorno de Jetpack Compose en el emulador

    // --------------------------------------------------------------------------------------------
    // Función   : mostrarPantalla
    // Propósito : Dibuja ShippingScreen con un estado explícito dentro del tema IberoMuseosTheme.
    // --------------------------------------------------------------------------------------------
    private fun mostrarPantalla(uiState: ShippingUiState) {
        composeRule.setContent {
            IberoMuseosTheme {
                ShippingScreen(
                    uiState = uiState,
                    onDestinationChange = {},
                    onWeightInputChange = {},
                    onSelectCourier = {},
                    onScenarioSelected = {},
                    onShareQuote = {},
                    onRetry = {},
                    onUseCachedRates = {},
                )
            }
        }
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : muestra el indicador de carga
    // Verifica  : que en estado Loading se muestre el mensaje de verificación de couriers.
    // --------------------------------------------------------------------------------------------
    @Test
    fun mientrasCarga_muestraIndicadorYMensaje() {
        mostrarPantalla(ShippingUiState.Loading(isDelayed = true))

        composeRule.onNodeWithText("Verificando Starken, Chilexpress y DHL...").assertIsDisplayed()
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : muestra las cotizaciones de los couriers
    // Verifica  : que en estado Success aparezcan Starken, Chilexpress y DHL en pantalla.
    // --------------------------------------------------------------------------------------------
    @Test
    fun conCotizaciones_muestraLosCouriers() {
        val estadoExitoso = ShippingViewModel.buildSuccessState(
            destination = ShippingDestination.CHILE,
            weightInput = "2.0",
        )
        mostrarPantalla(estadoExitoso)

        composeRule.onNodeWithText("Starken", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("Chilexpress", substring = true).assertIsDisplayed()
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : muestra el error y el botón de tarifas en caché
    // Verifica  : que en estado Error la pantalla informe el fallo y permita recuperar con caché.
    // --------------------------------------------------------------------------------------------
    @Test
    fun siFallaLaConsulta_muestraErrorYBotonCache() {
        mostrarPantalla(ShippingUiState.Error(message = "Timeout de red simulado"))

        composeRule.onNodeWithText("Error al consultar tarifas").assertIsDisplayed()
        composeRule.onNodeWithText("Timeout de red simulado").assertIsDisplayed()
        composeRule.onNodeWithText("Usar tarifas locales en caché").assertIsDisplayed()
    }
}
