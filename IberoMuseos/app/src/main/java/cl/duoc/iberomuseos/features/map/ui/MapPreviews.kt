// @pca:start
// @id(feature.map.previews)
// @kind(preview)
// @limit(lines: 110)
// @contract(previews: loading, successFiltered, empty, error)
// @relates(feature.map.state)
// @relates(feature.map.model)
// @relates(feature.map.screen)
// @relates(core.theme)
// @desc(Previews de MapScreen para Android Studio)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.features.map.model.VirtualMuseum

@Preview(name = "Map - Loading", showBackground = true)
@Composable
private fun MapPreviewLoading() {
    IberoMuseosTheme {
        MapScreen(
            uiState = MapUiState.Loading,
            onSelectMuseum = {},
            onSetFilterCountry = {},
            onOpenVirtualVisit = {},
            onShare = {},
        )
    }
}

@Preview(name = "Map - Success (Filtrado)", showBackground = true)
@Composable
private fun MapPreviewSuccessFiltered() {
    IberoMuseosTheme {
        val museums = listOf(
            VirtualMuseum(
                id = "CL-MNBA",
                name = "Museo Nacional de Bellas Artes",
                city = "Santiago",
                country = "Chile",
                countryCode = "CL",
                typology = "Arte Contemporáneo",
                latitude = -33.4357,
                longitude = -70.6432,
                description = "Principal pinacoteca de Chile.",
                virtualVisitUrl = "https://www.mnba.gob.cl/",
                imageUrl = null,
            ),
            VirtualMuseum(
                id = "AR-MNBA",
                name = "Museo Nacional de Bellas Artes",
                city = "Buenos Aires",
                country = "Argentina",
                countryCode = "AR",
                typology = "Arte",
                latitude = -34.5840,
                longitude = -58.3930,
                description = "Institución argentina destacada.",
                virtualVisitUrl = "https://www.bellasartes.gob.ar/",
                imageUrl = null,
            ),
        )
        MapScreen(
            uiState = MapUiState.Success(museums = museums, filterCountry = "Chile"),
            onSelectMuseum = {},
            onSetFilterCountry = {},
            onOpenVirtualVisit = {},
            onShare = {},
        )
    }
}

@Preview(name = "Map - Error", showBackground = true)
@Composable
private fun MapPreviewError() {
    IberoMuseosTheme {
        MapScreen(
            uiState = MapUiState.Error("Error al cargar museos"),
            onSelectMuseum = {},
            onSetFilterCountry = {},
            onOpenVirtualVisit = {},
            onShare = {},
        )
    }
}

@Preview(name = "Map - Empty", showBackground = true)
@Composable
private fun MapPreviewEmpty() {
    IberoMuseosTheme {
        MapScreen(
            uiState = MapUiState.Empty,
            onSelectMuseum = {},
            onSetFilterCountry = {},
            onOpenVirtualVisit = {},
            onShare = {},
        )
    }
}
