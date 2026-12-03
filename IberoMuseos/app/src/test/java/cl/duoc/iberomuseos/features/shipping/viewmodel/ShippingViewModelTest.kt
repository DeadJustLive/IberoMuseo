// ================================================================================================
// Prueba Unitaria: Pruebas de Estado y Corrutinas para el Cotizador de Envíos
// Archivo   : ShippingViewModelTest.kt (src/test: prueba unitaria, se ejecuta en el PC sin emulador)
// Propósito : Verifica que ShippingViewModel actualice cotizaciones al cambiar destino/peso,
//             seleccione couriers válidos y maneje los estados Loading y Error con corrutinas.
// ================================================================================================
package cl.duoc.iberomuseos.features.shipping.viewmodel

import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import cl.duoc.iberomuseos.features.shipping.ui.ShippingLabScenario
import cl.duoc.iberomuseos.features.shipping.ui.ShippingUiState
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

// ================================================================================================
// Clase     : ShippingViewModelTest
// Propósito : Agrupa las pruebas unitarias de ShippingViewModel.
// ================================================================================================
@OptIn(ExperimentalCoroutinesApi::class)
class ShippingViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    // --------------------------------------------------------------------------------------------
    // Función   : prepararCorrutinas
    // Propósito : viewModelScope usa Dispatchers.Main, que no existe en la JVM del PC.
    //             Se reemplaza por StandardTestDispatcher para controlar el tiempo virtual.
    // --------------------------------------------------------------------------------------------
    @Before
    fun prepararCorrutinas() {
        Dispatchers.setMain(testDispatcher)
    }

    // --------------------------------------------------------------------------------------------
    // Función   : restaurarCorrutinas
    // Propósito : Restaura Dispatchers.Main al finalizar cada prueba.
    // --------------------------------------------------------------------------------------------
    @After
    fun restaurarCorrutinas() {
        Dispatchers.resetMain()
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : al cambiar destino a internacional solo habilita couriers internacionales
    // Verifica  : que al elegir México con 2 kg, el estado sea Success con cotizaciones vigentes.
    // --------------------------------------------------------------------------------------------
    @Test
    fun onDestinationChange_actualizaDestinoYCotizaciones() {
        // Preparar: ViewModel inicializado con valores por defecto (Chile, 2.0 kg)
        val viewModel = ShippingViewModel()

        // Actuar: cambiar destino a México
        viewModel.onDestinationChange(ShippingDestination.MEXICO)

        // Verificar: destino actualizado y al menos un courier disponible
        val estado = viewModel.uiState.value.shouldBeInstanceOf<ShippingUiState.Success>()
        estado.destination shouldBe ShippingDestination.MEXICO
        estado.quotes.shouldNotBeEmpty()
        estado.isVirtualOnly shouldBe false
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : ingreso de peso 0 kg marca el envío como solo virtual (sin costo de flete)
    // Verifica  : que isVirtualOnly sea true y selectedShippingClp sea 0.
    // --------------------------------------------------------------------------------------------
    @Test
    fun onWeightInputChange_conPesoCero_omiteCobroDeFlete() {
        // Preparar
        val viewModel = ShippingViewModel()

        // Actuar: ingresar peso 0.0 con coma o punto
        viewModel.onWeightInputChange("0,0")

        // Verificar
        val estado = viewModel.uiState.value.shouldBeInstanceOf<ShippingUiState.Success>()
        estado.weightKg shouldBe 0.0
        estado.isVirtualOnly shouldBe true
        estado.selectedShippingClp shouldBe 0
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : escenario API_DELAY pasa por Loading y luego recupera Success
    // Verifica  : que durante el delay virtual el estado sea Loading(isDelayed = true) y luego Success.
    // --------------------------------------------------------------------------------------------
    @Test
    fun applyScenario_apiDelay_muestraLoadingYLuegoSuccess() = runTest(testDispatcher) {
        // Preparar
        val viewModel = ShippingViewModel()

        // Actuar: disparar escenario de demora (delay virtual de 1400 ms)
        viewModel.applyScenario(ShippingLabScenario.API_DELAY)
        runCurrent()

        // Verificar estado intermedio: cargando con demora
        val cargando = viewModel.uiState.value.shouldBeInstanceOf<ShippingUiState.Loading>()
        cargando.isDelayed shouldBe true

        // Avanzar el reloj virtual hasta completar la corrutina
        advanceUntilIdle()

        // Verificar estado final: vuelve a Success
        viewModel.uiState.value.shouldBeInstanceOf<ShippingUiState.Success>()
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : escenario API_ERROR expone estado Error y useCachedRates recupera tarifas
    // Verifica  : que el estado de error contenga el mensaje de Timeout y pueda recuperarse.
    // --------------------------------------------------------------------------------------------
    @Test
    fun applyScenario_apiError_muestraErrorYPermiteRecuperarConCache() {
        // Preparar
        val viewModel = ShippingViewModel()

        // Actuar: simular error de API
        viewModel.applyScenario(ShippingLabScenario.API_ERROR)

        // Verificar: estado de error legible
        val error = viewModel.uiState.value.shouldBeInstanceOf<ShippingUiState.Error>()
        error.message shouldContain "Timeout"

        // Actuar: recuperar con tarifas en caché
        viewModel.useCachedRates()

        // Verificar: vuelve a Success
        viewModel.uiState.value.shouldBeInstanceOf<ShippingUiState.Success>()
    }
}
