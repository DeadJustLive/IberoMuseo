// ================================================================================================
// Prueba Unitaria: Simulación de API REST y Gestión de Estado de Catálogo Admin con MockK y Kotest
// Archivo   : AdminCatalogViewModelTest.kt (src/test: prueba unitaria, se ejecuta en el PC sin emulador)
// Propósito : Verifica que AdminCatalogViewModel valide la sesión, cargue el catálogo desde una
//             IberoMuseosApiService simulada con MockK, bloquee acceso offline y elimine ítems.
// ================================================================================================
package cl.duoc.iberomuseos.features.admin.viewmodel

import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.RemoteCatalogItemDto
import cl.duoc.iberomuseos.core.network.api.TokenVerifyResponseDto
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.admin.ui.AdminCatalogUiState
import cl.duoc.iberomuseos.features.auth.model.UserRole
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

// ================================================================================================
// Clase     : AdminCatalogViewModelTest
// Propósito : Agrupa las pruebas unitarias de AdminCatalogViewModel.
// ================================================================================================
@OptIn(ExperimentalCoroutinesApi::class)
class AdminCatalogViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val backendApi: IberoMuseosApiService = mockk() // API falsa: no hace peticiones HTTP

    private val catalogoDePrueba = listOf(
        RemoteCatalogItemDto(
            id = 10L,
            code = "CUR-010",
            name = "Conservación Preventiva",
            category = "CURSOS",
            priceClp = 45000,
            isVirtual = true,
        ),
        RemoteCatalogItemDto(
            id = 11L,
            code = "MAT-011",
            name = "Guantes de Nitrilo",
            category = "MATERIALES",
            priceClp = 12990,
            weightKg = 0.4,
            isVirtual = false,
        ),
    )

    // --------------------------------------------------------------------------------------------
    // Función   : prepararCorrutinas
    // Propósito : Reemplaza Dispatchers.Main por StandardTestDispatcher y deja una sesión ADMIN
    //             válida en UserSessionStore antes de cada prueba.
    // --------------------------------------------------------------------------------------------
    @Before
    fun prepararCorrutinas() {
        Dispatchers.setMain(testDispatcher)
        UserSessionStore.resetAllToDefaults()
        UserSessionStore.updateSession(
            name = "Supervisor",
            email = "admin@iberomuseos.cl",
            role = UserRole.ADMIN,
            authToken = "token-admin-valido",
            refreshToken = "refresh-admin-valido",
        )
    }

    // --------------------------------------------------------------------------------------------
    // Función   : restaurarCorrutinas
    // Propósito : Restaura Dispatchers.Main para no afectar otras pruebas.
    // --------------------------------------------------------------------------------------------
    @After
    fun restaurarCorrutinas() {
        Dispatchers.resetMain()
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : verifyAndLoad bloquea el módulo cuando no hay conexión
    // Verifica  : que el estado pase a OfflineLocked sin invocar a backendApi.
    // --------------------------------------------------------------------------------------------
    @Test
    fun verifyAndLoad_cuandoEstaOffline_bloqueaElModulo() = runTest(testDispatcher) {
        // Preparar: dispositivo sin conexión
        val viewModel = AdminCatalogViewModel(
            backendApi = backendApi,
            sessionStore = UserSessionStore,
            isOfflineProvider = { true },
            ioDispatcher = testDispatcher,
        )

        // Actuar: intentar verificar sesión y cargar catálogo
        viewModel.verifyAndLoad()
        advanceUntilIdle()

        // Verificar: estado bloqueado por modo offline
        val estado = viewModel.uiState.value.shouldBeInstanceOf<AdminCatalogUiState.OfflineLocked>()
        estado.security.isOnline shouldBe false
        coVerify(exactly = 0) { backendApi.verifyToken(any()) }
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : verifyAndLoad muestra VerifyingSession mientras valida y luego carga el catálogo
    // Verifica  : que mientras responde la API se mantenga VerifyingSession y al finalizar pase a Ready.
    // --------------------------------------------------------------------------------------------
    @Test
    fun verifyAndLoad_conSesionValida_cargaCatalogoRemoto() = runTest(testDispatcher) {
        // Preparar: respuestas simuladas con retardo virtual en verificación de token
        coEvery { backendApi.verifyToken(any()) } coAnswers {
            delay(1_000)
            TokenVerifyResponseDto(valid = true, email = "admin@iberomuseos.cl", rol = "ADMIN", remainingSeconds = 600)
        }
        coEvery { backendApi.getCatalogProducts() } returns catalogoDePrueba

        val viewModel = AdminCatalogViewModel(
            backendApi = backendApi,
            sessionStore = UserSessionStore,
            isOfflineProvider = { false },
            ioDispatcher = testDispatcher,
        )

        // Actuar: iniciar verificación y avanzar hasta el delay
        viewModel.verifyAndLoad()
        runCurrent()

        // Verificar estado intermedio: verificando sesión
        viewModel.uiState.value.shouldBeInstanceOf<AdminCatalogUiState.VerifyingSession>()

        // Avanzar hasta completar todas las corrutinas
        advanceUntilIdle()

        // Verificar estado final: catálogo cargado
        val estado = viewModel.uiState.value.shouldBeInstanceOf<AdminCatalogUiState.Ready>()
        estado.items shouldHaveSize 2
        estado.items.first().name shouldBe "Conservación Preventiva"
        estado.security.isTokenValid shouldBe true
        coVerify(exactly = 1) { backendApi.verifyToken("Bearer token-admin-valido") }
        coVerify(exactly = 1) { backendApi.getCatalogProducts() }
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : verifyAndLoad expira sesión cuando el token es inválido
    // Verifica  : que si verifyToken devuelve valid = false, el estado sea SessionExpired.
    // --------------------------------------------------------------------------------------------
    @Test
    fun verifyAndLoad_cuandoTokenEsInvalido_transicionaASessionExpired() = runTest(testDispatcher) {
        // Preparar: token rechazado por backend
        coEvery { backendApi.verifyToken(any()) } returns TokenVerifyResponseDto(valid = false)

        val viewModel = AdminCatalogViewModel(
            backendApi = backendApi,
            sessionStore = UserSessionStore,
            isOfflineProvider = { false },
            ioDispatcher = testDispatcher,
        )

        // Actuar
        viewModel.verifyAndLoad()
        advanceUntilIdle()

        // Verificar
        viewModel.uiState.value.shouldBeInstanceOf<AdminCatalogUiState.SessionExpired>()
        coVerify(exactly = 0) { backendApi.getCatalogProducts() }
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : deleteProduct elimina el ítem del estado Ready tras respuesta exitosa
    // Verifica  : que se llame a deleteCatalogProduct y el ítem desaparezca de la lista.
    // --------------------------------------------------------------------------------------------
    @Test
    fun deleteProduct_eliminaElItemDelEstadoReady() = runTest(testDispatcher) {
        // Preparar: sesión verificada, catálogo cargado y DELETE exitoso
        coEvery { backendApi.verifyToken(any()) } returns TokenVerifyResponseDto(valid = true, rol = "ADMIN")
        coEvery { backendApi.getCatalogProducts() } returns catalogoDePrueba
        coEvery { backendApi.deleteCatalogProduct(any(), 10L) } returns mapOf("deleted" to true)

        val viewModel = AdminCatalogViewModel(
            backendApi = backendApi,
            sessionStore = UserSessionStore,
            isOfflineProvider = { false },
            ioDispatcher = testDispatcher,
        )
        viewModel.verifyAndLoad()
        advanceUntilIdle()

        // Actuar: eliminar el primer ítem
        viewModel.deleteProduct(id = 10L, name = "Conservación Preventiva")
        advanceUntilIdle()

        // Verificar: queda solo 1 ítem y feedback informativo
        val estado = viewModel.uiState.value.shouldBeInstanceOf<AdminCatalogUiState.Ready>()
        estado.items shouldHaveSize 1
        estado.items.none { it.id == 10L } shouldBe true
        estado.actionFeedback!! shouldContain "eliminado"
        coVerify(exactly = 1) { backendApi.deleteCatalogProduct("Bearer token-admin-valido", 10L) }
    }
}
