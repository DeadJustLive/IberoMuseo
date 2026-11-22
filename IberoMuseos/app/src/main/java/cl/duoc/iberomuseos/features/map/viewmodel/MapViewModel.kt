// @pca:start
// @id(feature.map.viewmodel)
// @kind(viewmodel)
// @limit(lines: 195)
// @contract(viewmodel: init(carga con delay)
// @relates(feature.map.model)
// @relates(feature.map.data.source)
// @relates(feature.map.sampledata)
// @relates(feature.map.state)
// @relates(home.sampledata)
// @relates(home.models)
// @relates(core.presentation.baseviewmodel)
// @relates(core.error)
// @desc(ViewModel que carga en init desde assets con muestra sintética de respaldo, filtra por país y gestiona selección (BaseViewModel)
// @pca:end
package cl.duoc.iberomuseos.features.map.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.error.ErrorMapper
import cl.duoc.iberomuseos.core.network.NetworkClient
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.MuseumRequestDto
import cl.duoc.iberomuseos.core.network.api.RemoteMuseumDto
import cl.duoc.iberomuseos.core.network.error.safeApiCall
import cl.duoc.iberomuseos.core.presentation.BaseViewModel
import cl.duoc.iberomuseos.data.assets.AndroidJsonAssetReader
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.home.model.RecentItemKind
import cl.duoc.iberomuseos.features.home.model.RecentlyViewedItem
import cl.duoc.iberomuseos.features.map.data.AssetVirtualMuseumSource
import cl.duoc.iberomuseos.features.map.data.MapSampleData
import cl.duoc.iberomuseos.features.map.model.VirtualMuseum
import cl.duoc.iberomuseos.features.map.ui.MapUiState
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MapViewModel(
    private val source: AssetVirtualMuseumSource,
    private val openContext: Context? = null,
    private val backendApi: IberoMuseosApiService = NetworkClient.backendApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow<MapUiState>(MapUiState.Loading)
    val uiState: StateFlow<MapUiState> = _uiState.asStateFlow()

    init {
        loadMuseums()
    }

    fun loadMuseums() {
        viewModelScope.launch(exceptionHandler) {
            _uiState.update { MapUiState.Loading }
            val remoteMuseums = safeApiCall(ioDispatcher) { backendApi.getMuseums() }
                .getOrNull()
                ?.map { it.toDomain() }
                .orEmpty()
            if (remoteMuseums.isNotEmpty()) {
                _uiState.update { MapUiState.Success(museums = remoteMuseums) }
                return@launch
            }
            source.getVirtualMuseums().onSuccess { museums ->
                val effective = museums.ifEmpty { MapSampleData.museums }
                _uiState.update {
                    if (effective.isEmpty()) MapUiState.Empty else MapUiState.Success(museums = effective)
                }
            }.onFailure { error ->
                handleErrorState(ErrorMapper.map(error))
            }
        }
    }

    fun createRemoteMuseum(
        name: String,
        city: String,
        country: String,
        typology: String,
        lat: Double,
        lon: Double,
        description: String,
    ) {
        viewModelScope.launch(exceptionHandler) {
            val countryCode = country.trim().take(2).uppercase().ifBlank { "IB" }
            val request = MuseumRequestDto(
                id = "$countryCode-${System.currentTimeMillis() % 100000}",
                name = name.trim(),
                city = city.trim(),
                country = country.trim(),
                countryCode = countryCode,
                typology = typology.trim().ifBlank { "Arte" },
                latitude = lat,
                longitude = lon,
                description = description.trim(),
            )
            safeApiCall(ioDispatcher) { backendApi.createMuseum(request) }
            loadMuseums()
        }
    }

    fun deleteRemoteMuseum(museumId: String) {
        viewModelScope.launch(exceptionHandler) {
            safeApiCall(ioDispatcher) { backendApi.deleteMuseum(museumId) }
            loadMuseums()
        }
    }

    fun selectMuseum(museum: VirtualMuseum?) {
        _uiState.update { if (it is MapUiState.Success) it.copy(selectedMuseum = museum) else it }
        if (museum != null) {
            HomeSampleData.recordViewed(
                RecentlyViewedItem(
                    id = museum.id,
                    kind = RecentItemKind.MUSEUM,
                    title = museum.name,
                    subtitle = "${museum.city}, ${museum.country} · ${museum.typology}",
                    imageUrl = museum.imageUrl ?: "https://images.unsplash.com/photo-1554907984-15263bfd63bd?auto=format&fit=crop&w=900&q=80",
                )
            )
        }
    }

    fun setFilterCountry(country: String?) {
        _uiState.update { if (it is MapUiState.Success) it.copy(filterCountry = country, selectedMuseum = null) else it }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { if (it is MapUiState.Success) it.copy(searchQuery = query) else it }
    }

    fun toggleControlsExpanded() {
        _uiState.update { if (it is MapUiState.Success) it.copy(isControlsExpanded = !it.isControlsExpanded) else it }
    }

    fun openVirtualVisit() {
        val museum = (uiState.value as? MapUiState.Success)?.selectedMuseum ?: return
        val url = museum.virtualVisitUrl ?: return
        val ctx = openContext ?: return
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Throwable) {
            // Ignorar silenciosamente
        }
    }

    fun shareMuseum() {
        val museum = (uiState.value as? MapUiState.Success)?.selectedMuseum ?: return
        val ctx = openContext ?: return
        try {
            val text = "Visita el museo virtual: ${museum.name} — ${museum.virtualVisitUrl.orEmpty()}"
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
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val reader = AndroidJsonAssetReader(context.applicationContext)
            val source = AssetVirtualMuseumSource(reader, Gson())
            return MapViewModel(source, context.applicationContext) as T
        }
    }

    private fun RemoteMuseumDto.toDomain(): VirtualMuseum = VirtualMuseum(
        id = id,
        name = name,
        city = city,
        country = country,
        countryCode = countryCode,
        typology = typology,
        latitude = latitude,
        longitude = longitude,
        description = description,
        virtualVisitUrl = virtualVisitUrl.ifBlank { null },
        imageUrl = imageUrl.ifBlank { null },
    )
}
