// @pca:start
// @id(settings.backenddiagnosticsdialog)
// @kind(component)
// @limit(lines: 130)
// @contract(composable: BackendDiagnosticsDialog(state, onRefresh, onDismiss))
// @relates(settings.backenddiagnosticsmodels)
// @relates(core.theme)
// @desc(Diálogo de diagnóstico en vivo para verificar conectividad con el API Gateway y microservicios)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.settings.model.BackendDiagnosticsState

@Composable
fun BackendDiagnosticsDialog(
    state: BackendDiagnosticsState,
    onRefresh: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Conexión con Backend") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Text(
                    text = "Gateway: ${state.gatewayUrl}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = if (state.isChecking) {
                        "Probando microservicios..."
                    } else {
                        "Activos: ${state.connectedCount}/${state.services.size} · ${state.lastCheckedLabel}"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (state.connectedCount > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                )

                if (state.isChecking) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = spacing.sm),
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                } else {
                    state.services.forEach { svc ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                        ) {
                            Column(modifier = Modifier.padding(spacing.sm)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = svc.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = if (svc.connected) "CONECTADO" else "SIN ACCESO",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (svc.connected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    )
                                }
                                Text(
                                    text = svc.detail,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onRefresh, enabled = !state.isChecking) {
                Text(text = "Probar ahora")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cerrar")
            }
        },
    )
}
