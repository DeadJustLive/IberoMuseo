// @pca:start
// @id(app.main)
// @kind(component)
// @limit(lines: 80)
// @relates(app.entry)
// @relates(core.theme)
// @relates(feature.shell)
// @desc(Actividad principal que monta el contenido Compose de la aplicación)
// @pca:end
package cl.duoc.iberomuseos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.shell.ui.MuseoShell

/**
 * Actividad principal. Monta el tema de marca y el shell de navegación de la aplicación.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IberoMuseosTheme {
                MuseoShell()
            }
        }
    }
}
