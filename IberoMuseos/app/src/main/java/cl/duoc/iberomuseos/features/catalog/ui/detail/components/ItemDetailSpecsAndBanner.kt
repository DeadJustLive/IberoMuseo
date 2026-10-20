// @pca:start
// @id(feature.catalog.detail.specs)
// @kind(component)
// @limit(lines: 140)
// @contract(composable: ItemDetailCapa8Banner(isVirtual, totalWeightKg, modifier)
// @relates(feature.catalog.detail.body)
// @relates(feature.catalog.model)
// @relates(core.theme)
// @desc(Sub-componentes del Detalle con soporte TalkBack: Banner Capa 8 con liveRegion, selector de cantidad con stateDescription y Ficha Técnica)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.catalog.model.formatBadgeWeight

@Composable
fun ItemDetailCapa8Banner(isVirtual: Boolean, totalWeightKg: Double, modifier: Modifier = Modifier) {
    val (containerColor, contentColor) = if (isVirtual) {
        MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }
    Surface(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        shape = MaterialTheme.shapes.medium,
        color = containerColor
    ) {
        Row(modifier = Modifier.padding(spacing.sm), horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalAlignment = Alignment.Top) {
            Icon(imageVector = if (isVirtual) Icons.Default.Info else Icons.Default.Place, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
            Text(
                text = if (isVirtual) {
                    "Formato Digital (Capa 8): Este curso no genera costos de envío (0.0 kg) ni requiere despacho físico. El acceso se habilita tras confirmar tu pedido."
                } else {
                    "Despacho a calcular (Capa 8): Este producto físico acumulará ${formatBadgeWeight(totalWeightKg)} al flete total en el cotizador de couriers (Starken, Chilexpress o DHL)."
                },
                style = MaterialTheme.typography.bodySmall,
                color = contentColor
            )
        }
    }
}

@Composable
fun ItemDetailQuantityRow(quantity: Int, onDecrement: () -> Unit, onIncrement: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth().semantics { stateDescription = "$quantity unidades seleccionadas" },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = spacing.md, vertical = spacing.xs),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Cantidad (Unidades físicas)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                FilledTonalIconButton(onClick = onDecrement, modifier = Modifier.size(40.dp).semantics { contentDescription = "Disminuir cantidad, actual $quantity" }) {
                    Text(text = "−", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(text = quantity.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                FilledTonalIconButton(onClick = onIncrement, modifier = Modifier.size(40.dp).semantics { contentDescription = "Aumentar cantidad, actual $quantity" }) {
                    Text(text = "+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ItemDetailSpecsGrid(specs: List<Pair<String, String>>, modifier: Modifier = Modifier) {
    if (specs.isEmpty()) return
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
        Text("Ficha Técnica / Especificaciones", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.semantics { heading() })
        specs.chunked(2).forEach { rowSpecs ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                rowSpecs.forEach { (label, value) ->
                    Surface(modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surface, tonalElevation = 1.dp) {
                        Column(modifier = Modifier.padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
