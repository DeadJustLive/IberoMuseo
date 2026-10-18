// @pca:start
// @id(app.main)
// @kind(component)
// @limit(lines: 80)
// @relates(app.entry)
// @relates(core.theme)
// @relates(app.root)
// @desc(Actividad principal que monta el tema de marca y la navegación raíz Splash a Shell de la aplicación)
// @pca:end
package cl.duoc.iberomuseos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import cl.duoc.iberomuseos.app.IberoMuseosApp
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme

/**
 * Actividad principal. Monta el tema de marca y la navegación raíz (Splash → Shell) de la app.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IberoMuseosTheme {
                IberoMuseosApp()
            }
        }
    }
}
