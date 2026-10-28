// @pca:start
// @id(data.local.session)
// @kind(util)
// @limit(lines: 90)
// @contract(store: UserSessionStore, UserSessionData)
// @relates(feature.auth.model)
// @desc(Almacen reactivo de sesion institucional y beneficios activos por rol con StateFlow y Room-ready)
// @pca:end
package cl.duoc.iberomuseos.data.local

import cl.duoc.iberomuseos.features.auth.model.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSessionData(
    val userName: String = "Dra. Fernanda Campos",
    val userEmail: String = "f.campos@museos.cl",
    val role: UserRole = UserRole.RESEARCHER,
    val institutionOrUniversity: String = "Centro Nacional de Conservación y Restauración",
    val careerOrId: String = "ORCID: 0000-0002-1825-0097",
    val isGuest: Boolean = false,
) {
    val discountPercentage: Int get() = role.discountPercentage
    val hasDiscount: Boolean get() = discountPercentage > 0
    val badgeLabel: String get() = role.badgeLabel
}

object UserSessionStore {
    private val _sessionFlow = MutableStateFlow(UserSessionData())
    val sessionFlow: StateFlow<UserSessionData> = _sessionFlow.asStateFlow()

    fun updateSession(
        name: String,
        email: String,
        role: UserRole,
        institutionOrUniversity: String = "",
        careerOrId: String = "",
        isGuest: Boolean = false,
    ) {
        _sessionFlow.value = UserSessionData(
            userName = name,
            userEmail = email,
            role = role,
            institutionOrUniversity = institutionOrUniversity,
            careerOrId = careerOrId,
            isGuest = isGuest,
        )
    }

    fun clearSession() {
        _sessionFlow.value = UserSessionData(
            userName = "Invitado",
            userEmail = "",
            role = UserRole.GENERAL,
            institutionOrUniversity = "",
            careerOrId = "",
            isGuest = true,
        )
    }
}
