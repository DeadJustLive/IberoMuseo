// @pca:start
// @id(feature.catalog.route)
// @kind(component)
// @limit(lines: 90)
// @relates(feature.catalog.state)
// @relates(feature.catalog.viewmodel)
// @relates(feature.catalog.screen)
// @relates(feature.catalog.model)
// @desc(Route stateful del Catálogo: conecta ViewModel con Screen y mapea dominio a tarjetas)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.catalog.viewmodel.CatalogViewModel

@Composable
fun CatalogRoute(
    viewModel: CatalogViewModel = viewModel(),
    onItemClick: (id: String, type: String) -> Unit = { _, _ -> },
    onToggleFavorite: (id: String, type: String) -> Unit = { _, _ -> },
    onAddToCart: (id: String, type: String) -> Unit = { _, _ -> }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(CatalogTabType.COURSES) }

    val cards = remember(uiState, selectedTab, query) {
        mapToCards(uiState = uiState, tab = selectedTab, query = query)
    }

    CatalogScreen(
        uiState = uiState,
        cards = cards,
        query = query,
        selectedTab = selectedTab,
        onTabSelected = { selectedTab = it },
        onQueryChanged = { query = it },
        onFilterClick = {},
        onItemClick = onItemClick,
        onToggleFavorite = onToggleFavorite,
        onAddToCart = onAddToCart,
        onRetry = { viewModel.retry() }
    )
}

/** Transforma el estado de dominio en tarjetas de render, filtrando por pestaña y búsqueda. */
private fun mapToCards(
    uiState: CatalogUiState,
    tab: CatalogTabType,
    query: String
): List<CatalogCardModel> {
    val success = uiState as? CatalogUiState.Success ?: return emptyList()
    val matches: (String) -> Boolean = { it.contains(query, ignoreCase = true) }
    return when (tab) {
        CatalogTabType.COURSES -> success.courses
            .filter { matches(it.title) }
            .map { CatalogCardModel(it.id, tab.name, it.title, it.imageUrl, "${it.level} • ${it.durationHours} h", formatPrice(it.price)) }
        CatalogTabType.MATERIALS -> success.materials
            .filter { matches(it.title) }
            .map { CatalogCardModel(it.id, tab.name, it.title, it.imageUrl, "${it.category} • ${it.stock} uds.", formatPrice(it.price)) }
        CatalogTabType.PUBLICATIONS -> success.publications
            .filter { matches(it.title) }
            .map { CatalogCardModel(it.id, tab.name, it.title, it.imageUrl, it.author, formatPrice(it.price)) }
    }
}

/** Formatea precio simple en pesos chilenos sin depender de locale (evita I/O de ICU). */
private fun formatPrice(value: Double): String {
    val whole = value.toLong().toString()
    val grouped = whole.reversed().chunked(3).joinToString(".").reversed()
    return "\$$grouped"
}
