// @pca:start
// @id(core.theme.spacing)
// @kind(theme)
// @limit(lines: 50)
// @contract(spacing: xxs, xs, sm, md, lg, xl, xxl, LocalSpacing)
// @desc(Escala de espaciado sobre grilla de 4dp expuesta vía CompositionLocal (LocalSpacing))
// @pca:end
package cl.duoc.iberomuseos.core.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Grilla base de 4dp: [xxs]=4, [xs]=8, [sm]=12, [md]=16, [lg]=24, [xl]=32, [xxl]=48. */
@Immutable
data class Spacing(
    val xxs: Dp = 4.dp,
    val xs: Dp = 8.dp,
    val sm: Dp = 12.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 24.dp,
    val xl: Dp = 32.dp,
    val xxl: Dp = 48.dp,
)

/**
 * Local con valor por defecto seguro: un Composable aislado (p. ej. un @Preview sin envolver)
 * recibe la grilla estándar en lugar de fallar.
 */
val LocalSpacing = staticCompositionLocalOf { Spacing() }

/** Acceso al espaciado del tema actual: `spacing.md`, `spacing.lg`, … */
val spacing: Spacing
    @Composable
    @ReadOnlyComposable
    get() = LocalSpacing.current
