// @pca:start
// @id(settings.models)
// @kind(model)
// @limit(lines: 40)
// @contract(models: UserProfile, SettingsLanguageOption)
// @desc(Modelo del perfil sintético y opciones de idioma/escritura adaptativa ES/PT/EN/ZH para Configuración)
// @pca:end
package cl.duoc.iberomuseos.features.settings.model

import androidx.compose.runtime.Immutable

@Immutable
data class UserProfile(
    val name: String,
    val role: String,
    val email: String,
    val initials: String,
)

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
