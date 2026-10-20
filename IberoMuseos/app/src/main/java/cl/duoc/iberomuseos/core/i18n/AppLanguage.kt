// @pca:start
// @id(core.i18n.language)
// @kind(model)
// @limit(lines: 90)
// @contract(models: ScriptType, AppLanguage, LanguageManager)
// @desc(Gestor reactivo de idioma (ES/PT/EN/ZH) y sistema de escritura (LATIN/CJK) para cambio dinámico de textos y fuentes)
// @pca:end
package cl.duoc.iberomuseos.core.i18n

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Define la familia de escritura del idioma activo para que [cl.duoc.iberomuseos.core.theme.typographyForScript]
 * seleccione automáticamente la fuente y métricas adecuadas (p. ej. NotoSans/SansSerif para ideogramas CJK).
 */
enum class ScriptType {
    LATIN,
    CJK,
}

/**
 * Idiomas soportados por la arquitectura centralizada de textos.
 * Para añadir un nuevo idioma basta con agregar una entrada aquí y su diccionario en [AppTranslations].
 */
enum class AppLanguage(
    val code: String,
    val displayName: String,
    val nativeName: String,
    val flagEmoji: String,
    val scriptType: ScriptType,
) {
    ES("es", "Español", "Español", "🇪🇸", ScriptType.LATIN),
    PT("pt", "Portugués", "Português", "🇧🇷", ScriptType.LATIN),
    EN("en", "Inglés", "English", "🇺🇸", ScriptType.LATIN),
    ZH("zh", "Chino Simplificado", "中文 (简体)", "🇨🇳", ScriptType.CJK),
}

/**
 * Estado global reactivo del idioma de la aplicación.
 */
object LanguageManager {
    private val _languageFlow = MutableStateFlow(AppLanguage.ES)
    val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

    val current: AppLanguage
        get() = _languageFlow.value

    fun setLanguage(language: AppLanguage) {
        _languageFlow.value = language
    }

    fun cycleLanguage(): AppLanguage {
        val all = AppLanguage.entries
        val next = all[(all.indexOf(_languageFlow.value) + 1) % all.size]
        _languageFlow.value = next
        return next
    }
}
