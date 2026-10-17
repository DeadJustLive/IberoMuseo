// @pca:start
// @id(app.main)
// @kind(component)
// @limit(lines: 80)
// @relates(app.entry)
// @relates(core.theme)
// @desc(Actividad principal que monta el contenido Compose de la aplicación)
// @pca:end
package cl.duoc.iberomuseos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme

/**
 * Actividad principal. Por ahora solo monta un marcador de posición:
 * el shell de navegación llega en T03.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IberoMuseosTheme {
                PlaceholderContent()
            }
        }
    }
}

@Composable
private fun PlaceholderContent() {
    Text(text = "IberoMuseos")
}
