package cl.duoc.iberomuseos.features.auth

import cl.duoc.iberomuseos.core.network.api.AuthResponseDto
import cl.duoc.iberomuseos.core.network.api.AuthUserDto
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.features.auth.model.AuthMode
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.auth.ui.AuthUiState
import cl.duoc.iberomuseos.features.auth.viewmodel.AuthViewModel
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AuthViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val backendApi: IberoMuseosApiService = mockk()

    @Test
    fun `login exitoso consulta backendApi y autentica con rol remoto`() {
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

        val vm = AuthViewModel(backendApi, Dispatchers.Unconfined)
        vm.onEmailChange("f.campos@museos.cl")
        vm.onPasswordChange("Ibero2026!")
        vm.onSubmit()

        val state = vm.uiState.value
        assertTrue(state is AuthUiState.Authenticated)
        val auth = state as AuthUiState.Authenticated
        assertEquals("Fernanda Campos", auth.userName)
        assertEquals(UserRole.RESEARCHER, auth.role)
        coVerify(exactly = 1) { backendApi.login(any()) }
    }

    @Test
    fun `registro valida campos obligatorios de STUDENT y muestra Error`() {
        val vm = AuthViewModel(backendApi, Dispatchers.Unconfined)
        vm.onSwitchMode(AuthMode.REGISTER)
        vm.onRoleSelect(UserRole.STUDENT)
        vm.onNameChange("Ana")
        vm.onEmailChange("ana@duocuc.cl")
        vm.onPasswordChange("123456")
        vm.onConfirmPasswordChange("123456")
        // Falta institucion y matricula
        vm.onSubmit()

        val state = vm.uiState.value
        assertTrue(state is AuthUiState.Error)
        assertEquals("VALIDATION_ERROR", (state as AuthUiState.Error).errorCode)
    }

    @Test
    fun `registro exitoso de INSTITUTION llama a backendApi register`() {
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

        val vm = AuthViewModel(backendApi, Dispatchers.Unconfined)
        vm.onSwitchMode(AuthMode.REGISTER)
        vm.onRoleSelect(UserRole.INSTITUTION)
        vm.onNameChange("Museo Nacional")
        vm.onEmailChange("contacto@museo.cl")
        vm.onPasswordChange("Ibero2026!")
        vm.onConfirmPasswordChange("Ibero2026!")
        vm.onInstitutionOrUniversityChange("Museo Nacional de Historia")
        vm.onCareerOrIdChange("60.901.000-K")
        vm.onSubmit()

        val state = vm.uiState.value
        assertTrue(state is AuthUiState.Authenticated)
        assertEquals(UserRole.INSTITUTION, (state as AuthUiState.Authenticated).role)
        coVerify(exactly = 1) { backendApi.register(any()) }
    }

    @Test
    fun `simulateApiError y simulatedDelay transicionan correctamente`() {
        val vm = AuthViewModel(backendApi, Dispatchers.Unconfined)
        vm.onSimulatedDelay()
        assertTrue(vm.uiState.value is AuthUiState.Loading)

        vm.onSimulateApiError()
        val error = vm.uiState.value as AuthUiState.Error
        assertEquals("HTTP 504 · AUTH_TIMEOUT", error.errorCode)

        vm.onResetToIdle()
        assertTrue(vm.uiState.value is AuthUiState.Idle)
    }
}
