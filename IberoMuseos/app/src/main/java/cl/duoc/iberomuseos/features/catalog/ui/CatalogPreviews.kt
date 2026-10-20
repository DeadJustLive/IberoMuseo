// @pca:start
// @id(feature.catalog.previews)
// @kind(preview)
// @limit(lines: 120)
// @contract(previews: CatalogCategoryHomePreview, CatalogGridSuccessPreview, CatalogScreenLoadingPreview, CatalogScreenErrorPreview)
// @relates(feature.catalog.screen)
// @relates(feature.catalog.state)
// @relates(feature.catalog.itemcard)
// @relates(core.theme)
// @desc(Previews de Android Studio para las pantallas del Catálogo: Home 2x2, Grilla 2 columnas, Loading y Error)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.catalog.data.CatalogSampleData
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory

private val sampleCards = listOf(
    CatalogCardModel(
        id = "course-001",
        type = "COURSES",
        title = "Curso: Museografía Contemporánea",
        imageUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?auto=format&fit=crop&w=900&q=80",
        metadata = "40 horas · Certificado",
        priceLabel = "$45.000",
        isFavorite = true,
        modalityBadge = "Virtual · 0 kg"
    ),
    CatalogCardModel(
        id = "publication-001",
        type = "PUBLICATIONS",
        title = "Guía de Conservación Preventiva",
        imageUrl = "https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&w=900&q=80",
        metadata = "Tapa dura · Edición 2026",
        priceLabel = "$18.500",
        isFavorite = false,
        modalityBadge = "Físico · 0.45 kg"
    )
)

@Preview(showBackground = true, name = "1. Catálogo Home Categorías 2x2")
@Composable
private fun CatalogCategoryHomePreview() {
    IberoMuseosTheme {
        CatalogScreen(
            uiState = CatalogUiState.Success(
                courses = CatalogSampleData.courses,
                materials = CatalogSampleData.materials,
                publications = CatalogSampleData.publications,
                allProducts = CatalogSampleData.allProducts
            ),
            cards = sampleCards,
            query = "",
            selectedTab = CatalogTabType.COURSES,
            onTabSelected = {}, onQueryChanged = {}, onFilterClick = {},
            onItemClick = { _, _ -> }, onToggleFavorite = { _, _ -> }, onAddToCart = { _, _ -> }, onRetry = {},
            isCategoryHomeMode = true,
            countsByCategory = mapOf(
                CatalogCategory.COURSES to 3,
                CatalogCategory.PUBLICATIONS to 2,
                CatalogCategory.MERCH to 2,
                CatalogCategory.MATERIALS to 2
            )
        )
    }
}

@Preview(showBackground = true, name = "2. Catálogo Grilla 2 Columnas")
@Composable
private fun CatalogGridSuccessPreview() {
    IberoMuseosTheme {
        CatalogScreen(
            uiState = CatalogUiState.Success(
                courses = CatalogSampleData.courses,
                materials = CatalogSampleData.materials,
                publications = CatalogSampleData.publications,
                allProducts = CatalogSampleData.allProducts,
                showAllProducts = true
            ),
            cards = sampleCards,
            query = "",
            selectedTab = CatalogTabType.COURSES,
            onTabSelected = {}, onQueryChanged = {}, onFilterClick = {},
            onItemClick = { _, _ -> }, onToggleFavorite = { _, _ -> }, onAddToCart = { _, _ -> }, onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "3. Catálogo Loading")
@Composable
private fun CatalogScreenLoadingPreview() {
    IberoMuseosTheme {
        CatalogScreen(
            uiState = CatalogUiState.Loading,
            cards = emptyList(),
            query = "",
            selectedTab = CatalogTabType.COURSES,
            onTabSelected = {}, onQueryChanged = {}, onFilterClick = {},
            onItemClick = { _, _ -> }, onToggleFavorite = { _, _ -> }, onAddToCart = { _, _ -> }, onRetry = {}
        )
    }
}

@Preview(showBackground = true, name = "4. Catálogo Error")
@Composable
private fun CatalogScreenErrorPreview() {
    IberoMuseosTheme {
        CatalogScreen(
            uiState = CatalogUiState.Error("El servidor del catálogo agotó el tiempo de espera."),
            cards = emptyList(),
            query = "",
            selectedTab = CatalogTabType.PUBLICATIONS,
            onTabSelected = {}, onQueryChanged = {}, onFilterClick = {},
            onItemClick = { _, _ -> }, onToggleFavorite = { _, _ -> }, onAddToCart = { _, _ -> }, onRetry = {}
        )
    }
}
