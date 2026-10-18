// @pca:start
// @id(feature.catalog.screen)
// @kind(component)
// @limit(lines: 150)
// @contract(composable: CatalogScreen(uiState, cards, query, selectedTab, onTabSelected, onQueryChanged, onFilterClick, onItemClick, onToggleFavorite, onAddToCart, onRetry))
// @relates(feature.catalog.route)
// @relates(feature.catalog.state)
// @relates(core.theme)
// @relates(feature.catalog.itemcard)
// @desc(CatalogScreen stateless con tabs, buscador y tarjetas de ítem)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import cl.duoc.iberomuseos.core.theme.LocalSpacing
import cl.duoc.iberomuseos.features.catalog.ui.components.CatalogStateContent

/** Pestañas del catálogo. */
enum class CatalogTabType(val label: String) {
    COURSES("Cursos"),
    MATERIALS("Materiales"),
    PUBLICATIONS("Publicaciones")
}

/** Modelo de tarjeta ya mapeado para render (proviene de la capa de dominio). */
data class CatalogCardModel(
    val id: String,
    val type: String,
    val title: String,
    val imageUrl: String,
    val metadata: String?,
    val priceLabel: String?,
    val isFavorite: Boolean = false
)

@Composable
fun CatalogSearchBar(
    modifier: Modifier = Modifier,
    query: String,
    onQueryChanged: (String) -> Unit
) {
    OutlinedTextField(
        modifier = modifier.fillMaxWidth(),
        value = query,
        onValueChange = onQueryChanged,
        placeholder = { Text(text = "Buscar en el catálogo...") },
        leadingIcon = {
            Icon(imageVector = Icons.Default.Search, contentDescription = "Buscar en el catálogo")
        },
        singleLine = true,
        shape = MaterialTheme.shapes.medium
    )
}

@Composable
fun CatalogTabs(
    modifier: Modifier = Modifier,
    selectedTab: CatalogTabType,
    onTabSelected: (CatalogTabType) -> Unit
) {
    TabRow(
        modifier = modifier.fillMaxWidth(),
        selectedTabIndex = selectedTab.ordinal,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        CatalogTabType.entries.forEach { tab ->
            Tab(
                selected = tab == selectedTab,
                onClick = { onTabSelected(tab) },
                text = { Text(text = tab.label, style = MaterialTheme.typography.labelLarge) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatalogScreen(
    modifier: Modifier = Modifier,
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
    onRetry: () -> Unit
) {
    val s = LocalSpacing.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = "Catálogo", style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = s.md, vertical = s.sm),
            verticalArrangement = Arrangement.spacedBy(s.md)
        ) {
            CatalogSearchBar(query = query, onQueryChanged = onQueryChanged)
            CatalogTabs(selectedTab = selectedTab, onTabSelected = onTabSelected)
            CatalogStateContent(
                modifier = Modifier.fillMaxSize().weight(1f),
                uiState = uiState,
                cards = cards,
                onFilterClick = onFilterClick,
                onItemClick = onItemClick,
                onToggleFavorite = onToggleFavorite,
                onAddToCart = onAddToCart,
                onRetry = onRetry
            )
        }
    }
}
