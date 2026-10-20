// @pca:start
// @id(feature.auth.viewmodel)
// @kind(component)
// @limit(lines: 140)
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

    fun onEmailChange(value: String) = updateForm { copy(email = value, emailError = null) }
    fun onPasswordChange(value: String) = updateForm { copy(password = value, passwordError = null) }
    fun onNameChange(value: String) = updateForm { copy(fullName = value) }
    fun onConfirmPasswordChange(value: String) = updateForm { copy(confirmPassword = value, passwordError = null) }
    fun onRoleSelect(role: UserRole) = updateForm { copy(selectedRole = role) }
    fun onToggleLawConsent(accepted: Boolean) = updateForm { copy(acceptedSyntheticLaw = accepted, lawError = null) }

    fun onSwitchMode(mode: AuthMode) {
        submitJob?.cancel()
        val form = _uiState.value.currentForm().copy(
            mode = mode,
            emailError = null,
            passwordError = null,
            lawError = null
        )
        _uiState.value = AuthUiState.Idle(form)
    }

    fun onResetToIdle() {
        submitJob?.cancel()
        _uiState.value = AuthUiState.Idle(_uiState.value.currentForm())
    }

    fun onSubmit() {
        val form = _uiState.value.currentForm()
        val emailErr = if (!form.email.contains("@") || form.email.length < 5) {
            "Revisa el formato del correo electrónico (ej. usuario@museos.cl)"
        } else null
        val passErr = when {
            form.password.length < 6 -> "La contraseña debe tener al menos 6 caracteres."
            form.mode == AuthMode.REGISTER && form.confirmPassword.isNotEmpty() && form.password != form.confirmPassword ->
                "Las contraseñas ingresadas no coinciden."
            else -> null
        }
        val lawErr = if (form.mode == AuthMode.REGISTER && !form.acceptedSyntheticLaw) {
            "Debes aceptar el consentimiento de datos sintéticos (Ley 21.719 / 19.628)."
        } else null

        if (emailErr != null || passErr != null || lawErr != null) {
            val updated = form.copy(emailError = emailErr, passwordError = passErr, lawError = lawErr)
            _uiState.value = AuthUiState.Error(
                form = updated,
                errorTitle = "Revisa los campos del formulario",
                errorMessage = lawErr ?: emailErr ?: passErr ?: "Datos incompletos",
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
                role = form.selectedRole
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
