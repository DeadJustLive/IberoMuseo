// @pca:start
// @id(feature.shipping.model)
// @kind(model)
// @limit(lines: 90)
// @contract(models: ShippingDestination, CourierQuoteStatus, CourierQuote)
// @desc(Modelos de dominio del Cotizador de Envíos: destinos de Iberoamérica, estados de cotización y tarjeta de courier)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.model

/**
 * Destinos habilitados para cotización de despacho nacional e internacional en Iberoamérica (`US-11`).
 */
enum class ShippingDestination(val label: String, val isNational: Boolean) {
    CHILE(label = "🇨🇱 Chile (Nacional)", isNational = true),
    ARGENTINA(label = "🇦🇷 Argentina", isNational = false),
    MEXICO(label = "🇲🇽 México", isNational = false),
    ESPANA(label = "🇪🇸 España", isNational = false),
    PERU(label = "🇵🇪 Perú", isNational = false),
    COLOMBIA(label = "🇨🇴 Colombia", isNational = false),
}

/**
 * Resultado determinista de evaluar un courier para un destino y peso físico (`US-12` / `US-13`).
 */
sealed interface CourierQuoteStatus {
    data class Available(
        val totalClp: Int,
        val breakdown: String,
        val etaLabel: String,
    ) : CourierQuoteStatus

    data class NoCoverage(val reason: String) : CourierQuoteStatus

    data class WeightExceeded(
        val maxWeightKg: Double,
        val currentWeightKg: Double,
    ) : CourierQuoteStatus
}

/**
 * Cotización individual de un courier (Starken, Chilexpress o DHL Express).
 */
data class CourierQuote(
    val id: String,
    val name: String,
    val scopeLabel: String,
    val status: CourierQuoteStatus,
) {
    val isAvailable: Boolean get() = status is CourierQuoteStatus.Available
}
