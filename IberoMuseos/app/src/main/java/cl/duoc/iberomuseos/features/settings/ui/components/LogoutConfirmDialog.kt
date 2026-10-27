// @pca:start
// @id(settings.logoutdialog)
// @kind(component)
// @limit(lines: 80)
// @contract(composable: LogoutConfirmDialog(onConfirm, onDismiss, modifier)
// @relates(core.theme)
// @desc(Diálogo de confirmación para cerrar la sesión activa y retornar a la pantalla de autenticación)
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
 * Diálogo de confirmación defensivo para cerrar sesión (`T-SETTINGS-03`).
 */
@Composable
fun LogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_logout_dialog_title)) },
        text = { Text(text = stringResource(R.string.settings_logout_dialog_text)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(text = stringResource(R.string.settings_logout_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.settings_logout_dialog_cancel))
            }
        },
    )
}
