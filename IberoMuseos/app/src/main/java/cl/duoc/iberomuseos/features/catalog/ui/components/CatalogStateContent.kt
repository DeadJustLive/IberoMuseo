// @pca:start
// @id(feature.catalog.statecontent)
// @kind(component)
// @limit(lines: 120)
// @contract(composable: CatalogStateContent(uiState, cards, onFilterClick, onItemClick, onToggleFavorite, onAddToCart, onRetry, modifier))
// @relates(feature.catalog.screen)
// @relates(feature.catalog.state)
// @relates(feature.catalog.itemcard)
// @relates(core.theme)
// @desc(Render de estados del catálogo (carga, vacío, error, lista de tarjetas))
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import cl.duoc.iberomuseos.core.theme.LocalSpacing
import cl.duoc.iberomuseos.features.catalog.ui.CatalogCardModel
import cl.duoc.iberomuseos.features.catalog.ui.CatalogUiState

@Composable
fun CatalogStateContent(
    modifier: Modifier = Modifier,
    uiState: CatalogUiState,
    cards: List<CatalogCardModel>,
    onFilterClick: () -> Unit,
    onItemClick: (id: String, type: String) -> Unit,
    onToggleFavorite: (id: String, type: String) -> Unit,
    onAddToCart: (id: String, type: String) -> Unit,
    onRetry: () -> Unit
) {
    val s = LocalSpacing.current
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        when (uiState) {
            is CatalogUiState.Loading -> CircularProgressIndicator()
            is CatalogUiState.Error -> CatalogMessage(
                message = uiState.message.ifEmpty { "Ha ocurrido un error al cargar el catálogo" },
                actionLabel = "Reintentar",
                onAction = onRetry
            )
            is CatalogUiState.Empty -> CatalogMessage(
                message = "No hay elementos para mostrar",
                actionLabel = "Filtros",
                onAction = onFilterClick
            )
            is CatalogUiState.Success -> {
                if (cards.isEmpty()) {
                    CatalogMessage(
                        message = "No encontramos elementos que coincidan con tu búsqueda",
                        actionLabel = "Filtros",
                        onAction = onFilterClick
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = s.sm),
                        verticalArrangement = Arrangement.spacedBy(s.sm)
                    ) {
                        items(items = cards, key = { it.id }) { card ->
                            CatalogItemCard(
                                id = card.id,
                                type = card.type,
                                title = card.title,
                                imageUrl = card.imageUrl,
                                metadata = card.metadata,
                                priceLabel = card.priceLabel,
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

@Composable
private fun CatalogMessage(message: String, actionLabel: String, onAction: () -> Unit) {
    val s = LocalSpacing.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(s.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(s.md)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Button(onClick = onAction) { Text(text = actionLabel) }
    }
}
