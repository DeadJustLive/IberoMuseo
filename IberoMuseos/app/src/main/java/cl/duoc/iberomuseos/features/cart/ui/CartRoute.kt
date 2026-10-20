// @pca:start
// @id(feature.cart.route)
// @kind(component)
// @limit(lines: 95)
// @contract(composable: CartRoute(onContinueToShipping, onExploreCatalog, modifier, viewModel)
// @relates(feature.cart.viewmodel)
// @relates(feature.cart.state)
// @relates(feature.cart.screen)
// @desc(Composable stateful del Carrito: observa el ViewModel, gestiona el snackbar de deshacer, el diálogo de vaciado y la navegación)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui

import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.features.cart.viewmodel.CartViewModel

/**
 * Route stateful del Carrito (T15-01): observa [CartViewModel.uiState], escucha los eventos
 * [CartEvent.ItemRemoved] para desplegar el snackbar con opción "Deshacer", gobierna el estado
 * efímero del diálogo de vaciado y delega el render en [CartScreen].
 */
@Composable
fun CartRoute(
    onContinueToShipping: () -> Unit = {},
    onExploreCatalog: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: CartViewModel = viewModel(factory = CartViewModel.factory()),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CartEvent.ItemRemoved -> {
                    val result = snackbarHostState.showSnackbar(
                        message = context.getString(R.string.cart_snackbar_removed, event.title),
                        actionLabel = context.getString(R.string.cart_snackbar_undo),
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.onUndoRemove()
                    }
                }
            }
        }
    }

    CartScreen(
        uiState = uiState,
        actions = CartActions(
            onIncrement = viewModel::onIncrement,
            onDecrement = viewModel::onDecrement,
            onRemove = viewModel::onRemove,
            onClearRequest = { showClearDialog = true },
            onClearConfirm = {
                showClearDialog = false
                viewModel.onClear()
            },
            onClearDismiss = { showClearDialog = false },
            onContinue = { viewModel.onContinue(onConfirmed = onContinueToShipping) },
            onExploreCatalog = onExploreCatalog,
            onRetry = viewModel::onRetry,
        ),
        snackbarHostState = snackbarHostState,
        showClearDialog = showClearDialog,
        modifier = modifier,
    )
}
