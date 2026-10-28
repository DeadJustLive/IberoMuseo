// @pca:start
// @id(test.features.podcast)
// @kind(test)
// @limit(lines: lines: 80)
// @contract(test: PodcastLogicTest)
// @relates(feature.podcast.model)
// @relates(home.sampledata)
// @relates(feature.catalog.model)
// @relates(feature.shell.destination)
// @desc(Pruebas unitarias de episodios de podcast, metadatos y enrutamiento con categoría en paneles del Home)
// @pca:end
package cl.duoc.iberomuseos.features.podcast

import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.podcast.model.samplePodcastEpisodes
import cl.duoc.iberomuseos.features.shell.navigation.Destination
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PodcastLogicTest {

    @Test
    fun sampleEpisodes_containsAtLeastFourEpisodesWithExpectedGuests() {
        assertTrue("Debe contener al menos 4 episodios", samplePodcastEpisodes.size >= 4)

        val guests = samplePodcastEpisodes.map { it.guest }
        assertTrue(guests.any { it.contains("Dra. Carmen Morales") })
        assertTrue(guests.any { it.contains("Prof. Roberto Silva") })
        assertTrue(guests.any { it.contains("Lic. Sofía Huamán") })
        assertTrue(guests.any { it.contains("Dr. Marcos Valenzuela") })

        samplePodcastEpisodes.forEach { episode ->
            assertTrue("La duración debe ser positiva", episode.durationMin > 0)
            assertTrue("El título no debe estar vacío", episode.title.isNotBlank())
            assertTrue("El resumen no debe estar vacío", episode.summary.isNotBlank())
        }
    }

    @Test
    fun homePanels_haveExpectedDestinationsAndTargetCategories() {
        val panels = HomeSampleData.panels
        assertEquals("Debe haber exactamente 5 paneles en Home", 5, panels.size)

        // Panel 0: Mapa
        assertEquals(Destination.MAP, panels[0].destination)
        assertNull(panels[0].targetCategory)

        // Panel 1: Cursos
        assertEquals(Destination.CATALOG, panels[1].destination)
        assertEquals(CatalogCategory.COURSES, panels[1].targetCategory)

        // Panel 2: Materiales
        assertEquals(Destination.CATALOG, panels[2].destination)
        assertEquals(CatalogCategory.MATERIALS, panels[2].targetCategory)

        // Panel 3: Publicaciones
        assertEquals(Destination.CATALOG, panels[3].destination)
        assertEquals(CatalogCategory.PUBLICATIONS, panels[3].targetCategory)

        // Panel 4: Podcast Patrimonial
        assertEquals(Destination.PODCAST, panels[4].destination)
        assertNull(panels[4].targetCategory)
        assertEquals("Podcast Patrimonial", panels[4].title)
    }

    @Test
    fun destination_podcast_isConfiguredAsSecondary() {
        val podcastDest = Destination.fromRoute("podcast")
        assertNotNull(podcastDest)
        assertEquals(Destination.PODCAST, podcastDest)
        assertEquals(false, podcastDest?.isTopLevel)
    }
}
