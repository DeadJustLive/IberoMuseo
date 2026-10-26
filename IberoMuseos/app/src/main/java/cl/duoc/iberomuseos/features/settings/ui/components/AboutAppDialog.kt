// @pca:start
// @id(settings.aboutdialog)
// @kind(component)
// @limit(lines: 120)
// @contract(composable: AboutAppDialog(appVersion, buildLabel, isDebug, onDismiss, modifier))
// @relates(core.theme)
// @desc(Diálogo modal Acerca de la Aplicación con versión, build, autoría institucional y licencia)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
fun AboutAppDialog(
    appVersion: String,
    buildLabel: String,
    isDebug: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val buildType = if (isDebug) "DEBUG (Evaluación Docente)" else "RELEASE"

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_about_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(
                    text = "IberoMuseos Mobile",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Versión $appVersion ($buildLabel) · $buildType",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "Desarrollado para el Museo de los Museos en colaboración con Duoc UC CITT (Centro de Innovación y Transferencia Tecnológica).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Plataforma de preservación cultural, catálogo patrimonial y simulación logística de envíos para Iberoamérica.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Licencia de Uso Académico y Docente · DSY1105. Todos los derechos reservados.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline,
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
