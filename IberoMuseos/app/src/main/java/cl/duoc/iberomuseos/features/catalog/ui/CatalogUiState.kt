// @pca:start
// @id(feature.catalog.state)
// @kind(model)
// @limit(lines: 65)
// @contract(states: Loading, Success, Empty, Error)
// @relates(feature.catalog.model)
// @relates(feature.catalog.route)
// @relates(feature.catalog.viewmodel)
// @desc(UiState del feature Catálogo con 4 estados explícitos y soporte para vista de 2 niveles: Home de Categorías 2x2 y Grilla 2 columnas)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui

import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.model.CatalogCourse
import cl.duoc.iberomuseos.features.catalog.model.CatalogMaterial
import cl.duoc.iberomuseos.features.catalog.model.CatalogProduct
import cl.duoc.iberomuseos.features.catalog.model.CatalogPublication

/** Estados UI explícitos para la pantalla de Catálogo (CONV-UI-02). */
sealed interface CatalogUiState {
    data object Loading : CatalogUiState

    data class Success(
        val courses: List<CatalogCourse>,
        val materials: List<CatalogMaterial>,
        val publications: List<CatalogPublication>,
        val allProducts: List<CatalogProduct> = emptyList(),
        val selectedCategory: CatalogCategory? = null,
        val showAllProducts: Boolean = false,
        val maxPriceClp: Double? = null,
        val onlyVirtual: Boolean = false
    ) : CatalogUiState {
        val hasActiveFilters: Boolean
            get() = maxPriceClp != null || onlyVirtual || selectedCategory != null
    }

    data object Empty : CatalogUiState

    data class Error(val message: String) : CatalogUiState
}
