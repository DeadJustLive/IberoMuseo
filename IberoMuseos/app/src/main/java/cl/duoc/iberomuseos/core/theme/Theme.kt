// @pca:start
// @id(core.theme)
// @kind(theme)
// @limit(lines: 110)
// @contract(theme: IberoMuseosTheme(content)
// @relates(core.theme.color)
// @relates(core.theme.type)
// @relates(core.theme.shape)
// @relates(core.theme.spacing)
// @relates(core.i18n.language)
// @relates(core.i18n.strings)
// @relates(core.i18n.translations)
// @desc(Tema dark-only global que provee colores, formas, espaciado, diccionario multi-idioma LocalAppStrings y tipografía adaptativa por idioma)
// @pca:end
package cl.duoc.iberomuseos.core.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.i18n.AppTranslations
import cl.duoc.iberomuseos.core.i18n.LanguageManager
import cl.duoc.iberomuseos.core.i18n.LocalAppStrings

/**
 * Tema global de IberoMuseos (dark-only).
 * Observa [LanguageManager.languageFlow] para publicar el diccionario [LocalAppStrings] del idioma
 * activo y conmutar automáticamente la tipografía ([typographyForScript]) cuando se selecciona un
 * sistema de escritura no latino como Chino Simplificado (CJK).
 */
@Composable
fun IberoMuseosTheme(content: @Composable () -> Unit) {
    val currentLanguage by LanguageManager.languageFlow.collectAsState()
    val strings = AppTranslations.forLanguage(currentLanguage)
    val adaptiveTypography = typographyForScript(currentLanguage.scriptType)

    CompositionLocalProvider(
        LocalSpacing provides Spacing(),
        LocalAppStrings provides strings,
    ) {
        MaterialTheme(
            colorScheme = IberoMuseosDarkColorScheme,
            typography = adaptiveTypography,
            shapes = IberoMuseosShapes,
            content = content,
        )
    }
}

@Preview(name = "Tema dark-only", showBackground = true, widthDp = 360)
@Composable
private fun ThemePreview() {
    IberoMuseosTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(spacing.md),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text("Playfair Display (títulos)", style = MaterialTheme.typography.headlineMedium)
                Text("Inter (cuerpo y UI)", style = MaterialTheme.typography.bodyLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Swatch(MaterialTheme.colorScheme.primary)
                    Swatch(MaterialTheme.colorScheme.secondary)
                    Swatch(MaterialTheme.colorScheme.surfaceVariant)
                    Swatch(MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun Swatch(color: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(MaterialTheme.shapes.small)
            .background(color),
    )
}
