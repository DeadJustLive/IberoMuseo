// @pca:start
// @id(feature.auth.components)
// @kind(component)
// @limit(lines: 175)
// @contract(composable: AuthBrandHeader, AuthModeTabs, AuthRoleSelector, AuthConsentBox, AuthStatusBanner, AuthLabSimulationBar)
// @relates(feature.auth.model)
// @relates(feature.auth.state)
// @relates(feature.auth.screen)
// @relates(core.theme)
// @desc(Sub-componentes reutilizables de Autenticación: cabecera con logo, pestañas, chips de rol, consentimiento Ley 21.719 y banners de API)
// @pca:end
package cl.duoc.iberomuseos.features.auth.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.auth.model.AuthMode
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.auth.ui.AuthUiState

@Composable
fun AuthBrandHeader(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Image(painter = painterResource(R.drawable.logo_museo), contentDescription = "Logo Museo de los Museos", modifier = Modifier.size(72.dp).clip(MaterialTheme.shapes.large))
        Text("Museo de los Museos", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.semantics { heading() })
        Text("Red Iberoamericana de Conservación, Formación y Patrimonio", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

@Composable
fun AuthModeTabs(selectedMode: AuthMode, enabled: Boolean, onSwitchMode: (AuthMode) -> Unit, modifier: Modifier = Modifier) {
    TabRow(selectedTabIndex = selectedMode.ordinal, modifier = modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium), containerColor = MaterialTheme.colorScheme.surfaceVariant) {
        Tab(selected = selectedMode == AuthMode.LOGIN, onClick = { if (enabled) onSwitchMode(AuthMode.LOGIN) }, enabled = enabled, text = { Text("Iniciar Sesión", style = MaterialTheme.typography.labelLarge) })
        Tab(selected = selectedMode == AuthMode.REGISTER, onClick = { if (enabled) onSwitchMode(AuthMode.REGISTER) }, enabled = enabled, text = { Text("Crear Cuenta", style = MaterialTheme.typography.labelLarge) })
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthRoleSelector(selectedRole: UserRole, enabled: Boolean, onRoleSelect: (UserRole) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
        Text("Rol / Perfil Institucional", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
            UserRole.entries.filter { it.isSelectableInRegister }.forEach { role ->
                FilterChip(selected = role == selectedRole, onClick = { onRoleSelect(role) }, enabled = enabled, label = { Text(role.label, style = MaterialTheme.typography.labelMedium) })
            }
        }
    }
}

@Composable
fun AuthConsentBox(accepted: Boolean, enabled: Boolean, lawError: String?, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().clickable(enabled = enabled) { onToggle(!accepted) }.semantics {
            stateDescription = if (accepted) "Consentimiento aceptado" else "Consentimiento pendiente, obligatorio para registrar"
        },
        shape = MaterialTheme.shapes.medium,
        color = if (lawError != null) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(modifier = Modifier.padding(spacing.sm), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Checkbox(checked = accepted, onCheckedChange = onToggle, enabled = enabled)
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(
                    text = "Consentimiento Obligatorio (Ley N.º 21.719 y 19.628): Entorno de laboratorio sin datos reales. Declaro usar credenciales sintéticas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (lawError != null) {
                    Text(text = lawError, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AuthStatusBanner(uiState: AuthUiState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    when (uiState) {
        is AuthUiState.Loading -> Surface(
            modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Row(modifier = Modifier.padding(spacing.sm), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                Text(uiState.statusMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        is AuthUiState.Error -> Surface(
            modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Column(modifier = Modifier.padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                    Text("${uiState.errorTitle} (${uiState.errorCode})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
                Text(uiState.errorMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Reintentar conexión") }
            }
        }
        else -> Unit
    }
}

@Composable
fun AuthLabSimulationBar(onNormal: () -> Unit, onDelay: () -> Unit, onError: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        TextButton(onClick = onNormal) { Text("Estado Normal", style = MaterialTheme.typography.labelSmall) }
        TextButton(onClick = onDelay) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp).padding(end = spacing.xxs))
            Text("Demora API", style = MaterialTheme.typography.labelSmall)
        }
        TextButton(onClick = onError) {
            Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(14.dp).padding(end = spacing.xxs))
            Text("Error 504", style = MaterialTheme.typography.labelSmall)
        }
    }
}
