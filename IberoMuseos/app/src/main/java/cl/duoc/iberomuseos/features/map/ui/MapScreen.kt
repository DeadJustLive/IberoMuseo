// @pca:start
// @id(feature.map.screen)
// @kind(component)
// @limit(lines: 420)
// @contract(composable: MapScreen(uiState, onSelectMuseum, onSetFilterCountry, onOpenVirtualVisit, onShare, modifier))
// @relates(feature.map.state)
// @relates(feature.map.model)
// @relates(core.theme)
// @desc(UI stateless de mapa con osmdroid, chips, marcadores y ficha)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui

import android.graphics.drawable.Drawable
import android.view.MotionEvent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Overlay

/**
 * Pantalla stateless del mapa (T06, UDF). Usa osmdroid con AndroidView.
 */
@Composable
fun MapScreen(
    uiState: MapUiState,
    onSelectMuseum: (cl.duoc.iberomuseos.features.map.model.VirtualMuseum?) -> Unit,
    onSetFilterCountry: (String?) -> Unit,
    onOpenVirtualVisit: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    // Inicializar configuración osmdroid una vez
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = "IberoMuseos/1.0"
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (uiState) {
            MapUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.map_loading),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            MapUiState.Empty -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.map_empty),
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
            is MapUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = uiState.message,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
            is MapUiState.Success -> {
                val museumsToShow = uiState.filteredMuseums
                val selected = uiState.selectedMuseum

                Column(modifier = Modifier.fillMaxSize()) {
                    // Chips de país
                    CountryChips(
                        museums = uiState.museums,
                        selectedCountry = uiState.filterCountry,
                        onCountrySelected = onSetFilterCountry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                    )

                    // Mapa
                    AndroidView(
                        factory = { ctx ->
                            MapView(ctx).apply {
                                setTileSource(TileSourceFactory.MAPNIK)
                                setMultiTouchControls(true)
                                controller.setZoom(4.0)
                                // Centro aproximado Iberoamérica
                                controller.setCenter(GeoPoint(0.0, -70.0))
                            }
                        },
                        update = { mapView ->
                            // Limpiar overlays
                            mapView.overlays.clear()
                            // Añadir marcadores
                            museumsToShow.forEach { museum ->
                                val marker = Marker(mapView).apply {
                                    position = GeoPoint(museum.latitude, museum.longitude)
                                    title = museum.name
                                    snippet = museum.city
                                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                    infoWindow = null // usamos ficha abajo
                                    setOnMarkerClickListener { _, _ ->
                                        onSelectMuseum(museum)
                                        true
                                    }
                                    // Diferenciación simple si es seleccionado
                                    if (selected?.id == museum.id) {
                                        alpha = 1.0f
                                    } else {
                                        alpha = 0.95f
                                    }
                                }
                                mapView.overlays.add(marker)
                            }
                            // Centrar en seleccionado si existe
                            selected?.let {
                                mapView.controller.animateTo(GeoPoint(it.latitude, it.longitude))
                                mapView.controller.setZoom(10.0)
                            } ?: run {
                                if (museumsToShow.isNotEmpty()) {
                                    // Centro promedio simple
                                    val first = museumsToShow.first()
                                    mapView.controller.setCenter(GeoPoint(first.latitude, first.longitude - 5.0))
                                }
                            }
                            mapView.invalidate()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )

                    // Ficha inferior
                    selected?.let { museum ->
                        MuseumSheet(
                            museum = museum,
                            onOpenVirtualVisit = onOpenVirtualVisit,
                            onShare = onShare,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CountryChips(
    museums: List<cl.duoc.iberomuseos.features.map.model.VirtualMuseum>,
    selectedCountry: String?,
    onCountrySelected: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val countriesWithCount = museums
        .groupBy { it.country }
        .mapValues { it.value.size }
        .toList()
        .sortedBy { it.first }

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FilterChip(
            selected = selectedCountry == null,
            onClick = { onCountrySelected(null) },
            label = { Text(text = stringResource(R.string.map_filter_all)) },
        )
        countriesWithCount.forEach { (country, count) ->
            FilterChip(
                selected = selectedCountry == country,
                onClick = { onCountrySelected(if (selectedCountry == country) null else country) },
                label = { Text(text = "$country ($count)") },
            )
        }
    }
}

@Composable
private fun MuseumSheet(
    museum: cl.duoc.iberomuseos.features.map.model.VirtualMuseum,
    onOpenVirtualVisit: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = museum.name,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${museum.city}, ${museum.country}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = museum.typology,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = museum.description,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onOpenVirtualVisit,
                    enabled = !museum.virtualVisitUrl.isNullOrBlank(),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(text = stringResource(R.string.map_visit_virtual), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onShare,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                ) {
                    Text(text = stringResource(R.string.map_share), maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
