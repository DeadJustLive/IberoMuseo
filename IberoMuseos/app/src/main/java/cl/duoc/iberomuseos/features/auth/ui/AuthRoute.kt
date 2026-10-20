// @pca:start
// @id(feature.auth.route)
// @kind(component)
// @limit(lines: 80)
// @contract(composable: AuthRoute(onAuthSuccess, modifier, viewModel)
// @relates(feature.auth.viewmodel)
// @relates(feature.auth.state)
// @relates(feature.auth.screen)
// @desc(Composable stateful de Autenticación: observa AuthViewModel y dispara onAuthSuccess al autenticar o continuar como invitado)
// @pca:end
package cl.duoc.iberomuseos.features.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.auth.viewmodel.AuthViewModel

@Composable
fun AuthRoute(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Authenticated) {
            onAuthSuccess()
        }
    }

    AuthScreen(
        uiState = uiState,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onNameChange = viewModel::onNameChange,
        onConfirmPasswordChange = viewModel::onConfirmPasswordChange,
        onRoleSelect = viewModel::onRoleSelect,
        onToggleLawConsent = viewModel::onToggleLawConsent,
        onSwitchMode = viewModel::onSwitchMode,
        onSubmit = viewModel::onSubmit,
        onGuestContinue = onAuthSuccess,
        onSimulateDelay = viewModel::onSimulatedDelay,
        onSimulateError = viewModel::onSimulateApiError,
        onResetState = viewModel::onResetToIdle,
        modifier = modifier
    )
}
