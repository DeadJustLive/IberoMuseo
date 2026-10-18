// @pca:start
// @id(settings.viewmodel)
// @kind(component)
// @limit(lines: 70)
// @contract(state: StateFlow<SettingsUiState>)
// @relates(settings.uistate)
// @relates(settings.sampledata)
// @desc(ViewModel de Configuración y Perfil: expone el estado y la preferencia de notificaciones en memoria)
// @pca:end
package cl.duoc.iberomuseos.features.settings.viewmodel

import androidx.lifecycle.ViewModel
import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.features.settings.data.SettingsSampleData
import cl.duoc.iberomuseos.features.settings.ui.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * ViewModel de Configuración y Perfil (UDF): siembra el estado con datos sintéticos y los metadatos
 * del build, y es la única fuente de verdad de la pantalla. El switch de notificaciones solo vive en
 * memoria hasta que T18/T14 lo persistan.
 */
class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            profile = SettingsSampleData.profile,
            notificationsEnabled = SettingsSampleData.NOTIFICATIONS_ENABLED_DEFAULT,
            isDebugBuild = BuildConfig.DEBUG,
            appVersion = BuildConfig.VERSION_NAME,
            buildLabel = SettingsSampleData.BUILD_LABEL,
        ),
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    /** Cambia la preferencia de notificaciones (en memoria hasta que T18/T14 la persistan). */
    fun onNotificationsChange(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
    }
}
