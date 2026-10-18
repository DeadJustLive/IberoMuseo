// @pca:start
// @id(feature.map.detail.previews)
// @kind(preview)
// @limit(lines: 80)
// @relates(feature.map.detail.screen)
// @relates(feature.map.detail.state)
// @relates(core.theme)
// @desc(Previews de Android Studio para los estados del detalle de museo)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme

private val sampleMuseumSuccess = MuseumDetailUiState.Success(
    id = "CL-MNBA",
    name = "Museo Nacional de Bellas Artes",
    city = "Santiago",
    country = "Chile",
    countryCode = "CL",
    typology = "Arte Contemporáneo",
    coordinatesLabel = "33.4357° S, 70.6432° W",
    description = "Principal pinacoteca de Chile, en el Parque Forestal de Santiago. Pionero en digitalización y recorridos virtuales 360°.",
    virtualVisitUrl = "https://www.mnba.gob.cl/",
    imageUrl = null,
    specialties = listOf("Arte Contemporáneo", "Patrimonio Virtual", "Archivos Digitales"),
)

@Preview(showBackground = true)
@Composable
private fun MuseumDetailLoadingPreview() {
    IberoMuseosTheme {
        MuseumDetailScreen(
            uiState = MuseumDetailUiState.Loading,
            onBack = {},
            onOpenVirtualVisit = {},
            onShare = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MuseumDetailSuccessPreview() {
    IberoMuseosTheme {
        MuseumDetailScreen(
            uiState = sampleMuseumSuccess,
            onBack = {},
            onOpenVirtualVisit = {},
            onShare = {},
            onRetry = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MuseumDetailErrorPreview() {
    IberoMuseosTheme {
        MuseumDetailScreen(
            uiState = MuseumDetailUiState.Error("No se pudo cargar la información del museo"),
            onBack = {},
            onOpenVirtualVisit = {},
            onShare = {},
            onRetry = {},
        )
    }
}
