// @pca:start
// @id(settings.viewmodel)
// @kind(component)
// @limit(lines: 145)
// @contract(state: StateFlow<SettingsUiState>)
// @relates(settings.uistate)
// @relates(settings.sampledata)
// @relates(settings.models)
// @relates(core.i18n.language)
// @relates(data.local.sync)
// @relates(data.local.session)
// @desc(ViewModel de Configuración: expone estado, notificaciones, perfil, despacho, unidades y reseteo reactivo)
// @pca:end
package cl.duoc.iberomuseos.features.settings.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.i18n.AppLanguage
import cl.duoc.iberomuseos.core.i18n.LanguageManager
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.data.local.UserSessionData
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.settings.data.SettingsSampleData
import cl.duoc.iberomuseos.features.settings.model.PersonalShippingData
import cl.duoc.iberomuseos.features.settings.model.SettingsLanguageOption
import cl.duoc.iberomuseos.features.settings.model.UnitSystem
import cl.duoc.iberomuseos.features.settings.model.calculateInitials
import cl.duoc.iberomuseos.features.settings.ui.SettingsUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            profile = SettingsSampleData.profile,
            shippingData = SettingsSampleData.shippingData,
            unitSystem = SettingsSampleData.defaultUnitSystem,
            notificationsEnabled = SettingsSampleData.NOTIFICATIONS_ENABLED_DEFAULT,
            isDebugBuild = BuildConfig.DEBUG,
            appVersion = BuildConfig.VERSION_NAME,
            buildLabel = SettingsSampleData.BUILD_LABEL,
            selectedLanguage = SettingsLanguageOption.entries.firstOrNull {
                it.code == LanguageManager.current.code
            } ?: SettingsLanguageOption.ES,
        ),
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun syncSession(session: UserSessionData) {
        _uiState.update { current ->
            current.copy(
                profile = current.profile.copy(
                    name = session.userName,
                    email = session.userEmail,
                    role = if (session.institutionOrUniversity.isNotBlank()) {
                        "${session.role.label} · ${session.institutionOrUniversity}"
                    } else {
                        session.role.label
                    },
                    initials = calculateInitials(session.userName),
                ),
            )
        }
    }

    fun onNotificationsChange(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun onLanguageChange(language: SettingsLanguageOption) {
        _uiState.update { it.copy(selectedLanguage = language) }
        val target = AppLanguage.entries.firstOrNull { it.code == language.code } ?: AppLanguage.ES
        LanguageManager.setLanguage(target)
    }

    fun updateProfile(name: String, role: String, email: String, phone: String) {
        val initials = calculateInitials(name)
        _uiState.update {
            it.copy(
                profile = it.profile.copy(
                    name = name,
                    role = role,
                    email = email,
                    phone = phone,
                    initials = initials,
                ),
            )
        }
    }

    fun updateShippingData(street: String, number: String, city: String, region: String, phone: String) {
        _uiState.update {
            it.copy(
                shippingData = PersonalShippingData(
                    street = street,
                    number = number,
                    city = city,
                    region = region,
                    phone = phone,
                ),
            )
        }
    }

    fun updateUnitSystem(unit: UnitSystem) {
        _uiState.update { it.copy(unitSystem = unit) }
    }

    fun resetData(context: Context, onResetDone: () -> Unit = {}) {
        viewModelScope.launch {
            CartSessionStore.clear()
            UserSessionStore.clearSession()
            _uiState.update {
                it.copy(
                    profile = SettingsSampleData.profile,
                    shippingData = SettingsSampleData.shippingData,
                    unitSystem = SettingsSampleData.defaultUnitSystem,
                    notificationsEnabled = SettingsSampleData.NOTIFICATIONS_ENABLED_DEFAULT,
                    selectedLanguage = SettingsLanguageOption.ES,
                )
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    context.getString(R.string.settings_reset_toast_success),
                    Toast.LENGTH_SHORT,
                ).show()
                onResetDone()
            }
        }
    }
}
