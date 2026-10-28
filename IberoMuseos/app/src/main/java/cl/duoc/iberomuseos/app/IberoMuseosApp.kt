// @pca:start
// @id(app.root)
// @kind(component)
// @limit(lines: 75)
// @contract(composable: IberoMuseosApp()
// @relates(app.main)
// @relates(feature.shell)
// @relates(splash.route)
// @relates(feature.auth.route)
// @relates(data.local.session)
// @relates(core.theme)
// @desc(Composable raíz de la aplicación: NavHost con las rutas splash, auth y shell y transición de fundido)
// @pca:end
package cl.duoc.iberomuseos.app

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.auth.ui.AuthRoute
import cl.duoc.iberomuseos.features.shell.ui.MuseoShell
import cl.duoc.iberomuseos.features.splash.ui.SplashRoute

private const val ROUTE_SPLASH = "splash"
private const val ROUTE_AUTH = "auth"
private const val ROUTE_SHELL = "shell"
private const val TRANSITION_DURATION_MS = 400

/**
 * Composable raíz de la aplicación: monta el NavHost de primer nivel con Splash -> Auth -> Shell.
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
                    val nextRoute = if (UserSessionStore.isAuthenticated()) ROUTE_SHELL else ROUTE_AUTH
                    navController.navigate(nextRoute) {
                        popUpTo(ROUTE_SPLASH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(ROUTE_AUTH) {
            AuthRoute(
                onAuthSuccess = {
                    navController.navigate(ROUTE_SHELL) {
                        popUpTo(ROUTE_AUTH) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable(ROUTE_SHELL) {
            MuseoShell(
                onLogout = {
                    navController.navigate(ROUTE_AUTH) {
                        popUpTo(ROUTE_SHELL) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
    }
}
