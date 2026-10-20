// @pca:start
// @id(feature.shipping.card)
// @kind(component)
// @limit(lines: 165)
// @contract(composable: CourierQuoteCard(quote, isSelected, onSelect, modifier)
// @relates(feature.shipping.model)
// @relates(core.theme)
// @desc(Tarjeta seleccionable de courier que muestra tarifa y desglose o estado deshabilitado con motivo de restricción)
// @pca:end
package cl.duoc.iberomuseos.features.shipping.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.shipping.model.CourierQuote
import cl.duoc.iberomuseos.features.shipping.model.CourierQuoteStatus

private const val DISABLED_ALPHA = 0.38f

/**
 * Tarjeta de cotización de un courier (`T13-01`) fiel a `mockups/shipping/shipping_calculator.html`.
 * Cuando el courier está restringido (`NoCoverage` o `WeightExceeded`), reduce la opacidad a `0.38f`
 * y muestra el motivo exacto sin permitir su selección.
 */
@Composable
fun CourierQuoteCard(
    quote: CourierQuote,
    isSelected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isAvailable = quote.isAvailable
    val containerColor = when {
        isSelected && isAvailable -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val borderStroke = when {
        isSelected && isAvailable -> BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isAvailable) 1f else DISABLED_ALPHA)
            .let { base -> if (isAvailable) base.clickable(onClick = onSelect) else base },
        shape = MaterialTheme.shapes.medium,
        border = borderStroke,
        colors = CardDefaults.cardColors(containerColor = containerColor),
    ) {
        Column(
            modifier = Modifier.padding(spacing.sm),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            when (val status = quote.status) {
                is CourierQuoteStatus.Available -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = quote.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${formatShippingClp(status.totalClp)} CLP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${quote.scopeLabel} · ${status.etaLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = if (isSelected) "● Seleccionado" else "✓ Disponible",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.extraSmall,
                    ) {
                        Text(
                            text = status.breakdown,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = spacing.xs, vertical = spacing.xxs),
                        )
                    }
                }
                is CourierQuoteStatus.NoCoverage -> {
                    RestrictedCourierHeader(name = quote.name, scope = quote.scopeLabel)
                    Text(
                        text = "⚠️ ${status.reason}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                is CourierQuoteStatus.WeightExceeded -> {
                    RestrictedCourierHeader(name = quote.name, scope = quote.scopeLabel)
                    Text(
                        text = "⚠️ Peso máx. ${status.maxWeightKg} kg · Tu pedido: ${status.currentWeightKg} kg",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun RestrictedCourierHeader(name: String, scope: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = scope,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Formatea montos enteros en CLP con separador de miles '.'. */
fun formatShippingClp(amount: Int): String {
    val grouped = amount.toString().reversed().chunked(3).joinToString(".").reversed()
    return "$$grouped"
}
