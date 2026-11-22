// @pca:start
// @id(feature.admin.catalog.state)
// @kind(model)
// @limit(lines: 60)
// @contract(states: VerifyingSession, OfflineLocked, SessionExpired, Ready, Error)
// @relates(feature.admin.model)
// @desc(Estados explícitos de UI para gestión CRUD de catálogo por administrador online-only)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui

import androidx.compose.runtime.Immutable
import cl.duoc.iberomuseos.core.network.api.RemoteCatalogItemDto
import cl.duoc.iberomuseos.features.admin.model.AdminSessionSecurityState

@Immutable
sealed interface AdminCatalogUiState {
    data object VerifyingSession : AdminCatalogUiState

    data class OfflineLocked(
        val security: AdminSessionSecurityState,
        val message: String = "El CRUD de catálogo requiere conexión activa para validar tu sesión.",
    ) : AdminCatalogUiState

    data class SessionExpired(
        val security: AdminSessionSecurityState,
        val message: String = "Tu token de administración expiró. Revalida tu sesión para editar el catálogo.",
    ) : AdminCatalogUiState

    data class Ready(
        val security: AdminSessionSecurityState,
        val items: List<RemoteCatalogItemDto>,
        val isSaving: Boolean = false,
        val actionFeedback: String? = null,
    ) : AdminCatalogUiState

    data class Error(
        val security: AdminSessionSecurityState,
        val message: String,
    ) : AdminCatalogUiState
}
