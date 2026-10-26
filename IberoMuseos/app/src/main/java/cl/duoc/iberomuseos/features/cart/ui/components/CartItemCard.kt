// @pca:start
// @id(feature.cart.itemcard)
// @kind(component)
// @limit(lines: 205)
// @contract(composable: CartItemCard(item, isProcessing, onIncrement, onDecrement, onRemove, modifier)
// @relates(feature.cart.model)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Tarjeta de línea del carrito con icono vectorial SVG, chip de modalidad/peso, stepper accesible de 48dp, subtotal CLP y eliminar)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.cart.model.CartItem
import kotlin.math.roundToInt

private val THUMB_SIZE = 56.dp
private val TOUCH_TARGET = 48.dp
private val QTY_MIN_WIDTH = 32.dp

@Composable
fun CartItemCard(
    item: CartItem,
    isProcessing: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val itemIcon = when {
        item.isVirtual || item.type == "COURSES" -> MuseoIcons.VirtualCourse
        item.type == "PUBLICATIONS" -> MuseoIcons.BookPublication
        else -> MuseoIcons.ConservationBrush
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
                Box(
                    modifier = Modifier.size(THUMB_SIZE).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(imageVector = itemIcon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Text(text = item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = item.meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ModalityChip(isVirtual = item.isVirtual, weightKg = item.weightKg)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                QuantityStepper(
                    quantity = item.quantity,
                    enabled = !isProcessing,
                    isVirtual = item.isVirtual,
                    onDecrement = onDecrement,
                    onIncrement = onIncrement,
                )
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatClp(item.unitPrice),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = stringResource(R.string.cart_subtotal_line, formatClp(item.lineTotal)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(
                    onClick = onRemove,
                    enabled = !isProcessing,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) {
                    Icon(imageVector = MuseoIcons.Trash, contentDescription = null, modifier = Modifier.size(16.dp))
                    Text(text = stringResource(R.string.cart_remove_action), modifier = Modifier.padding(start = spacing.xxs))
                }
            }
        }
    }
}

@Composable
private fun ModalityChip(isVirtual: Boolean, weightKg: Double, modifier: Modifier = Modifier) {
    val label = if (isVirtual) {
        stringResource(R.string.cart_modality_virtual)
    } else {
        stringResource(R.string.cart_modality_physical, formatWeightKg(weightKg))
    }
    Surface(modifier = modifier, shape = MaterialTheme.shapes.extraSmall, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
        Row(
            modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (isVirtual) MuseoIcons.VirtualCourse else MuseoIcons.PhysicalPackage,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(13.dp),
            )
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun QuantityStepper(
    quantity: Int,
    enabled: Boolean,
    isVirtual: Boolean,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val canDecrement = enabled && quantity > 1
    val canIncrement = enabled && (!isVirtual && quantity < 20)
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), CircleShape)
            .padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onDecrement, enabled = canDecrement, modifier = Modifier.size(TOUCH_TARGET)) {
            Icon(imageVector = MuseoIcons.ZoomOut, contentDescription = null, tint = if (canDecrement) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.size(16.dp))
        }
        Text(
            text = quantity.toString(),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(min = QTY_MIN_WIDTH),
        )
        IconButton(onClick = onIncrement, enabled = canIncrement, modifier = Modifier.size(TOUCH_TARGET)) {
            Icon(imageVector = MuseoIcons.ZoomIn, contentDescription = null, tint = if (canIncrement) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.size(16.dp))
        }
    }
}

fun formatClp(amount: Double): String {
    val grouped = amount.toLong().toString().reversed().chunked(3).joinToString(".").reversed()
    return "$$grouped"
}

fun formatWeightKg(weightKg: Double): String {
    val scaled = (weightKg * 100.0).roundToInt()
    val integerPart = scaled / 100
    val decimals = scaled % 100
    return when {
        decimals == 0 -> integerPart.toString()
        decimals % 10 == 0 -> "$integerPart.${decimals / 10}"
        else -> "$integerPart.${decimals.toString().padStart(2, '0')}"
    }
}
