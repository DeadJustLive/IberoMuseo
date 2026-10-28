// @pca:start
// @id(feature.cart.itemcard)
// @kind(component)
// @limit(lines: 160)
// @contract(composable: CartItemCard(item, isProcessing, onIncrement, onDecrement, onRemove, modifier)
// @relates(feature.cart.model)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Tarjeta accesible con franja lateral de 6dp, píldora de alto contraste de envío o digital, peso en flete y TalkBack)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.cart.model.CartItem
import kotlin.math.roundToInt

private val StripePhysical = Color(0xFFD0BCFF)
private val StripeVirtual = Color(0xFF68D391)

@Composable
fun CartItemCard(
    item: CartItem,
    isProcessing: Boolean,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isVirtual = item.isVirtual
    val stripeColor = if (isVirtual) StripeVirtual else StripePhysical
    val cardBackground = if (isVirtual) Color(0xFF172420) else Color(0xFF231E2E)
    val cardBorder = if (isVirtual) Color(0xFF234E40) else Color(0xFF4F378B)
    val a11yDesc = if (isVirtual) {
        "${item.title}, curso virtual sin despacho físico, total ${formatClp(item.lineTotal)}"
    } else {
        "${item.title}, producto físico, peso unitario ${formatWeight(item.weightKg)} kg, cantidad ${item.quantity}, subtotal peso ${formatWeight(item.lineWeightKg)} kg en flete, subtotal ${formatClp(item.lineTotal)}"
    }

    Card(
        modifier = modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).drawBehind {
            drawRect(color = stripeColor, topLeft = Offset.Zero, size = Size(6.dp.toPx(), size.height))
        }.semantics { contentDescription = a11yDesc },
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = cardBackground),
        border = BorderStroke(1.dp, cardBorder),
    ) {
        Column(modifier = Modifier.padding(start = 16.dp, end = spacing.sm, top = spacing.sm, bottom = spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.sm), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier.size(52.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    contentAlignment = Alignment.Center,
                ) {
                    val icon = when {
                        isVirtual || item.type == "COURSES" -> MuseoIcons.VirtualCourse
                        item.type == "PUBLICATIONS" -> MuseoIcons.BookPublication
                        else -> MuseoIcons.ConservationBrush
                    }
                    Icon(imageVector = icon, contentDescription = null, tint = stripeColor, modifier = Modifier.size(24.dp))
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    HighContrastModalityPill(isVirtual = isVirtual, weightKg = item.weightKg)
                    Text(text = item.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = item.meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val legend = if (isVirtual) "✓ Acceso inmediato en aula virtual · Sin envío ($0)" else "${formatWeight(item.lineWeightKg)} kg en flete"
                    Text(text = legend, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = stripeColor)
                }
                IconButton(onClick = onRemove, enabled = !isProcessing, modifier = Modifier.size(36.dp)) {
                    Icon(imageVector = MuseoIcons.Trash, contentDescription = stringResource(R.string.cart_remove_action), tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                if (isVirtual) {
                    Text(text = "1 cupo · Licencia digital", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    QuantityStepper(item.quantity, !isProcessing, isVirtual, onDecrement, onIncrement)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(formatClp(item.lineTotal), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    if (!isVirtual && item.quantity > 1) {
                        Text(stringResource(R.string.cart_subtotal_line, formatClp(item.unitPrice)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun HighContrastModalityPill(isVirtual: Boolean, weightKg: Double, modifier: Modifier = Modifier) {
    val bg = if (isVirtual) Color(0xFF1C4D3B) else Color(0xFF4F378B)
    val border = if (isVirtual) StripeVirtual else StripePhysical
    val label = if (isVirtual) "💻 FORMACIÓN DIGITAL · 0 KG FLETE" else "📦 REQUIERE ENVÍO FÍSICO · ${formatWeight(weightKg)} KG C/U"
    Surface(modifier = modifier, shape = CircleShape, color = bg, border = BorderStroke(1.dp, border)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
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
        modifier = modifier.clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), CircleShape).padding(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onDecrement, enabled = canDecrement, modifier = Modifier.size(36.dp)) {
            Icon(MuseoIcons.ZoomOut, stringResource(R.string.cart_decrement_cd), tint = if (canDecrement) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.size(16.dp))
        }
        Text(quantity.toString(), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 28.dp))
        IconButton(onClick = onIncrement, enabled = canIncrement, modifier = Modifier.size(36.dp)) {
            Icon(MuseoIcons.ZoomIn, stringResource(R.string.cart_increment_cd), tint = if (canIncrement) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant, modifier = Modifier.size(16.dp))
        }
    }
}

fun formatClp(amount: Double): String = "$" + amount.toLong().toString().reversed().chunked(3).joinToString(".").reversed()

fun formatWeight(weightKg: Double): String {
    val scaled = (weightKg * 100.0).roundToInt()
    val (intPart, dec) = scaled / 100 to scaled % 100
    return if (dec == 0) "$intPart" else if (dec % 10 == 0) "$intPart.${dec / 10}" else "$intPart.${dec.toString().padStart(2, '0')}"
}

fun formatWeightKg(weightKg: Double): String = formatWeight(weightKg)
