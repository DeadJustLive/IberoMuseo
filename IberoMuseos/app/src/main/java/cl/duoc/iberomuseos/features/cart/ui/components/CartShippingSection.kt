// @pca:start
// @id(feature.cart.shipping.section)
// @kind(component)
// @limit(lines: 160)
// @contract(composable: CartShippingSection(physicalItems, physicalWeightKg, courierQuotes, selectedCourierId, onSelectCourier, modifier)
// @relates(feature.shipping.model)
// @relates(feature.cart.model)
// @relates(core.ui.icons)
// @relates(core.theme)
// @desc(Sección de Despacho y Encomienda integrada en el Carrito con franja visual conectora y opciones de couriers)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.core.ui.icons.MuseoIcons
import cl.duoc.iberomuseos.features.cart.model.CartItem
import cl.duoc.iberomuseos.features.shipping.model.CourierQuote
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus

private val SuccessGreen = Color(0xFF10B981)
private val SuccessGreenBg = Color(0xFF0D2818)

@Composable
fun CartShippingSection(
    physicalItems: List<CartItem>,
    physicalWeightKg: Double,
    courierQuotes: List<CourierQuote>,
    selectedCourierId: String?,
    onSelectCourier: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (physicalWeightKg <= 0.0) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.5.dp, SuccessGreen),
            colors = CardDefaults.cardColors(containerColor = SuccessGreenBg),
        ) {
            Row(
                modifier = Modifier.padding(spacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Icon(imageVector = MuseoIcons.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(24.dp))
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Text(text = "Modalidad Digital Exenta de Envío", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
                    Text(text = "Tu compra contiene únicamente formación virtual. Acceso inmediato sin costo de despacho ($0 CLP).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        return
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    Icon(imageVector = MuseoIcons.TruckShipping, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Text(text = "Despacho y Couriers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                }
                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = CircleShape) {
                    Text(text = "${formatWeightKg(physicalWeightKg)} kg físico", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs))
                }
            }
            val strokeColor = MaterialTheme.colorScheme.outlineVariant
            Box(
                modifier = Modifier.fillMaxWidth().drawBehind {
                    drawRoundRect(color = strokeColor, style = Stroke(width = 1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)), cornerRadius = CornerRadius(8.dp.toPx()))
                }.padding(spacing.sm),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                    Text(text = "Paquete a despachar a Chile (Nacional)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    physicalItems.forEach { item ->
                        Text(text = "• ${item.quantity}x ${item.title} (${formatWeightKg(item.lineWeightKg)} kg)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                courierQuotes.forEach { quote ->
                    val isSelected = quote.id == selectedCourierId
                    val isAvailable = quote.isAvailable
                    val available = quote.status as? CourierQuoteStatus.Available
                    val priceText = if (available != null) "${formatClp(available.totalClp.toDouble())} CLP" else "No disponible"
                    val etaText = available?.etaLabel ?: "Sin cobertura"
                    Surface(
                        modifier = Modifier.fillMaxWidth().alpha(if (isAvailable) 1f else 0.45f).clickable(enabled = isAvailable) { onSelectCourier(quote.id) },
                        shape = MaterialTheme.shapes.medium,
                        color = if (isSelected && isAvailable) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(if (isSelected && isAvailable) 1.5.dp else 1.dp, if (isSelected && isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(modifier = Modifier.padding(horizontal = spacing.sm, vertical = spacing.xs), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                            RadioButton(selected = isSelected && isAvailable, onClick = null, enabled = isAvailable, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = quote.name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                Text(text = etaText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(text = priceText, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (isSelected && isAvailable) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
