// @pca:start
// @id(feature.shell.previews)
// @kind(preview)
// @limit(lines: 40)
// @contract(previews: MuseoShell)
// @relates(feature.shell)
// @relates(core.theme)
// @desc(Preview de Android Studio del Shell completo: encabezado de marca, barra inferior y Home)
// @pca:end
package cl.duoc.iberomuseos.features.shell.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme

@Preview(name = "Shell · Inicio", showBackground = true, heightDp = 900)
@Composable
private fun MuseoShellPreview() {
    IberoMuseosTheme {
        MuseoShell()
    }
}
