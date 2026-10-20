// @pca:start
// @id(feature.orders.previews)
// @kind(preview)
// @limit(lines: 90)
// @contract(previews: OrdersScreen(Success, DetailSheet, Empty, Error)
// @relates(feature.orders.screen)
// @relates(feature.orders.state)
// @relates(feature.orders.sampledata)
// @relates(core.theme)
// @desc(Previews de Android Studio para los estados de Mis Solicitudes)
// @pca:end
package cl.duoc.iberomuseos.features.orders.ui

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.orders.data.OrdersSampleData
import cl.duoc.iberomuseos.features.orders.ui.components.OrderDetailContent

@Preview(name = "Orders - Success", showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun OrdersSuccessPreview() {
    IberoMuseosTheme {
        Surface {
            OrdersScreen(
                uiState = OrdersUiState.Success(orders = OrdersSampleData.initialOrders),
                onOrderClick = {},
                onDismissDetail = {},
                onExploreCatalog = {},
                onRetry = {},
            )
        }
    }
}

@Preview(name = "Orders - Detail Sheet", showBackground = true, widthDp = 390)
@Composable
private fun OrdersDetailPreview() {
    IberoMuseosTheme {
        Surface {
            OrderDetailContent(
                order = OrdersSampleData.initialOrders[1],
                onDismiss = {},
            )
        }
    }
}

@Preview(name = "Orders - Empty", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun OrdersEmptyPreview() {
    IberoMuseosTheme {
        Surface {
            OrdersScreen(
                uiState = OrdersUiState.Empty,
                onOrderClick = {},
                onDismissDetail = {},
                onExploreCatalog = {},
                onRetry = {},
            )
        }
    }
}

@Preview(name = "Orders - Error Room", showBackground = true, widthDp = 390, heightDp = 640)
@Composable
private fun OrdersErrorPreview() {
    IberoMuseosTheme {
        Surface {
            OrdersScreen(
                uiState = OrdersUiState.Error(
                    message = "No pudimos actualizar los cambios de estado remotos. Mostrando caché Room.",
                    cachedOrders = OrdersSampleData.initialOrders.take(1),
                ),
                onOrderClick = {},
                onDismissDetail = {},
                onExploreCatalog = {},
                onRetry = {},
            )
        }
    }
}
