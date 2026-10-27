package cl.duoc.iberomuseos.features.scanner

import cl.duoc.iberomuseos.features.scanner.model.LabQrOption
import cl.duoc.iberomuseos.features.scanner.model.parseHeritageQr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HeritageQrParsingTest {

    @Test
    fun testParseValidPaintingRestoreQr() {
        val result = parseHeritageQr(LabQrOption.PAINTING_RESTORE.rawJson)
        assertTrue(result.isSuccess)
        val payload = result.getOrNull()
        assertNotNull(payload)
        assertEquals("CL-MNBA-2026-089", payload!!.inventoryId)
        assertEquals("Retrato de la Marquesa de Montepío", payload.title)
        assertEquals("Museo Nacional de Bellas Artes", payload.institution)
        assertEquals("material-001", payload.catalogItemId)
    }

    @Test
    fun testParseValidManuscriptQr() {
        val result = parseHeritageQr(LabQrOption.HISTORIC_MANUSCRIPT.rawJson)
        assertTrue(result.isSuccess)
        val payload = result.getOrNull()
        assertNotNull(payload)
        assertEquals("PE-MNAAHP-DOC-12", payload!!.inventoryId)
        assertEquals("publication-002", payload.catalogItemId)
    }

    @Test
    fun testParseCorruptQrFailsGracefully() {
        val result = parseHeritageQr(LabQrOption.INVALID_CORRUPT.rawJson)
        assertTrue(result.isFailure)
    }

    @Test
    fun testParseArbitraryStringFailsGracefully() {
        val result = parseHeritageQr("PLAIN_NON_JSON_STRING_12345")
        assertTrue(result.isFailure)
    }
}
