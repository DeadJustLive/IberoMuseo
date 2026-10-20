// @pca:start
// @id(feature.auth.previews)
// @kind(preview)
// @limit(lines: 100)
// @contract(previews: AuthLoginPreview, AuthRegisterPreview, AuthLoadingDelayPreview, AuthErrorPreview)
// @relates(feature.auth.screen)
// @relates(feature.auth.state)
// @relates(feature.auth.model)
// @relates(core.theme)
// @desc(Previews de Android Studio para los 4 teléfonos de mockups/auth/auth_screens.html)
// @pca:end
package cl.duoc.iberomuseos.features.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.auth.model.AuthFormState
import cl.duoc.iberomuseos.features.auth.model.AuthMode

@Preview(showBackground = true, name = "1. Login Success")
@Composable
private fun AuthLoginPreview() {
    IberoMuseosTheme {
        AuthScreen(
            uiState = AuthUiState.Idle(AuthFormState(mode = AuthMode.LOGIN, password = "password123")),
            onEmailChange = {}, onPasswordChange = {}, onNameChange = {}, onConfirmPasswordChange = {},
            onRoleSelect = {}, onToggleLawConsent = {}, onSwitchMode = {}, onSubmit = {},
            onGuestContinue = {}, onSimulateDelay = {}, onSimulateError = {}, onResetState = {}
        )
    }
}

@Preview(showBackground = true, name = "2. Registro Success")
@Composable
private fun AuthRegisterPreview() {
    IberoMuseosTheme {
        AuthScreen(
            uiState = AuthUiState.Idle(
                AuthFormState(
                    mode = AuthMode.REGISTER,
                    fullName = "Dra. Elena Valdivieso",
                    email = "e.valdivieso@museos.cl"
                )
            ),
            onEmailChange = {}, onPasswordChange = {}, onNameChange = {}, onConfirmPasswordChange = {},
            onRoleSelect = {}, onToggleLawConsent = {}, onSwitchMode = {}, onSubmit = {},
            onGuestContinue = {}, onSimulateDelay = {}, onSimulateError = {}, onResetState = {}
        )
    }
}

@Preview(showBackground = true, name = "3. Loading / Demora API")
@Composable
private fun AuthLoadingDelayPreview() {
    IberoMuseosTheme {
        AuthScreen(
            uiState = AuthUiState.Loading(
                form = AuthFormState(mode = AuthMode.LOGIN),
                isDelayed = true,
                statusMessage = "Verificando credenciales con el servidor... Esto está tardando más de lo habitual."
            ),
            onEmailChange = {}, onPasswordChange = {}, onNameChange = {}, onConfirmPasswordChange = {},
            onRoleSelect = {}, onToggleLawConsent = {}, onSwitchMode = {}, onSubmit = {},
            onGuestContinue = {}, onSimulateDelay = {}, onSimulateError = {}, onResetState = {}
        )
    }
}

@Preview(showBackground = true, name = "4. Error / Timeout 504")
@Composable
private fun AuthErrorPreview() {
    IberoMuseosTheme {
        AuthScreen(
            uiState = AuthUiState.Error(
                form = AuthFormState(
                    email = "investigador@dominio-invalido",
                    emailError = "Revisa el formato del correo electrónico",
                    passwordError = "Contraseña incorrecta"
                ),
                errorTitle = "Error de autenticación o caída del servicio",
                errorMessage = "El servidor institucional agotó el tiempo de espera (Timeout HTTP 504)."
            ),
            onEmailChange = {}, onPasswordChange = {}, onNameChange = {}, onConfirmPasswordChange = {},
            onRoleSelect = {}, onToggleLawConsent = {}, onSwitchMode = {}, onSubmit = {},
            onGuestContinue = {}, onSimulateDelay = {}, onSimulateError = {}, onResetState = {}
        )
    }
}
