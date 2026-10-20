// @pca:start
// @id(feature.cart.previews)
// @kind(preview)
// @limit(lines: 110)
// @contract(previews: CartScreen(Success, Processing, ClearDialog, Empty, Error, Loading)
// @relates(feature.cart.screen)
// @relates(feature.cart.state)
// @relates(feature.cart.sampledata)
// @relates(feature.cart.model)
// @relates(core.theme)
// @desc(Previews de Android Studio para todos los estados de la pantalla del Carrito)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.cart.data.CartSampleData
import cl.duoc.iberomuseos.features.cart.model.toTotals

private val previewActions = CartActions(
    onIncrement = {},
    onDecrement = {},
    onRemove = {},
    onClearRequest = {},
    onClearConfirm = {},
    onClearDismiss = {},
    onContinue = {},
    onExploreCatalog = {},
    onRetry = {},
)

@Preview(name = "Carrito - Success (Mixto)", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CartSuccessPreview() {
    IberoMuseosTheme {
        Surface {
            CartScreen(
                uiState = CartUiState.Success(
                    items = CartSampleData.items,
                    totals = CartSampleData.items.toTotals(),
                    isProcessing = false,
                ),
                actions = previewActions,
                snackbarHostState = remember { SnackbarHostState() },
                showClearDialog = false,
            )
        }
    }
}

@Preview(name = "Carrito - Processing (CMP-EVT-01)", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CartProcessingPreview() {
    IberoMuseosTheme {
        Surface {
            CartScreen(
                uiState = CartUiState.Success(
                    items = CartSampleData.items,
                    totals = CartSampleData.items.toTotals(),
                    isProcessing = true,
                ),
                actions = previewActions,
                snackbarHostState = remember { SnackbarHostState() },
                showClearDialog = false,
            )
        }
    }
}

@Preview(name = "Carrito - Diálogo Vaciar", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun CartClearDialogPreview() {
    IberoMuseosTheme {
        Surface {
            CartScreen(
                uiState = CartUiState.Success(
                    items = CartSampleData.items,
                    totals = CartSampleData.items.toTotals(),
                ),
                actions = previewActions,
                snackbarHostState = remember { SnackbarHostState() },
                showClearDialog = true,
            )
        }
    }
}

@Preview(name = "Carrito - Empty", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun CartEmptyPreview() {
    IberoMuseosTheme {
        Surface {
            CartScreen(
                uiState = CartUiState.Empty,
                actions = previewActions,
                snackbarHostState = remember { SnackbarHostState() },
                showClearDialog = false,
            )
        }
    }
}

@Preview(name = "Carrito - Error", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun CartErrorPreview() {
    IberoMuseosTheme {
        Surface {
            CartScreen(
                uiState = CartUiState.Error("Ocurrió un error al leer tus ítems guardados."),
                actions = previewActions,
                snackbarHostState = remember { SnackbarHostState() },
                showClearDialog = false,
            )
        }
    }
}
