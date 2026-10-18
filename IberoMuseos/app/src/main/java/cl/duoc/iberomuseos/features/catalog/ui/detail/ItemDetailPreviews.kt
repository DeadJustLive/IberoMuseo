// @pca:start
// @id(feature.catalog.detail.previews)
// @kind(preview)
// @limit(lines: 80)
// @relates(feature.catalog.detail.screen)
// @relates(feature.catalog.detail.state)
// @relates(core.theme)
// @desc(Previews de Android Studio para los estados del detalle de ítem)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme

private val sampleItem = ItemDetailUiState.Success(
    id = "course-001",
    type = "COURSES",
    title = "Museología y Curaduría",
    description = "Introducción a la museología, curaduría y gestión de colecciones.",
    priceLabel = "$150.000",
    imageUrl = "",
    isFavorite = true
)

@Preview(showBackground = true)
@Composable
private fun ItemDetailLoadingPreview() {
    IberoMuseosTheme {
        ItemDetailScreen(
            uiState = ItemDetailUiState.Loading,
            onBack = {},
            onToggleFavorite = {},
            onAddToCart = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ItemDetailSuccessPreview() {
    IberoMuseosTheme {
        ItemDetailScreen(
            uiState = sampleItem,
            onBack = {},
            onToggleFavorite = {},
            onAddToCart = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ItemDetailErrorPreview() {
    IberoMuseosTheme {
        ItemDetailScreen(
            uiState = ItemDetailUiState.Error("No se pudo cargar el ítem"),
            onBack = {},
            onToggleFavorite = {},
            onAddToCart = {},
            onRetry = {}
        )
    }
}
