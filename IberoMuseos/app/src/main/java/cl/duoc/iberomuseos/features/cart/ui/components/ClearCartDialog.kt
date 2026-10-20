// @pca:start
// @id(feature.cart.cleardialog)
// @kind(component)
// @limit(lines: 80)
// @contract(composable: ClearCartDialog(onConfirm, onDismiss, modifier)
// @relates(core.theme)
// @desc(Diálogo de confirmación para vaciar el carrito con acción destructiva en color error)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui.components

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
 * Diálogo de confirmación antes de vaciar el carrito completo (acción destructiva en `error`).
 */
@Composable
fun ClearCartDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.cart_clear_dialog_title)) },
        text = { Text(text = stringResource(R.string.cart_clear_dialog_text)) },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Text(text = stringResource(R.string.cart_clear_dialog_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.cart_clear_dialog_cancel))
            }
        },
    )
}
