// @pca:start
// @id(feature.catalog.itemcard)
// @kind(component)
// @limit(lines: 165)
// @contract(composable: CatalogItemCard(id, type, title, imageUrl, metadata, priceLabel, modalityBadge, emoji, isFavorite, onItemClick, onToggleFavorite, onAddToCart, modifier)
// @relates(feature.catalog.screen)
// @relates(core.theme)
// @desc(Tarjeta de ítem para la grilla de 2 columnas con badge de modalidad/peso, corazón de favoritos, precio y botón +)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.core.theme.spacing
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun CatalogItemCard(
    id: String,
    type: String,
    title: String,
    imageUrl: String,
    modifier: Modifier = Modifier,
    metadata: String? = null,
    priceLabel: String? = null,
    modalityBadge: String = "💻 Virtual · 0 kg",
    emoji: String = "🏛️",
    isFavorite: Boolean = false,
    onItemClick: (id: String, type: String) -> Unit = { _, _ -> },
    onToggleFavorite: (id: String, type: String) -> Unit = { _, _ -> },
    onAddToCart: (id: String, type: String) -> Unit = { _, _ -> }
) {
    Surface(
        modifier = modifier.fillMaxWidth().clip(MaterialTheme.shapes.large),
        color = MaterialTheme.colorScheme.surface,
        onClick = { onItemClick(id, type) },
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().height(112.dp), contentAlignment = Alignment.Center) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surfaceVariant) {}
                Text(text = emoji, style = MaterialTheme.typography.headlineLarge)
                if (imageUrl.isNotEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current).data(imageUrl).crossfade(true).build(),
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(spacing.xs),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.85f)
                ) {
                    Text(
                        text = modalityBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                        modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs)
                    )
                }
                IconButton(onClick = { onToggleFavorite(id, type) }, modifier = Modifier.align(Alignment.TopEnd).size(40.dp)) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                        tint = if (isFavorite) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Column(modifier = Modifier.fillMaxWidth().padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, maxLines = 2, minLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
                metadata?.takeIf { it.isNotEmpty() }?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = spacing.xxs),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = priceLabel.orEmpty(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    FilledTonalIconButton(onClick = { onAddToCart(id, type) }, modifier = Modifier.size(36.dp)) {
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Añadir al carrito")
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CatalogItemCardPreview() {
    IberoMuseosTheme {
        CatalogItemCard(id = "course-001", type = "COURSES", title = "Curso: Museografía Contemporánea", imageUrl = "", metadata = "40 horas · Certificado", priceLabel = "$45.000")
    }
}
