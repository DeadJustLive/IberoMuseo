// @pca:start
// @id(feature.catalog.detail.viewmodel)
// @kind(component)
// @limit(lines: 115)
// @contract(viewmodel: uiState, loadItem(itemId)
// @relates(feature.catalog.detail.state)
// @relates(feature.catalog.detail.route)
// @relates(feature.catalog.sampledata)
// @relates(feature.catalog.model)
// @desc(ViewModel del detalle de ítem: carga producto por itemId desde CatalogSampleData, sincroniza favoritos y gestiona cantidad)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.model.formatClpPrice
import cl.duoc.iberomuseos.features.catalog.ui.detail.ItemDetailUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ItemDetailViewModel : ViewModel() {
    private val _uiState = MutableStateFlow<ItemDetailUiState>(ItemDetailUiState.Loading)
    val uiState: StateFlow<ItemDetailUiState> = _uiState.asStateFlow()
    private var currentItemId: String? = null

    init {
        loadItem(null)
    }

    fun loadItem(itemId: String?) {
        if (itemId != null && itemId == currentItemId && _uiState.value is ItemDetailUiState.Success) {
            return
        }
        currentItemId = itemId
        _uiState.value = ItemDetailUiState.Loading
        viewModelScope.launch {
            delay(150L)
            val product = CatalogSampleData.findProductById(itemId)
            val isFav = product.id in CatalogSampleData.favoriteIds.value
            _uiState.value = ItemDetailUiState.Success(
                id = product.id,
                type = product.category.name,
                title = product.title,
                description = product.description,
                priceLabel = "${formatClpPrice(product.price)} CLP",
                imageUrl = product.imageUrl,
                isFavorite = isFav,
                unitPrice = product.price,
                weightKg = product.weightKg,
                quantity = 1,
                specs = product.specs
            )
        }
    }

    fun onToggleFavorite() {
        val current = _uiState.value as? ItemDetailUiState.Success ?: return
        CatalogSampleData.toggleFavorite(current.id)
        val isFav = current.id in CatalogSampleData.favoriteIds.value
        _uiState.value = current.copy(isFavorite = isFav)
    }

    fun onIncrementQty() {
        val current = _uiState.value as? ItemDetailUiState.Success ?: return
        if (!current.isVirtual && current.quantity < 20) {
            _uiState.value = current.copy(quantity = current.quantity + 1, addedFeedback = null)
        }
    }

    fun onDecrementQty() {
        val current = _uiState.value as? ItemDetailUiState.Success ?: return
        if (!current.isVirtual && current.quantity > 1) {
            _uiState.value = current.copy(quantity = current.quantity - 1, addedFeedback = null)
        }
    }

    fun onAddToCartFeedback() {
        val current = _uiState.value as? ItemDetailUiState.Success ?: return
        _uiState.value = current.copy(
            addedFeedback = "✓ Añadido al carrito (${current.quantity} ud. · ${current.subtotalLabel})"
        )
    }

    fun retry() {
        loadItem(currentItemId)
    }
}
