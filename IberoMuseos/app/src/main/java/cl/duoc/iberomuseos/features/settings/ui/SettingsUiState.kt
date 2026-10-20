// @pca:start
// @id(settings.uistate)
// @kind(model)
// @limit(lines: 50)
// @contract(state: SettingsUiState(profile, notificationsEnabled, isDebugBuild, appVersion, buildLabel, selectedLanguage)
// @relates(settings.models)
// @desc(Estado inmutable de la pantalla de Configuración y Perfil con idioma y tipografía activa)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui

import androidx.compose.runtime.Immutable
import cl.duoc.iberomuseos.features.settings.model.SettingsLanguageOption
import cl.duoc.iberomuseos.features.settings.model.UserProfile

/**
 * Estado inmutable de Configuración y Perfil (UDF).
 *
 * Incluye [selectedLanguage] para el selector de idioma y escritura adaptativa (`ES / PT / EN / ZH`).
 */
@Immutable
data class SettingsUiState(
    val profile: UserProfile,
    val notificationsEnabled: Boolean,
    val isDebugBuild: Boolean,
    val appVersion: String,
    val buildLabel: String,
    val selectedLanguage: SettingsLanguageOption = SettingsLanguageOption.ES,
)
