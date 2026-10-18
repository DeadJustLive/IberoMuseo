// @pca:start
// @id(app.root)
// @kind(component)
// @limit(lines: 70)
// @contract(composable: IberoMuseosApp())
// @relates(app.main)
// @relates(feature.shell)
// @relates(splash.route)
// @relates(core.theme)
// @desc(Composable raíz de la aplicación: NavHost con las rutas splash y shell y transición de fundido entre ambas)
// @pca:end
package cl.duoc.iberomuseos.app

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duoc.iberomuseos.features.shell.ui.MuseoShell
import cl.duoc.iberomuseos.features.splash.ui.SplashRoute

private const val ROUTE_SPLASH = "splash"
private const val ROUTE_SHELL = "shell"
private const val TRANSITION_DURATION_MS = 400

/**
 * Composable raíz de la aplicación: monta el NavHost de primer nivel con la bienvenida (Splash) y
 * el Shell de pestañas. El fundido entre ambas rutas suaviza la entrada y el Splash sale del
 * backstack al avanzar, por lo que no se puede volver a él con el botón Atrás.
 */
@Composable
fun IberoMuseosApp() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ROUTE_SPLASH,
        enterTransition = { fadeIn(tween(TRANSITION_DURATION_MS)) },
        exitTransition = { fadeOut(tween(TRANSITION_DURATION_MS)) },
        popEnterTransition = { fadeIn(tween(TRANSITION_DURATION_MS)) },
        popExitTransition = { fadeOut(tween(TRANSITION_DURATION_MS)) },
    ) {
        composable(ROUTE_SPLASH) {
            SplashRoute(
                onEnterApp = {
                    navController.navigate(ROUTE_SHELL) {
                        popUpTo(ROUTE_SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(ROUTE_SHELL) {
            MuseoShell()
        }
    }
}
