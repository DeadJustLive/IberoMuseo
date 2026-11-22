package cl.duoc.iberomuseos.features.map

import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.RemoteMuseumDto
import cl.duoc.iberomuseos.data.assets.JsonAssetReader
import cl.duoc.iberomuseos.features.map.data.AssetVirtualMuseumSource
import cl.duoc.iberomuseos.features.map.ui.MapUiState
import cl.duoc.iberomuseos.features.map.ui.detail.MuseumDetailUiState
import cl.duoc.iberomuseos.features.map.viewmodel.MapViewModel
import cl.duoc.iberomuseos.features.map.viewmodel.MuseumDetailViewModel
import cl.duoc.iberomuseos.features.splash.ui.SplashUiState
import cl.duoc.iberomuseos.features.splash.viewmodel.SplashViewModel
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import com.google.gson.Gson
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MapAndSplashViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `MapViewModel carga museos desde AssetVirtualMuseumSource y filtra por pais`() = runTest {
        val fakeJson = """
            {
              "museums": [
                {
                  "id": "CL-MNBA",
                  "name": "Museo Nacional de Bellas Artes",
                  "city": "Santiago",
                  "country": "Chile",
                  "countryCode": "CL",
                  "typology": "Arte",
                  "latitude": -33.4357,
                  "longitude": -70.6432,
                  "description": "Pinacoteca",
                  "virtualVisitUrl": "https://www.mnba.gob.cl/",
                  "imageUrl": "https://img.test/mnba.jpg"
                },
                {
                  "id": "ES-PRADO",
                  "name": "Museo del Prado",
                  "city": "Madrid",
                  "country": "España",
                  "countryCode": "ES",
                  "typology": "Arte",
                  "latitude": 40.4138,
                  "longitude": -3.6921,
                  "description": "Pinacoteca",
                  "virtualVisitUrl": "https://www.museodelprado.es/",
                  "imageUrl": "https://img.test/prado.jpg"
                }
              ]
            }
        """.trimIndent()
        val reader = object : JsonAssetReader {
            override suspend fun readText(assetPath: String): String = fakeJson
        }
        val source = AssetVirtualMuseumSource(reader, Gson())
        val api = mockk<IberoMuseosApiService>()
        coEvery { api.getMuseums() } returns emptyList()
        val vm = MapViewModel(source, backendApi = api, ioDispatcher = Dispatchers.Unconfined)
        advanceUntilIdle()
        Thread.sleep(100L)
        advanceUntilIdle()

        val state = vm.uiState.value as MapUiState.Success
        assertEquals(2, state.museums.size)

        vm.setFilterCountry("Chile")
        val filtered = vm.uiState.value as MapUiState.Success
        assertEquals("Chile", filtered.filterCountry)
        assertEquals(1, filtered.filteredMuseums.size)

        vm.selectMuseum(filtered.filteredMuseums.first())
        assertEquals("CL-MNBA", (vm.uiState.value as MapUiState.Success).selectedMuseum?.id)

        vm.selectMuseum(null)
        assertEquals(null, (vm.uiState.value as MapUiState.Success).selectedMuseum)

        vm.setFilterCountry(null)
        vm.setSearchQuery("Prado")
        vm.toggleControlsExpanded()
        assertEquals(1, (vm.uiState.value as MapUiState.Success).filteredMuseums.size)
    }

    @Test
    fun `MapViewModel degrada a Error cuando falla la fuente`() = runTest {
        val brokenReader = object : JsonAssetReader {
            override suspend fun readText(assetPath: String): String {
                throw IllegalStateException("Error de lectura")
            }
        }
        val api = mockk<IberoMuseosApiService>()
        coEvery { api.getMuseums() } returns emptyList()
        val vm = MapViewModel(AssetVirtualMuseumSource(brokenReader, Gson()), backendApi = api, ioDispatcher = Dispatchers.Unconfined)
        advanceUntilIdle()
        Thread.sleep(100L)
        advanceUntilIdle()
        assertTrue(vm.uiState.value is MapUiState.Error)
    }

    @Test
    fun `MapViewModel crea y elimina museos en backendApi`() = runTest {
        val api = mockk<IberoMuseosApiService>()
        val dto = RemoteMuseumDto(id = "CL-NEW", name = "Museo Nuevo", city = "Valdivia", country = "Chile", countryCode = "CL", typology = "Historia", latitude = -39.8, longitude = -73.2)
        coEvery { api.getMuseums() } returns listOf(dto)
        coEvery { api.createMuseum(any()) } returns dto
        coEvery { api.deleteMuseum("CL-NEW") } returns mapOf("deleted" to true)

        val dummyReader = object : JsonAssetReader {
            override suspend fun readText(assetPath: String): String = """{"museums":[]}"""
        }
        val vm = MapViewModel(AssetVirtualMuseumSource(dummyReader, Gson()), backendApi = api, ioDispatcher = Dispatchers.Unconfined)
        advanceUntilIdle()
        vm.createRemoteMuseum("Museo Nuevo", "Valdivia", "Chile", "Historia", -39.8, -73.2, "Desc")
        vm.deleteRemoteMuseum("CL-NEW")
        advanceUntilIdle()

        coVerify(exactly = 1) { api.createMuseum(any()) }
        coVerify(exactly = 1) { api.deleteMuseum("CL-NEW") }
    }

    @Test
    fun `MuseumDetailViewModel carga museo por id o error si no existe`() = runTest {
        val vm = MuseumDetailViewModel("CL-MNBA")
        advanceUntilIdle()
        val success = vm.uiState.value as MuseumDetailUiState.Success
        assertEquals("CL-MNBA", success.id)

        vm.loadMuseum("NO-EXISTE")
        advanceUntilIdle()
        assertTrue(vm.uiState.value is MuseumDetailUiState.Error)
    }

    @Test
    fun `SplashViewModel avanza de Loading a Ready`() = runTest {
        val vm = SplashViewModel()
        assertTrue(vm.uiState.value is SplashUiState.Loading)
        advanceUntilIdle()
        assertTrue(vm.uiState.value is SplashUiState.Ready)
    }
}
