// @pca:start
// @id(feature.map.detail.state)
// @kind(model)
// @limit(lines: 40)
// @relates(feature.map.detail.viewmodel)
// @relates(feature.map.detail.route)
// @relates(feature.map.model)
// @desc(UiState del detalle de museo con estados explícitos Loading/Success/Error)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui.detail

/** Estados UI explícitos del detalle de museo (CONV-UI-02). */
sealed interface MuseumDetailUiState {
    data object Loading : MuseumDetailUiState

    data class Success(
        val id: String,
        val name: String,
        val city: String,
        val country: String,
        val countryCode: String,
        val typology: String,
        val coordinatesLabel: String,
        val description: String,
        val virtualVisitUrl: String?,
        val imageUrl: String?,
        val specialties: List<String> = emptyList(),
        val isProcessing: Boolean = false,
    ) : MuseumDetailUiState

    data class Error(val message: String) : MuseumDetailUiState
}
