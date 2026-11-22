package cl.duoc.iberomuseos.features.home

import cl.duoc.iberomuseos.core.network.external.ArticArtworkDto
import cl.duoc.iberomuseos.core.network.external.ArticArtworksResponseDto
import cl.duoc.iberomuseos.core.network.external.ArticMuseumApiService
import cl.duoc.iberomuseos.data.assets.JsonAssetReader
import cl.duoc.iberomuseos.data.catalog.AssetCatalogSource
import cl.duoc.iberomuseos.features.home.ui.HomeUiState
import cl.duoc.iberomuseos.features.home.viewmodel.HomeViewModel
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import com.google.gson.Gson
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val articApi: ArticMuseumApiService = mockk()

    @Test
    fun `loadHome carga curso destacado y obras de API externa Artic`() {
        val fakeJson = """
            {
              "items": [
                {
                  "id": "CUR-001",
                  "name": "Curso Museografía",
                  "description": "Desc",
                  "category": "CURSOS",
                  "modality": "VIRTUAL",
                  "price": 45000,
                  "weightKg": 0.0,
                  "imageUrl": "https://img.test/1.jpg",
                  "meta": "40h",
                  "isFeatured": true
                }
              ]
            }
        """.trimIndent()
        val reader = object : JsonAssetReader {
            override suspend fun readText(assetPath: String): String = fakeJson
        }
        val source = AssetCatalogSource(reader, Gson())

        coEvery { articApi.getFeaturedArtworks() } returns ArticArtworksResponseDto(
            data = listOf(
                ArticArtworkDto(id = 101L, title = "Nighthawks", artistDisplay = "Edward Hopper", imageId = "abc123")
            )
        )

        val vm = HomeViewModel(source, articApi, Dispatchers.Unconfined)
        val state = vm.uiState.value
        assertTrue(state is HomeUiState.Success)
        val success = state as HomeUiState.Success
        assertEquals("Curso Museografía", success.featuredCourse?.title)
        assertEquals(1, success.externalArtworks.size)
        assertEquals("Nighthawks", success.externalArtworks.first().title)
    }

    @Test
    fun `loadHome degrada a Error cuando falla AssetCatalogSource`() {
        val brokenReader = object : JsonAssetReader {
            override suspend fun readText(assetPath: String): String {
                throw IllegalStateException("Asset corrupto")
            }
        }
        val source = AssetCatalogSource(brokenReader, Gson())
        coEvery { articApi.getFeaturedArtworks() } returns ArticArtworksResponseDto()

        val vm = HomeViewModel(source, articApi, Dispatchers.Unconfined)
        assertTrue(vm.uiState.value is HomeUiState.Error)
    }
}
