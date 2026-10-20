// @pca:start
// @id(feature.catalog.favorites.route)
// @kind(component)
// @limit(lines: 90)
// @contract(composable: FavoritesRoute(onItemClick, onAddToCart, onExploreCatalog, modifier)
// @relates(feature.catalog.favorites.state)
// @relates(feature.catalog.favorites.screen)
// @relates(feature.catalog.sampledata)
// @relates(feature.catalog.model)
// @desc(Route stateful de Mis Favoritos: observa el store compartido de CatalogSampleData y gestiona estados y acciones)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.favorites

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData

@Composable
fun FavoritesRoute(
    modifier: Modifier = Modifier,
    onItemClick: (String) -> Unit = {},
    onAddToCart: (String) -> Unit = {},
    onExploreCatalog: () -> Unit = {}
) {
    val favoriteIds by CatalogSampleData.favoriteIds.collectAsStateWithLifecycle()
    var simulatedError by remember { mutableStateOf<String?>(null) }

    val favoriteProducts = remember(favoriteIds) {
        CatalogSampleData.allProducts.filter { it.id in favoriteIds }
    }

    val uiState: FavoritesUiState = when {
        simulatedError != null -> FavoritesUiState.Error(simulatedError.orEmpty())
        favoriteProducts.isEmpty() -> FavoritesUiState.Empty
        else -> FavoritesUiState.Success(items = favoriteProducts)
    }

    FavoritesScreen(
        modifier = modifier,
        uiState = uiState,
        onItemClick = onItemClick,
        onAddToCart = onAddToCart,
        onRemoveFavorite = { id -> CatalogSampleData.removeFavorite(id) },
        onExploreCatalog = onExploreCatalog,
        onRetry = { simulatedError = null }
    )
}
