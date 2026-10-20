// @pca:start
// @id(feature.shipping.state)
// @kind(model)
// @limit(lines: 70)
// @contract(states: Loading(isDelayed)
// @relates(feature.shipping.model)
// @desc(Estados explícitos de UI del Cotizador de Envíos y presets de escenarios de laboratorio)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.ui

import cl.duoc.iberomuseos.features.shipping.model.CourierQuote
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination

/**
 * Estados de UI del Cotizador de Envíos (`T13-01` / `CONV-UI-02`).
 */
sealed interface ShippingUiState {
    data class Loading(val isDelayed: Boolean = false) : ShippingUiState

    data class Success(
        val destination: ShippingDestination,
        val weightInput: String,
        val weightKg: Double,
        val isVirtualOnly: Boolean,
        val quotes: List<CourierQuote>,
        val selectedCourierId: String?,
        val allRestricted: Boolean,
    ) : ShippingUiState {
        val selectedQuote: CourierQuote?
            get() = quotes.firstOrNull { it.id == selectedCourierId && it.isAvailable }

        val selectedShippingClp: Int
            get() = if (isVirtualOnly) {
                0
            } else {
                (selectedQuote?.status as? CourierQuoteStatus.Available)?.totalClp ?: 0
            }
    }

    data object Empty : ShippingUiState

    data class Error(val message: String) : ShippingUiState
}

/** Escenarios rápidos de laboratorio para verificar todos los casos límite del cotizador en vivo. */
enum class ShippingLabScenario(val label: String) {
    MIXED_2KG("Caso Mixto 2 kg"),
    HEAVY_18KG("18 kg (Restringe Chilexpress)"),
    VIRTUAL_0KG("Solo Cursos 0 kg (EC-SHIP-01)"),
    EXCEEDED_60KG("60 kg Inviable (EC-SHIP-05)"),
    API_DELAY("Demora API"),
    API_ERROR("Error API"),
}
