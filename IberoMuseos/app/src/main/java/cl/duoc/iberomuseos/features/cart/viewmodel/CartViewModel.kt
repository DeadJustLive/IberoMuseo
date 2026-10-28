// @pca:start
// @id(feature.cart.viewmodel)
// @kind(component)
// @limit(lines: 145)
// @contract(viewmodel: uiState: StateFlow<CartUiState>, events: SharedFlow<CartEvent>, onIncrement(id)
// @relates(feature.cart.data.repo)
// @relates(feature.cart.data.inmemory)
// @relates(feature.cart.model)
// @relates(feature.cart.state)
// @relates(core.presentation.baseviewmodel)
// @relates(core.error)
// @relates(data.local.session)
// @desc(ViewModel del carrito: deriva UiState desde el repositorio, simula confirmación con isProcessing y publica el evento de deshacer)
// @pca:end
package cl.duoc.iberomuseos.features.cart.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.iberomuseos.core.error.AppError
import cl.duoc.iberomuseos.core.presentation.BaseViewModel
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.cart.data.CartRepository
import cl.duoc.iberomuseos.features.cart.data.CartSampleData
import cl.duoc.iberomuseos.features.cart.data.InMemoryCartRepository
import cl.duoc.iberomuseos.features.cart.model.CartItem
import cl.duoc.iberomuseos.features.cart.model.toTotals
import cl.duoc.iberomuseos.features.cart.ui.CartEvent
import cl.duoc.iberomuseos.features.cart.ui.CartUiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * ViewModel del carrito (BaseViewModel): deriva el [CartUiState] desde [CartRepository].
 * `isProcessing` simula la confirmación de "Continuar a cotización" (CMP-EVT-01); la integración
 * real con el cotizador de envío es de T16.
 */
class CartViewModel(private val repository: CartRepository) : BaseViewModel() {

    private val _uiState = MutableStateFlow<CartUiState>(CartUiState.Loading)
    val uiState: StateFlow<CartUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<CartEvent>()
    val events: SharedFlow<CartEvent> = _events.asSharedFlow()

    private var lastRemoved: CartItem? = null

    init {
        viewModelScope.launch(exceptionHandler) {
            combine(
                repository.observeItems(),
                UserSessionStore.sessionFlow,
            ) { items, session ->
                items to session
            }.collect { (items, session) ->
                val current = _uiState.value as? CartUiState.Success
                _uiState.value = if (items.isEmpty()) {
                    CartUiState.Empty
                } else {
                    CartUiState.Success(
                        items = items,
                        totals = items.toTotals(
                            discountPercentage = session.discountPercentage,
                            roleBadge = session.badgeLabel,
                        ),
                        isProcessing = current?.isProcessing ?: false,
                    )
                }
            }
        }
    }

    fun onIncrement(id: String) = changeQuantity(id, delta = 1)

    fun onDecrement(id: String) = changeQuantity(id, delta = -1)

    fun onRemove(id: String) {
        val line = (uiState.value as? CartUiState.Success)?.items?.firstOrNull { it.id == id } ?: return
        lastRemoved = line
        viewModelScope.launch(exceptionHandler) {
            repository.remove(id)
            _events.emit(CartEvent.ItemRemoved(line.title))
        }
    }

    /** Restaura la última línea eliminada por el snackbar de deshacer (3 s). */
    fun onUndoRemove() {
        val line = lastRemoved ?: return
        lastRemoved = null
        viewModelScope.launch(exceptionHandler) { repository.addItem(line) }
    }

    fun onClear() {
        lastRemoved = null
        viewModelScope.launch(exceptionHandler) { repository.clear() }
    }

    /** Simula la confirmación del pedido antes de pasar al cotizador de T16 (CMP-EVT-01). */
    fun onContinue(onConfirmed: () -> Unit = {}) {
        if ((uiState.value as? CartUiState.Success)?.isProcessing == true) return
        setProcessing(true)
        viewModelScope.launch(exceptionHandler) {
            delay(CONFIRM_DELAY_MS)
            setProcessing(false)
            onConfirmed()
        }
    }

    fun onRetry() {
        _uiState.value = CartUiState.Loading
        viewModelScope.launch(exceptionHandler) { repository.observeItems().collect(::publish) }
    }

    override fun handleErrorState(error: AppError) {
        _uiState.value = CartUiState.Error(error.userMessage)
    }

    private fun changeQuantity(id: String, delta: Int) {
        val line = (uiState.value as? CartUiState.Success)?.items?.firstOrNull { it.id == id } ?: return
        viewModelScope.launch(exceptionHandler) {
            repository.setQuantity(id, (line.quantity + delta).coerceAtLeast(1))
        }
    }

    private fun setProcessing(isProcessing: Boolean) {
        val success = uiState.value as? CartUiState.Success ?: return
        _uiState.value = success.copy(isProcessing = isProcessing)
    }

    private fun publish(items: List<CartItem>) {
        _uiState.value = if (items.isEmpty()) CartUiState.Empty
        else CartUiState.Success(items, items.toTotals())
    }

    companion object {
        private const val CONFIRM_DELAY_MS = 200L

        /** Crea el ViewModel con el almacén reactivo global sincronizado con Room. */
        fun factory(): ViewModelProvider.Factory = viewModelFactory {
            initializer { CartViewModel(CartSessionStore) }
        }
    }
}
