// @pca:start
// @id(home.viewmodel)
// @kind(view)
// @limit(lines: 125)
// @contract(viewmodel: uiState: StateFlow<HomeUiState>, loadHome()
// @relates(home.uistate)
// @relates(home.sampledata)
// @relates(data.catalog.source)
// @relates(core.presentation.baseviewmodel)
// @relates(core.error)
// @desc(ViewModel del Home que carga el curso destacado desde el asset sintético y degrada a estado Error ante fallo)
// @pca:end
package cl.duoc.iberomuseos.features.home.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.error.ErrorMapper
import cl.duoc.iberomuseos.core.network.NetworkClient
import cl.duoc.iberomuseos.core.network.error.safeApiCall
import cl.duoc.iberomuseos.core.network.external.ArticMuseumApiService
import cl.duoc.iberomuseos.core.presentation.BaseViewModel
import cl.duoc.iberomuseos.data.assets.AndroidJsonAssetReader
import cl.duoc.iberomuseos.data.catalog.AssetCatalogSource
import cl.duoc.iberomuseos.data.catalog.CatalogItem
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.home.model.FeaturedCourse
import cl.duoc.iberomuseos.features.home.ui.ExternalArtworkUi
import cl.duoc.iberomuseos.features.home.ui.HomeUiState
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel del Home. Expone el estado de la pantalla como [StateFlow] y obtiene el curso destacado
 * desde el asset sintético a través de [AssetCatalogSource].
 */
class HomeViewModel(
    private val catalogSource: AssetCatalogSource,
    private val articApi: ArticMuseumApiService = NetworkClient.articMuseumApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : BaseViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)

    /** Estado observable de la pantalla. Empieza en [HomeUiState.Loading]. */
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHome()
    }

    /** Publica Loading y carga el contenido; degrada a [HomeUiState.Error] ante cualquier fallo. */
    fun loadHome() {
        _uiState.value = HomeUiState.Loading
        viewModelScope.launch(exceptionHandler) {
            catalogSource.loadFeaturedItem()
                .onSuccess { item ->
                    _uiState.value = HomeUiState.Success(
                        panels = HomeSampleData.panels,
                        activeOrder = HomeSampleData.activeOrder,
                        featuredCourse = item.toFeaturedCourse(),
                    )
                    loadExternalArtworks()
                }
                .onFailure { throwable ->
                    _uiState.value = HomeUiState.Error(ErrorMapper.map(throwable).userMessage)
                }
        }
    }

    private fun loadExternalArtworks() {
        viewModelScope.launch(exceptionHandler) {
            safeApiCall(ioDispatcher) { articApi.getFeaturedArtworks() }.onSuccess { response ->
                val artworks = response.data.map { dto ->
                    ExternalArtworkUi(
                        id = dto.id,
                        title = dto.title,
                        artist = dto.artistDisplay ?: "Art Institute of Chicago",
                        imageUrl = dto.buildThumbnailUrl(),
                        fullImageUrl = dto.buildFullImageUrl() ?: dto.buildThumbnailUrl(),
                        dateDisplay = dto.dateDisplay,
                        medium = dto.mediumDisplay,
                        origin = dto.placeOfOrigin,
                        department = dto.departmentTitle,
                        dimensions = dto.dimensions,
                        creditLine = dto.creditLine,
                    )
                }
                val current = _uiState.value as? HomeUiState.Success ?: return@onSuccess
                _uiState.value = current.copy(externalArtworks = artworks)
            }
        }
    }

    override fun handleErrorState(error: AppError) {
        _uiState.value = HomeUiState.Error(error.userMessage)
    }

    /** Transforma el ítem de dominio en el modelo de presentación del Home con fotografía de obra. */
    private fun CatalogItem.toFeaturedCourse(): FeaturedCourse = FeaturedCourse(
        id = id,
        title = name,
        subtitle = meta,
        imageUrl = "https://images.unsplash.com/photo-1579783900882-c0d3dad7b119?auto=format&fit=crop&w=900&q=80",
    )

    companion object {
        /** Crea el ViewModel con sus dependencias reales sin necesidad de un contenedor de DI. */
        fun factory(context: Context): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val reader = AndroidJsonAssetReader(context.applicationContext)
                HomeViewModel(AssetCatalogSource(reader, Gson()))
            }
        }
    }
}
