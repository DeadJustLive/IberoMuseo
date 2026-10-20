// @pca:start
// @id(feature.catalog.statecontent)
// @kind(component)
// @limit(lines: 170)
// @contract(composable: CatalogStateContent(uiState, cards, isCategoryHomeMode, countsByCategory, selectedCategory, onSelectCategory, onShowAllProducts, onBackToCategories, onFilterClick, onItemClick, onToggleFavorite, onAddToCart, onRetry, modifier)
// @relates(feature.catalog.screen)
// @relates(feature.catalog.state)
// @relates(feature.catalog.itemcard)
// @relates(feature.catalog.categorygrid)
// @relates(core.theme)
// @desc(Render de estados del catálogo: Loading, Error, Empty, Home de Categorías 2x2 y Grilla 2 columnas con iconos vectoriales)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.ui.CatalogCardModel
import cl.duoc.iberomuseos.features.catalog.ui.CatalogUiState

@Composable
fun CatalogStateContent(
    uiState: CatalogUiState,
    cards: List<CatalogCardModel>,
    onFilterClick: () -> Unit,
    onItemClick: (id: String, type: String) -> Unit,
    onToggleFavorite: (id: String, type: String) -> Unit,
    onAddToCart: (id: String, type: String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    isCategoryHomeMode: Boolean = false,
    countsByCategory: Map<CatalogCategory, Int> = emptyMap(),
    selectedCategory: CatalogCategory? = null,
    onSelectCategory: (CatalogCategory?) -> Unit = {},
    onShowAllProducts: () -> Unit = {},
    onBackToCategories: () -> Unit = {}
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when (uiState) {
            is CatalogUiState.Loading -> Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                CircularProgressIndicator()
                Text("Consultando catálogo museográfico...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            is CatalogUiState.Error -> CatalogMessage(
                title = "Error al cargar el catálogo",
                message = uiState.message.ifEmpty { "Ha ocurrido un error al cargar el catálogo" },
                actionLabel = "Reintentar conexión",
                onAction = onRetry,
                isError = true
            )
            is CatalogUiState.Empty -> CatalogMessage(
                title = "Catálogo vacío",
                message = "No hay elementos registrados para mostrar.",
                actionLabel = "Ajustar filtros",
                onAction = onFilterClick
            )
            is CatalogUiState.Success -> {
                if (isCategoryHomeMode) {
                    CatalogCategoryHomeContent(
                        countsByCategory = countsByCategory,
                        onSelectCategory = { onSelectCategory(it) },
                        onShowAll = onShowAllProducts
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        CatalogCategoryMiniStrip(
                            selectedCategory = selectedCategory,
                            onSelectCategory = onSelectCategory,
                            onBackToCategories = onBackToCategories
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(selectedCategory?.title ?: "Todos los ítems", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                            Text("${cards.size} resultados", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                        if (cards.isEmpty()) {
                            CatalogMessage(
                                title = "Sin coincidencias",
                                message = "No encontramos cursos o productos que coincidan con tu búsqueda o filtros.",
                                actionLabel = "Limpiar o ajustar filtros",
                                onAction = onFilterClick
                            )
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(2),
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = spacing.xs),
                                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                                verticalArrangement = Arrangement.spacedBy(spacing.sm)
                            ) {
                                items(items = cards, key = { it.id }) { card ->
                                    CatalogItemCard(
                                        id = card.id,
                                        type = card.type,
                                        title = card.title,
                                        imageUrl = card.imageUrl,
                                        metadata = card.metadata,
                                        priceLabel = card.priceLabel,
                                        modalityBadge = card.modalityBadge,
                                        isFavorite = card.isFavorite,
                                        onItemClick = onItemClick,
                                        onToggleFavorite = onToggleFavorite,
                                        onAddToCart = onAddToCart
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatalogMessage(title: String, message: String, actionLabel: String, onAction: () -> Unit, isError: Boolean = false) {
    Column(modifier = Modifier.fillMaxWidth().padding(spacing.md), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Icon(
            imageVector = if (isError) Icons.Default.Warning else Icons.Default.Info,
            contentDescription = null,
            tint = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
        )
        Text(text = title, style = MaterialTheme.typography.titleMedium, color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground)
        Text(text = message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (isError) {
            OutlinedButton(onClick = onAction) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp).padding(end = spacing.xxs))
                Text(actionLabel)
            }
        } else {
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}
