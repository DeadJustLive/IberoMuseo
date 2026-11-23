// @pca:start
// @id(feature.auth.presentation.autofill)
// @kind(component)
// @limit(lines: 105)
// @contract(composable: AuthPresentationAutofillCard(enabled, onFillCredentials, modifier))
// @relates(feature.auth.screen, core.theme)
// @desc(Ayuda temporal en Login para rellenar credenciales válidas de presentación sin saltar validaciones ni seguridad)
// @pca:end
package cl.duoc.iberomuseos.features.auth.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import cl.duoc.iberomuseos.core.theme.spacing

private data class PresentationAccountPreset(
    val label: String,
    val email: String,
    val password: String,
)

private val PRESENTATION_PRESETS = listOf(
    PresentationAccountPreset("Visitante", "visitante@museos.cl", "Ibero2026!"),
    PresentationAccountPreset("Estudiante", "estudiante@duocuc.cl", "Ibero2026!"),
    PresentationAccountPreset("Investigador", "f.campos@museos.cl", "Ibero2026!"),
    PresentationAccountPreset("Admin / Supervisor", "admin@iberomuseos.cl", "Admin2026!"),
    PresentationAccountPreset("Usuario Real (Matías)", "matiasretamalbarrera.45@gmail.com", "Ibero2026!"),
)

/**
 * Componente temporal para presentación académica: únicamente completa los campos del formulario
 * con credenciales válidas para evitar tipeo manual; el usuario sigue pasando por validación y login real.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuthPresentationAutofillCard(
    enabled: Boolean,
    onFillCredentials: (email: String, password: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(
                text = "Relleno rápido de presentación (solo completa campos)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "No omite autenticación ni validaciones; luego presiona Iniciar sesión.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                PRESENTATION_PRESETS.forEach { preset ->
                    AssistChip(
                        onClick = { onFillCredentials(preset.email, preset.password) },
                        enabled = enabled,
                        label = { Text(preset.label) },
                    )
                }
            }
        }
    }
}
