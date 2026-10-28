// @pca:start
// @id(settings.sampledata)
// @kind(util)
// @limit(lines: 55)
// @contract(data: profile, shippingData, defaultUnitSystem, BUILD_LABEL, NOTIFICATIONS_ENABLED_DEFAULT)
// @relates(settings.models)
// @desc(Datos sintéticos del perfil, despacho y etiquetas de laboratorio para Ajustes)
// @pca:end
package cl.duoc.iberomuseos.features.settings.data

import cl.duoc.iberomuseos.features.settings.model.PersonalShippingData
import cl.duoc.iberomuseos.features.settings.model.UnitSystem
import cl.duoc.iberomuseos.features.settings.model.UserProfile

/**
 * Datos 100 % sintéticos de la pantalla de Ajustes, en cumplimiento de las Leyes N.º 21.719 y
 * N.º 19.628: no hay datos personales reales.
 */
object SettingsSampleData {

    val profile: UserProfile = UserProfile(
        name = "Freddy Campos",
        role = "Investigador Museológico · DSY1105",
        email = "investigador.demo@museomuseos.cl",
        initials = "FC",
        phone = "+56 9 8765 4321",
    )

    val shippingData: PersonalShippingData = PersonalShippingData(
        street = "Av. España",
        number = "8",
        city = "Santiago Centro",
        region = "Región Metropolitana",
        phone = "+56 9 8765 4321",
    )

    val defaultUnitSystem: UnitSystem = UnitSystem.METRIC

    /** Etiqueta de laboratorio que acompaña a la versión del sistema. */
    const val BUILD_LABEL: String = "DSY1105-CITT"

    /** Estado inicial del switch de notificaciones mientras T14 no persista la preferencia. */
    const val NOTIFICATIONS_ENABLED_DEFAULT: Boolean = true
}
