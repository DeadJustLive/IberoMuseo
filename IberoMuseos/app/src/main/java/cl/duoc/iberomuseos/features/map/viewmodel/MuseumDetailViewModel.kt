// @pca:start
// @id(feature.map.detail.viewmodel)
// @kind(component)
// @limit(lines: 95)
// @relates(feature.map.detail.state)
// @relates(feature.map.detail.route)
// @relates(feature.map.model)
// @relates(feature.map.sampledata)
// @desc(ViewModel del detalle de museo: StateFlow con museo de muestra y formateo de coordenadas)
// @pca:end
package cl.duoc.iberomuseos.features.map.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.features.map.data.MapSampleData
import cl.duoc.iberomuseos.features.map.model.VirtualMuseum
import cl.duoc.iberomuseos.features.map.ui.detail.MuseumDetailUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

/**
 * ViewModel del detalle de museo (T07-01). Carga museo por ID o fallback de muestra.
 */
class MuseumDetailViewModel(private val defaultMuseumId: String? = null) : ViewModel() {
    private val _uiState = MutableStateFlow<MuseumDetailUiState>(MuseumDetailUiState.Loading)
    val uiState: StateFlow<MuseumDetailUiState> = _uiState.asStateFlow()

    init {
        loadMuseum(defaultMuseumId)
    }

    fun loadMuseum(id: String?) {
        _uiState.value = MuseumDetailUiState.Loading
        viewModelScope.launch {
            delay(SAMPLE_DELAY_MS)
            val museum = if (id != null) {
                MapSampleData.museums.find { it.id == id }
            } else {
                MapSampleData.museums.firstOrNull()
            }

            _uiState.value = museum?.toSuccessState()
                ?: MuseumDetailUiState.Error("No se encontró el museo solicitado")
        }
    }

    fun retry(id: String? = defaultMuseumId) {
        loadMuseum(id)
    }

    private fun VirtualMuseum.toSuccessState(): MuseumDetailUiState.Success {
        val latDir = if (latitude >= 0) "N" else "S"
        val lngDir = if (longitude >= 0) "E" else "W"
        val absLat = kotlin.math.abs(latitude)
        val absLng = kotlin.math.abs(longitude)
        val coords = String.format(Locale.US, "%.4f° %s, %.4f° %s", absLat, latDir, absLng, lngDir)
        val specialtiesList = listOf(typology, "Patrimonio Virtual", "Archivos Digitales").distinct()

        return MuseumDetailUiState.Success(
            id = id,
            name = name,
            city = city,
            country = country,
            countryCode = countryCode,
            typology = typology,
            coordinatesLabel = coords,
            description = description,
            virtualVisitUrl = virtualVisitUrl,
            imageUrl = imageUrl,
            specialties = specialtiesList,
        )
    }

    private companion object {
        const val SAMPLE_DELAY_MS = 200L
    }
}
