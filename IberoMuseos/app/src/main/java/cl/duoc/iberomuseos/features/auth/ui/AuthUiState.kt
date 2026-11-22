// @pca:start
// @id(feature.auth.state)
// @kind(model)
// @limit(lines: 60)
// @contract(states: Idle, Loading, Error, Authenticated)
// @relates(feature.auth.model)
// @relates(feature.auth.viewmodel)
// @relates(feature.auth.screen)
// @desc(UiState del feature de Autenticación con soporte para espera de API, validación y errores de red)
// @pca:end
package cl.duoc.iberomuseos.features.auth.ui

import cl.duoc.iberomuseos.features.auth.model.AuthFormState
import cl.duoc.iberomuseos.features.auth.model.UserRole

/** Estados explícitos de la pantalla de Login y Registro (US-01, US-02). */
sealed interface AuthUiState {
    data class Idle(val form: AuthFormState) : AuthUiState

    data class Loading(
        val form: AuthFormState,
        val isDelayed: Boolean = false,
        val statusMessage: String = "Verificando credenciales con el servidor..."
    ) : AuthUiState

    data class Error(
        val form: AuthFormState,
        val errorTitle: String,
        val errorMessage: String,
        val errorCode: String = "HTTP 504 · AUTH_TIMEOUT"
    ) : AuthUiState

    data class Authenticated(
        val userName: String,
        val userEmail: String,
        val role: UserRole,
        val institutionOrUniversity: String = "",
        val careerOrId: String = "",
        val authToken: String = "",
        val refreshToken: String = "",
        val tokenExpiresAtEpochMs: Long = 0L,
        val pendingRequestedRole: String = "",
    ) : AuthUiState
}

/** Extrae el [AuthFormState] actual sin importar el subestado de UI. */
fun AuthUiState.currentForm(): AuthFormState = when (this) {
    is AuthUiState.Idle -> form
    is AuthUiState.Loading -> form
    is AuthUiState.Error -> form
    is AuthUiState.Authenticated -> AuthFormState(
        fullName = userName,
        email = userEmail,
        selectedRole = role,
        institutionOrUniversity = institutionOrUniversity,
        careerOrId = careerOrId,
    )
}
