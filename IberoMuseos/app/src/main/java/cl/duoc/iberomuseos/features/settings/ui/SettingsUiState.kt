// @pca:start
// @id(settings.uistate)
// @kind(model)
// @limit(lines: 50)
// @contract(state: SettingsUiState(profile, notificationsEnabled, isDebugBuild, appVersion, buildLabel))
// @relates(settings.models)
// @desc(Estado inmutable de la pantalla de Configuración y Perfil)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui

import androidx.compose.runtime.Immutable
import cl.duoc.iberomuseos.features.settings.model.UserProfile

/**
 * Estado inmutable de Configuración y Perfil (UDF).
 *
 * Excepción documentada de `CONV-UI-02`: esta pantalla no modela `Loading`/`Empty`/`Error` porque
 * todos sus datos son locales y síncronos (perfil sintético, preferencia en memoria y metadatos del
 * build), así que esos estados serían estado muerto que nunca se alcanza. Cuando T08 (Room) y T14
 * (persistencia) aporten datos asíncronos, la pantalla migrará a un `sealed interface` con los
 * cuatro estados exigidos.
 */
@Immutable
data class SettingsUiState(
    val profile: UserProfile,
    val notificationsEnabled: Boolean,
    val isDebugBuild: Boolean,
    val appVersion: String,
    val buildLabel: String,
)
