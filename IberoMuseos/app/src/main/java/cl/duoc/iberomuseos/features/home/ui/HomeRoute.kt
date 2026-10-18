// @pca:start
// @id(home.route)
// @kind(component)
// @limit(lines: 46)
// @contract(composable: HomeRoute(onNavigateTo, modifier, viewModel))
// @relates(home.viewmodel)
// @relates(home.screen)
// @relates(core.theme)
// @desc(Composable stateful del Home: conecta el ViewModel, observa su estado y delega en HomeScreen)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.features.home.viewmodel.HomeViewModel
import cl.duoc.iberomuseos.features.shell.navigation.Destination

/**
 * Composable stateful del Home: obtiene el [HomeViewModel], observa su estado respetando el ciclo
 * de vida y delega el render en el [HomeScreen] stateless. Los eventos de navegación suben por
 * [onNavigateTo].
 */
@Composable
fun HomeRoute(
    onNavigateTo: (Destination) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel(factory = HomeViewModel.factory(LocalContext.current)),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        onNavigateTo = onNavigateTo,
        onRetry = viewModel::loadHome,
        modifier = modifier,
    )
}
