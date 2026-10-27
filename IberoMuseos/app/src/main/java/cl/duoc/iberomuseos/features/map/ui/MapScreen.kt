// @pca:start
// @id(feature.map.screen)
// @kind(component)
// @limit(lines: 420)
// @contract(composable: MapScreen(uiState, onSelectMuseum, onSetFilterCountry, onSearchQueryChange, onToggleControlsExpanded, onOpenVirtualVisit, onShare, onNavigateToDetail, modifier)
// @relates(feature.map.state)
// @relates(feature.map.model)
// @relates(feature.map.floating.topbar)
// @relates(feature.map.floating.controls)
// @relates(feature.map.list.bottomsheet)
// @relates(feature.map.peek.card)
// @relates(core.theme)
// @desc(UI stateless de mapa con lienzo osmdroid sin botones nativos, barra flotante de búsqueda, chips, controles colapsables y tarjeta peek)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.features.map.model.VirtualMuseum
import cl.duoc.iberomuseos.features.map.ui.components.MapFloatingControls
import cl.duoc.iberomuseos.features.map.ui.components.MapFloatingTopBar
import cl.duoc.iberomuseos.features.map.ui.components.MapMuseumPeekCard
import cl.duoc.iberomuseos.features.map.ui.components.MuseumListBottomSheet
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun MapScreen(
    uiState: MapUiState,
    onSelectMuseum: (VirtualMuseum?) -> Unit,
    onSetFilterCountry: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit = {},
    onToggleControlsExpanded: () -> Unit = {},
    onOpenVirtualVisit: () -> Unit = {},
    onShare: () -> Unit = {},
    onNavigateToDetail: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = "IberoMuseos/1.0"
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (uiState) {
            MapUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            MapUiState.Empty -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(R.string.map_empty),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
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
                var mapViewRef by remember { mutableStateOf<MapView?>(null) }
                var showMuseumListBottomSheet by rememberSaveable { mutableStateOf(false) }
                val museumsToShow = uiState.filteredMuseums
                val selected = uiState.selectedMuseum
                val controlsBottomPadding by animateDpAsState(
                    targetValue = if (selected != null) 180.dp else 24.dp,
                    label = "MapControlsBottomPadding",
                )

                AndroidView(
                    factory = { ctx ->
                        MapView(ctx).apply {
                            setTileSource(TileSourceFactory.MAPNIK)
                            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                            setMultiTouchControls(true)
                            controller.setZoom(4.0)
                            controller.setCenter(GeoPoint(0.0, -70.0))
                            mapViewRef = this
                        }
                    },
                    update = { mapView ->
                        mapViewRef = mapView
                        mapView.zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                        mapView.overlays.clear()
                        museumsToShow.forEach { museum ->
                            val marker = Marker(mapView).apply {
                                position = GeoPoint(museum.latitude, museum.longitude)
                                title = museum.name
                                snippet = museum.city
                                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                                infoWindow = null
                                setOnMarkerClickListener { _, _ ->
                                    onSelectMuseum(museum)
                                    true
                                }
                                alpha = if (selected?.id == museum.id) 1.0f else 0.85f
                            }
                            mapView.overlays.add(marker)
                        }
                        selected?.let {
                            mapView.controller.animateTo(GeoPoint(it.latitude, it.longitude))
                        }
                        mapView.invalidate()
                    },
                    modifier = Modifier.fillMaxSize().zIndex(0f),
                )

                MapFloatingTopBar(
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    activeCount = museumsToShow.size,
                    allMuseums = uiState.museums,
                    selectedCountry = uiState.filterCountry,
                    onCountrySelected = onSetFilterCountry,
                    onOpenMuseumList = { showMuseumListBottomSheet = true },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .zIndex(10f),
                )

                MapFloatingControls(
                    isExpanded = uiState.isControlsExpanded,
                    onToggleExpanded = onToggleControlsExpanded,
                    onCenterMap = {
                        mapViewRef?.controller?.apply {
                            setZoom(4.0)
                            setCenter(GeoPoint(0.0, -70.0))
                        }
                    },
                    onZoomIn = { mapViewRef?.controller?.zoomIn() },
                    onZoomOut = { mapViewRef?.controller?.zoomOut() },
                    onOpenMuseumList = { showMuseumListBottomSheet = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = controlsBottomPadding)
                        .zIndex(10f),
                )

                if (showMuseumListBottomSheet) {
                    MuseumListBottomSheet(
                        museums = museumsToShow,
                        onSelectMuseum = { museum ->
                            onSelectMuseum(museum)
                            mapViewRef?.controller?.apply {
                                setZoom(6.0)
                                setCenter(GeoPoint(museum.latitude, museum.longitude))
                            }
                            showMuseumListBottomSheet = false
                        },
                        onNavigateToDetail = onNavigateToDetail,
                        onDismiss = { showMuseumListBottomSheet = false },
                    )
                }

                AnimatedVisibility(
                    visible = selected != null,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .zIndex(15f),
                ) {
                    if (selected != null) {
                        MapMuseumPeekCard(
                            museum = selected,
                            onDismiss = { onSelectMuseum(null) },
                            onExpandDetails = { onNavigateToDetail?.invoke(selected.id) },
                            onShare = onShare,
                        )
                    }
                }
            }
        }
    }
}
