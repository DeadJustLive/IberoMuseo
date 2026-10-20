// @pca:start
// @id(settings.viewmodel)
// @kind(component)
// @limit(lines: 75)
// @contract(state: StateFlow<SettingsUiState>)
// @relates(settings.uistate)
// @relates(settings.sampledata)
// @relates(core.i18n.language)
// @desc(ViewModel de Configuración y Perfil: expone estado, notificaciones y sincroniza idioma/tipografía global con LanguageManager)
// @pca:end
package cl.duoc.iberomuseos.features.settings.viewmodel

import androidx.lifecycle.ViewModel
import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.core.i18n.AppLanguage
import cl.duoc.iberomuseos.core.i18n.LanguageManager
import cl.duoc.iberomuseos.features.settings.data.SettingsSampleData
import cl.duoc.iberomuseos.features.settings.model.SettingsLanguageOption
import cl.duoc.iberomuseos.features.settings.ui.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            profile = SettingsSampleData.profile,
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

    fun onNotificationsChange(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }

    fun onLanguageChange(language: SettingsLanguageOption) {
        _uiState.update { it.copy(selectedLanguage = language) }
        val target = AppLanguage.entries.firstOrNull { it.code == language.code } ?: AppLanguage.ES
        LanguageManager.setLanguage(target)
    }
}
