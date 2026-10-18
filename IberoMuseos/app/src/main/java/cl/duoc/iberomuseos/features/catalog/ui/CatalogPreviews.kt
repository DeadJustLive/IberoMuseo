// @pca:start
// @id(feature.catalog.previews)
// @kind(preview)
// @limit(lines: 110)
// @relates(feature.catalog.screen)
// @relates(feature.catalog.state)
// @relates(feature.catalog.itemcard)
// @relates(core.theme)
// @desc(Previews de Android Studio para las pantallas del Catálogo)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData

private val sampleCards = listOf(
    CatalogCardModel("course-001", "COURSES", "Museología y Curaduría", "", "Intermedio • 40 h", "$150.000"),
    CatalogCardModel("course-002", "COURSES", "Conservación Preventiva", "", "Básico • 24 h", "$95.000")
)

@Preview(showBackground = true)
@Composable
private fun CatalogScreenLoadingPreview() {
    IberoMuseosTheme {
        CatalogScreen(
            uiState = CatalogUiState.Loading,
            cards = emptyList(),
            query = "",
            selectedTab = CatalogTabType.COURSES,
            onTabSelected = {},
            onQueryChanged = {},
            onFilterClick = {},
            onItemClick = { _, _ -> },
            onToggleFavorite = { _, _ -> },
            onAddToCart = { _, _ -> },
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenSuccessPreview() {
    IberoMuseosTheme {
        CatalogScreen(
            uiState = CatalogUiState.Success(
                courses = CatalogSampleData.courses,
                materials = CatalogSampleData.materials,
                publications = CatalogSampleData.publications
            ),
            cards = sampleCards,
            query = "",
            selectedTab = CatalogTabType.COURSES,
            onTabSelected = {},
            onQueryChanged = {},
            onFilterClick = {},
            onItemClick = { _, _ -> },
            onToggleFavorite = { _, _ -> },
            onAddToCart = { _, _ -> },
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenEmptyPreview() {
    IberoMuseosTheme {
        CatalogScreen(
            uiState = CatalogUiState.Empty,
            cards = emptyList(),
            query = "",
            selectedTab = CatalogTabType.MATERIALS,
            onTabSelected = {},
            onQueryChanged = {},
            onFilterClick = {},
            onItemClick = { _, _ -> },
            onToggleFavorite = { _, _ -> },
            onAddToCart = { _, _ -> },
            onRetry = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CatalogScreenErrorPreview() {
    IberoMuseosTheme {
        CatalogScreen(
            uiState = CatalogUiState.Error("No se pudo cargar el catálogo"),
            cards = emptyList(),
            query = "",
            selectedTab = CatalogTabType.PUBLICATIONS,
            onTabSelected = {},
            onQueryChanged = {},
            onFilterClick = {},
            onItemClick = { _, _ -> },
            onToggleFavorite = { _, _ -> },
            onAddToCart = { _, _ -> },
            onRetry = {}
        )
    }
}
