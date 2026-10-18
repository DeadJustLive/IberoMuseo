// @pca:start
// @id(test.data.synthetic)
// @kind(test)
// @limit(lines: 236)
// @contract(tests: coherencia de catálogo, museos, couriers y regla de cobertura)
// @relates(data.catalog.source)
// @desc(Auditoría sintáctica y de coherencia de los tres assets JSON sintéticos leídos del disco)
// @pca:end
package cl.duoc.iberomuseos.data.synthetic

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private data class GeoBounds(
    val minLatitude: Double,
    val maxLatitude: Double,
    val minLongitude: Double,
    val maxLongitude: Double,
)

private val COUNTRY_BOUNDS: Map<String, GeoBounds> = mapOf(
    "CL" to GeoBounds(-56.0, -17.0, -76.0, -66.0),
    "AR" to GeoBounds(-55.0, -21.0, -74.0, -53.0),
    "MX" to GeoBounds(14.0, 33.0, -118.0, -86.0),
    "ES" to GeoBounds(36.0, 44.0, -10.0, 5.0),
    "PE" to GeoBounds(-19.0, 0.0, -82.0, -68.0),
    "CO" to GeoBounds(-5.0, 13.0, -80.0, -66.0),
)

private val CATALOG_CATEGORIES = setOf("CURSOS", "PUBLICACIONES", "MERCHANDISING", "CONSERVACION")

/**
 * Auditoría sintáctica y de coherencia de los tres assets JSON sintéticos leídos del disco
 * para funcionar tanto en Gradle como en el IDE. Los mensajes de aserción indican el asset y el
 * campo que falló.
 */
class SyntheticDataFormatTest {

    @Test
    fun `el catalogo sintetico cumple las reglas de coherencia`() {
        val root = readAsset("catalog_data.json")
        assertComplianceMetadata(root, "catalog_data.json")

        val items = root.getAsJsonArray("items")
        assertEquals("catalog_data.json debe tener 18 ítems", 18, items.size())

        val categoryCount = mutableMapOf<String, Int>()
        var featuredCount = 0
        var featuredModality: String? = null

        items.forEach { element ->
            val item = element.asJsonObject
            val id = item.get("id").asString
            val category = item.get("category").asString
            val modality = item.get("modality").asString
            val price = item.get("price").asInt
            val weight = item.get("weightKg").asDouble
            val barcode = item.get("barcode").asString

            assertTrue(category in CATALOG_CATEGORIES)
            assertTrue(modality == "VIRTUAL" || modality == "FISICO")
            assertTrue(price > 0)

            if (modality == "VIRTUAL") {
                assertEquals(0.0, weight, 0.0001)
            } else {
                assertTrue(weight > 0.0)
            }

            assertTrue(isValidEan13(barcode))

            categoryCount[category] = (categoryCount[category] ?: 0) + 1

            if (item.get("isFeatured").asBoolean) {
                featuredCount++
                featuredModality = modality
            }
        }

        assertEquals(1, featuredCount)
        assertEquals("VIRTUAL", featuredModality)
        assertEquals(
            mapOf("CURSOS" to 6, "PUBLICACIONES" to 4, "MERCHANDISING" to 4, "CONSERVACION" to 4),
            categoryCount,
        )
    }

    @Test
    fun `los museos virtuales cubren los seis paises con coordenadas plausibles`() {
        val root = readAsset("virtual_museums.json")
        assertComplianceMetadata(root, "virtual_museums.json")

        val museums = root.getAsJsonArray("museums")
        assertEquals(6, museums.size())

        val countryCodes = mutableSetOf<String>()
        museums.forEach { element ->
            val museum = element.asJsonObject
            val countryCode = museum.get("countryCode").asString
            val bounds = COUNTRY_BOUNDS[countryCode]
            assertTrue(bounds != null)
            val expected = requireNotNull(bounds)
            val latitude = museum.get("latitude").asDouble
            val longitude = museum.get("longitude").asDouble
            assertTrue(latitude in expected.minLatitude..expected.maxLatitude)
            assertTrue(longitude in expected.minLongitude..expected.maxLongitude)
            countryCodes.add(countryCode)
        }

        assertEquals(COUNTRY_BOUNDS.keys, countryCodes)
    }

    @Test
    fun `los courier respetan las tarifas aprobadas y sus maximos de peso`() {
        val root = readAsset("courier_rules.json")
        assertComplianceMetadata(root, "courier_rules.json")

        val couriers = root.getAsJsonArray("couriers").map { it.asJsonObject }
        assertEquals(3, couriers.size)

        val expected = mapOf(
            "STARKEN" to Triple(3500, 200, 30),
            "CHILEXPRESS" to Triple(4200, 350, 15),
            "DHL" to Triple(12000, 800, 50),
        )

        val foundIds = couriers.map { it.get("id").asString }.toSet()
        assertEquals(expected.keys, foundIds)

        couriers.forEach { courier ->
            val id = courier.get("id").asString
            val rate = requireNotNull(expected[id])
            assertEquals(rate.first, courier.get("basePrice").asInt)
            assertEquals(rate.second, courier.get("pricePerKg").asInt)
            assertEquals(rate.third, courier.get("maxWeightKg").asInt)
        }
    }

    @Test
    fun `los destinos cubren las zonas CHILE e IBEROAMERICA y documentan la regla`() {
        val root = readAsset("courier_rules.json")
        val destinations = root.getAsJsonArray("destinations").map { it.asJsonObject }
        val zones = destinations.map { it.get("zone").asString }.toSet()
        assertTrue("CHILE" in zones)
        assertTrue("IBEROAMERICA" in zones)
        val coverageRule = root.getAsJsonObject("metadata").get("coverageRule").asString
        assertTrue(coverageRule.isNotBlank())
    }

    private fun assertComplianceMetadata(root: JsonObject, asset: String) {
        val metadata = root.getAsJsonObject("metadata")
        assertTrue(metadata.get("synthetic").asBoolean)
        val compliance = metadata.getAsJsonArray("compliance").joinToString(" ") { it.asString }
        assertTrue(compliance.contains("21.719"))
        assertTrue(compliance.contains("19.628"))
    }

    private fun readAsset(fileName: String): JsonObject {
        val candidates = listOf(
            File("src/main/assets/data/$fileName"),
            File("app/src/main/assets/data/$fileName"),
        )
        val file = candidates.firstOrNull { it.isFile }
            ?: error("No se encontró el asset sintético '$fileName'.")
        return JsonParser.parseString(file.readText()).asJsonObject
    }

    private fun isValidEan13(code: String): Boolean {
        if (code.length != 13 || code.any { !it.isDigit() }) return false
        val digits = code.map { it - '0' }
        val sum = digits.take(12)
            .mapIndexed { index, digit -> if (index % 2 == 0) digit else digit * 3 }
            .sum()
        val checkDigit = (10 - (sum % 10)) % 10
        return checkDigit == digits[12]
    }
}
