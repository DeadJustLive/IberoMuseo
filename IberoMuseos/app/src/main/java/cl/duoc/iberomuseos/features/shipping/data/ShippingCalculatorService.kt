// @pca:start
// @id(feature.shipping.calculator)
// @kind(service)
// @limit(lines: 100)
// @contract(service: calculateQuotes(destination, weightKg)
// @relates(feature.shipping.model)
// @desc(Motor determinista puro de cálculo de tarifas y restricciones para Starken, Chilexpress y DHL Express)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.data

import cl.duoc.iberomuseos.features.shipping.model.CourierQuote
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import kotlin.math.roundToInt

/**
 * Servicio puro de cálculo de envíos (`T13-01` / `US-11..13`).
 *
 * Reglas oficiales del proyecto:
 * 1. **Starken**: Solo Chile (`isNational`), máx 30.0 kg, Base `$3.500 + $200/kg`, 3–5 días hábiles.
 * 2. **Chilexpress**: Solo Chile (`isNational`), máx 15.0 kg, Base `$4.200 + $350/kg`, 1–2 días hábiles.
 * 3. **DHL Express**: Nacional e Internacional (Iberoamérica), máx 50.0 kg, Base `$12.000 + $800/kg`, 2–4 días hábiles.
 */
object ShippingCalculatorService {

    private data class CourierRule(
        val id: String,
        val name: String,
        val scopeLabel: String,
        val nationalOnly: Boolean,
        val maxWeightKg: Double,
        val baseClp: Int,
        val perKgClp: Int,
        val etaLabel: String,
    )

    private val rules = listOf(
        CourierRule(
            id = "starken",
            name = "Starken Nacional",
            scopeLabel = "Cobertura Nacional · Chile",
            nationalOnly = true,
            maxWeightKg = 30.0,
            baseClp = 3500,
            perKgClp = 200,
            etaLabel = "3–5 días hábiles",
        ),
        CourierRule(
            id = "chilexpress",
            name = "Chilexpress",
            scopeLabel = "Express Nacional · Chile",
            nationalOnly = true,
            maxWeightKg = 15.0,
            baseClp = 4200,
            perKgClp = 350,
            etaLabel = "1–2 días hábiles (Express)",
        ),
        CourierRule(
            id = "dhl",
            name = "DHL Express",
            scopeLabel = "Cobertura Iberoamérica",
            nationalOnly = false,
            maxWeightKg = 50.0,
            baseClp = 12000,
            perKgClp = 800,
            etaLabel = "2–4 días hábiles (Internacional)",
        ),
    )

    /** Calcula las 3 cotizaciones para [destination] y [weightKg] físico. */
    fun calculateQuotes(destination: ShippingDestination, weightKg: Double): List<CourierQuote> {
        val safeWeight = weightKg.coerceAtLeast(0.0)
        if (safeWeight == 0.0) {
            return emptyList()
        }
        return rules.map { rule ->
            val status = when {
                rule.nationalOnly && !destination.isNational -> CourierQuoteStatus.NoCoverage(
                    reason = "Sin cobertura internacional (Solo Chile)",
                )
                safeWeight > rule.maxWeightKg -> CourierQuoteStatus.WeightExceeded(
                    maxWeightKg = rule.maxWeightKg,
                    currentWeightKg = safeWeight,
                )
                else -> {
                    val variableCost = (safeWeight * rule.perKgClp).roundToInt()
                    val total = rule.baseClp + variableCost
                    CourierQuoteStatus.Available(
                        totalClp = total,
                        breakdown = "Desglose: Base $${formatNum(rule.baseClp)} + $safeWeight kg × $${formatNum(rule.perKgClp)}",
                        etaLabel = rule.etaLabel,
                    )
                }
            }
            CourierQuote(
                id = rule.id,
                name = rule.name,
                scopeLabel = rule.scopeLabel,
                status = status,
            )
        }
    }

    private fun formatNum(value: Int): String =
        value.toString().reversed().chunked(3).joinToString(".").reversed()
}
