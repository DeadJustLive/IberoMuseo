// @pca:start
// @id(core.theme.color)
// @kind(theme)
// @limit(lines: 110)
// @contract(roles: darkColorScheme, palette)
// @desc(Paleta de marca de mockups/design.md y esquema dark-only de Material 3 con alto contraste en botones primarios y tonales)
// @pca:end
package cl.duoc.iberomuseos.core.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

// ===== Paleta de marca — mockups/design.md (fuente de verdad cromática) =====
val NewCork = Color(0xFFB89C6B) // primary: CTA, acentos y bordes destacados
val FolkstoneGrey = Color(0xFF5F677A) // secondary: bordes, íconos y estados deshabilitados
val HauntedDreams = Color(0xFF323754) // surface / secondaryContainer: contenedores, tarjetas y botones tonales
val Nightwalker = Color(0xFF161A37) // background: fondo general de la aplicación
val RiverStyx = Color(0xFF141625) // onPrimary y fondos profundos de barra inferior/footers
val TextPrimary = Color(0xFFF8F9FA) // onBackground / onSurface / onSecondaryContainer: texto e íconos blancos nítidos

// ===== Derivados de la paleta de marca =====
val NewCorkDim = Color(0xFF4A3F2A) // New Cork oscurecido: primaryContainer
val NewCorkSoft = Color(0xFFE9D8B0) // New Cork aclarado: onPrimaryContainer / inversePrimary
val FolkstoneDim = Color(0xFF2A2F44)
val FolkstoneSoft = Color(0xFFD3D7E3)
val FolkstoneLight = Color(0xFFA7AEBF) // Texto secundario (onSurfaceVariant): ≈5.2:1 sobre Haunted Dreams (WCAG AA)

// ===== Roles funcionales =====
val ErrorRed = Color(0xFFEF4444)
val ErrorDim = Color(0xFF7F1D1D)
val ErrorSoft = Color(0xFFFECACA)
val OutlineVariantSoft = Color(0xFF3A3F5C)
val SurfaceDeep = Color(0xFF0E1020)
val SurfaceLow = Color(0xFF1B203F)
val SurfaceMid = Color(0xFF212648)
val SurfaceHigh = Color(0xFF2A3054)
val SurfaceBrightTone = Color(0xFF3C4266)

/**
 * Esquema cromático fiel a `mockups/design.md`:
 * - Botones primarios (`Button`, `FilledIconButton`, `ExtendedFloatingActionButton`):
 *   fondo `NewCork (#B89C6B)` y texto/icono `RiverStyx (#141625)`.
 * - Botones secundarios/tonales (`FilledTonalButton`, `FilledTonalIconButton`):
 *   fondo `HauntedDreams (#323754)` e icono/texto `TextPrimary (#F8F9FA)`.
 */
val IberoMuseosDarkColorScheme = darkColorScheme(
    primary = NewCork,
    onPrimary = RiverStyx,
    primaryContainer = NewCorkDim,
    onPrimaryContainer = NewCorkSoft,
    inversePrimary = NewCorkSoft,
    secondary = FolkstoneGrey,
    onSecondary = TextPrimary,
    secondaryContainer = HauntedDreams,
    onSecondaryContainer = TextPrimary,
    tertiary = NewCork,
    onTertiary = RiverStyx,
    tertiaryContainer = NewCorkDim,
    onTertiaryContainer = NewCorkSoft,
    background = Nightwalker,
    onBackground = TextPrimary,
    surface = HauntedDreams,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHigh,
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
