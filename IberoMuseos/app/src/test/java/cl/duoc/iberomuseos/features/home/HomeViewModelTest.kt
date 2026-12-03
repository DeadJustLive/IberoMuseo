// ================================================================================================
// Prueba Unitaria: Simulación de API Externa (Artic) y Catálogo Local en HomeViewModel
// Archivo   : HomeViewModelTest.kt (src/test: prueba unitaria, se ejecuta en el PC sin emulador)
// Propósito : Verifica que HomeViewModel cargue el curso destacado desde AssetCatalogSource y las
//             obras desde ArticMuseumApiService simulada con MockK, y maneje errores de lectura.
// ================================================================================================
package cl.duoc.iberomuseos.features.home

import cl.duoc.iberomuseos.core.network.external.ArticArtworkDto
import cl.duoc.iberomuseos.core.network.external.ArticArtworksResponseDto
import cl.duoc.iberomuseos.core.network.external.ArticMuseumApiService
import cl.duoc.iberomuseos.data.assets.JsonAssetReader
import cl.duoc.iberomuseos.data.catalog.AssetCatalogSource
import cl.duoc.iberomuseos.features.home.ui.HomeUiState
import cl.duoc.iberomuseos.features.home.viewmodel.HomeViewModel
import com.google.gson.Gson
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

// ================================================================================================
// Clase     : HomeViewModelTest
// Propósito : Agrupa las pruebas unitarias de HomeViewModel.
// ================================================================================================
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val articApi: ArticMuseumApiService = mockk() // API externa falsa (Art Institute of Chicago)

    // --------------------------------------------------------------------------------------------
    // Función   : prepararCorrutinas
    // Propósito : Reemplaza Dispatchers.Main por StandardTestDispatcher antes de cada prueba.
    // --------------------------------------------------------------------------------------------
    @Before
    fun prepararCorrutinas() {
        Dispatchers.setMain(testDispatcher)
    }

    // --------------------------------------------------------------------------------------------
    // Función   : restaurarCorrutinas
    // Propósito : Restaura Dispatchers.Main al finalizar cada prueba.
    // --------------------------------------------------------------------------------------------
    @After
    fun restaurarCorrutinas() {
        Dispatchers.resetMain()
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : loadHome carga curso destacado y obras de API externa Artic
    // Verifica  : que el estado final sea Success con el curso destacado y las obras simuladas.
    // --------------------------------------------------------------------------------------------
    @Test
    fun loadHome_cargaCursoDestacadoYObrasDeApiExternaArtic() = runTest(testDispatcher) {
        // Preparar: JSON local simulado y respuesta de API externa simulada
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

        // Actuar: inicializar ViewModel y completar corrutinas
        val viewModel = HomeViewModel(source, articApi, testDispatcher)
        advanceUntilIdle()

        // Verificar: curso y obras cargadas correctamente
        val success = viewModel.uiState.value.shouldBeInstanceOf<HomeUiState.Success>()
        success.featuredCourse?.title shouldBe "Curso Museografía"
        success.externalArtworks shouldHaveSize 1
        success.externalArtworks.first().title shouldBe "Nighthawks"
        coVerify(exactly = 1) { articApi.getFeaturedArtworks() }
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : loadHome degrada a Error cuando falla AssetCatalogSource
    // Verifica  : que ante un JSON corrupto el ViewModel emita HomeUiState.Error sin caerse.
    // --------------------------------------------------------------------------------------------
    @Test
    fun loadHome_degradaAErrorCuandoFallaAssetCatalogSource() = runTest(testDispatcher) {
        // Preparar: lector que lanza excepción
        val brokenReader = object : JsonAssetReader {
            override suspend fun readText(assetPath: String): String {
                throw IllegalStateException("Asset corrupto")
            }
        }
        val source = AssetCatalogSource(brokenReader, Gson())
        coEvery { articApi.getFeaturedArtworks() } returns ArticArtworksResponseDto()

        // Actuar
        val viewModel = HomeViewModel(source, articApi, testDispatcher)
        advanceUntilIdle()

        // Verificar
        viewModel.uiState.value.shouldBeInstanceOf<HomeUiState.Error>()
    }
}
