// @pca:start
// @id(feature.catalog.filterdialog)
// @kind(component)
// @limit(lines: 170)
// @contract(composable: FilterFullScreenDialog(isOpen, selectedCategory, maxPriceClp, onlyVirtual, onSelectCategory, onSelectMaxPrice, onToggleOnlyVirtual, onDismiss, onApply, onClearAll, modifier)
// @relates(feature.catalog.screen)
// @relates(feature.catalog.model)
// @relates(core.theme)
// @desc(Modal de filtros full-screen con selección real de categoría, tope de precio y modalidad virtual)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.catalog.model.CatalogCategory

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterFullScreenDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
    selectedCategory: CatalogCategory? = null,
    maxPriceClp: Double? = null,
    onlyVirtual: Boolean = false,
    onSelectCategory: (CatalogCategory?) -> Unit = {},
    onSelectMaxPrice: (Double?) -> Unit = {},
    onToggleOnlyVirtual: (Boolean) -> Unit = {}
) {
    if (!isOpen) return

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(text = "Filtros del Catálogo", style = MaterialTheme.typography.titleLarge) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) { Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar filtros") }
                    }
                )
            },
            bottomBar = { FilterDialogFooter(onClearAll = onClearAll, onApply = onApply) }
        ) { paddingValues ->
            Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues).verticalScroll(rememberScrollState()).padding(horizontal = spacing.md, vertical = spacing.sm),
                verticalArrangement = Arrangement.spacedBy(spacing.lg)
            ) {
                FilterSection(title = "Categoría Museográfica") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        FilterChip(selected = selectedCategory == null, onClick = { onSelectCategory(null) }, label = { Text("Todas") })
                        CatalogCategory.entries.forEach { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { onSelectCategory(category) },
                                label = { Text("${category.emoji} ${category.shortTitle}") }
                            )
                        }
                    }
                }
                FilterSection(title = "Rango de Precio (CLP)") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(spacing.xs), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        listOf(null to "Sin límite", 20000.0 to "Hasta \$20.000", 35000.0 to "Hasta \$35.000", 50000.0 to "Hasta \$50.000").forEach { (limit, label) ->
                            FilterChip(selected = maxPriceClp == limit, onClick = { onSelectMaxPrice(limit) }, label = { Text(label) })
                        }
                    }
                }
                FilterSection(title = "Modalidad y Flete (Regla Capa 8)") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f).padding(end = spacing.sm)) {
                            Text("Solo cursos virtuales (0.0 kg)", style = MaterialTheme.typography.bodyLarge)
                            Text("Excluye ítems físicos con cobro de envío", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = onlyVirtual, onCheckedChange = onToggleOnlyVirtual)
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterDialogFooter(onClearAll: () -> Unit, onApply: () -> Unit) {
    Surface(tonalElevation = 3.dp) {
        Row(modifier = Modifier.fillMaxWidth().padding(spacing.md), horizontalArrangement = Arrangement.spacedBy(spacing.sm)) {
            OutlinedButton(onClick = onClearAll, modifier = Modifier.weight(1f)) { Text("Limpiar todos") }
            Button(onClick = onApply, modifier = Modifier.weight(1f)) { Text("Aplicar filtros") }
        }
    }
}

@Composable
private fun FilterSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterFullScreenDialogPreview() {
    IberoMuseosTheme { FilterFullScreenDialog(isOpen = true, onDismiss = {}, onApply = {}, onClearAll = {}) }
}
