// @pca:start
// @id(feature.map.state)
// @kind(state)
// @limit(lines: 60)
// @contract(sealed: Loading, Success(museums, filterCountry, selectedMuseum), Error(message), Empty)
// @relates(feature.map.model)
// @desc(UI state inmutable para Map (UDF))
// @pca:end
package cl.duoc.iberomuseos.features.map.ui

import cl.duoc.iberomuseos.features.map.model.VirtualMuseum

/**
 * Estados de UI para la pantalla de mapa (T06), UDF.
 */
sealed class MapUiState {
    data object Loading : MapUiState()

    data class Success(
        val museums: List<VirtualMuseum> = emptyList(),
        val filterCountry: String? = null,
        val searchQuery: String = "",
        val selectedMuseum: VirtualMuseum? = null,
        val isControlsExpanded: Boolean = false,
    ) : MapUiState() {
        val filteredMuseums: List<VirtualMuseum>
            get() {
                val byCountry = if (filterCountry.isNullOrBlank()) {
                    museums
                } else {
                    museums.filter { it.country.equals(filterCountry, ignoreCase = true) }
                }
                return if (searchQuery.isBlank()) {
                    byCountry
                } else {
                    byCountry.filter {
                        it.name.contains(searchQuery, ignoreCase = true) ||
                            it.city.contains(searchQuery, ignoreCase = true)
                    }
                }
            }
    }

    data class Error(val message: String) : MapUiState()
    data object Empty : MapUiState()
}
