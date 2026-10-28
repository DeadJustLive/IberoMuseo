// @pca:start
// @id(feature.cart.summarycard)
// @kind(component)
// @limit(lines: 165)
// @contract(composable: CartSummaryCard(totals, isProcessing, onContinue, onExploreCatalog, modifier)
// @relates(feature.cart.model)
// @relates(feature.cart.itemcard)
// @relates(core.theme)
// @desc(Banner anti-error Capa 8 y tarjeta de resumen del pedido con subtotal, peso físico, envío, total y acciones)
// @pca:end
package cl.duoc.iberomuseos.features.cart.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.accessibility.a11yHeader
import cl.duoc.iberomuseos.core.i18n.appStrings
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.cart.model.CartTotals

@Composable
fun CartCapa8Banner(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.secondaryContainer,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
            verticalAlignment = Alignment.Top,
        ) {
            Icon(
                imageVector = Icons.Outlined.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = stringResource(R.string.cart_capa8_banner),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
fun CartSummaryCard(
    totals: CartTotals,
    isProcessing: Boolean,
    onContinue: () -> Unit,
    onExploreCatalog: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings.cart
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
            Text(
                text = s.summaryTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.a11yHeader(),
            )
            SummaryRow(
                label = stringResource(R.string.cart_summary_items_label),
                value = pluralStringResource(R.plurals.cart_summary_items_value, totals.unitCount, totals.unitCount),
            )
            SummaryRow(label = stringResource(R.string.cart_summary_subtotal_label), value = formatClp(totals.subtotal))
            if (totals.discountAmount > 0.0) {
                SummaryRow(
                    label = "Descuento ${totals.roleBadge} (${totals.discountPercentage}%)",
                    value = "-${formatClp(totals.discountAmount)}",
                )
            }
            if (totals.physicalWeightKg > 0.0) {
                val courierLabel = if (totals.courierName.isNotBlank()) totals.courierName else stringResource(R.string.cart_summary_shipping_label)
                SummaryRow(
                    label = stringResource(R.string.cart_summary_weight_label),
                    value = stringResource(R.string.cart_summary_weight_value, formatWeightKg(totals.physicalWeightKg)),
                )
                SummaryRow(label = courierLabel, value = "+${formatClp(totals.shippingCost.toDouble())}")
            } else {
                SummaryRow(label = stringResource(R.string.cart_summary_shipping_label), value = "$0 CLP (Modalidad digital exenta)")
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = spacing.xxs), color = MaterialTheme.colorScheme.outlineVariant)
            val finalTotal = totals.total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.cart_summary_total_label),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = formatClp(finalTotal),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Column(modifier = Modifier.padding(top = spacing.xxs), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                Button(onClick = onContinue, enabled = !isProcessing, modifier = Modifier.fillMaxWidth()) {
                    Text(text = "Continuar al Pago Seguro")
                }
                TextButton(onClick = onExploreCatalog, enabled = !isProcessing, modifier = Modifier.fillMaxWidth()) {
                    Text(text = s.keepShopping)
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
    }
}
