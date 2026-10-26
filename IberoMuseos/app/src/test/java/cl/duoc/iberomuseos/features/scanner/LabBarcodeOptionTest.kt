package cl.duoc.iberomuseos.features.scanner

import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.scanner.ui.LabBarcodeOption
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LabBarcodeOptionTest {

    @Test
    fun testAllEan13CodesMatchCatalogExpectations() {
        val options = LabBarcodeOption.entries

        // Verify total options
        assertEquals(5, options.size)

        // 1. Japanese Paper -> material-001
        val paper = options.first { it.ean13 == "7800000002012" }
        assertEquals("material-001", paper.catalogItemId)
        val productPaper = CatalogSampleData.findProductById(paper.catalogItemId)
        assertEquals("material-001", productPaper.id)

        // 2. Museography Course -> course-001
        val course = options.first { it.ean13 == "7800000001015" }
        assertEquals("course-001", course.catalogItemId)
        val productCourse = CatalogSampleData.findProductById(course.catalogItemId)
        assertEquals("course-001", productCourse.id)

        // 3. Conservation Book -> publication-002
        val book = options.first { it.ean13 == "9789561234567" }
        assertEquals("publication-002", book.catalogItemId)
        val productBook = CatalogSampleData.findProductById(book.catalogItemId)
        assertEquals("publication-002", productBook.id)

        // 4. Restoration Kit -> material-002
        val kit = options.first { it.ean13 == "7804567890123" }
        assertEquals("material-002", kit.catalogItemId)
        val productKit = CatalogSampleData.findProductById(kit.catalogItemId)
        assertEquals("material-002", productKit.id)

        // 5. Invalid barcode -> null
        val invalid = options.first { it.ean13 == "0009998887776" }
        assertNull(invalid.catalogItemId)
    }
}
