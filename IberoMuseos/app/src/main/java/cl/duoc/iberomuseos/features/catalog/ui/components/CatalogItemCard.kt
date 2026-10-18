// @pca:start
// @id(feature.catalog.itemcard)
// @kind(component)
// @limit(lines: 110)
// @contract(composable: CatalogItemCard(id, type, title, imageUrl, metadata, priceLabel, isFavorite, onItemClick, onToggleFavorite, onAddToCart, modifier))
// @relates(feature.catalog.screen)
// @relates(core.theme)
// @desc(Tarjeta de ítem catálogo)
// @pca:end

package cl.duoc.iberomuseos.features.catalog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.core.theme.LocalSpacing
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun CatalogItemCard(
    modifier: Modifier = Modifier,
    id: String,
    type: String,
    title: String,
    imageUrl: String,
    metadata: String? = null,
    priceLabel: String? = null,
    isFavorite: Boolean = false,
    onItemClick: (id: String, type: String) -> Unit = { _, _ -> },
    onToggleFavorite: (id: String, type: String) -> Unit = { _, _ -> },
    onAddToCart: (id: String, type: String) -> Unit = { _, _ -> }
) {
    val s = LocalSpacing.current
    Surface(
        modifier = modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium),
        color = MaterialTheme.colorScheme.surface,
        onClick = { onItemClick(id, type) },
        tonalElevation = 1.dp,
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(s.sm),
            horizontalArrangement = Arrangement.spacedBy(s.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(imageUrl.ifEmpty { null })
                    .crossfade(true)
                    .build(),
                contentDescription = title,
                modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.small),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(s.xs)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                metadata?.takeIf { it.isNotEmpty() }?.let {
                    Text(text = it, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                priceLabel?.takeIf { it.isNotEmpty() }?.let {
                    Text(text = it, style = MaterialTheme.typography.labelLarge)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(s.xs)) {
                IconButton(onClick = { onToggleFavorite(id, type) }) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (isFavorite) "Quitar de favoritos" else "Agregar a favoritos",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(onClick = { onAddToCart(id, type) }) {
                    Icon(imageVector = Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(text = "Añadir", style = MaterialTheme.typography.labelMedium)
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
            id = "course-001",
            type = "COURSES",
            title = "Museología y Curaduría",
            imageUrl = "",
            metadata = "Intermedio • 40 h",
            priceLabel = "$150.000"
        )
    }
}
