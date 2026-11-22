// @pca:start
// @id(feature.checkout.flowtestcardsbottomsheet)
// @kind(component)
// @limit(lines: 145)
// @contract(composable: FlowTestCardsBottomSheet(onDismiss))
// @relates(feature.checkout.flowtestcredentials)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(ModalBottomSheet con credenciales de prueba Flow.cl Chile y copia rápida al portapapeles)
// @pca:end
package cl.duoc.iberomuseos.features.checkout.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.checkout.model.FlowTestCredentials
import cl.duoc.iberomuseos.features.checkout.model.FlowTestField

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FlowTestCardsBottomSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val clipboard = LocalClipboardManager.current
    var copiedMessage by remember { mutableStateOf<String?>(null) }

    fun copyField(field: FlowTestField) {
        clipboard.setText(AnnotatedString(field.copyValue))
        copiedMessage = "Copiado ${field.label}: ${field.copyValue}"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.md)
                .padding(bottom = spacing.lg),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Icon(
                        imageVector = MuseoIcons.ShieldLock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Credenciales Flow Chile",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text("Cerrar")
                }
            }

            copiedMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            CredentialSection(
                title = "Tarjeta de Crédito (Chile)",
                fields = FlowTestCredentials.chileCreditCard,
                onCopy = ::copyField,
            )
            CredentialSection(
                title = "Simulación de Banco (Paso adicional)",
                fields = FlowTestCredentials.chileBankSimulation,
                onCopy = ::copyField,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CredentialSection(
    title: String,
    fields: List<FlowTestField>,
    onCopy: (FlowTestField) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                fields.forEach { field ->
                    AssistChip(
                        onClick = { onCopy(field) },
                        label = { Text("${field.label}: ${field.displayValue}") },
                    )
                }
            }
        }
    }
}
