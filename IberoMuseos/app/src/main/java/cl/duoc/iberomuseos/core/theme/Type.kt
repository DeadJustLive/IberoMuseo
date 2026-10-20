// @pca:start
// @id(core.theme.type)
// @kind(theme)
// @limit(lines: 135)
// @contract(typography: IberoMuseosTypography, typographyForScript(scriptType), ScriptFontPair, ScriptFontRegistry, families: PlayfairDisplay, Inter)
// @relates(core.i18n.language)
// @desc(Sistema tipográfico adaptable por escritura: Playfair Display + Inter para alfabeto latino y SansSerif/Noto CJK con interlineado extendido para chino u otros idiomas)
// @pca:end
package cl.duoc.iberomuseos.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.i18n.ScriptType

val PlayfairDisplay = FontFamily(Font(R.font.playfair_display_bold, weight = FontWeight.Bold))
val Inter = FontFamily(
    Font(R.font.inter_regular, weight = FontWeight.Normal),
    Font(R.font.inter_medium, weight = FontWeight.Medium),
)

/**
 * Define el par de fuentes (títulos y cuerpo) y ajustes métricos asociados a un sistema de escritura.
 * Si el desarrollador agrega un nuevo sistema de escritura en [ScriptType] (por ejemplo, Árabe, Cirílico
 * o Japonés), basta con registrar su [ScriptFontPair] en [ScriptFontRegistry].
 */
data class ScriptFontPair(
    val headingFamily: FontFamily,
    val bodyFamily: FontFamily,
    val lineHeightMultiplier: Float,
    val allowTightTracking: Boolean,
)

val ScriptFontRegistry: Map<ScriptType, ScriptFontPair> = mapOf(
    ScriptType.LATIN to ScriptFontPair(
        headingFamily = PlayfairDisplay,
        bodyFamily = Inter,
        lineHeightMultiplier = 1.0f,
        allowTightTracking = true,
    ),
    // Para Chino (CJK) u otros alfabetos no latinos, Playfair Display no contiene ideogramas Han;
    // se conmuta automáticamente a SansSerif / NotoSans CJK del sistema con interlineado 1.15x y tracking neutro.
    ScriptType.CJK to ScriptFontPair(
        headingFamily = FontFamily.SansSerif,
        bodyFamily = FontFamily.SansSerif,
        lineHeightMultiplier = 1.15f,
        allowTightTracking = false,
    ),
)

/**
 * Construye dinámicamente la escala [Typography] según el [ScriptType] del idioma activo.
 */
fun typographyForScript(scriptType: ScriptType): Typography {
    val pair = ScriptFontRegistry[scriptType] ?: ScriptFontRegistry.getValue(ScriptType.LATIN)
    val h = pair.headingFamily
    val b = pair.bodyFamily
    val m = pair.lineHeightMultiplier
    val track = if (pair.allowTightTracking) 1f else 0f

    return Typography(
        displayLarge = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = (64 * m).sp, letterSpacing = (-0.25 * track).sp),
        displayMedium = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 45.sp, lineHeight = (52 * m).sp, letterSpacing = 0.sp),
        displaySmall = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = (44 * m).sp, letterSpacing = 0.sp),
        headlineLarge = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = (40 * m).sp, letterSpacing = 0.sp),
        headlineMedium = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = (36 * m).sp, letterSpacing = 0.sp),
        headlineSmall = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = (32 * m).sp, letterSpacing = 0.sp),
        titleLarge = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = (28 * m).sp, letterSpacing = 0.sp),
        titleMedium = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = (24 * m).sp, letterSpacing = (0.15 * track).sp),
        titleSmall = TextStyle(fontFamily = h, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = (20 * m).sp, letterSpacing = (0.1 * track).sp),
        bodyLarge = TextStyle(fontFamily = b, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = (24 * m).sp, letterSpacing = (0.5 * track).sp),
        bodyMedium = TextStyle(fontFamily = b, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = (20 * m).sp, letterSpacing = (0.25 * track).sp),
        bodySmall = TextStyle(fontFamily = b, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = (16 * m).sp, letterSpacing = (0.4 * track).sp),
        labelLarge = TextStyle(fontFamily = b, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = (20 * m).sp, letterSpacing = (0.1 * track).sp),
        labelMedium = TextStyle(fontFamily = b, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = (16 * m).sp, letterSpacing = (0.5 * track).sp),
        labelSmall = TextStyle(fontFamily = b, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = (16 * m).sp, letterSpacing = (0.5 * track).sp),
    )
}

val IberoMuseosTypography = typographyForScript(ScriptType.LATIN)
