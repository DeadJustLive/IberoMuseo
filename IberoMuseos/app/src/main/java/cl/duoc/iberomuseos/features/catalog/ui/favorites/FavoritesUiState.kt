// @pca:start
// @id(feature.catalog.favorites.state)
// @kind(model)
// @limit(lines: 45)
// @contract(states: Loading, Success(items)
// @relates(feature.catalog.favorites.screen)
// @relates(feature.catalog.favorites.route)
// @relates(feature.catalog.model)
// @desc(UiState de Mis Favoritos / Wishlist con los 4 estados explícitos: Loading, Success, Empty y Error)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.favorites

import cl.duoc.iberomuseos.features.catalog.model.CatalogProduct

/** Estados UI explícitos para Mis Favoritos / Wishlist (US-04, T10-02). */
sealed interface FavoritesUiState {
    data object Loading : FavoritesUiState

    data class Success(val items: List<CatalogProduct>) : FavoritesUiState

    data object Empty : FavoritesUiState

    data class Error(val message: String) : FavoritesUiState
}
