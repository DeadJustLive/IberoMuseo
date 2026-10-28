package cl.duoc.iberomuseos.features.catalog

import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import org.junit.Assert.*
import org.junit.Test

class FavoritesLogicTest {

    @Test
    fun `favoritos inicia vacio y permite alternar estado reactivo`() {
        val initial = CatalogSampleData.favoriteIds.value
        val testId = "test-item-999"

        assertFalse("El item no debe estar en favoritos inicialmente", testId in initial)

        CatalogSampleData.toggleFavorite(testId)
        assertTrue("El item debe haber ingresado a favoritos", testId in CatalogSampleData.favoriteIds.value)

        CatalogSampleData.toggleFavorite(testId)
        assertFalse("El segundo toggle debe removerlo de favoritos", testId in CatalogSampleData.favoriteIds.value)
    }

    @Test
    fun `removeFavorite es idempotente`() {
        val testId = "test-item-888"
        CatalogSampleData.toggleFavorite(testId)
        assertTrue(testId in CatalogSampleData.favoriteIds.value)

        CatalogSampleData.removeFavorite(testId)
        assertFalse(testId in CatalogSampleData.favoriteIds.value)

        // Removerlo de nuevo no lanza excepcion
        CatalogSampleData.removeFavorite(testId)
        assertFalse(testId in CatalogSampleData.favoriteIds.value)
    }
}
