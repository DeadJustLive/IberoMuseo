// @pca:start
// @id(settings.privacydialog)
// @kind(component)
// @limit(lines: 120)
// @contract(composable: PrivacyPolicyDialog(onDismiss, modifier))
// @relates(core.theme)
// @desc(Diálogo modal informativo sobre privacidad, protección de datos y cumplimiento Leyes 21.719 y 19.628)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_privacy_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(
                    text = "Marco Normativo: Leyes N.º 21.719 y N.º 19.628",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "IberoMuseos es una plataforma académica desarrollada con fines de investigación y docencia por Duoc UC CITT en colaboración con el Museo de los Museos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "1. Datos 100% Sintéticos: Los nombres de usuario, correos, catálogos y direcciones mostrados en este sistema corresponden exclusivamente a registros ficticios de laboratorio.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "2. Cero Almacenamiento Financiero: No se registran números de tarjetas de crédito o débito reales, claves de banco ni transferencias de dinero reales.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "3. Persistencia Local Controlada: La información se conserva únicamente en la base de datos Room SQLite de este dispositivo y puede ser eliminada mediante la opción Restablecer Datos.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.settings_btn_close))
            }
        },
    )
}
