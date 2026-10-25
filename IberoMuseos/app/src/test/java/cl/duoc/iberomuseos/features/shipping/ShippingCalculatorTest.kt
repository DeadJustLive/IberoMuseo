// @pca:start
// @id(test.shipping.calculator)
// @kind(test)
// @limit(lines: 160)
// @contract(tests: EC-SHIP-01 a EC-SHIP-07, tarifas aprobadas y restricciones de peso/destino)
// @relates(feature.shipping.calculator)
// @relates(feature.shipping.model)
// @desc(Pruebas unitarias JUnit rigurosas de ShippingCalculator y edge cases EC-SHIP)
// @pca:end
package cl.duoc.iberomuseos.features.shipping

import cl.duoc.iberomuseos.features.shipping.data.ShippingCalculatorService
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus
import cl.duoc.iberomuseos.features.shipping.model.ShippingDestination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShippingCalculatorTest {

    @Test
    fun ecShip01_pesoCeroRetornaListaVaciaExentaDeFlete() {
        val quotesChile = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 0.0)
        assertTrue("Con peso 0.0 kg (cursos virtuales) la cotización debe ser vacía/exenta", quotesChile.isEmpty())

        val quotesIntl = ShippingCalculatorService.calculateQuotes(ShippingDestination.ARGENTINA, 0.0)
        assertTrue("Con peso 0.0 kg internacional también debe ser exenta", quotesIntl.isEmpty())
    }

    @Test
    fun ecShip02_limiteSuperiorInclusivoDePeso() {
        // Starken: límite exacto 30.0 kg
        val quotes30kg = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 30.0)
        val starken30 = quotes30kg.first { it.id == "starken" }
        assertTrue("Starken a 30.0 kg exactos debe estar disponible", starken30.isAvailable)
        val starkenCost = (starken30.status as CourierQuoteStatus.Available).totalClp
        // Base 3500 + (30.0 * 200) = 3500 + 6000 = 9500
        assertEquals(9500, starkenCost)

        // Chilexpress: límite exacto 15.0 kg
        val quotes15kg = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 15.0)
        val chilexpress15 = quotes15kg.first { it.id == "chilexpress" }
        assertTrue("Chilexpress a 15.0 kg exactos debe estar disponible", chilexpress15.isAvailable)
        val chilexpressCost = (chilexpress15.status as CourierQuoteStatus.Available).totalClp
        // Base 4200 + (15.0 * 350) = 4200 + 5250 = 9450
        assertEquals(9450, chilexpressCost)

        // DHL: límite exacto 50.0 kg
        val quotes50kg = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 50.0)
        val dhl50 = quotes50kg.first { it.id == "dhl" }
        assertTrue("DHL a 50.0 kg exactos debe estar disponible", dhl50.isAvailable)
        val dhlCost = (dhl50.status as CourierQuoteStatus.Available).totalClp
        // Base 12000 + (50.0 * 800) = 12000 + 40000 = 52000
        assertEquals(52000, dhlCost)
    }

    @Test
    fun ecShip03_pesoExcedidoPorEncimaDelLimiteSuperior() {
        // Starken con 30.1 kg
        val quotes301 = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 30.1)
        val starkenExceeded = quotes301.first { it.id == "starken" }
        assertFalse(starkenExceeded.isAvailable)
        val starkenStatus = starkenExceeded.status as CourierQuoteStatus.WeightExceeded
        assertEquals(30.0, starkenStatus.maxWeightKg, 0.001)
        assertEquals(30.1, starkenStatus.currentWeightKg, 0.001)

        // Chilexpress con 15.05 kg
        val quotes1505 = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 15.05)
        val chxExceeded = quotes1505.first { it.id == "chilexpress" }
        assertFalse(chxExceeded.isAvailable)
        val chxStatus = chxExceeded.status as CourierQuoteStatus.WeightExceeded
        assertEquals(15.0, chxStatus.maxWeightKg, 0.001)
        assertEquals(15.05, chxStatus.currentWeightKg, 0.001)

        // DHL con 50.1 kg
        val quotes501 = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 50.1)
        val dhlExceeded = quotes501.first { it.id == "dhl" }
        assertFalse(dhlExceeded.isAvailable)
        val dhlStatus = dhlExceeded.status as CourierQuoteStatus.WeightExceeded
        assertEquals(50.0, dhlStatus.maxWeightKg, 0.001)
    }

    @Test
    fun ecShip04_destinoInternacionalRechazaCouriersSoloNacionales() {
        val destinations = listOf(
            ShippingDestination.ARGENTINA,
            ShippingDestination.MEXICO,
            ShippingDestination.ESPANA,
            ShippingDestination.PERU,
            ShippingDestination.COLOMBIA,
        )

        for (dest in destinations) {
            val quotes = ShippingCalculatorService.calculateQuotes(dest, 2.5)
            val starken = quotes.first { it.id == "starken" }
            val chilexpress = quotes.first { it.id == "chilexpress" }
            val dhl = quotes.first { it.id == "dhl" }

            assertTrue("Starken no debe tener cobertura en ${dest.name}", starken.status is CourierQuoteStatus.NoCoverage)
            assertTrue("Chilexpress no debe tener cobertura en ${dest.name}", chilexpress.status is CourierQuoteStatus.NoCoverage)
            assertTrue("DHL debe tener cobertura en ${dest.name}", dhl.status is CourierQuoteStatus.Available)

            // Tarifa DHL 2.5 kg: 12000 + (2.5 * 800) = 12000 + 2000 = 14000
            val dhlCost = (dhl.status as CourierQuoteStatus.Available).totalClp
            assertEquals(14000, dhlCost)
        }
    }

    @Test
    fun ecShip05_todosLosCouriersInviablesRetornaListaCompletaConMotivosIndividuales() {
        // En Chile con 55.0 kg todos superan su peso máximo
        val quotesChile55 = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 55.0)
        assertEquals(3, quotesChile55.size)
        assertTrue(quotesChile55.none { it.isAvailable })
        assertTrue(quotesChile55.all { it.status is CourierQuoteStatus.WeightExceeded })

        // En México con 55.0 kg Starken/Chilexpress NoCoverage y DHL WeightExceeded
        val quotesMex55 = ShippingCalculatorService.calculateQuotes(ShippingDestination.MEXICO, 55.0)
        assertEquals(3, quotesMex55.size)
        assertTrue(quotesMex55.none { it.isAvailable })
        assertTrue(quotesMex55.first { it.id == "starken" }.status is CourierQuoteStatus.NoCoverage)
        assertTrue(quotesMex55.first { it.id == "chilexpress" }.status is CourierQuoteStatus.NoCoverage)
        assertTrue(quotesMex55.first { it.id == "dhl" }.status is CourierQuoteStatus.WeightExceeded)
    }

    @Test
    fun ecShip06_calculoExactoConDecimalesYTiemposDeEntrega() {
        // 2.85 kg en Chile
        val quotes = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, 2.85)

        val starken = quotes.first { it.id == "starken" }
        val chx = quotes.first { it.id == "chilexpress" }
        val dhl = quotes.first { it.id == "dhl" }

        val starkenAvailable = starken.status as CourierQuoteStatus.Available
        val chxAvailable = chx.status as CourierQuoteStatus.Available
        val dhlAvailable = dhl.status as CourierQuoteStatus.Available

        // 3500 + round(2.85 * 200) = 3500 + 570 = 4070
        assertEquals(4070, starkenAvailable.totalClp)
        assertEquals("3–5 días hábiles", starkenAvailable.etaLabel)

        // 4200 + round(2.85 * 350) = 4200 + 998 = 5198
        assertEquals(5198, chxAvailable.totalClp)
        assertEquals("1–2 días hábiles (Express)", chxAvailable.etaLabel)

        // 12000 + round(2.85 * 800) = 12000 + 2280 = 14280
        assertEquals(14280, dhlAvailable.totalClp)
        assertEquals("2–4 días hábiles (Internacional)", dhlAvailable.etaLabel)
    }

    @Test
    fun ecShip07_valoresFronteraNegativosManejadosDefensivamente() {
        val quotesNeg = ShippingCalculatorService.calculateQuotes(ShippingDestination.CHILE, -4.5)
        assertTrue("Pesos negativos deben ser forzados defensivamente a 0.0 (lista vacía)", quotesNeg.isEmpty())
    }
}
