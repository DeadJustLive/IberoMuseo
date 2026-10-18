// @pca:start
// @id(settings.resetdialog)
// @kind(component)
// @limit(lines: 80)
// @contract(composable: ResetDataDialog(onConfirm, onDismiss, modifier))
// @relates(core.theme)
// @desc(Diálogo de confirmación para restablecer los datos locales de prueba, con acción en color error)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cl.duoc.iberomuseos.R

/**
 * Confirmación de la acción destructiva "Restablecer Datos Locales de Prueba". El botón de
 * confirmar usa el rol `error` del tema; cancelar es la vía segura y siempre está disponible.
 */
@Composable
fun ResetDataDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_reset_dialog_title)) },
        text = { Text(text = stringResource(R.string.settings_reset_dialog_text)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(text = stringResource(R.string.settings_reset_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.settings_reset_dialog_cancel))
            }
        },
    )
}
