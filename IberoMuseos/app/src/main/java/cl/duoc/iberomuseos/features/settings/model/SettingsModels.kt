// @pca:start
// @id(settings.models)
// @kind(model)
// @limit(lines: 75)
// @contract(models: UserProfile, PersonalShippingData, UnitSystem, SettingsLanguageOption, SettingsActiveDialog)
// @desc(Modelos de dominio de Ajustes: perfil de usuario, despacho, unidades de medida y modales activos)
// @pca:end
package cl.duoc.iberomuseos.features.settings.model

import androidx.compose.runtime.Immutable

@Immutable
data class UserProfile(
    val name: String,
    val role: String,
    val email: String,
    val initials: String,
    val phone: String = "+56 9 8765 4321",
)

@Immutable
data class PersonalShippingData(
    val street: String = "Av. España",
    val number: String = "8",
    val city: String = "Santiago Centro",
    val region: String = "Región Metropolitana",
    val phone: String = "+56 9 8765 4321",
)

enum class UnitSystem(
    val label: String,
    val weightUnit: String,
    val dimensionUnit: String,
    val description: String,
) {
    METRIC("Métrico (kg / cm)", "kg", "cm", "Kilos y centímetros"),
    IMPERIAL("Imperial (lb / in)", "lb", "in", "Libras y pulgadas"),
}

enum class SettingsActiveDialog {
    EDIT_PROFILE,
    PERSONAL_DATA,
    SYNC_CACHE,
    UNITS,
    PRIVACY,
    ABOUT,
    RESET_DATA,
    LOGOUT,
    BACKEND_DIAGNOSTICS,
}

fun calculateInitials(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "IM"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first().uppercase()}${parts[1].first().uppercase()}"
    }
}

/** Opciones de idioma y sistema tipográfico adaptativo (Latín Playfair+Inter vs CJK Sans-Serif). */
enum class SettingsLanguageOption(
    val code: String,
    val label: String,
    val scriptSystem: String,
    val isCjk: Boolean,
) {
    ES("ES", "Español", "Playfair Display + Inter (Latín)", false),
    PT("PT", "Português", "Playfair Display + Inter (Latín)", false),
    EN("EN", "English", "Playfair Display + Inter (Latín)", false),
    ZH("ZH", "中文 CJK", "Sans-Serif CJK Adaptativa", true),
}
