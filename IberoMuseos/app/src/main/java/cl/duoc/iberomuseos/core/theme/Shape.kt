// @pca:start
// @id(core.theme.shape)
// @kind(theme)
// @limit(lines: 30)
// @contract(shapes: extraSmall, small, medium, large, extraLarge)
// @desc(Formas y radios de esquina de la marca para Material 3)
// @pca:end
package cl.duoc.iberomuseos.core.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** Radios de esquina de la marca: de 4dp (chips/campos) a 28dp (hojas y diálogos). */
val IberoMuseosShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
