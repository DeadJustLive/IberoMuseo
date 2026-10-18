// @pca:start
// @id(feature.catalog.viewmodel)
// @kind(component)
// @limit(lines: 100)
// @relates(feature.catalog.state)
// @relates(feature.catalog.sampledata)
// @relates(feature.catalog.route)
// @desc(ViewModel del Catálogo expone StateFlow y carga samples en init)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.ui.CatalogUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = CatalogUiState.Loading
            // Simula carga inicial sin I/O real (samples)
            delay(200L)
            _uiState.value = CatalogUiState.Success(
                courses = CatalogSampleData.courses,
                materials = CatalogSampleData.materials,
                publications = CatalogSampleData.publications
            )
        }
    }

    fun retry() {
        loadInitialData()
    }
}
