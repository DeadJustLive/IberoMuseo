// @pca:start
// @id(feature.admin.catalog.formdialog)
// @kind(component)
// @limit(lines: 185)
// @contract(composable: AdminCatalogFormDialog(initialItem, isSaving, onSave, onDismiss))
// @relates(core.theme)
// @desc(Diálogo modal de creación y edición de ítems del catálogo con carga de imagen por URL o archivo del dispositivo)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import cl.duoc.iberomuseos.core.network.api.CatalogProductRequestDto
import cl.duoc.iberomuseos.core.network.api.RemoteCatalogItemDto
import cl.duoc.iberomuseos.core.theme.spacing

private val ADMIN_CATEGORIES = listOf("COURSES", "MATERIALS", "PUBLICATIONS", "MERCH")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminCatalogFormDialog(
    initialItem: RemoteCatalogItemDto?,
    isSaving: Boolean,
    onSave: (CatalogProductRequestDto, Uri?) -> Unit,
    onDismiss: () -> Unit,
) {
    var code by remember(initialItem) { mutableStateOf(initialItem?.code ?: "") }
    var name by remember(initialItem) { mutableStateOf(initialItem?.name ?: "") }
    var description by remember(initialItem) { mutableStateOf(initialItem?.description ?: "") }
    var category by remember(initialItem) { mutableStateOf(initialItem?.category?.ifBlank { "COURSES" } ?: "COURSES") }
    var modality by remember(initialItem) { mutableStateOf(initialItem?.modality?.ifBlank { "VIRTUAL" } ?: "VIRTUAL") }
    var priceText by remember(initialItem) { mutableStateOf(initialItem?.priceClp?.toString() ?: "") }
    var weightText by remember(initialItem) { mutableStateOf(initialItem?.weightKg?.toString() ?: "0.0") }
    var imageUrl by remember(initialItem) { mutableStateOf(initialItem?.imageUrl ?: "") }
    var featured by remember(initialItem) { mutableStateOf(initialItem?.featured ?: false) }
    var available by remember(initialItem) { mutableStateOf(initialItem?.available ?: true) }
    var pickedUri by remember(initialItem) { mutableStateOf<Uri?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) pickedUri = uri
    }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = {
            Text(
                text = if (initialItem == null) "Nuevo ítem de catálogo" else "Editar ${initialItem.code}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(spacing.xs),
            ) {
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("Código (ej. CUR-010)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Descripción") }, maxLines = 3, modifier = Modifier.fillMaxWidth())

                Text("Categoría", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    ADMIN_CATEGORIES.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }

                Text("Modalidad", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    listOf("VIRTUAL", "FISICO").forEach { mod ->
                        FilterChip(selected = modality == mod, onClick = { modality = mod }, label = { Text(mod) })
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("Precio CLP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("Peso (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("URL de imagen (opcional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { imagePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (pickedUri == null) "Seleccionar imagen del dispositivo" else "Imagen seleccionada ✓")
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Destacado en Inicio", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = featured, onCheckedChange = { featured = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Disponible para compra", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = available, onCheckedChange = { available = it })
                }

                formError?.let { err ->
                    Text(text = err, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    val price = priceText.toIntOrNull()
                    val weight = weightText.toDoubleOrNull() ?: 0.0
                    if (code.isBlank() || name.isBlank() || price == null || price < 0) {
                        formError = "Completa código, nombre y un precio CLP válido."
                        return@Button
                    }
                    formError = null
                    onSave(
                        CatalogProductRequestDto(
                            code = code.trim(),
                            name = name.trim(),
                            description = description.trim(),
                            category = category,
                            modality = modality,
                            priceClp = price,
                            weightKg = if (modality == "VIRTUAL") 0.0 else weight,
                            isVirtual = modality == "VIRTUAL",
                            imageUrl = imageUrl.trim(),
                            featured = featured,
                            available = available,
                        ),
                        pickedUri,
                    )
                },
            ) { Text(if (isSaving) "Guardando..." else "Guardar") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) { Text("Cancelar") }
        },
    )
}
