// @pca:start
// @id(feature.auth.screen)
// @kind(component)
// @limit(lines: 195)
// @contract(composable: AuthScreen(uiState, onEmailChange, onPasswordChange, onNameChange, onConfirmPasswordChange, onRoleSelect, onToggleLawConsent, onSwitchMode, onSubmit, onGuestContinue, onSimulateDelay, onSimulateError, onResetState, modifier)
// @relates(feature.auth.state)
// @relates(feature.auth.model)
// @relates(feature.auth.components)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Pantalla stateless de Login y Registro con bloqueo CMP-EVT-01 durante carga, errores por campo y modo invitado de laboratorio)
// @pca:end
package cl.duoc.iberomuseos.features.auth.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.auth.model.AuthMode
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.auth.ui.components.AuthBrandHeader
import cl.duoc.iberomuseos.features.auth.ui.components.AuthConsentBox
import cl.duoc.iberomuseos.features.auth.ui.components.AuthLabSimulationBar
import cl.duoc.iberomuseos.features.auth.ui.components.AuthModeTabs
import cl.duoc.iberomuseos.features.auth.ui.components.AuthRoleSelector
import cl.duoc.iberomuseos.features.auth.ui.components.AuthStatusBanner

@Composable
fun AuthScreen(
    uiState: AuthUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onConfirmPasswordChange: (String) -> Unit,
    onRoleSelect: (UserRole) -> Unit,
    onToggleLawConsent: (Boolean) -> Unit,
    onSwitchMode: (AuthMode) -> Unit,
    onSubmit: () -> Unit,
    onGuestContinue: () -> Unit,
    onSimulateDelay: () -> Unit,
    onSimulateError: () -> Unit,
    onResetState: () -> Unit,
    modifier: Modifier = Modifier
) {
    val form = uiState.currentForm()
    val isLoading = uiState is AuthUiState.Loading
    val disabledAlpha = if (isLoading) 0.38f else 1f

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            AuthBrandHeader()
            AuthStatusBanner(uiState = uiState, onRetry = onSubmit)
            AuthModeTabs(selectedMode = form.mode, enabled = !isLoading, onSwitchMode = onSwitchMode)

            Card(
                modifier = Modifier.fillMaxWidth().alpha(disabledAlpha),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    if (form.mode == AuthMode.REGISTER) {
                        OutlinedTextField(
                            value = form.fullName,
                            onValueChange = onNameChange,
                            enabled = !isLoading,
                            isError = form.fullNameError != null,
                            label = { Text("Nombre completo (Sintético)") },
                            placeholder = { Text("Dra. Elena Valdivieso") },
                            supportingText = form.fullNameError?.let { err -> { Text(err) } },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    OutlinedTextField(
                        value = form.email,
                        onValueChange = onEmailChange,
                        enabled = !isLoading,
                        isError = form.emailError != null,
                        label = { Text("Correo Institucional o Personal") },
                        supportingText = form.emailError?.let { err -> { Text(err) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (form.mode == AuthMode.REGISTER) {
                        AuthRoleSelector(selectedRole = form.selectedRole, enabled = !isLoading, onRoleSelect = onRoleSelect)
                    }
                    OutlinedTextField(
                        value = form.password,
                        onValueChange = onPasswordChange,
                        enabled = !isLoading,
                        isError = form.passwordError != null,
                        label = { Text("Contraseña") },
                        supportingText = form.passwordError?.let { err -> { Text(err) } },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (form.mode == AuthMode.REGISTER) {
                        OutlinedTextField(
                            value = form.confirmPassword,
                            onValueChange = onConfirmPasswordChange,
                            enabled = !isLoading,
                            isError = form.confirmPasswordError != null,
                            label = { Text("Confirmar contraseña") },
                            supportingText = form.confirmPasswordError?.let { err -> { Text(err) } },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        AuthConsentBox(
                            accepted = form.acceptedSyntheticLaw,
                            enabled = !isLoading,
                            lawError = form.lawError,
                            onToggle = onToggleLawConsent
                        )
                    } else {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = onResetState, enabled = !isLoading) { Text("¿Olvidaste tu contraseña?") }
                        }
                    }
                    form.submitErrorBanner?.let { bannerText ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.small
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                            ) {
                                Icon(
                                    imageVector = MuseoIcons.WarningTriangle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = bannerText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }
                    Button(onClick = onSubmit, enabled = !isLoading, modifier = Modifier.fillMaxWidth()) {
                        Text(if (form.mode == AuthMode.LOGIN) "Iniciar sesión" else "Registrar cuenta")
                    }
                    OutlinedButton(
                        onClick = { onSwitchMode(if (form.mode == AuthMode.LOGIN) AuthMode.REGISTER else AuthMode.LOGIN) },
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (form.mode == AuthMode.LOGIN) "Crear cuenta nueva" else "¿Ya tienes cuenta? Inicia sesión")
                    }
                }
            }

            HorizontalDivider()
            OutlinedButton(onClick = onGuestContinue, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.padding(end = spacing.xs))
                Text("Continuar como invitado (Modo Laboratorio)")
            }
            AuthLabSimulationBar(onNormal = onResetState, onDelay = onSimulateDelay, onError = onSimulateError)
        }
    }
}
