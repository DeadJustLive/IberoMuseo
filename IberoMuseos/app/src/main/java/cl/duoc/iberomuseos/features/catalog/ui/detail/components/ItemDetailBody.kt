// @pca:start
// @id(feature.catalog.detail.body)
// @kind(component)
// @limit(lines: 165)
// @contract(composable: ItemDetailBody(item, onDecrementQty, onIncrementQty, modifier)
// @relates(feature.catalog.detail.screen)
// @relates(feature.catalog.detail.state)
// @relates(feature.catalog.detail.specs)
// @relates(feature.catalog.model)
// @relates(core.theme)
// @desc(Cuerpo visual del detalle con fotografía real por URL, badge vectorial de modalidad/peso, selector de cantidad, banner Capa 8 y ficha 2x2)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.detail.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.catalog.model.formatBadgeWeight
import cl.duoc.iberomuseos.features.catalog.ui.detail.ItemDetailUiState
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade

@Composable
fun ItemDetailBody(
    item: ItemDetailUiState.Success,
    modifier: Modifier = Modifier,
    onDecrementQty: () -> Unit = {},
    onIncrementQty: () -> Unit = {}
) {
    val fallback = ColorPainter(MaterialTheme.colorScheme.surfaceVariant)
    Column(modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(item.imageUrl).crossfade(true).build(),
                contentDescription = item.title,
                placeholder = fallback,
                error = fallback,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm)
        ) {
            val badgeTint = if (item.isVirtual) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
            Surface(
                shape = MaterialTheme.shapes.small,
                color = if (item.isVirtual) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xxs),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs)
                ) {
                    Icon(
                        imageVector = if (item.isVirtual) Icons.Default.Info else Icons.Default.Place,
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(text = item.modalityBannerLabel, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = badgeTint)
                }
            }
            Text(text = item.title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.semantics { heading() })
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(text = item.priceLabel, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    item.foreignPricesLabel?.let { foreign ->
                        Text(text = foreign, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    text = if (item.isVirtual) "Peso despacho: 0.0 kg" else "Peso unitario: ${formatBadgeWeight(item.weightKg)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            HorizontalDivider()
            if (!item.isVirtual) {
                ItemDetailQuantityRow(quantity = item.quantity, onDecrement = onDecrementQty, onIncrement = onIncrementQty)
            }
            ItemDetailCapa8Banner(isVirtual = item.isVirtual, totalWeightKg = item.totalWeightKg)
            ItemDetailSpecsGrid(specs = item.specs)
            Text(
                text = "Descripción y Objetivos",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.semantics { heading() }
            )
            Text(text = item.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ItemDetailAddToCartBar(
    isProcessing: Boolean,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
    subtotalLabel: String = "$45.000",
    quantity: Int = 1,
    isVirtual: Boolean = true,
    addedFeedback: String? = null
) {
    Surface(modifier = modifier.fillMaxWidth(), tonalElevation = 3.dp) {
        Column(modifier = Modifier.fillMaxWidth().padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            if (addedFeedback != null) {
                Row(
                    modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xxs)
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Text(text = addedFeedback, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.padding(end = spacing.md)) {
                    Text(text = if (isVirtual) "Total a pagar" else "Subtotal ($quantity ud.)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = subtotalLabel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Button(onClick = onAddToCart, enabled = !isProcessing, modifier = Modifier.weight(1f)) {
                    Icon(imageVector = Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.padding(end = spacing.xs))
                    Text(text = "Añadir al carrito")
                }
            }
        }
    }
}
