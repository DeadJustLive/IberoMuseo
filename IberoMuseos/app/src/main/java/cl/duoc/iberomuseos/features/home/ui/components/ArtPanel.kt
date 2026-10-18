// @pca:start
// @id(home.artpanel)
// @kind(component)
// @limit(lines: 200)
// @contract(composable: ArtPanel(panel, onClick, panelHeight, modifier, compact))
// @relates(home.models)
// @relates(core.theme)
// @desc(Panel reutilizable con imagen de obra, overlay degradado, kicker, título, subtítulo y fila CTA, accesible y clickable)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.home.model.HomePanel
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.allowHardware
import coil3.size.Size

/**
 * Panel reutilizable del Home: imagen de obra con overlay cinemático, kicker, título y subtítulo.
 *
 * La imagen de fondo es decorativa (`contentDescription = null`); el panel completo es un único
 * objetivo táctil con [HomePanel.onClickLabel] como etiqueta de acción accesible. Si la imagen no
 * carga, Coil pinta el color de tema `surfaceVariant` y el panel sigue siendo legible.
 */
@Composable
fun ArtPanel(
    panel: HomePanel,
    onClick: () -> Unit,
    panelHeight: Dp,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val fallbackColor = MaterialTheme.colorScheme.surfaceVariant
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(panelHeight)
            .clip(MaterialTheme.shapes.large)
            .clickable(onClickLabel = panel.onClickLabel) { onClick() }
            .semantics { contentDescription = panel.onClickLabel },
    ) {
        val density = LocalDensity.current
        val context = LocalContext.current
        val widthPx = remember(panelHeight) {
            with(density) { (panelHeight * 1.5f).toPx().toInt().coerceAtLeast(1) }
        }
        val heightPx = remember(panelHeight) {
            with(density) { panelHeight.roundToPx() }
        }
        val imageRequest = remember(panel.imageUrl, widthPx, heightPx) {
            ImageRequest.Builder(context)
                .data(panel.imageUrl)
                .size(widthPx, heightPx)
                .allowHardware(false)
                .build()
        }
        AsyncImage(
            model = imageRequest,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = ColorPainter(fallbackColor),
            error = ColorPainter(fallbackColor),
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.scrim.copy(alpha = 0.9f),
                        ),
                    ),
                ),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(if (compact) spacing.sm else spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.xxs),
        ) {
            KickerChip(text = panel.kicker)
            Text(
                text = panel.title,
                style = if (compact) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.titleLarge
                },
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = panel.subtitle,
                style = if (compact) {
                    MaterialTheme.typography.labelSmall
                } else {
                    MaterialTheme.typography.bodySmall
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (compact) 2 else 3,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.xxs),
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(
                    text = panel.cta,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

/** Etiqueta superior del panel (kicker). Usa `scrim` translúcido para legibilidad sobre la obra. */
@Composable
private fun KickerChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
        )
    }
}
