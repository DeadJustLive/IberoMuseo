// @pca:start
// @id(feature.map.floating.controls)
// @kind(component)
// @limit(lines: 125)
// @contract(composable: MapFloatingControls(isExpanded, onToggleExpanded, onCenterMap, onZoomIn, onZoomOut, onOpenMuseumList, modifier)
// @relates(feature.map.screen)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Controles flotantes colapsables de mapa con iconos SVG personalizados: centrado en Iberoamérica, lista de museos y zoom + / -)
// @pca:end
package cl.duoc.iberomuseos.features.map.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons

@Composable
fun MapFloatingControls(
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onCenterMap: () -> Unit,
    onZoomIn: () -> Unit,
    onZoomOut: () -> Unit,
    onOpenMuseumList: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnimatedVisibility(visible = isExpanded) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                    shadowElevation = 6.dp,
                    onClick = onCenterMap,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = MuseoIcons.TargetCenter,
                            contentDescription = "Centrar en Iberoamérica",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                    shadowElevation = 6.dp,
                    onClick = onOpenMuseumList,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            imageVector = MuseoIcons.Museum,
                            contentDescription = "Ver lista de museos",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            border = BorderStroke(1.5.dp, if (isExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 8.dp,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
            ) {
                if (isExpanded) {
                    IconButton(onClick = onZoomOut, modifier = Modifier.size(38.dp)) {
                        Icon(imageVector = MuseoIcons.ZoomOut, contentDescription = "Alejar mapa", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
                IconButton(onClick = onToggleExpanded, modifier = Modifier.size(44.dp)) {
                    Icon(imageVector = if (isExpanded) Icons.Default.Close else MuseoIcons.Compass, contentDescription = "Controles de mapa", tint = if (isExpanded) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
                if (isExpanded) {
                    IconButton(onClick = onZoomIn, modifier = Modifier.size(38.dp)) {
                        Icon(imageVector = MuseoIcons.ZoomIn, contentDescription = "Acercar mapa", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}
