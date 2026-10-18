// @pca:start
// @id(splash.previews)
// @kind(preview)
// @limit(lines: 50)
// @contract(previews: SplashScreen(Loading, Ready))
// @relates(splash.screen)
// @relates(splash.uistate)
// @relates(core.theme)
// @desc(Previews de Android Studio de los dos estados de la pantalla de bienvenida)
// @pca:end
package cl.duoc.iberomuseos.features.splash.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.splash.data.SplashSampleData

@Preview(name = "Splash · cargando", showBackground = true, heightDp = 900)
@Composable
private fun SplashLoadingPreview() {
    IberoMuseosTheme {
        SplashScreen(
            uiState = SplashUiState.Loading(
                message = SplashSampleData.loadingMessages.first(),
                progress = 0.65f,
            ),
            onEnterApp = {},
        )
    }
}

@Preview(name = "Splash · listo", showBackground = true, heightDp = 900)
@Composable
private fun SplashReadyPreview() {
    IberoMuseosTheme {
        SplashScreen(uiState = SplashUiState.Ready, onEnterApp = {})
    }
}
