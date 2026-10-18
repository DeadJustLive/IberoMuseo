// @pca:start
// @id(settings.sampledata)
// @kind(util)
// @limit(lines: 50)
// @contract(data: profile, BUILD_LABEL, NOTIFICATIONS_ENABLED_DEFAULT)
// @relates(settings.models)
// @desc(Datos sintéticos del perfil y etiquetas de laboratorio para la pantalla de Configuración y Perfil)
// @pca:end
package cl.duoc.iberomuseos.features.settings.data

import cl.duoc.iberomuseos.features.settings.model.UserProfile

/**
 * Datos 100 % sintéticos de la pantalla de Ajustes, en cumplimiento de las Leyes N.º 21.719 y
 * N.º 19.628: no hay datos personales reales. T08 (sincronización de Room) y T14 (persistencia)
 * reemplazarán esta fuente por el repositorio local; la UI no cambia porque solo consume
 * [cl.duoc.iberomuseos.features.settings.ui.SettingsUiState].
 */
object SettingsSampleData {

    val profile: UserProfile = UserProfile(
        name = "Freddy Campos",
        role = "Investigador Museológico · DSY1105",
        email = "investigador.demo@museomuseos.cl",
        initials = "FC",
    )

    /** Etiqueta de laboratorio que acompaña a la versión del sistema. */
    const val BUILD_LABEL: String = "DSY1105-CITT"

    /** Estado inicial del switch de notificaciones mientras T14 no persista la preferencia. */
    const val NOTIFICATIONS_ENABLED_DEFAULT: Boolean = true
}
