// @pca:start
// @id(feature.map.viewmodel)
// @kind(viewmodel)
// @limit(lines: 140)
// @contract(viewmodel: init(carga con delay), loadMuseums, selectMuseum, setFilterCountry, openVirtualVisit, shareMuseum, factory(context))
// @relates(feature.map.model)
// @relates(feature.map.data.source)
// @relates(feature.map.sampledata)
// @relates(feature.map.state)
// @relates(core.presentation.baseviewmodel)
// @relates(core.error)
// @desc(ViewModel que carga en init desde assets con muestra sintética de respaldo, filtra por país y gestiona selección (BaseViewModel))
// @pca:end
package cl.duoc.iberomuseos.features.map.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.presentation.BaseViewModel
import cl.duoc.iberomuseos.data.assets.AndroidJsonAssetReader
import cl.duoc.iberomuseos.features.map.data.AssetVirtualMuseumSource
import cl.duoc.iberomuseos.features.map.data.MapSampleData
import cl.duoc.iberomuseos.features.map.model.VirtualMuseum
import cl.duoc.iberomuseos.features.map.ui.MapUiState
import com.google.gson.Gson
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * MapViewModel (T06): extiende BaseViewModel para error handling.
 */
class MapViewModel(
    private val source: AssetVirtualMuseumSource,
    private val openContext: Context? = null,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow<MapUiState>(MapUiState.Loading)
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadMuseums()
    }

    fun loadMuseums() {
        viewModelScope.launch(exceptionHandler) {
            _uiState.update { MapUiState.Loading }
            delay(LOAD_DELAY_MS)
            source.getVirtualMuseums().onSuccess { museums ->
                val effective = museums.ifEmpty { MapSampleData.museums }
                _uiState.update {
                    if (effective.isEmpty()) MapUiState.Empty else MapUiState.Success(museums = effective)
                }
            }.onFailure { error ->
                handleErrorState(cl.duoc.iberomuseos.core.error.ErrorMapper.map(error))
            }
        }
    }

    fun selectMuseum(museum: VirtualMuseum?) {
        _uiState.update { current ->
            when (current) {
                is MapUiState.Success -> current.copy(selectedMuseum = museum)
                else -> current
            }
        }
    }

    fun setFilterCountry(country: String?) {
        _uiState.update { current ->
            when (current) {
                is MapUiState.Success -> current.copy(filterCountry = country, selectedMuseum = null)
                else -> current
            }
        }
    }

    fun openVirtualVisit() {
        val museum = (uiState.value as? MapUiState.Success)?.selectedMuseum ?: return
        val url = museum.virtualVisitUrl ?: return
        val ctx = openContext ?: return
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            ctx.startActivity(intent)
        } catch (_: Throwable) {
            // Ignorar silenciosamente; UX no exige toast en T06
        }
    }

    fun shareMuseum() {
        val museum = (uiState.value as? MapUiState.Success)?.selectedMuseum ?: return
        val name = museum.name
        val url = museum.virtualVisitUrl ?: ""
        val ctx = openContext ?: return
        try {
            val text = "Visita el museo virtual: $name — $url"
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, text)
            }
            ctx.startActivity(Intent.createChooser(intent, null))
        } catch (_: Throwable) {
            // Ignorar silenciosamente
        }
    }

    override fun handleErrorState(error: AppError) {
        _uiState.update { MapUiState.Error(error.message ?: "Error al cargar los museos") }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            @Suppress("UNCHECKED_CAST")
            val reader = AndroidJsonAssetReader(context.applicationContext)
            val source = AssetVirtualMuseumSource(reader, Gson())
            return MapViewModel(source, context.applicationContext) as T
        }
    }

    private companion object {
        const val LOAD_DELAY_MS = 200L
    }
}
