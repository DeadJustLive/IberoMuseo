// @pca:start
// @id(feature.auth.viewmodel)
// @kind(component)
// @limit(lines: 215)
// @contract(viewmodel: uiState, onEmailChange, onPasswordChange, onNameChange, onConfirmPasswordChange, onRoleSelect, onToggleLawConsent, onSwitchMode, onSubmit, onSimulateApiError, onSimulatedDelay, onResetToIdle)
// @relates(feature.auth.model)
// @relates(feature.auth.state)
// @relates(feature.auth.route)
// @desc(ViewModel de Autenticación: validación normativa Ley 21.719/19.628, simulación de demora de API y errores HTTP 504)
// @pca:end
package cl.duoc.iberomuseos.features.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.features.auth.model.AuthFormState
import cl.duoc.iberomuseos.features.auth.model.AuthMode
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.auth.ui.AuthUiState
import cl.duoc.iberomuseos.features.auth.ui.currentForm
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {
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
                UserRole.GENERAL -> null to null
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
            delay(400L)
            _uiState.value = AuthUiState.Loading(
                form = form,
                isDelayed = true,
                statusMessage = "Verificando credenciales con el servidor... Esto está tardando más de lo habitual."
            )
            delay(400L)
            val resolvedName = form.fullName.ifBlank { "Dra. Fernanda Campos" }
            _uiState.value = AuthUiState.Authenticated(
                userName = resolvedName,
                userEmail = form.email,
                role = form.selectedRole,
                institutionOrUniversity = form.institutionOrUniversity.trim(),
                careerOrId = form.careerOrId.trim(),
            )
        }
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
