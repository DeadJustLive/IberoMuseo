// @pca:start
// @id(feature.debug.dialog)
// @kind(component)
// @limit(lines: 175)
// @contract(composable: DebugSimulationDialog, DebugSimOption)
// @relates(feature.orders.sampledata)
// @relates(core.notification.helper)
// @relates(core.theme)
// @desc(Modal de simulacion QA para notificaciones locales, avance de pedidos SIM-01 y modo offline T19)
// @pca:end
package cl.duoc.iberomuseos.features.debug.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import cl.duoc.iberomuseos.core.notification.MuseoNotificationHelper
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData

enum class DebugSimOption(
    val code: String,
    val title: String,
    val subtitle: String,
) {
    SIM_01(
        code = "SIM-01",
        title = "SIM-01 · Avance de Pedido",
        subtitle = "Pendiente -> En proceso -> Completada + Notificación local",
    ),
    SIM_02(
        code = "SIM-02",
        title = "SIM-02 · Nuevo Curso Destacado / Alerta Académica",
        subtitle = "Dispara aviso de apertura de cupos museológicos",
    ),
    SIM_03(
        code = "SIM-03",
        title = "SIM-03 · Carga Pesada en Carrito (18 kg)",
        subtitle = "Permite probar restricción de peso máximo Chilexpress (>15 kg)",
    ),
}

@Composable
fun DebugSimulationDialog(
    isOfflineSimulated: Boolean = false,
    onToggleOffline: (Boolean) -> Unit = {},
    onSimulationsExecuted: (Set<DebugSimOption>, String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val selections = remember {
        mutableStateMapOf(
            DebugSimOption.SIM_01 to true,
            DebugSimOption.SIM_02 to false,
            DebugSimOption.SIM_03 to false,
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(
                    text = "Simular eventos y notificaciones",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Panel de Laboratorio QA · US-15 / EC-01",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                DebugSimOption.entries.forEach { option ->
                    val checked = selections[option] == true
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selections[option] = !checked }
                            .padding(vertical = spacing.xxs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { selections[option] = it })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = option.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = option.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(spacing.sm),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Simular Modo Offline / Caída de API", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                            Text(text = "Activa icono Offline junto al carrito, notificación y caché Room", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = isOfflineSimulated, onCheckedChange = onToggleOffline)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val chosen = selections.filterValues { it }.keys
                    if (DebugSimOption.SIM_01 in chosen) {
                        OrdersSampleData.advanceOrderStatuses()
                        MuseoNotificationHelper.notifyOrderAdvance(context, "Los pedidos activos avanzaron al siguiente estado de trazabilidad.")
                    }
                    val summary = if (chosen.isEmpty()) "Configuración QA actualizada" else "Simulaciones ejecutadas: ${chosen.joinToString { it.code }}"
                    onSimulationsExecuted(chosen, summary)
                    onDismiss()
                },
            ) {
                Text(text = "Ejecutar seleccionadas")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}
