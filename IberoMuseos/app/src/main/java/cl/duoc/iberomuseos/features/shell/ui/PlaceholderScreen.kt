// @pca:start
// @id(feature.shell.placeholder)
// @kind(component)
// @limit(lines: 50)
// @contract(composable: PlaceholderScreen(title, modifier))
// @relates(core.theme)
// @desc(Pantalla provisional que centra el nombre del destino mientras las features reales no existen)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Marcador de posición de un destino del shell. Lo reemplaza la pantalla real de cada feature
 * en su ticket correspondiente (T-UI-01, T09, T13, T17, T-SETTINGS-01).
 */
@Composable
fun PlaceholderScreen(title: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
    }
}
