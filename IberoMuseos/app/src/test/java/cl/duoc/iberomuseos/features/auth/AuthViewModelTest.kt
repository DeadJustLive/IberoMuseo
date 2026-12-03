// ================================================================================================
// Prueba Unitaria: Simulación de Autenticación contra API REST con MockK y Kotest
// Archivo   : AuthViewModelTest.kt (src/test: prueba unitaria, se ejecuta en el PC sin emulador)
// Propósito : Verifica que AuthViewModel autentique y registre usuarios usando una API simulada
//             con MockK, valide campos obligatorios y maneje estados de carga y error.
// ================================================================================================
package cl.duoc.iberomuseos.features.auth

import cl.duoc.iberomuseos.core.network.api.AuthResponseDto
import cl.duoc.iberomuseos.core.network.api.AuthUserDto
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.features.auth.model.AuthMode
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.auth.ui.AuthUiState
import cl.duoc.iberomuseos.features.auth.viewmodel.AuthViewModel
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
// Clase     : AuthViewModelTest
// Propósito : Agrupa las pruebas unitarias de AuthViewModel.
// ================================================================================================
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val backendApi: IberoMuseosApiService = mockk() // API falsa: no hace peticiones HTTP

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
    // Prueba    : login exitoso consulta backendApi y autentica con rol remoto
    // Verifica  : que el estado final sea Authenticated con el nombre y rol devueltos por la API.
    // --------------------------------------------------------------------------------------------
    @Test
    fun loginExitoso_consultaBackendApiYAutenticaConRolRemoto() = runTest(testDispatcher) {
        // Preparar: respuesta simulada de login
        coEvery { backendApi.login(any()) } returns AuthResponseDto(
            token = "jwt-test",
            usuario = AuthUserDto(
                id = 1L,
                nombre = "Fernanda Campos",
                email = "f.campos@museos.cl",
                rol = "RESEARCHER",
                institutionOrUniversity = "CNCR",
                careerOrId = "ORCID-123",
                discountPercentage = 15,
            ),
        )

        val viewModel = AuthViewModel(backendApi, testDispatcher)
        viewModel.onEmailChange("f.campos@museos.cl")
        viewModel.onPasswordChange("Ibero2026!")

        // Actuar: enviar formulario de login
        viewModel.onSubmit()
        advanceUntilIdle()

        // Verificar: usuario autenticado y llamada única a login
        val auth = viewModel.uiState.value.shouldBeInstanceOf<AuthUiState.Authenticated>()
        auth.userName shouldBe "Fernanda Campos"
        auth.role shouldBe UserRole.RESEARCHER
        coVerify(exactly = 1) { backendApi.login(any()) }
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : registro valida campos obligatorios de STUDENT y muestra Error
    // Verifica  : que al omitir institución y matrícula se emita AuthUiState.Error(VALIDATION_ERROR).
    // --------------------------------------------------------------------------------------------
    @Test
    fun registro_validaCamposObligatoriosDeStudentYMuestraError() = runTest(testDispatcher) {
        // Preparar: formulario incompleto en modo registro
        val viewModel = AuthViewModel(backendApi, testDispatcher)
        viewModel.onSwitchMode(AuthMode.REGISTER)
        viewModel.onRoleSelect(UserRole.STUDENT)
        viewModel.onNameChange("Ana")
        viewModel.onEmailChange("ana@duocuc.cl")
        viewModel.onPasswordChange("123456")
        viewModel.onConfirmPasswordChange("123456")

        // Actuar: enviar sin institución ni matrícula
        viewModel.onSubmit()
        advanceUntilIdle()

        // Verificar: error de validación local
        val error = viewModel.uiState.value.shouldBeInstanceOf<AuthUiState.Error>()
        error.errorCode shouldBe "VALIDATION_ERROR"
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : registro exitoso de INSTITUTION llama a backendApi.register
    // Verifica  : que el registro válido autentique con rol INSTITUTION e invoque la API.
    // --------------------------------------------------------------------------------------------
    @Test
    fun registroExitosoDeInstitution_llamaABackendApiRegister() = runTest(testDispatcher) {
        // Preparar: respuesta simulada de registro
        coEvery { backendApi.register(any()) } returns AuthResponseDto(
            token = "jwt-inst",
            usuario = AuthUserDto(
                id = 2L,
                nombre = "Museo Nacional",
                email = "contacto@museo.cl",
                rol = "INSTITUTION",
                discountPercentage = 25,
            ),
        )

        val viewModel = AuthViewModel(backendApi, testDispatcher)
        viewModel.onSwitchMode(AuthMode.REGISTER)
        viewModel.onRoleSelect(UserRole.INSTITUTION)
        viewModel.onNameChange("Museo Nacional")
        viewModel.onEmailChange("contacto@museo.cl")
        viewModel.onPasswordChange("Ibero2026!")
        viewModel.onConfirmPasswordChange("Ibero2026!")
        viewModel.onInstitutionOrUniversityChange("Museo Nacional de Historia")
        viewModel.onCareerOrIdChange("60.901.000-K")

        // Actuar
        viewModel.onSubmit()
        advanceUntilIdle()

        // Verificar
        val auth = viewModel.uiState.value.shouldBeInstanceOf<AuthUiState.Authenticated>()
        auth.role shouldBe UserRole.INSTITUTION
        coVerify(exactly = 1) { backendApi.register(any()) }
    }

    // --------------------------------------------------------------------------------------------
    // Prueba    : simulateApiError y simulatedDelay transicionan correctamente
    // Verifica  : transiciones Loading -> Error (HTTP 504) -> Idle.
    // --------------------------------------------------------------------------------------------
    @Test
    fun simulateApiErrorYSimulatedDelay_transicionanCorrectamente() = runTest(testDispatcher) {
        // Preparar
        val viewModel = AuthViewModel(backendApi, testDispatcher)

        // Actuar & Verificar: Loading
        viewModel.onSimulatedDelay()
        viewModel.uiState.value.shouldBeInstanceOf<AuthUiState.Loading>()

        // Actuar & Verificar: Error simulado
        viewModel.onSimulateApiError()
        val error = viewModel.uiState.value.shouldBeInstanceOf<AuthUiState.Error>()
        error.errorCode shouldBe "HTTP 504 · AUTH_TIMEOUT"

        // Actuar & Verificar: Reset a Idle
        viewModel.onResetToIdle()
        viewModel.uiState.value.shouldBeInstanceOf<AuthUiState.Idle>()
    }
}
