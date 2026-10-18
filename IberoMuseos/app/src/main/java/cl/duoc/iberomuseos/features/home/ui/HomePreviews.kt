// @pca:start
// @id(home.previews)
// @kind(preview)
// @limit(lines: 92)
// @contract(previews: HomeScreen(Success con/sin solicitud, Loading, Empty, Error))
// @relates(home.screen)
// @relates(home.uistate)
// @relates(home.sampledata)
// @relates(home.models)
// @relates(core.theme)
// @desc(Previews de Android Studio para inspeccionar los estados y variantes del Home sin ejecutar la app)
// @pca:end
package cl.duoc.iberomuseos.features.home.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.home.data.HomeSampleData
import cl.duoc.iberomuseos.features.home.model.FeaturedCourse

/**
 * Curso destacado de muestra, solo para las previews: reproduce el destacado real del asset
 * sintético sin leer `assets` ni red, para que las previews se rendericen aisladas.
 */
private val previewFeaturedCourse = FeaturedCourse(
    id = "CUR-001",
    title = "Curso: Museografía Contemporánea",
    subtitle = "40 horas · Certificado",
    imageUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/Hampisch_Interior_of_a_gallery_of_paintings.jpg/960px-Hampisch_Interior_of_a_gallery_of_paintings.jpg",
)

private val successWithOrder = HomeUiState.Success(
    panels = HomeSampleData.panels,
    activeOrder = HomeSampleData.activeOrder,
    featuredCourse = previewFeaturedCourse,
)

private val successWithoutOrder = successWithOrder.copy(activeOrder = null)

@Preview(name = "Home · con solicitud activa", showBackground = true, heightDp = 900)
@Composable
private fun HomeSuccessWithOrderPreview() {
    IberoMuseosTheme {
        HomeScreen(uiState = successWithOrder, onNavigateTo = {}, onRetry = {})
    }
}

@Preview(name = "Home · sin solicitud (curso destacado)", showBackground = true, heightDp = 900)
@Composable
private fun HomeSuccessWithoutOrderPreview() {
    IberoMuseosTheme {
        HomeScreen(uiState = successWithoutOrder, onNavigateTo = {}, onRetry = {})
    }
}

@Preview(name = "Home · cargando", showBackground = true, heightDp = 600)
@Composable
private fun HomeLoadingPreview() {
    IberoMuseosTheme {
        HomeScreen(uiState = HomeUiState.Loading, onNavigateTo = {}, onRetry = {})
    }
}

@Preview(name = "Home · vacío", showBackground = true, heightDp = 600)
@Composable
private fun HomeEmptyPreview() {
    IberoMuseosTheme {
        HomeScreen(uiState = HomeUiState.Empty, onNavigateTo = {}, onRetry = {})
    }
}

@Preview(name = "Home · error", showBackground = true, heightDp = 600)
@Composable
private fun HomeErrorPreview() {
    IberoMuseosTheme {
        HomeScreen(
            uiState = HomeUiState.Error("No se pudieron cargar los contenidos."),
            onNavigateTo = {},
            onRetry = {},
        )
    }
}
