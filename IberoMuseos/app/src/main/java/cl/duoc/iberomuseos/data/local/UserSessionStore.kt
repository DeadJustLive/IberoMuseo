// @pca:start
// @id(data.local.session)
// @kind(util)
// @limit(lines: 160)
// @contract(store: UserSessionStore, UserSessionData, UserPreferencesData)
// @relates(feature.auth.model)
// @desc(Almacen reactivo y persistente en SharedPreferences de sesion institucional, rol y preferencias de usuario)
// @pca:end
package cl.duoc.iberomuseos.data.local

import android.content.Context
import android.content.SharedPreferences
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
    val phone: String = "+56 9 8765 4321",
    val isGuest: Boolean = false,
    val isAuthenticated: Boolean = false,
) {
    val discountPercentage: Int get() = role.discountPercentage
    val hasDiscount: Boolean get() = discountPercentage > 0
    val badgeLabel: String get() = role.badgeLabel
}

data class UserPreferencesData(
    val notificationsEnabled: Boolean = true,
    val unitSystemName: String = "METRIC",
    val languageCode: String = "ES",
    val shippingStreet: String = "Av. España",
    val shippingNumber: String = "8",
    val shippingCity: String = "Santiago Centro",
    val shippingRegion: String = "Región Metropolitana",
    val shippingPhone: String = "+56 9 8765 4321",
)

object UserSessionStore {
    private const val PREFS_NAME = "iberomuseos_user_session_prefs"
    private var prefs: SharedPreferences? = null

    private val _sessionFlow = MutableStateFlow(UserSessionData())
    val sessionFlow: StateFlow<UserSessionData> = _sessionFlow.asStateFlow()

    private val _preferencesFlow = MutableStateFlow(UserPreferencesData())
    val preferencesFlow: StateFlow<UserPreferencesData> = _preferencesFlow.asStateFlow()

    fun init(context: Context) {
        val sp = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sp
        val roleName = sp.getString("role", UserRole.RESEARCHER.name) ?: UserRole.RESEARCHER.name
        val resolvedRole = UserRole.entries.firstOrNull { it.name == roleName } ?: UserRole.RESEARCHER
        _sessionFlow.value = UserSessionData(
            userName = sp.getString("userName", "Dra. Fernanda Campos") ?: "Dra. Fernanda Campos",
            userEmail = sp.getString("userEmail", "f.campos@museos.cl") ?: "f.campos@museos.cl",
            role = resolvedRole,
            institutionOrUniversity = sp.getString("institution", "Centro Nacional de Conservación y Restauración") ?: "",
            careerOrId = sp.getString("careerOrId", "ORCID: 0000-0002-1825-0097") ?: "",
            phone = sp.getString("phone", "+56 9 8765 4321") ?: "+56 9 8765 4321",
            isGuest = sp.getBoolean("isGuest", false),
            isAuthenticated = sp.getBoolean("isAuthenticated", false),
        )
        _preferencesFlow.value = UserPreferencesData(
            notificationsEnabled = sp.getBoolean("notificationsEnabled", true),
            unitSystemName = sp.getString("unitSystemName", "METRIC") ?: "METRIC",
            languageCode = sp.getString("languageCode", "ES") ?: "ES",
            shippingStreet = sp.getString("shippingStreet", "Av. España") ?: "Av. España",
            shippingNumber = sp.getString("shippingNumber", "8") ?: "8",
            shippingCity = sp.getString("shippingCity", "Santiago Centro") ?: "Santiago Centro",
            shippingRegion = sp.getString("shippingRegion", "Región Metropolitana") ?: "Región Metropolitana",
            shippingPhone = sp.getString("shippingPhone", "+56 9 8765 4321") ?: "+56 9 8765 4321",
        )
    }

    fun isAuthenticated(): Boolean = _sessionFlow.value.isAuthenticated

    fun updateSession(
        name: String,
        email: String,
        role: UserRole,
        institutionOrUniversity: String = "",
        careerOrId: String = "",
        isGuest: Boolean = false,
    ) {
        val updated = _sessionFlow.value.copy(
            userName = name,
            userEmail = email,
            role = role,
            institutionOrUniversity = institutionOrUniversity,
            careerOrId = careerOrId,
            isGuest = isGuest,
            isAuthenticated = true,
        )
        _sessionFlow.value = updated
        saveSessionToDisk(updated)
    }

    fun updateProfileDetails(name: String, email: String, phone: String) {
        val updated = _sessionFlow.value.copy(userName = name, userEmail = email, phone = phone)
        _sessionFlow.value = updated
        saveSessionToDisk(updated)
    }

    fun updatePreferences(transform: UserPreferencesData.() -> UserPreferencesData) {
        val updated = _preferencesFlow.value.transform()
        _preferencesFlow.value = updated
        prefs?.edit()?.apply {
            putBoolean("notificationsEnabled", updated.notificationsEnabled)
            putString("unitSystemName", updated.unitSystemName)
            putString("languageCode", updated.languageCode)
            putString("shippingStreet", updated.shippingStreet)
            putString("shippingNumber", updated.shippingNumber)
            putString("shippingCity", updated.shippingCity)
            putString("shippingRegion", updated.shippingRegion)
            putString("shippingPhone", updated.shippingPhone)
            apply()
        }
    }

    fun clearSession(asGuest: Boolean = false) {
        val updated = UserSessionData(
            userName = "Invitado",
            userEmail = "",
            role = UserRole.GENERAL,
            institutionOrUniversity = "",
            careerOrId = "",
            phone = _sessionFlow.value.phone,
            isGuest = true,
            isAuthenticated = asGuest,
        )
        _sessionFlow.value = updated
        saveSessionToDisk(updated)
    }

    fun resetAllToDefaults() {
        prefs?.edit()?.clear()?.apply()
        _sessionFlow.value = UserSessionData()
        _preferencesFlow.value = UserPreferencesData()
    }

    private fun saveSessionToDisk(data: UserSessionData) {
        prefs?.edit()?.apply {
            putString("userName", data.userName)
            putString("userEmail", data.userEmail)
            putString("role", data.role.name)
            putString("institution", data.institutionOrUniversity)
            putString("careerOrId", data.careerOrId)
            putString("phone", data.phone)
            putBoolean("isGuest", data.isGuest)
            putBoolean("isAuthenticated", data.isAuthenticated)
            apply()
        }
    }
}
