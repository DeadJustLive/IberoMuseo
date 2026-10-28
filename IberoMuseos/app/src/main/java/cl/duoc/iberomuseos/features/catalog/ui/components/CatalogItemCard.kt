// @pca:start
// @id(feature.catalog.itemcard)
// @kind(component)
// @limit(lines: 165)
// @contract(composable: CatalogItemCard(id, type, title, imageUrl, metadata, priceLabel, modalityBadge, isFavorite, onItemClick, onToggleFavorite, onAddToCart, modifier)
// @relates(feature.catalog.screen)
// @relates(core.theme)
// @desc(Tarjeta de ítem para la grilla de 2 columnas con fotografía real por URL, badge vectorial de modalidad/peso, favoritos, precio y botón +)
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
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
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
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
    modalityBadge: String = "Virtual · 0 kg",
    isFavorite: Boolean = false,
    onItemClick: (id: String, type: String) -> Unit = { _, _ -> },
    onToggleFavorite: (id: String, type: String) -> Unit = { _, _ -> },
    onAddToCart: (id: String, type: String) -> Unit = { _, _ -> }
) {
    val fallback = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    val isVirtual = modalityBadge.startsWith("Virtual", ignoreCase = true)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .semantics(mergeDescendants = true) {
                contentDescription = "$title, $modalityBadge, precio ${priceLabel ?: "consultar"}"
            },
        color = MaterialTheme.colorScheme.surface,
        onClick = { onItemClick(id, type) },
        tonalElevation = 2.dp,
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().height(112.dp), contentAlignment = Alignment.Center) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current).data(imageUrl).crossfade(true).build(),
                    contentDescription = null,
                    placeholder = fallback,
                    error = fallback,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(spacing.xs),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xxs)
                    ) {
                        Icon(
                            imageVector = if (isVirtual) Icons.Default.Info else Icons.Default.Place,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.inverseOnSurface,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(text = modalityBadge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.inverseOnSurface)
                    }
                }
                IconButton(
                    onClick = { onToggleFavorite(id, type) },
                    modifier = Modifier.align(Alignment.TopEnd).size(40.dp).semantics {
                        stateDescription = if (isFavorite) "Guardado en favoritos" else "No guardado en favoritos"
                    }
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar $title de favoritos" else "Guardar $title en favoritos",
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
                        Icon(imageVector = Icons.Filled.Add, contentDescription = "Añadir $title al carrito")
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
        CatalogItemCard(
            id = "course-001", type = "COURSES", title = "Curso: Museografía Contemporánea",
            imageUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?auto=format&fit=crop&w=900&q=80",
            metadata = "40 horas · Certificado", priceLabel = "$45.000"
        )
    }
}
