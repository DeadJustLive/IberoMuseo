// @pca:start
// @id(feature.auth.route)
// @kind(component)
// @limit(lines: 90)
// @contract(composable: AuthRoute(onAuthSuccess, modifier, viewModel))
// @relates(feature.auth.viewmodel)
// @relates(feature.auth.state)
// @relates(feature.auth.screen)
// @relates(data.local.session)
// @desc(Composable stateful de Autenticación: actualiza UserSessionStore y dispara onAuthSuccess al autenticar o continuar como invitado)
// @pca:end
package cl.duoc.iberomuseos.features.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.auth.viewmodel.AuthViewModel

@Composable
fun AuthRoute(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        val auth = uiState
        if (auth is AuthUiState.Authenticated) {
            UserSessionStore.updateSession(
                name = auth.userName,
                email = auth.userEmail,
                role = auth.role,
                institutionOrUniversity = auth.institutionOrUniversity,
                careerOrId = auth.careerOrId,
                isGuest = false,
                authToken = auth.authToken,
                refreshToken = auth.refreshToken,
                tokenExpiresAtEpochMs = auth.tokenExpiresAtEpochMs,
                pendingRequestedRole = auth.pendingRequestedRole,
            )
            onAuthSuccess()
        }
    }

    AuthScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onNameChange = viewModel::onNameChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onInstitutionOrUniversityChange = viewModel::onInstitutionOrUniversityChange,
        onCareerOrIdChange = viewModel::onCareerOrIdChange,
        onRoleSelect = viewModel::onRoleSelect,
        onToggleLawConsent = viewModel::onToggleLawConsent,
        onSwitchMode = viewModel::onSwitchMode,
        onSubmit = viewModel::onSubmit,
        onGuestContinue = {
            UserSessionStore.clearSession(asGuest = true)
            onAuthSuccess()
        },
        onSimulateDelay = viewModel::onSimulatedDelay,
        onSimulateError = viewModel::onSimulateApiError,
        onResetState = viewModel::onResetToIdle,
        modifier = modifier
    )
}
