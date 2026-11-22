// @pca:start
// @id(home.artworkdetaildialog)
// @kind(component)
// @limit(lines: 120)
// @contract(composable: ArtworkDetailDialog(artwork, onDismiss))
// @relates(home.uistate)
// @relates(core.theme)
// @desc(Modal de ficha museológica con detalle completo de obra destacada del Art Institute of Chicago)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.home.ui.ExternalArtworkUi
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun ArtworkDetailDialog(
    artwork: ExternalArtworkUi,
    onDismiss: () -> Unit,
) {
    val fallback = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = artwork.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(artwork.fullImageUrl ?: artwork.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = artwork.title,
                    placeholder = fallback,
                    error = fallback,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(MaterialTheme.shapes.medium),
                )
                Text(
                    text = artwork.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                ArtworkMetaRow("Fecha", artwork.dateDisplay)
                ArtworkMetaRow("Técnica / Medio", artwork.medium)
                ArtworkMetaRow("Origen", artwork.origin)
                ArtworkMetaRow("Departamento", artwork.department)
                ArtworkMetaRow("Dimensiones", artwork.dimensions)
                ArtworkMetaRow("Colección", artwork.creditLine)
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Cerrar")
            }
        },
    )
}

@Composable
private fun ArtworkMetaRow(label: String, value: String?) {
    if (value.isNullOrBlank()) return
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
