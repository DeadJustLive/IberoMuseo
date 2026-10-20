// @pca:start
// @id(feature.catalog.favorites.screen)
// @kind(component)
// @limit(lines: 175)
// @contract(composable: FavoritesScreen(uiState, onItemClick, onAddToCart, onRemoveFavorite, onExploreCatalog, onRetry, modifier)
// @relates(feature.catalog.favorites.state)
// @relates(feature.catalog.favorites.route)
// @relates(feature.catalog.model)
// @relates(core.theme)
// @desc(Pantalla stateless de Mis Favoritos: lista de tarjetas con ❤️, Añadir al carrito, Quitar y estados Empty/Loading/Error)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.favorites

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.model.CatalogProduct
import cl.duoc.iberomuseos.features.catalog.model.formatClpPrice

@Composable
fun FavoritesScreen(
    uiState: FavoritesUiState,
    onItemClick: (String) -> Unit,
    onAddToCart: (String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
    onExploreCatalog: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when (uiState) {
                is FavoritesUiState.Loading -> Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    CircularProgressIndicator()
                    Text("Cargando tus favoritos guardados...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                is FavoritesUiState.Empty -> Column(
                    modifier = Modifier.fillMaxWidth().padding(spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Text(text = "🤍", style = MaterialTheme.typography.displaySmall)
                    Text("Tu lista de favoritos está vacía", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Marca con ❤️ los cursos o materiales del catálogo para guardarlos y revisarlos más tarde.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onExploreCatalog, modifier = Modifier.fillMaxWidth()) {
                        Text("Explorar catálogo")
                    }
                }
                is FavoritesUiState.Error -> Column(
                    modifier = Modifier.fillMaxWidth().padding(spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    Text(text = "⚠️", style = MaterialTheme.typography.displaySmall)
                    Text("No pudimos leer tu lista de favoritos", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                    Text(text = uiState.message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) {
                        Text("🔄 Reintentar")
                    }
                }
                is FavoritesUiState.Success -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(spacing.md),
                    verticalArrangement = Arrangement.spacedBy(spacing.sm)
                ) {
                    items(items = uiState.items, key = { it.id }) { product ->
                        FavoriteItemCard(
                            product = product,
                            onItemClick = { onItemClick(product.id) },
                            onAddToCart = { onAddToCart(product.id) },
                            onRemoveFavorite = { onRemoveFavorite(product.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteItemCard(
    product: CatalogProduct,
    onItemClick: () -> Unit,
    onAddToCart: () -> Unit,
    onRemoveFavorite: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onItemClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Surface(modifier = Modifier.size(56.dp), shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Box(contentAlignment = Alignment.Center) { Text(text = product.emoji, style = MaterialTheme.typography.headlineSmall) }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Text(text = product.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    Surface(shape = MaterialTheme.shapes.extraSmall, color = MaterialTheme.colorScheme.secondaryContainer) {
                        Text(text = product.modalityBadge, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs))
                    }
                    Text(text = "${formatClpPrice(product.price)} CLP", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onRemoveFavorite) {
                    Icon(imageVector = Icons.Filled.Favorite, contentDescription = "Quitar de favoritos", tint = MaterialTheme.colorScheme.error)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onAddToCart, modifier = Modifier.weight(1f)) { Text("🛒 Añadir al carrito") }
                TextButton(onClick = onRemoveFavorite) { Text("Quitar") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun FavoritesScreenSuccessPreview() {
    IberoMuseosTheme {
        FavoritesScreen(uiState = FavoritesUiState.Success(CatalogSampleData.allProducts.take(2)), onItemClick = {}, onAddToCart = {}, onRemoveFavorite = {}, onExploreCatalog = {}, onRetry = {})
    }
}
