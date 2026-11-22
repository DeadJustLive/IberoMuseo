// @pca:start
// @id(feature.auth.viewmodel)
// @kind(component)
// @limit(lines: 280)
// @contract(viewmodel: uiState, onEmailChange, onPasswordChange, onNameChange, onConfirmPasswordChange, onRoleSelect, onToggleLawConsent, onSwitchMode, onSubmit, onSimulateApiError, onSimulatedDelay, onResetToIdle)
// @relates(feature.auth.model)
// @relates(feature.auth.state)
// @relates(feature.auth.route)
// @desc(ViewModel de Autenticación: validación normativa Ley 21.719/19.628, simulación de demora de API y errores HTTP 504)
// @pca:end
package cl.duoc.iberomuseos.features.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.core.error.NetworkError
import cl.duoc.iberomuseos.core.network.NetworkClient
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.LoginRequestDto
import cl.duoc.iberomuseos.core.network.api.RegisterRequestDto
import cl.duoc.iberomuseos.core.network.error.safeApiCall
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.auth.model.AuthFormState
import cl.duoc.iberomuseos.features.auth.model.AuthMode
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.auth.ui.AuthUiState
import cl.duoc.iberomuseos.features.auth.ui.currentForm
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val backendApi: IberoMuseosApiService = NetworkClient.backendApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle(AuthFormState()))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    private var submitJob: Job? = null

    fun onEmailChange(value: String) = updateForm { copy(email = value, emailError = null, submitErrorBanner = null) }
    fun onPasswordChange(value: String) = updateForm { copy(password = value, passwordError = null, submitErrorBanner = null) }
    fun onNameChange(value: String) = updateForm { copy(fullName = value, fullNameError = null, submitErrorBanner = null) }
    fun onConfirmPasswordChange(value: String) = updateForm { copy(confirmPassword = value, confirmPasswordError = null, submitErrorBanner = null) }
    fun onInstitutionOrUniversityChange(value: String) = updateForm { copy(institutionOrUniversity = value, institutionOrUniversityError = null, submitErrorBanner = null) }
    fun onCareerOrIdChange(value: String) = updateForm { copy(careerOrId = value, careerOrIdError = null, submitErrorBanner = null) }
    fun onRoleSelect(role: UserRole) = updateForm {
        copy(
            selectedRole = role,
            institutionOrUniversityError = null,
            careerOrIdError = null,
            submitErrorBanner = null,
        )
    }
    fun onToggleLawConsent(accepted: Boolean) = updateForm { copy(acceptedSyntheticLaw = accepted, lawError = null, submitErrorBanner = null) }

    fun onSwitchMode(mode: AuthMode) {
        submitJob?.cancel()
        val form = _uiState.value.currentForm().copy(
            mode = mode,
            fullNameError = null,
            emailError = null,
            passwordError = null,
            confirmPasswordError = null,
            institutionOrUniversityError = null,
            careerOrIdError = null,
            lawError = null,
            submitErrorBanner = null
        )
        _uiState.value = AuthUiState.Idle(form)
    }

    fun onResetToIdle() {
        submitJob?.cancel()
        _uiState.value = AuthUiState.Idle(_uiState.value.currentForm())
    }

    fun onSubmit() {
        val form = _uiState.value.currentForm()
        val trimmedEmail = form.email.trim()
        val trimmedName = form.fullName.trim()

        val nameErr = if (form.mode == AuthMode.REGISTER) {
            when {
                trimmedName.isEmpty() -> "Ingresa el nombre del titular o investigador."
                trimmedName.length < 3 -> "El nombre debe tener al menos 3 caracteres."
                else -> null
            }
        } else null

        val emailErr = when {
            trimmedEmail.isEmpty() -> "El correo electrónico no puede estar vacío."
            !trimmedEmail.contains("@") || trimmedEmail.length < 5 || !trimmedEmail.contains(".") ->
                "Revisa el formato del correo (ej. usuario@museos.cl)"
            else -> null
        }

        val passErr = when {
            form.password.isEmpty() -> "La contraseña no puede estar vacía."
            form.password.length < 6 -> "La contraseña debe tener al menos 6 caracteres."
            else -> null
        }

        val confirmErr = if (form.mode == AuthMode.REGISTER) {
            when {
                form.confirmPassword.isEmpty() -> "Confirma la contraseña ingresada."
                form.password != form.confirmPassword -> "Las contraseñas no coinciden."
                else -> null
            }
        } else null

        val (instErr, careerErr) = if (form.mode == AuthMode.REGISTER) {
            val instTrimmed = form.institutionOrUniversity.trim()
            val careerTrimmed = form.careerOrId.trim()
            when (form.selectedRole) {
                UserRole.STUDENT -> {
                    val iErr = if (instTrimmed.length < 3) "Ingresa tu universidad o instituto." else null
                    val cErr = if (careerTrimmed.length < 3) "Ingresa tu carrera o matrícula." else null
                    iErr to cErr
                }
                UserRole.RESEARCHER -> {
                    val iErr = if (instTrimmed.length < 3) "Indica tu centro o museo de afiliación." else null
                    val cErr = if (careerTrimmed.length < 3) "Indica tu código ORCID o registro ICOM." else null
                    iErr to cErr
                }
                UserRole.INSTITUTION -> {
                    val iErr = if (instTrimmed.length < 4) "Indica el nombre oficial del museo o entidad." else null
                    val cErr = if (careerTrimmed.length < 5) "Ingresa el RUT o identificador institucional." else null
                    iErr to cErr
                }
                UserRole.GENERAL, UserRole.ADMIN -> null to null
            }
        } else null to null

        val lawErr = if (form.mode == AuthMode.REGISTER && !form.acceptedSyntheticLaw) {
            "Debes aceptar el consentimiento de datos sintéticos (Ley 21.719 / 19.628)."
        } else null

        if (nameErr != null || emailErr != null || passErr != null || confirmErr != null || instErr != null || careerErr != null || lawErr != null) {
            val updated = form.copy(
                fullNameError = nameErr,
                emailError = emailErr,
                passwordError = passErr,
                confirmPasswordError = confirmErr,
                institutionOrUniversityError = instErr,
                careerOrIdError = careerErr,
                lawError = lawErr,
                submitErrorBanner = "Corrige los campos marcados en rojo antes de continuar."
            )
            _uiState.value = AuthUiState.Error(
                form = updated,
                errorTitle = "Revisa los campos del formulario",
                errorMessage = "Existen campos con formato inválido o incompletos marcados en rojo.",
                errorCode = "VALIDATION_ERROR"
            )
            return
        }

        submitJob?.cancel()
        submitJob = viewModelScope.launch {
            _uiState.value = AuthUiState.Loading(form = form, isDelayed = false)
            val result = safeApiCall(ioDispatcher) {
                if (form.mode == AuthMode.REGISTER) {
                    backendApi.register(
                        RegisterRequestDto(
                            nombre = trimmedName,
                            email = trimmedEmail,
                            password = form.password,
                            rol = form.selectedRole.name,
                            institutionOrUniversity = form.institutionOrUniversity.trim(),
                            careerOrId = form.careerOrId.trim(),
                        ),
                    )
                } else {
                    backendApi.login(LoginRequestDto(email = trimmedEmail, password = form.password))
                }
            }
            if (result.isFailure) {
                val err = result.exceptionOrNull()
                val (title, code, msg) = when (err) {
                    is NetworkError.ServerError -> Triple(
                        "Error de autenticación (HTTP ${err.code})",
                        "HTTP ${err.code} · AUTH_ERROR",
                        err.userMessage,
                    )
                    is NetworkError.Timeout -> Triple(
                        "Tiempo de espera agotado",
                        "TIMEOUT · AUTH_UNREACHABLE",
                        "El servidor de autenticación no respondió a tiempo. Verifica que el backend esté activo.",
                    )
                    is NetworkError.NoInternet -> Triple(
                        "Sin conexión con el backend",
                        "OFFLINE · AUTH_REQUIRED",
                        "Se requiere conexión con el servidor para iniciar sesión o crear una cuenta.",
                    )
                    else -> Triple(
                        "Error al autenticar",
                        "AUTH_ERROR",
                        (err as? cl.duoc.iberomuseos.core.error.AppError)?.userMessage
                            ?: err?.message
                            ?: "No se pudo completar la autenticación.",
                    )
                }
                _uiState.value = AuthUiState.Error(
                    form = form.copy(submitErrorBanner = msg),
                    errorTitle = title,
                    errorMessage = msg,
                    errorCode = code,
                )
                return@launch
            }
            val response = result.getOrNull()
            val remoteUser = response?.usuario
            UserSessionStore.updateRemoteUserId(remoteUser?.id)
            val resolvedRole = remoteUser?.rol?.let { raw ->
                if (raw.equals("SUPERVISOR", ignoreCase = true)) UserRole.ADMIN
                else UserRole.entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: UserRole.GENERAL
            } ?: if (form.mode == AuthMode.REGISTER) UserRole.GENERAL else resolveOfflineRoleByEmail(trimmedEmail)
            val resolvedName = remoteUser?.nombre?.takeIf { it.isNotBlank() }
                ?: form.fullName.ifBlank { resolveOfflineNameByEmail(trimmedEmail) }
            val expiresAtMs = response?.expiresAtEpochMs
                ?: response?.expiresInSeconds?.let { System.currentTimeMillis() + it * 1000L }
                ?: 0L
            _uiState.value = AuthUiState.Authenticated(
                userName = resolvedName,
                userEmail = remoteUser?.email?.takeIf { it.isNotBlank() } ?: trimmedEmail,
                role = resolvedRole,
                institutionOrUniversity = remoteUser?.institutionOrUniversity ?: form.institutionOrUniversity.trim(),
                careerOrId = remoteUser?.careerOrId ?: form.careerOrId.trim(),
                authToken = response?.accessToken ?: response?.token.orEmpty(),
                refreshToken = response?.refreshToken.orEmpty(),
                tokenExpiresAtEpochMs = expiresAtMs,
                pendingRequestedRole = response?.roleRequest?.requestedRole.orEmpty(),
            )
        }
    }

    private fun resolveOfflineRoleByEmail(email: String): UserRole = when (email.lowercase()) {
        "f.campos@museos.cl" -> UserRole.RESEARCHER
        "estudiante@duocuc.cl", "matiasretamalbarrera.45@gmail.com" -> UserRole.STUDENT
        "institucion@iberomuseos.cl" -> UserRole.INSTITUTION
        "admin@iberomuseos.cl" -> UserRole.ADMIN
        else -> UserRole.GENERAL
    }

    private fun resolveOfflineNameByEmail(email: String): String = when (email.lowercase()) {
        "f.campos@museos.cl" -> "Dra. Fernanda Campos"
        "estudiante@duocuc.cl", "matiasretamalbarrera.45@gmail.com" -> "Matías Retamal"
        "institucion@iberomuseos.cl" -> "Museo Histórico Nacional"
        "visitante@iberomuseos.cl" -> "Anaís Jorquera"
        "visitante@museos.cl" -> "Visitante IberoMuseos"
        "admin@iberomuseos.cl" -> "Supervisor IberoMuseos"
        else -> email.substringBefore("@").ifBlank { "Usuario IberoMuseos" }
    }

    fun onSimulatedDelay() {
        submitJob?.cancel()
        val form = _uiState.value.currentForm()
        _uiState.value = AuthUiState.Loading(
            form = form,
            isDelayed = true,
            statusMessage = "Verificando credenciales con el servidor... Esto está tardando más de lo habitual."
        )
    }

    fun onSimulateApiError() {
        submitJob?.cancel()
        val form = _uiState.value.currentForm().copy(
            emailError = "Formato de correo inválido o servidor sin respuesta",
            passwordError = "No se pudo verificar la contraseña con el nodo institucional"
        )
        _uiState.value = AuthUiState.Error(
            form = form,
            errorTitle = "Error de autenticación o caída del servicio",
            errorMessage = "Las credenciales no coinciden o el servidor institucional agotó el tiempo de espera (Timeout HTTP 504).",
            errorCode = "HTTP 504 · AUTH_TIMEOUT"
        )
    }

    private fun updateForm(transform: AuthFormState.() -> AuthFormState) {
        val updated = _uiState.value.currentForm().transform()
        _uiState.value = AuthUiState.Idle(updated)
    }
}
