// @pca:start
// @id(settings.group)
// @kind(component)
// @limit(lines: 80)
// @contract(composable: SettingsGroup(title, modifier, content); SettingsDivider(modifier))
// @relates(core.theme)
// @desc(Contenedor de grupo de ajustes con título y divisor sutil reutilizable entre filas)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing

private val GROUP_BORDER_WIDTH = 1.dp

/**
 * Grupo de ajustes: título en mayúsculas (`labelMedium`, `primary`) sobre una tarjeta `surface` con
 * borde sutil que agrupa las filas. El contenido lo aporta [content]; las filas se separan con
 * [SettingsDivider], que se omite en la última.
 */
@Composable
fun SettingsGroup(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Text(
            text = title.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = spacing.xxs),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(GROUP_BORDER_WIDTH, MaterialTheme.colorScheme.outlineVariant),
            content = { Column(content = content) },
        )
    }
}

/** Divisor sutil entre filas del mismo grupo; la última fila no lo lleva (lo decide el grupo). */
@Composable
fun SettingsDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier = modifier, color = MaterialTheme.colorScheme.outlineVariant)
}
