// @pca:start
// @id(feature.catalog.detail.viewmodel)
// @kind(component)
// @limit(lines: 80)
// @relates(feature.catalog.detail.state)
// @relates(feature.catalog.detail.route)
// @relates(feature.catalog.sampledata)
// @desc(ViewModel del detalle de ítem: StateFlow con ítem de muestra y favorito en memoria)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.ui.detail.ItemDetailUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Carga un ítem de muestra en `init` y alterna el favorito solo en memoria.
 * La persistencia (Room / Wishlist) se difiere a un ticket posterior.
 */
class ItemDetailViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ItemDetailUiState>(ItemDetailUiState.Loading)
    val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()

    init {
        loadSampleItem()
    }

    /** Alterna el favorito en memoria; solo actúa sobre un estado [ItemDetailUiState.Success]. */
    fun onToggleFavorite() {
        val current = _uiState.value
        if (current is ItemDetailUiState.Success) {
            _uiState.value = current.copy(isFavorite = !current.isFavorite)
        }
    }

    /** Reintenta la carga del ítem de muestra desde el estado de error. */
    fun retry() {
        loadSampleItem()
    }

    private fun loadSampleItem() {
        _uiState.value = ItemDetailUiState.Loading
        viewModelScope.launch {
            delay(SAMPLE_DELAY_MS)
            _uiState.value = CatalogSampleData.courses.firstOrNull()?.let { course ->
                ItemDetailUiState.Success(
                    id = course.id,
                    type = TYPE_COURSE,
                    title = course.title,
                    description = course.description,
                    priceLabel = formatPrice(course.price),
                    imageUrl = course.imageUrl,
                    isFavorite = false
                )
            } ?: ItemDetailUiState.Error("No se pudo cargar el ítem")
        }
    }

    /** Formatea el precio en pesos chilenos sin depender del locale (evita el I/O de ICU). */
    private fun formatPrice(value: Double): String {
        val grouped = value.toLong().toString().reversed().chunked(3).joinToString(".").reversed()
        return "\$$grouped"
    }

    private companion object {
        const val SAMPLE_DELAY_MS = 200L
        const val TYPE_COURSE = "COURSES"
    }
}
