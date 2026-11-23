// @pca:start
// @id(feature.admin.viewmodel)
// @kind(viewmodel)
// @limit(lines: 235)
// @contract(viewmodel: uiState: StateFlow<AdminRequestsUiState>, verifyAndLoad, refreshToken, decideRequest)
// @relates(feature.admin.state, feature.admin.model, core.presentation.baseviewmodel)
// @desc(ViewModel para supervisión de roles con guardia online-only, single-flight refresh y auditoría en vivo)
// @pca:end
package cl.duoc.iberomuseos.features.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.core.error.NetworkError
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.core.network.NetworkClient
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.RemoteRoleRequestDto
import cl.duoc.iberomuseos.core.network.api.RoleAuditDto
import cl.duoc.iberomuseos.core.network.api.RoleDecisionRequestDto
import cl.duoc.iberomuseos.core.network.error.safeApiCall
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.admin.model.AdminSessionSecurityState
import cl.duoc.iberomuseos.features.admin.model.RoleAuditEntry
import cl.duoc.iberomuseos.features.admin.model.RoleRequestItem
import cl.duoc.iberomuseos.features.admin.model.RoleRequestStatus
import cl.duoc.iberomuseos.features.admin.ui.AdminRequestsUiState
import cl.duoc.iberomuseos.features.auth.model.UserRole
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class AdminRequestsViewModel(
    private val backendApi: IberoMuseosApiService = NetworkClient.backendApi,
    private val sessionStore: UserSessionStore = UserSessionStore,
    private val isOfflineProvider: () -> Boolean = { ConnectivityObserver.isOfflineFlow.value },
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _uiState = MutableStateFlow<AdminRequestsUiState>(AdminRequestsUiState.VerifyingSession)
    val uiState: StateFlow<AdminRequestsUiState> = _uiState.asStateFlow()

    private val refreshMutex = Mutex()

    fun verifyAndLoad() {
        viewModelScope.launch {
            val session = sessionStore.sessionFlow.value
            val isOffline = isOfflineProvider()
            val baseSecurity = AdminSessionSecurityState(
                isOnline = !isOffline,
                isTokenValid = !isOffline && session.authToken.isNotBlank(),
                tokenRemainingSeconds = 0,
                verifiedSupervisorEmail = session.userEmail,
            )
            if (isOffline) {
                _uiState.value = AdminRequestsUiState.OfflineLocked(security = baseSecurity)
                return@launch
            }
            if (!session.isAdmin || session.authToken.isBlank()) {
                _uiState.value = AdminRequestsUiState.SessionExpired(security = baseSecurity)
                return@launch
            }

            _uiState.value = AdminRequestsUiState.VerifyingSession
            val bearer = "Bearer ${session.authToken}"
            val verifyRes = safeApiCall(ioDispatcher) { backendApi.verifyToken(bearer) }
            var verifyDto = verifyRes.getOrNull()
            if (verifyRes.isFailure) {
                val err = verifyRes.exceptionOrNull()
                if (err is NetworkError.NoInternet) {
                    _uiState.value = AdminRequestsUiState.OfflineLocked(security = baseSecurity.copy(isOnline = false))
                    return@launch
                }
                if (err is NetworkError.ServerError && err.code != 401 && err.code != 403) {
                    _uiState.value = AdminRequestsUiState.Error(
                        security = baseSecurity,
                        message = "Error al verificar token (HTTP ${err.code}). Verifica que el backend esté compilado y activo.",
                    )
                    return@launch
                }
            }
            if (verifyRes.isFailure || verifyDto == null || !verifyDto.valid) {
                val refreshed = refreshTokenInternal()
                if (!refreshed) {
                    _uiState.value = AdminRequestsUiState.SessionExpired(security = baseSecurity.copy(isTokenValid = false))
                    return@launch
                }
                val newBearer = "Bearer ${sessionStore.sessionFlow.value.authToken}"
                verifyDto = safeApiCall(ioDispatcher) { backendApi.verifyToken(newBearer) }.getOrNull()
            }

            val verifiedSecurity = AdminSessionSecurityState(
                isOnline = true,
                isTokenValid = true,
                tokenRemainingSeconds = verifyDto?.remainingSeconds?.takeIf { it > 0 } ?: 900,
                lastVerifiedAtUtc = verifyDto?.verifiedAtUtc.orEmpty().ifBlank { "Verificado" },
                verifiedSupervisorEmail = sessionStore.sessionFlow.value.userEmail,
            )

            val activeBearer = "Bearer ${sessionStore.sessionFlow.value.authToken}"
            val requestsRes = safeApiCall(ioDispatcher) { backendApi.getAdminRoleRequests(activeBearer) }
            if (requestsRes.isFailure) {
                val err = requestsRes.exceptionOrNull()
                if (err is NetworkError.NoInternet) {
                    _uiState.value = AdminRequestsUiState.OfflineLocked(security = verifiedSecurity.copy(isOnline = false))
                } else {
                    val detail = (err as? cl.duoc.iberomuseos.core.error.AppError)?.userMessage
                        ?: err?.message
                        ?: err?.javaClass?.simpleName
                        ?: "Error desconocido"
                    _uiState.value = AdminRequestsUiState.Error(
                        security = verifiedSecurity,
                        message = "No se pudieron cargar las solicitudes ($detail).",
                    )
                }
                return@launch
            }

            _uiState.value = AdminRequestsUiState.Ready(
                security = verifiedSecurity,
                requests = requestsRes.getOrNull().orEmpty().map { it.toDomain() },
            )
        }
    }

    fun refreshToken() {
        viewModelScope.launch {
            if (isOfflineProvider()) {
                _uiState.value = AdminRequestsUiState.OfflineLocked(
                    security = AdminSessionSecurityState(
                        isOnline = false,
                        isTokenValid = false,
                        verifiedSupervisorEmail = sessionStore.sessionFlow.value.userEmail,
                    )
                )
                return@launch
            }
            val ok = refreshTokenInternal()
            if (ok) {
                verifyAndLoad()
            } else {
                _uiState.value = AdminRequestsUiState.SessionExpired(
                    security = AdminSessionSecurityState(
                        isOnline = true,
                        isTokenValid = false,
                        verifiedSupervisorEmail = sessionStore.sessionFlow.value.userEmail,
                    )
                )
            }
        }
    }

    private suspend fun refreshTokenInternal(): Boolean = refreshMutex.withLock {
        val session = sessionStore.sessionFlow.value
        val refreshOrAccess = session.refreshToken.ifBlank { session.authToken }
        if (refreshOrAccess.isBlank()) return@withLock false
        val res = safeApiCall(ioDispatcher) { backendApi.refreshToken("Bearer $refreshOrAccess") }
        val dto = res.getOrNull() ?: return@withLock false
        val newToken = dto.accessToken ?: dto.token ?: return@withLock false
        val newRefresh = dto.refreshToken ?: session.refreshToken
        val newExpiry = dto.expiresAtEpochMs
            ?: dto.expiresInSeconds?.let { System.currentTimeMillis() + it * 1000L }
            ?: 0L
        sessionStore.updateTokens(newToken, newExpiry, newRefresh)
        true
    }

    fun decideRequest(requestId: String, decision: RoleRequestStatus, reason: String) {
        val current = _uiState.value as? AdminRequestsUiState.Ready ?: return
        if (isOfflineProvider()) {
            _uiState.value = AdminRequestsUiState.OfflineLocked(security = current.security.copy(isOnline = false))
            return
        }
        if (!current.security.isTokenValid || current.processingRequestId != null) return

        viewModelScope.launch {
            _uiState.value = current.copy(processingRequestId = requestId)
            val bearer = "Bearer ${sessionStore.sessionFlow.value.authToken}"
            val res = safeApiCall(ioDispatcher) {
                backendApi.decideRoleRequest(bearer, requestId, RoleDecisionRequestDto(decision.name, reason))
            }
            if (res.isFailure) {
                val err = res.exceptionOrNull()
                _uiState.value = when (err) {
                    is NetworkError.NoInternet -> AdminRequestsUiState.OfflineLocked(security = current.security.copy(isOnline = false))
                    is NetworkError.ServerError -> {
                        if (err.code == 401) AdminRequestsUiState.SessionExpired(security = current.security.copy(isTokenValid = false))
                        else current.copy(
                            processingRequestId = null,
                            lastActionFeedback = err.serverMessage ?: "No se pudo registrar la decisión.",
                        )
                    }
                    else -> current.copy(
                        processingRequestId = null,
                        lastActionFeedback = err?.message ?: "No se pudo registrar la decisión.",
                    )
                }
                return@launch
            }
            val updatedItem = res.getOrNull()?.request?.toDomain()
            val updatedList = current.requests.map { item ->
                if (item.requestId == requestId && updatedItem != null) updatedItem else item
            }
            _uiState.value = current.copy(
                requests = updatedList,
                processingRequestId = null,
                lastActionFeedback = res.getOrNull()?.message ?: "Solicitud $requestId actualizada (${decision.label}).",
            )
        }
    }

    private fun RemoteRoleRequestDto.toDomain(): RoleRequestItem = RoleRequestItem(
        requestId = requestId,
        requesterName = requesterName,
        requesterEmail = requesterEmail,
        requestedRole = UserRole.entries.firstOrNull { it.name.equals(requestedRole, ignoreCase = true) } ?: UserRole.GENERAL,
        institutionName = institutionName,
        affiliationCode = affiliationCode,
        requestedAtUtc = requestedAtUtc,
        status = RoleRequestStatus.entries.firstOrNull { it.name.equals(status, ignoreCase = true) } ?: RoleRequestStatus.PENDING,
        lastAudit = lastAudit?.toDomain(),
    )

    private fun RoleAuditDto.toDomain(): RoleAuditEntry = RoleAuditEntry(
        auditId = auditId,
        supervisorName = supervisorName,
        supervisorEmail = supervisorEmail,
        decision = RoleRequestStatus.entries.firstOrNull { it.name.equals(decision, ignoreCase = true) } ?: RoleRequestStatus.PENDING,
        decidedAtUtc = decidedAtUtc,
        originContext = originContext,
        reason = reason,
    )
}
