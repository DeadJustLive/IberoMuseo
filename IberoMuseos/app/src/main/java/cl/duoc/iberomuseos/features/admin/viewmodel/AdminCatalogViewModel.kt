// @pca:start
// @id(feature.admin.catalog.viewmodel)
// @kind(viewmodel)
// @limit(lines: 185)
// @contract(viewmodel: uiState: StateFlow<AdminCatalogUiState>, verifyAndLoad, saveProduct, deleteProduct, uploadImageFromUri)
// @relates(feature.admin.catalog.state, feature.admin.model, core.presentation.baseviewmodel)
// @desc(ViewModel de CRUD de catálogo para ADMIN con guardia online-only, validación de token y subida/optimización de imágenes)
// @pca:end
package cl.duoc.iberomuseos.features.admin.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.core.error.NetworkError
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.core.network.NetworkClient
import cl.duoc.iberomuseos.core.network.api.CatalogProductRequestDto
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.RemoteCatalogItemDto
import cl.duoc.iberomuseos.core.network.error.safeApiCall
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.admin.model.AdminSessionSecurityState
import cl.duoc.iberomuseos.features.admin.ui.AdminCatalogUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class AdminCatalogViewModel(
    private val backendApi: IberoMuseosApiService = NetworkClient.backendApi,
    private val sessionStore: UserSessionStore = UserSessionStore,
    private val isOfflineProvider: () -> Boolean = { ConnectivityObserver.isOfflineFlow.value },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminCatalogUiState>(AdminCatalogUiState.VerifyingSession)
    val uiState: StateFlow<AdminCatalogUiState> = _uiState.asStateFlow()

    fun verifyAndLoad() {
        viewModelScope.launch {
            val session = sessionStore.sessionFlow.value
            val isOffline = isOfflineProvider()
            val baseSecurity = AdminSessionSecurityState(
                isOnline = !isOffline,
                isTokenValid = !isOffline && session.authToken.isNotBlank(),
                verifiedSupervisorEmail = session.userEmail,
            )
            if (isOffline) {
                _uiState.value = AdminCatalogUiState.OfflineLocked(security = baseSecurity)
                return@launch
            }
            if (!session.isAdmin || session.authToken.isBlank()) {
                _uiState.value = AdminCatalogUiState.SessionExpired(security = baseSecurity)
                return@launch
            }

            _uiState.value = AdminCatalogUiState.VerifyingSession
            val bearer = "Bearer ${session.authToken}"
            val verifyRes = safeApiCall(ioDispatcher) { backendApi.verifyToken(bearer) }
            val verifyDto = verifyRes.getOrNull()
            if (verifyRes.isFailure || verifyDto == null || !verifyDto.valid) {
                _uiState.value = AdminCatalogUiState.SessionExpired(security = baseSecurity)
                return@launch
            }

            val itemsRes = safeApiCall(ioDispatcher) { backendApi.getCatalogProducts() }
            if (itemsRes.isFailure) {
                _uiState.value = AdminCatalogUiState.Error(
                    security = baseSecurity,
                    message = itemsRes.exceptionOrNull()?.message ?: "No se pudo cargar el catálogo.",
                )
                return@launch
            }
            val security = AdminSessionSecurityState(
                isOnline = true,
                isTokenValid = true,
                tokenRemainingSeconds = verifyDto.remainingSeconds.takeIf { it > 0 } ?: 900,
                lastVerifiedAtUtc = verifyDto.verifiedAtUtc,
                verifiedSupervisorEmail = session.userEmail,
            )
            _uiState.value = AdminCatalogUiState.Ready(
                security = security,
                items = itemsRes.getOrNull().orEmpty(),
            )
        }
    }

    fun saveProduct(
        editingId: Long?,
        request: CatalogProductRequestDto,
        selectedImageUri: Uri?,
        context: Context,
    ) {
        val current = _uiState.value as? AdminCatalogUiState.Ready ?: return
        if (isOfflineProvider()) {
            _uiState.value = AdminCatalogUiState.OfflineLocked(security = current.security.copy(isOnline = false))
            return
        }
        viewModelScope.launch {
            _uiState.value = current.copy(isSaving = true, actionFeedback = null)
            val bearer = "Bearer ${sessionStore.sessionFlow.value.authToken}"
            val saveRes = safeApiCall(ioDispatcher) {
                if (editingId == null) backendApi.createCatalogProduct(bearer, request)
                else backendApi.updateCatalogProduct(bearer, editingId, request)
            }
            if (saveRes.isFailure) {
                val err = saveRes.exceptionOrNull()
                _uiState.value = when (err) {
                    is NetworkError.NoInternet -> AdminCatalogUiState.OfflineLocked(security = current.security.copy(isOnline = false))
                    is NetworkError.ServerError -> {
                        if (err.code == 401) AdminCatalogUiState.SessionExpired(security = current.security.copy(isTokenValid = false))
                        else current.copy(isSaving = false, actionFeedback = err.serverMessage ?: "Error al guardar producto.")
                    }
                    else -> current.copy(isSaving = false, actionFeedback = err?.message ?: "Error al guardar producto.")
                }
                return@launch
            }

            var savedItem: RemoteCatalogItemDto = saveRes.getOrThrow()
            if (selectedImageUri != null) {
                val bytes = runCatching {
                    context.contentResolver.openInputStream(selectedImageUri)?.use { it.readBytes() }
                }.getOrNull()
                if (bytes != null) {
                    val part = MultipartBody.Part.createFormData(
                        "file",
                        "upload_${savedItem.code}.jpg",
                        bytes.toRequestBody("image/*".toMediaTypeOrNull()),
                    )
                    safeApiCall(ioDispatcher) {
                        backendApi.uploadCatalogProductImageFile(bearer, savedItem.id, part)
                    }.getOrNull()?.let { savedItem = it }
                }
            } else if (request.imageUrl.startsWith("http", ignoreCase = true) && !request.imageUrl.contains("/api/")) {
                safeApiCall(ioDispatcher) {
                    backendApi.uploadCatalogProductImageUrl(bearer, savedItem.id, request.imageUrl)
                }.getOrNull()?.let { savedItem = it }
            }

            val refreshed = safeApiCall(ioDispatcher) { backendApi.getCatalogProducts() }.getOrNull()
                ?: if (editingId == null) current.items + savedItem else current.items.map { if (it.id == editingId) savedItem else it }
            _uiState.value = current.copy(
                items = refreshed,
                isSaving = false,
                actionFeedback = if (editingId == null) "Ítem '${savedItem.name}' creado." else "Ítem '${savedItem.name}' actualizado.",
            )
        }
    }

    fun deleteProduct(id: Long, name: String) {
        val current = _uiState.value as? AdminCatalogUiState.Ready ?: return
        if (isOfflineProvider()) {
            _uiState.value = AdminCatalogUiState.OfflineLocked(security = current.security.copy(isOnline = false))
            return
        }
        viewModelScope.launch {
            _uiState.value = current.copy(isSaving = true, actionFeedback = null)
            val bearer = "Bearer ${sessionStore.sessionFlow.value.authToken}"
            val res = safeApiCall(ioDispatcher) { backendApi.deleteCatalogProduct(bearer, id) }
            if (res.isFailure) {
                _uiState.value = current.copy(
                    isSaving = false,
                    actionFeedback = res.exceptionOrNull()?.message ?: "No se pudo eliminar '$name'.",
                )
                return@launch
            }
            _uiState.value = current.copy(
                items = current.items.filterNot { it.id == id },
                isSaving = false,
                actionFeedback = "Ítem '$name' eliminado del catálogo.",
            )
        }
    }
}
