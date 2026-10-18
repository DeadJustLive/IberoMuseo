// @pca:start
// @id(settings.row)
// @kind(component)
// @limit(lines: 135)
// @contract(composable: SettingsRow(icon, title, description, modifier, trailing, onClick); SettingsRowValue(text, modifier, color))
// @relates(core.theme)
// @desc(Fila reutilizable de ajustes con ícono, título, descripción, valor y click opcional)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing

private val ROW_ICON_BADGE_SIZE = 36.dp
private val ROW_ICON_SIZE = 18.dp
private val ROW_CHEVRON_SIZE = 20.dp

/**
 * Fila reutilizable de un grupo de ajustes.
 *
 * Si [onClick] es `null` la fila es informativa: no responde al toque ni dibuja onda (sin ripple).
 * Cuando hay [onClick] se añade la flecha de avance. El slot [trailing] permite un control o un
 * valor propio (p. ej. un `Switch`); la fila puede seguir siendo conmutable desde [modifier].
 */
@Composable
fun SettingsRow(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = spacing.md, vertical = spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(spacing.sm),
    ) {
        RowIconBadge(icon = icon)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        trailing?.invoke()
        if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                // Decorativo: el título de la fila ya describe la acción disponible.
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(ROW_CHEVRON_SIZE),
            )
        }
    }
}

/** Valor de texto de una fila (p. ej. "Sincronizar" o "Métrico (kg / cm)"). */
@Composable
fun SettingsRowValue(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = color,
        modifier = modifier,
    )
}

/** Contenedor cuadrado del ícono de la fila: fondo `surfaceVariant` y esquina `small`. */
@Composable
private fun RowIconBadge(icon: ImageVector, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(ROW_ICON_BADGE_SIZE)
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            // Decorativo: el texto adyacente comunica el significado de la fila.
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(ROW_ICON_SIZE),
        )
    }
}
