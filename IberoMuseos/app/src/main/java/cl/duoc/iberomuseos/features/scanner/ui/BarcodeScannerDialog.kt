// @pca:start
// @id(feature.scanner.dialog)
// @kind(component)
// @limit(lines: 170)
// @contract(composable: BarcodeScannerDialog, LabBarcodeOption)
// @relates(core.theme)
// @desc(Modal de escaner simulado EAN-13 T20 con visor optico, codigos de laboratorio y validacion)
// @pca:end
package cl.duoc.iberomuseos.features.scanner.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing

enum class LabBarcodeOption(
    val ean13: String,
    val label: String,
    val catalogItemId: String?,
) {
    JAPANESE_PAPER("7800000002012", "EAN-13 Papel Japón · 7800000002012", "material-001"),
    MUSEOGRAPHY_COURSE("7800000001015", "EAN-13 Curso Museografía · 7800000001015", "course-001"),
    BOOK_CONSERVATION("9789561234567", "EAN-13 Libro Conservación · 9789561234567", "publication-002"),
    KIT_RESTORATION("7804567890123", "EAN-13 Kit Restauración · 7804567890123", "material-002"),
    INVALID_CODE("0009998887776", "Código inválido / no encontrado · 0009998887776", null),
}

/**
 * Modal de escáner óptico simulado (`T20` / `US-14`) para búsqueda directa por EAN-13.
 */
@Composable
fun BarcodeScannerDialog(
    onProductScanned: (catalogItemId: String, ean13: String) -> Unit = { _, _ -> },
    onDismiss: () -> Unit,
) {
    var selectedOption by remember { mutableStateOf(LabBarcodeOption.BOOK_CONSERVATION) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(
                    text = "Escáner de Código de Barras (EAN-13)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Apunta al código ISBN/EAN-13 de la publicación o material",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.background,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth().height(88.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(spacing.sm)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "[  ━━━━━ LÁSER ÓPTICO EAN-13 ━━━━━  ]",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = selectedOption.ean13,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }

                Text(text = "Códigos de prueba de laboratorio:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)

                LabBarcodeOption.entries.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedOption = option; errorMessage = null }
                            .padding(vertical = spacing.xxs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = selectedOption == option, onClick = { selectedOption = option; errorMessage = null })
                        Text(text = option.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                errorMessage?.let { error ->
                    Surface(color = MaterialTheme.colorScheme.errorContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                        Text(text = error, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.padding(spacing.sm))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val targetId = selectedOption.catalogItemId
                    if (targetId == null) {
                        errorMessage = "Código EAN-13 (${selectedOption.ean13}) no registrado en el catálogo patrimonial."
                    } else {
                        onProductScanned(targetId, selectedOption.ean13)
                        onDismiss()
                    }
                },
            ) {
                Text(text = "Simular lectura")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}
