// @pca:start
// @id(feature.catalog.detail.previews)
// @kind(preview)
// @limit(lines: 95)
// @contract(previews: ItemDetailVirtualPreview, ItemDetailPhysicalPreview, ItemDetailLoadingPreview, ItemDetailErrorPreview)
// @relates(feature.catalog.detail.screen)
// @relates(feature.catalog.detail.state)
// @relates(core.theme)
// @desc(Previews de Android Studio para los estados del detalle de ítem: Curso Virtual, Producto Físico, Loading y Error)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme

private val sampleVirtualItem = ItemDetailUiState.Success(
    id = "course-001",
    type = "COURSES",
    title = "Curso: Museografía Contemporánea y Mediación Cultural",
    description = "Programa especializado dirigido a profesionales y gestores culturales interesados en renovar las estrategias expositivas.",
    priceLabel = "$45.000 CLP",
    imageUrl = "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?auto=format&fit=crop&w=900&q=80",
    isFavorite = true,
    unitPrice = 45000.0,
    weightKg = 0.0,
    specs = listOf("Duración" to "40 horas cronológicas", "Modalidad" to "Asincrónico + 4 talleres", "Certificación" to "Museo de los Museos", "Cupos" to "Disponibilidad inmediata")
)

private val samplePhysicalItem = ItemDetailUiState.Success(
    id = "publication-001",
    type = "PUBLICATIONS",
    title = "Guía de Conservación Preventiva en Museos (Ed. 2026)",
    description = "Manual técnico imprescindible para conservadores, archivistas y estudiantes sobre control ambiental y almacenamiento seguro.",
    priceLabel = "$18.500 CLP",
    imageUrl = "https://images.unsplash.com/photo-1507842217343-583bb7270b66?auto=format&fit=crop&w=900&q=80",
    isFavorite = false,
    unitPrice = 18500.0,
    weightKg = 0.45,
    quantity = 2,
    specs = listOf("Editorial" to "Publicaciones DSY1105", "Encuadernación" to "Tapa dura · 320 págs.", "Dimensiones" to "24 × 17 × 3 cm", "Inventario" to "Disponible en bodega")
)

@Preview(showBackground = true, name = "1. Detalle Curso Virtual (0 kg)")
@Composable
private fun ItemDetailVirtualPreview() {
    IberoMuseosTheme {
        ItemDetailScreen(uiState = sampleVirtualItem, onBack = {}, onToggleFavorite = {}, onAddToCart = {}, onRetry = {})
    }
}

@Preview(showBackground = true, name = "2. Detalle Producto Físico (Con Peso)")
@Composable
private fun ItemDetailPhysicalPreview() {
    IberoMuseosTheme {
        ItemDetailScreen(uiState = samplePhysicalItem, onBack = {}, onToggleFavorite = {}, onAddToCart = {}, onRetry = {})
    }
}

@Preview(showBackground = true, name = "3. Detalle Loading")
@Composable
private fun ItemDetailLoadingPreview() {
    IberoMuseosTheme {
        ItemDetailScreen(uiState = ItemDetailUiState.Loading, onBack = {}, onToggleFavorite = {}, onAddToCart = {}, onRetry = {})
    }
}

@Preview(showBackground = true, name = "4. Detalle Error")
@Composable
private fun ItemDetailErrorPreview() {
    IberoMuseosTheme {
        ItemDetailScreen(uiState = ItemDetailUiState.Error("No se pudo cargar el ítem"), onBack = {}, onToggleFavorite = {}, onAddToCart = {}, onRetry = {})
    }
}
