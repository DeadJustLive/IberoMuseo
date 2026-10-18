// @pca:start
// @id(feature.catalog.state)
// @kind(model)
// @limit(lines: 40)
// @relates(feature.catalog.model)
// @relates(feature.catalog.route)
// @relates(feature.catalog.viewmodel)
// @desc(UiState del feature Catálogo con 4 estados explícitos)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui

import cl.duoc.iberomuseos.features.catalog.model.CatalogCourse
import cl.duoc.iberomuseos.features.catalog.model.CatalogMaterial
import cl.duoc.iberomuseos.features.catalog.model.CatalogPublication

/** Estados UI explícitos para la pantalla de Catálogo (CONV-UI-02). */
sealed interface CatalogUiState {
    data object Loading : CatalogUiState

    data class Success(
        val courses: List<CatalogCourse>,
        val materials: List<CatalogMaterial>,
        val publications: List<CatalogPublication>
    ) : CatalogUiState

    data object Empty : CatalogUiState

    data class Error(val message: String) : CatalogUiState
}
