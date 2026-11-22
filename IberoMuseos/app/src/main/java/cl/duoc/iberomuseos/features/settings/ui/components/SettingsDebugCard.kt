// @pca:start
// @id(settings.debugcard)
// @kind(component)
// @limit(lines: 115)
// @contract(composable: SettingsDebugCard(onOpenDebugPanel, modifier)
// @relates(core.theme)
// @desc(Tarjeta del modo simulación y pruebas visible solo en builds DEBUG, con acceso al panel de US-17)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing

private val DEBUG_BORDER_WIDTH = 1.dp
private val DEBUG_ICON_SIZE = 20.dp

/**
 * Tarjeta de herramientas académicas (US-17). El mockup usa un amarillo de aviso que no existe en
 * la paleta de marca, así que se traduce a tokens del tema: `secondaryContainer` /
 * `onSecondaryContainer` con borde `outline`. El ícono 🐛 del mockup se aproxima con
 * [Icons.Filled.Warning] (el set de íconos es el reducido y se afina en T21).
 *
 * Solo el llamador decide cuándo mostrarla; [SettingsScreen] lo hace cuando `isDebugBuild` es `true`.
 */
@Composable
fun SettingsDebugCard(
    onOpenDebugPanel: () -> Unit,
    onOpenBackendDiagnostics: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.secondaryContainer,
        border = BorderStroke(DEBUG_BORDER_WIDTH, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    // Decorativo: el título adyacente identifica la tarjeta.
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.size(DEBUG_ICON_SIZE),
                )
                Text(
                    text = stringResource(R.string.settings_debug_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            Text(
                text = stringResource(R.string.settings_debug_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            Button(
                onClick = onOpenDebugPanel,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = stringResource(R.string.settings_debug_open))
            }
            OutlinedButton(
                onClick = onOpenBackendDiagnostics,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(text = "Diagnóstico de Microservicios (Backend)")
            }
        }
    }
}
