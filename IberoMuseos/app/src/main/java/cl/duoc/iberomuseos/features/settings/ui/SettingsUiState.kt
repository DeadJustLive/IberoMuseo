// @pca:start
// @id(settings.uistate)
// @kind(model)
// @limit(lines: 50)
// @contract(state: SettingsUiState(profile, shippingData, unitSystem, notificationsEnabled, isDebugBuild, appVersion, buildLabel, selectedLanguage)
// @relates(settings.models)
// @desc(Estado inmutable de la pantalla de Configuración y Perfil con idioma, despacho y unidades)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui

import androidx.compose.runtime.Immutable
import cl.duoc.iberomuseos.features.settings.model.PersonalShippingData
import cl.duoc.iberomuseos.features.settings.model.SettingsLanguageOption
import cl.duoc.iberomuseos.features.settings.model.UnitSystem
import cl.duoc.iberomuseos.features.settings.model.UserProfile

/**
 * Estado inmutable de Configuración y Perfil (UDF).
 */
@Immutable
data class SettingsUiState(
    val profile: UserProfile,
    val shippingData: PersonalShippingData = PersonalShippingData(),
    val unitSystem: UnitSystem = UnitSystem.METRIC,
    val notificationsEnabled: Boolean,
    val isDebugBuild: Boolean,
    val appVersion: String,
    val buildLabel: String,
    val selectedLanguage: SettingsLanguageOption = SettingsLanguageOption.ES,
)
