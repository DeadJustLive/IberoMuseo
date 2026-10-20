// @pca:start
// @id(feature.shipping.viewmodel)
// @kind(viewmodel)
// @limit(lines: 140)
// @contract(viewmodel: uiState: StateFlow<ShippingUiState>, onDestinationChange(dest)
// @relates(feature.shipping.model)
// @relates(feature.shipping.calculator)
// @relates(feature.shipping.state)
// @relates(core.presentation.baseviewmodel)
// @relates(core.error)
// @desc(ViewModel del Cotizador de Envíos: evalúa Starken, Chilexpress y DHL en tiempo real y soporta escenarios EC-SHIP-01 y EC-SHIP-05)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.viewmodel

import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.presentation.BaseViewModel
import cl.duoc.iberomuseos.features.shipping.data.ShippingCalculatorService
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import cl.duoc.iberomuseos.features.shipping.ui.ShippingLabScenario
import cl.duoc.iberomuseos.features.shipping.ui.ShippingUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del Cotizador de Envíos (`T13-01`).
 */
class ShippingViewModel : BaseViewModel() {

    private var currentDestination: ShippingDestination = ShippingDestination.CHILE
    private var currentWeightInput: String = "2.0"

    private val _uiState = MutableStateFlow<ShippingUiState>(
        buildSuccessState(destination = currentDestination, weightInput = currentWeightInput),
    )
    val uiState: StateFlow<ShippingUiState> = _uiState.asStateFlow()

    fun onDestinationChange(destination: ShippingDestination) {
        currentDestination = destination
        _uiState.value = buildSuccessState(currentDestination, currentWeightInput)
    }

    fun onWeightInputChange(input: String) {
        val sanitized = input.replace(',', '.').filter { it.isDigit() || it == '.' }
        currentWeightInput = sanitized
        _uiState.value = buildSuccessState(currentDestination, currentWeightInput)
    }

    fun onSelectCourier(courierId: String) {
        val current = _uiState.value as? ShippingUiState.Success ?: return
        val target = current.quotes.firstOrNull { it.id == courierId && it.isAvailable } ?: return
        _uiState.value = current.copy(selectedCourierId = target.id)
    }

    fun applyScenario(scenario: ShippingLabScenario) {
        when (scenario) {
            ShippingLabScenario.MIXED_2KG -> {
                currentDestination = ShippingDestination.CHILE
                currentWeightInput = "2.0"
                _uiState.value = buildSuccessState(currentDestination, currentWeightInput)
            }
            ShippingLabScenario.HEAVY_18KG -> {
                currentDestination = ShippingDestination.CHILE
                currentWeightInput = "18.0"
                _uiState.value = buildSuccessState(currentDestination, currentWeightInput)
            }
            ShippingLabScenario.VIRTUAL_0KG -> {
                currentDestination = ShippingDestination.CHILE
                currentWeightInput = "0.0"
                _uiState.value = buildSuccessState(currentDestination, currentWeightInput)
            }
            ShippingLabScenario.EXCEEDED_60KG -> {
                currentDestination = ShippingDestination.MEXICO
                currentWeightInput = "60.0"
                _uiState.value = buildSuccessState(currentDestination, currentWeightInput)
            }
            ShippingLabScenario.API_DELAY -> {
                viewModelScope.launch(exceptionHandler) {
                    _uiState.value = ShippingUiState.Loading(isDelayed = true)
                    delay(1400L)
                    _uiState.value = buildSuccessState(currentDestination, currentWeightInput)
                }
            }
            ShippingLabScenario.API_ERROR -> {
                _uiState.value = ShippingUiState.Error(
                    message = "El servicio remoto de cotización agotó el tiempo de espera (Timeout). Puedes reintentar o usar las tarifas locales en caché.",
                )
            }
        }
    }

    fun retry() = applyScenario(ShippingLabScenario.API_DELAY)

    fun useCachedRates() {
        _uiState.value = buildSuccessState(currentDestination, currentWeightInput)
    }

    override fun handleErrorState(error: AppError) {
        _uiState.value = ShippingUiState.Error(error.userMessage)
    }

    companion object {
        fun buildSuccessState(
            destination: ShippingDestination,
            weightInput: String,
        ): ShippingUiState.Success {
            val weightKg = weightInput.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            val isVirtualOnly = weightKg == 0.0
            val quotes = ShippingCalculatorService.calculateQuotes(destination, weightKg)
            val firstAvailableId = quotes.firstOrNull { it.isAvailable }?.id
            val allRestricted = !isVirtualOnly && firstAvailableId == null
            return ShippingUiState.Success(
                destination = destination,
                weightInput = weightInput,
                weightKg = weightKg,
                isVirtualOnly = isVirtualOnly,
                quotes = quotes,
                selectedCourierId = firstAvailableId,
                allRestricted = allRestricted,
            )
        }
    }
}
