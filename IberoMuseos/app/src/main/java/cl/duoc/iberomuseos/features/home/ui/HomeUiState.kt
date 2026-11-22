// @pca:start
// @id(home.uistate)
// @kind(model)
// @limit(lines: 60)
// @contract(states: Loading, Success(panels, activeOrder, featuredCourse)
// @relates(home.models)
// @desc(Estado inmutable del Home con los cuatro estados de UI y el slot de solicitud activa o destacado)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui

import cl.duoc.iberomuseos.features.home.model.ActiveOrderSummary
import cl.duoc.iberomuseos.features.home.model.FeaturedCourse
import cl.duoc.iberomuseos.features.home.model.HomePanel

/**
 * Estado inmutable del Home (UDF). Cubre los cuatro estados exigidos por `CONV-UI-02`.
 *
 * [Success.panels] es una lista ordenada por contrato de maquetación: índice 0 = hero,
 * índice 1 = panel ancho, índices 2..3 = fila dual. Cuando [Success.activeOrder] es `null`,
 * el slot inferior muestra [Success.featuredCourse].
 */
data class ExternalArtworkUi(
    val id: Long,
    val title: String,
    val artist: String,
    val imageUrl: String?,
    val fullImageUrl: String? = imageUrl,
    val dateDisplay: String? = null,
    val medium: String? = null,
    val origin: String? = null,
    val department: String? = null,
    val dimensions: String? = null,
    val creditLine: String? = null,
)

sealed interface HomeUiState {

    data object Loading : HomeUiState

    data class Success(
        val panels: List<HomePanel>,
        val activeOrder: ActiveOrderSummary?,
        val featuredCourse: FeaturedCourse?,
        val externalArtworks: List<ExternalArtworkUi> = emptyList(),
    ) : HomeUiState

    data object Empty : HomeUiState

    data class Error(val message: String) : HomeUiState
}
