// @pca:start
// @id(feature.catalog.viewmodel)
// @kind(component)
// @limit(lines: 130)
// @contract(viewmodel: uiState, favoriteIds, onSelectCategory, onShowAllProducts, onBackToCategories, onApplyFilters, onClearFilters, onToggleFavorite, simulateLoadingDelay, simulateApiError, retry)
// @relates(feature.catalog.state)
// @relates(feature.catalog.sampledata)
// @relates(feature.catalog.route)
// @relates(feature.catalog.model)
// @desc(ViewModel del Catálogo con navegación de 2 niveles, filtrado real, favoritos compartidos y simulación de demora/error de API)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.ui.CatalogUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<CatalogUiState>(CatalogUiState.Loading)
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()
    val favoriteIds: StateFlow<Set<String>> = CatalogSampleData.favoriteIds

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.value = CatalogUiState.Loading
            delay(200L)
            _uiState.value = defaultSuccessState()
        }
    }

    fun onSelectCategory(category: CatalogCategory?) {
        val current = _uiState.value as? CatalogUiState.Success ?: defaultSuccessState()
        _uiState.value = current.copy(
            selectedCategory = category,
            showAllProducts = category != null
        )
    }

    fun onShowAllProducts() {
        val current = _uiState.value as? CatalogUiState.Success ?: defaultSuccessState()
        _uiState.value = current.copy(selectedCategory = null, showAllProducts = true)
    }

    fun onBackToCategories() {
        val current = _uiState.value as? CatalogUiState.Success ?: defaultSuccessState()
        _uiState.value = current.copy(selectedCategory = null, showAllProducts = false)
    }

    fun resetToCategoryHome() {
        onBackToCategories()
    }

    fun onApplyFilters(category: CatalogCategory?, maxPriceClp: Double?, onlyVirtual: Boolean) {
        val current = _uiState.value as? CatalogUiState.Success ?: defaultSuccessState()
        _uiState.value = current.copy(
            selectedCategory = category,
            showAllProducts = true,
            maxPriceClp = maxPriceClp,
            onlyVirtual = onlyVirtual
        )
    }

    fun onClearFilters() {
        val current = _uiState.value as? CatalogUiState.Success ?: defaultSuccessState()
        _uiState.value = current.copy(
            selectedCategory = null,
            maxPriceClp = null,
            onlyVirtual = false
        )
    }

    fun onToggleFavorite(id: String) {
        CatalogSampleData.toggleFavorite(id)
    }

    fun simulateLoadingDelay() {
        viewModelScope.launch {
            _uiState.value = CatalogUiState.Loading
            delay(1400L)
            _uiState.value = defaultSuccessState()
        }
    }

    fun simulateApiError() {
        _uiState.value = CatalogUiState.Error(
            "El servicio del catálogo tardó demasiado en responder (Timeout HTTP 504). Verifica tu conexión o reintenta cargar desde caché local."
        )
    }

    fun retry() {
        loadInitialData()
    }

    private fun defaultSuccessState(): CatalogUiState.Success = CatalogUiState.Success(
        courses = CatalogSampleData.courses,
        materials = CatalogSampleData.materials,
        publications = CatalogSampleData.publications,
        allProducts = CatalogSampleData.allProducts
    )
}
