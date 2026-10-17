// @pca:start
// @id(core.theme.color)
// @kind(theme)
// @limit(lines: 110)
// @contract(roles: darkColorScheme, palette)
// @desc(Paleta de marca de mockups/design.md y esquema dark-only de Material 3)
// @pca:end
package cl.duoc.iberomuseos.core.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

// ===== Paleta de marca — mockups/design.md (fuente de verdad cromática) =====
// Único archivo donde se permiten literales HEX (CMP-THM-01).
val NewCork = Color(0xFFB89C6B) // primary: CTA, acentos y bordes destacados
val FolkstoneGrey = Color(0xFF5F677A) // secondary: bordes, íconos y estados deshabilitados
val HauntedDreams = Color(0xFF323754) // surface: contenedores, tarjetas y barras elevadas
val Nightwalker = Color(0xFF161A37) // background: fondo general de la aplicación
val RiverStyx = Color(0xFF141625) // onPrimary y fondos profundos (contraste de accesibilidad)
val TextPrimary = Color(0xFFF8F9FA) // onBackground / onSurface: texto sobre fondos oscuros

// ===== Derivados de la paleta de marca (para los roles "container" de M3) =====
val NewCorkDim = Color(0xFF4A3F2A) // New Cork oscurecido: primaryContainer / tertiaryContainer
val NewCorkSoft = Color(0xFFE9D8B0) // New Cork aclarado: onPrimaryContainer / inversePrimary
val FolkstoneDim = Color(0xFF2A2F44) // Folkstone Grey oscurecido: secondaryContainer
val FolkstoneSoft = Color(0xFFD3D7E3) // Folkstone Grey aclarado: onSecondaryContainer
val FolkstoneLight = Color(0xFFA7AEBF) // Folkstone aclarado para TEXTO secundario (onSurfaceVariant): ≈5.2:1 sobre Haunted Dreams (WCAG AA)

// ===== Roles funcionales NO de marca =====
// design.md no define semántica de error, divisores ni elevación tonal. Estos valores son
// funcionales: sostienen el tema oscuro sin introducir colores nuevos de identidad.
val ErrorRed = Color(0xFFEF4444) // error
val ErrorDim = Color(0xFF7F1D1D) // errorContainer
val ErrorSoft = Color(0xFFFECACA) // onErrorContainer
val OutlineVariantSoft = Color(0xFF3A3F5C) // outlineVariant: divisores sutiles
val SurfaceDeep = Color(0xFF0E1020) // surfaceDim / surfaceContainerLowest
val SurfaceLow = Color(0xFF1B203F) // surfaceContainerLow
val SurfaceMid = Color(0xFF212648) // surfaceContainer
val SurfaceHigh = Color(0xFF2A3054) // surfaceContainerHigh
val SurfaceBrightTone = Color(0xFF3C4266) // surfaceBright

/** Esquema único de la app: la marca no contempla modo claro (dark-only global). */
val IberoMuseosDarkColorScheme = darkColorScheme(
    primary = NewCork,
    onPrimary = RiverStyx,
    primaryContainer = NewCorkDim,
    onPrimaryContainer = NewCorkSoft,
    inversePrimary = NewCorkSoft,
    secondary = FolkstoneGrey,
    onSecondary = TextPrimary,
    secondaryContainer = FolkstoneDim,
    onSecondaryContainer = FolkstoneSoft,
    tertiary = NewCork,
    onTertiary = RiverStyx,
    tertiaryContainer = NewCorkDim,
    onTertiaryContainer = NewCorkSoft,
    background = Nightwalker,
    onBackground = TextPrimary,
    surface = HauntedDreams,
    onSurface = TextPrimary,
    surfaceVariant = HauntedDreams,
    onSurfaceVariant = FolkstoneLight,
    surfaceTint = NewCork,
    inverseSurface = TextPrimary,
    inverseOnSurface = Nightwalker,
    error = ErrorRed,
    onError = RiverStyx,
    errorContainer = ErrorDim,
    onErrorContainer = ErrorSoft,
    outline = FolkstoneGrey,
    outlineVariant = OutlineVariantSoft,
    scrim = RiverStyx,
    surfaceBright = SurfaceBrightTone,
    surfaceDim = SurfaceDeep,
    surfaceContainerLowest = SurfaceDeep,
    surfaceContainerLow = SurfaceLow,
    surfaceContainer = SurfaceMid,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = HauntedDreams,
)
