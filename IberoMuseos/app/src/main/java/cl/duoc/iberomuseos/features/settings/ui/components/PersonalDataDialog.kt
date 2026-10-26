// @pca:start
// @id(settings.personaldatadialog)
// @kind(component)
// @limit(lines: 140)
// @contract(composable: PersonalDataDialog(data, onSave, onDismiss, modifier))
// @relates(settings.models)
// @relates(core.theme)
// @desc(Diálogo modal para editar datos personales y de despacho sintéticos)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.settings.model.PersonalShippingData

@Composable
fun PersonalDataDialog(
    data: PersonalShippingData,
    onSave: (street: String, number: String, city: String, region: String, phone: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var street by remember(data) { mutableStateOf(data.street) }
    var number by remember(data) { mutableStateOf(data.number) }
    var city by remember(data) { mutableStateOf(data.city) }
    var region by remember(data) { mutableStateOf(data.region) }
    var phone by remember(data) { mutableStateOf(data.phone) }

    val isValid = street.isNotBlank() && city.isNotBlank() && phone.isNotBlank()

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_personal_data_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Text(
                    text = "Dirección de despacho y contacto de prueba para simulaciones logísticas (Leyes 21.719 / 19.628).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = street,
                    onValueChange = { street = it },
                    label = { Text(stringResource(R.string.settings_personal_data_street)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = number,
                    onValueChange = { number = it },
                    label = { Text(stringResource(R.string.settings_personal_data_number)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = city,
                    onValueChange = { city = it },
                    label = { Text(stringResource(R.string.settings_personal_data_city)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text(stringResource(R.string.settings_personal_data_region)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text(stringResource(R.string.settings_personal_data_phone)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(street.trim(), number.trim(), city.trim(), region.trim(), phone.trim()) },
                enabled = isValid,
            ) {
                Text(text = stringResource(R.string.settings_btn_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.settings_btn_cancel))
            }
        },
    )
}
