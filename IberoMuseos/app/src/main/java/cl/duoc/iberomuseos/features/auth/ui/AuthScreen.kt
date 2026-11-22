// @pca:start
// @id(feature.auth.screen)
// @kind(component)
// @limit(lines: 275)
// @contract(composable: AuthScreen(uiState, onEmailChange, onPasswordChange, onNameChange, onConfirmPasswordChange, onRoleSelect, onToggleLawConsent, onSwitchMode, onSubmit, onGuestContinue, onSimulateDelay, onSimulateError, onResetState, modifier)
// @relates(feature.auth.state)
// @relates(feature.auth.model)
// @relates(feature.auth.components)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Pantalla stateless de Login y Registro con bloqueo CMP-EVT-01 durante carga, errores por campo y modo invitado de laboratorio)
// @pca:end
package cl.duoc.iberomuseos.features.auth.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.auth.model.AuthMode
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.auth.ui.components.AuthBrandHeader
import cl.duoc.iberomuseos.features.auth.ui.components.AuthConsentBox
import cl.duoc.iberomuseos.features.auth.ui.components.AuthLabSimulationBar
import cl.duoc.iberomuseos.features.auth.ui.components.AuthModeTabs
import cl.duoc.iberomuseos.features.auth.ui.components.AuthPresentationAutofillCard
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
    modifier: Modifier = Modifier,
    onInstitutionOrUniversityChange: (String) -> Unit = {},
    onCareerOrIdChange: (String) -> Unit = {},
) {
    val form = uiState.currentForm()
    val isLoading = uiState is AuthUiState.Loading
    val disabledAlpha = if (isLoading) 0.38f else 1f
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            AuthBrandHeader()
            AuthStatusBanner(uiState = uiState, onRetry = onSubmit)
            AuthModeTabs(selectedMode = form.mode, enabled = !isLoading, onSwitchMode = onSwitchMode)
            if (form.mode == AuthMode.LOGIN && BuildConfig.DEBUG) {
                AuthPresentationAutofillCard(
                    enabled = !isLoading,
                    onFillCredentials = { email, password ->
                        onEmailChange(email)
                        onPasswordChange(password)
                    },
                )
            }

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

                        AnimatedVisibility(visible = form.selectedRole != UserRole.GENERAL) {
                            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                Text(
                                    text = "Tu cuenta iniciará como Visitante; el rol elegido quedará pendiente de aprobación por un supervisor.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                val (label1, placeholder1) = when (form.selectedRole) {
                                    UserRole.STUDENT -> "Universidad / Instituto" to "ej. Duoc UC"
                                    UserRole.RESEARCHER -> "Centro o Museo de Afiliación" to "ej. CNCR / MNBA"
                                    UserRole.INSTITUTION -> "Nombre Oficial de la Institución" to "ej. Museo Histórico Nacional"
                                    UserRole.GENERAL, UserRole.ADMIN -> "" to ""
                                }
                                val (label2, placeholder2) = when (form.selectedRole) {
                                    UserRole.STUDENT -> "Carrera o N° Matrícula" to "ej. Licenciatura en Arte / 202611"
                                    UserRole.RESEARCHER -> "Código ORCID o Registro ICOM" to "ej. 0000-0002-1825-0097"
                                    UserRole.INSTITUTION -> "RUT o Identificador Institucional" to "ej. 65.123.456-7"
                                    UserRole.GENERAL, UserRole.ADMIN -> "" to ""
                                }
                                OutlinedTextField(
                                    value = form.institutionOrUniversity,
                                    onValueChange = onInstitutionOrUniversityChange,
                                    enabled = !isLoading,
                                    isError = form.institutionOrUniversityError != null,
                                    label = { Text(label1) },
                                    placeholder = { Text(placeholder1) },
                                    supportingText = form.institutionOrUniversityError?.let { err -> { Text(err) } },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = form.careerOrId,
                                    onValueChange = onCareerOrIdChange,
                                    enabled = !isLoading,
                                    isError = form.careerOrIdError != null,
                                    label = { Text(label2) },
                                    placeholder = { Text(placeholder2) },
                                    supportingText = form.careerOrIdError?.let { err -> { Text(err) } },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = form.password,
                        onValueChange = onPasswordChange,
                        enabled = !isLoading,
                        isError = form.passwordError != null,
                        label = { Text("Contraseña") },
                        supportingText = form.passwordError?.let { err -> { Text(err) } },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }, enabled = !isLoading) {
                                Icon(
                                    imageVector = if (passwordVisible) MuseoIcons.EyeOpen else MuseoIcons.EyeClosed,
                                    contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                    tint = if (passwordVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        },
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
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }, enabled = !isLoading) {
                                    Icon(
                                        imageVector = if (confirmPasswordVisible) MuseoIcons.EyeOpen else MuseoIcons.EyeClosed,
                                        contentDescription = if (confirmPasswordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                                        tint = if (confirmPasswordVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            },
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
