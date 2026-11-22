// @pca:start
// @id(feature.catalog.viewmodel)
// @kind(component)
// @limit(lines: 235)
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
import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.core.network.NetworkClient
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.RemoteCatalogItemDto
import cl.duoc.iberomuseos.core.network.error.safeApiCall
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory
import cl.duoc.iberomuseos.features.catalog.model.CatalogCourse
import cl.duoc.iberomuseos.features.catalog.model.CatalogMaterial
import cl.duoc.iberomuseos.features.catalog.model.CatalogProduct
import cl.duoc.iberomuseos.features.catalog.model.CatalogPublication
import cl.duoc.iberomuseos.features.catalog.ui.CatalogUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CatalogViewModel(
    private val backendApi: IberoMuseosApiService = NetworkClient.backendApi,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {
    private val _uiState = MutableStateFlow<CatalogUiState>(defaultSuccessState())
    val uiState: StateFlow<CatalogUiState> = _uiState.asStateFlow()
    val favoriteIds: StateFlow<Set<String>> = CatalogSampleData.favoriteIds

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        if (_uiState.value is CatalogUiState.Error) {
            _uiState.value = defaultSuccessState()
        }
        viewModelScope.launch {
            val remoteItems = safeApiCall(ioDispatcher) { backendApi.getCatalogProducts() }.getOrNull()
            if (remoteItems.isNullOrEmpty()) return@launch
            val mapped = mapRemoteCatalogToSuccess(remoteItems)
            val current = _uiState.value as? CatalogUiState.Success ?: defaultSuccessState()
            if (mapped.allProducts != current.allProducts) {
                _uiState.value = mapped.copy(
                    selectedCategory = current.selectedCategory,
                    showAllProducts = current.showAllProducts,
                    maxPriceClp = current.maxPriceClp,
                    onlyVirtual = current.onlyVirtual,
                )
            }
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
            showAllProducts = false,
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

    private fun mapRemoteCatalogToSuccess(items: List<RemoteCatalogItemDto>): CatalogUiState.Success {
        val courses = mutableListOf<CatalogCourse>()
        val materials = mutableListOf<CatalogMaterial>()
        val publications = mutableListOf<CatalogPublication>()
        val allProducts = mutableListOf<CatalogProduct>()

        items.forEach { dto ->
            val itemId = dto.code.ifBlank { dto.id.toString() }
            val price = dto.priceClp.toDouble()
            val category = resolveCategory(dto.category)
            val subtitle = dto.meta?.takeIf { it.isNotBlank() } ?: dto.modality
            val resolvedImage = resolveProductImage(itemId, dto.imageUrl)
            when (category) {
                CatalogCategory.COURSES -> courses += CatalogCourse(
                    id = itemId,
                    title = dto.name,
                    description = dto.description,
                    instructor = "Red IberoMuseos",
                    durationHours = 24,
                    level = dto.modality.ifBlank { "Virtual" },
                    price = price,
                    imageUrl = resolvedImage,
                    weightKg = dto.weightKg,
                    subtitle = subtitle,
                )
                CatalogCategory.MATERIALS -> materials += CatalogMaterial(
                    id = itemId,
                    title = dto.name,
                    description = dto.description,
                    category = dto.category.ifBlank { "Conservación" },
                    stock = 20,
                    price = price,
                    imageUrl = resolvedImage,
                    weightKg = dto.weightKg,
                    subtitle = subtitle,
                )
                CatalogCategory.PUBLICATIONS -> publications += CatalogPublication(
                    id = itemId,
                    title = dto.name,
                    description = dto.description,
                    author = "Red IberoMuseos",
                    isbn = dto.barcode ?: dto.code,
                    price = price,
                    imageUrl = resolvedImage,
                    weightKg = dto.weightKg,
                    subtitle = subtitle,
                )
                CatalogCategory.MERCH -> Unit
            }
            allProducts += CatalogProduct(
                id = itemId,
                category = category,
                title = dto.name,
                subtitle = subtitle,
                description = dto.description,
                price = price,
                weightKg = dto.weightKg,
                imageUrl = resolvedImage,
            )
        }
        CatalogSampleData.updateRemoteProducts(allProducts)
        return CatalogUiState.Success(
            courses = courses,
            materials = materials,
            publications = publications,
            allProducts = allProducts,
        )
    }

    private fun resolveProductImage(code: String, rawUrl: String): String {
        val localFallback = when (code.uppercase()) {
            "PUB-001" -> "file:///android_asset/images/libros/pub-001.jpg"
            "PUB-002" -> "file:///android_asset/images/libros/pub-002.jpg"
            "MAT-001" -> "file:///android_asset/images/libros/pub-003.jpg"
            "MAT-002" -> "file:///android_asset/images/libros/pub-004.jpg"
            "MER-001" -> "file:///android_asset/images/mercancia/tote-bag.jpg"
            "MER-002" -> "file:///android_asset/images/mercancia/gorra.jpg"
            else -> ""
        }
        val clean = rawUrl.trim()
        return when {
            clean.startsWith("/api/") -> BuildConfig.GATEWAY_BASE_URL.trimEnd('/') + clean
            clean.isNotBlank() -> clean
            localFallback.isNotBlank() -> localFallback
            else -> "file:///android_asset/images/libros/pub-001.jpg"
        }
    }

    private fun resolveCategory(raw: String): CatalogCategory = when (raw.trim().uppercase()) {
        "COURSES", "COURSE", "CURSOS" -> CatalogCategory.COURSES
        "MATERIALS", "MATERIAL", "MATERIALES" -> CatalogCategory.MATERIALS
        "MERCH", "MERCHANDISING" -> CatalogCategory.MERCH
        else -> CatalogCategory.PUBLICATIONS
    }
}
