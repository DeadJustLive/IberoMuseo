// @pca:start
// @id(splash.route)
// @kind(component)
// @limit(lines: 70)
// @contract(composable: SplashRoute(onEnterApp, modifier, viewModel))
// @relates(splash.viewmodel)
// @relates(splash.screen)
// @desc(Composable stateful del Splash: conecta el ViewModel, gobierna el auto-avance y delega en SplashScreen)
// @pca:end
package cl.duoc.iberomuseos.features.splash.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.splash.viewmodel.SplashViewModel
import kotlinx.coroutines.delay

private const val AUTO_ADVANCE_MS = 4_000L

/**
 * Composable stateful del Splash: observa el [SplashViewModel] y delega el render en [SplashScreen].
 *
 * Cuando el estado queda [SplashUiState.Ready], arranca un temporizador de [AUTO_ADVANCE_MS] que
 * entra a la app si el usuario no tocó el botón. El guard `entered` (recordado entre
 * recomposiciones y sobrevive a la rotación) impide navegar dos veces si el botón se pulsa justo
 * antes del auto-avance.
 */
@Composable
fun SplashRoute(
    onEnterApp: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SplashViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var entered by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState) {
        if (uiState is SplashUiState.Ready) {
            delay(AUTO_ADVANCE_MS)
            if (!entered) {
                entered = true
                onEnterApp()
            }
        }
    }

    SplashScreen(
        uiState = uiState,
        onEnterApp = {
            if (!entered) {
                entered = true
                onEnterApp()
            }
        },
        modifier = modifier,
    )
}
