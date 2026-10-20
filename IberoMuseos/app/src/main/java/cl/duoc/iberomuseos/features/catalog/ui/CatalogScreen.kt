// @pca:start
// @id(feature.catalog.screen)
// @kind(component)
// @limit(lines: lines: 180)
// @contract(composable: CatalogScreen(uiState, cards, query, selectedTab, onTabSelected, onQueryChanged, onFilterClick, onItemClick, onToggleFavorite, onAddToCart, onRetry, modifier, isCategoryHomeMode, countsByCategory, selectedCategory, onSelectCategory, onShowAllProducts, onBackToCategories, onOpenFavorites, onOpenScanner, hasActiveFilters)
// @relates(feature.catalog.route)
// @relates(feature.catalog.state)
// @relates(core.theme)
// @relates(feature.catalog.itemcard)
// @relates(feature.catalog.statecontent)
// @desc(CatalogScreen stateless sin TopAppBar duplicado, con fila de buscador + Filtro/Favoritos/Escáner vectoriales y flujo de 2 niveles)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.ui.components.CatalogStateContent

enum class CatalogTabType(val label: String) {
    COURSES("Cursos"),
    MATERIALS("Materiales"),
    PUBLICATIONS("Publicaciones")
}

data class CatalogCardModel(
    val id: String,
    val type: String,
    val title: String,
    val imageUrl: String,
    val metadata: String?,
    val priceLabel: String?,
    val isFavorite: Boolean = false,
    val modalityBadge: String = "Virtual · 0 kg"
)

private val BarcodeScannerIcon: ImageVector by lazy {
    ImageVector.Builder("BarcodeScanner", 24.dp, 24.dp, 24f, 24f).apply {
        path(fill = SolidColor(Color.Black)) {
            moveTo(4f, 6f); horizontalLineTo(6f); verticalLineTo(18f); horizontalLineTo(4f); close()
            moveTo(8f, 6f); horizontalLineTo(10f); verticalLineTo(18f); horizontalLineTo(8f); close()
            moveTo(12f, 6f); horizontalLineTo(15f); verticalLineTo(18f); horizontalLineTo(12f); close()
            moveTo(17f, 6f); horizontalLineTo(20f); verticalLineTo(18f); horizontalLineTo(17f); close()
        }
    }.build()
}

@Composable
fun CatalogSearchBar(
    query: String,
    onQueryChanged: (String) -> Unit,
    onFilterClick: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenScanner: () -> Unit,
    hasActiveFilters: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            modifier = Modifier.weight(1f),
            value = query,
            onValueChange = onQueryChanged,
            placeholder = { Text(text = "Buscar cursos y productos...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar en el catálogo") },
            singleLine = true,
            shape = MaterialTheme.shapes.extraLarge
        )
        if (hasActiveFilters) {
            FilledIconButton(onClick = onFilterClick, modifier = Modifier.size(48.dp)) {
                BadgedBox(badge = { Badge() }) {
                    Icon(imageVector = Icons.Default.Build, contentDescription = "Filtros activos del catálogo")
                }
            }
        } else {
            FilledTonalIconButton(onClick = onFilterClick, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = "Filtros del catálogo",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        FilledTonalIconButton(onClick = onOpenFavorites, modifier = Modifier.size(48.dp)) {
            Icon(imageVector = Icons.Default.Favorite, contentDescription = "Mis Favoritos", tint = MaterialTheme.colorScheme.error)
        }
        FilledTonalIconButton(onClick = onOpenScanner, modifier = Modifier.size(48.dp)) {
            Icon(imageVector = BarcodeScannerIcon, contentDescription = "Escáner QR / Código de barras")
        }
    }
}

@Composable
fun CatalogScreen(
    uiState: CatalogUiState,
    cards: List<CatalogCardModel>,
    query: String,
    selectedTab: CatalogTabType,
    onTabSelected: (CatalogTabType) -> Unit,
    onQueryChanged: (String) -> Unit,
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
    onBackToCategories: () -> Unit = {},
    onOpenFavorites: () -> Unit = {},
    onOpenScanner: () -> Unit = {},
    hasActiveFilters: Boolean = false
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = spacing.md, vertical = spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            CatalogSearchBar(query, onQueryChanged, onFilterClick, onOpenFavorites, onOpenScanner, hasActiveFilters)
            CatalogStateContent(
                modifier = Modifier.fillMaxSize().weight(1f),
                uiState = uiState,
                cards = cards,
                isCategoryHomeMode = isCategoryHomeMode,
                countsByCategory = countsByCategory,
                selectedCategory = selectedCategory,
                onSelectCategory = onSelectCategory,
                onShowAllProducts = onShowAllProducts,
                onBackToCategories = onBackToCategories,
                onFilterClick = onFilterClick,
                onItemClick = onItemClick,
                onToggleFavorite = onToggleFavorite,
                onAddToCart = onAddToCart,
                onRetry = onRetry
            )
        }
    }
}
