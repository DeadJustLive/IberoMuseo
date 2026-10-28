// @pca:start
// @id(feature.scanner.labpanel)
// @kind(component)
// @limit(lines: 90)
// @contract(composable: ScannerLabModePanel(selectedScanPresetType, selectedBarcodeOption, selectedQrOption, onSelectBarcode, onSelectQr, modifier))
// @relates(feature.scanner.model)
// @relates(core.theme)
// @desc(Panel de seleccion de presets sinteticos para pruebas de laboratorio de escaner EAN-13 y QR)
// @pca:end
package cl.duoc.iberomuseos.features.scanner.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.scanner.model.LabBarcodeOption
import cl.duoc.iberomuseos.features.scanner.model.LabQrOption

@Composable
fun ScannerLabModePanel(
    selectedScanPresetType: Int,
    selectedBarcodeOption: LabBarcodeOption,
    selectedQrOption: LabQrOption,
    onSelectBarcode: (LabBarcodeOption) -> Unit,
    onSelectQr: (LabQrOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(spacing.xs),
    ) {
        Text(
            text = "Códigos EAN-13 de Tienda:",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        LabBarcodeOption.entries.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectBarcode(option) }
                    .padding(vertical = spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selectedScanPresetType == 0 && selectedBarcodeOption == option,
                    onClick = { onSelectBarcode(option) },
                )
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(modifier = Modifier.height(spacing.xs))
        Text(
            text = "Códigos QR Patrimoniales (JSON):",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.secondary,
        )
        LabQrOption.entries.forEach { option ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectQr(option) }
                    .padding(vertical = spacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selectedScanPresetType == 1 && selectedQrOption == option,
                    onClick = { onSelectQr(option) },
                )
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
