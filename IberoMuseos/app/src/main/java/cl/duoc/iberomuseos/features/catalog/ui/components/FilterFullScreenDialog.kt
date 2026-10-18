// @pca:start
// @id(feature.catalog.filterdialog)
// @kind(component)
// @limit(lines: 140)
// @contract(composable: FilterFullScreenDialog(isOpen, onDismiss, onApply, onClearAll, modifier, content))
// @relates(feature.catalog.screen)
// @relates(core.theme)
// @desc(Dialogo de filtros full-screen con footer fijo)
// @pca:end
package cl.duoc.iberomuseos.features.catalog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import cl.duoc.iberomuseos.core.theme.IberoMuseosTheme
import cl.duoc.iberomuseos.core.theme.LocalSpacing

/**
 * Modal de filtros a pantalla completa con topBar y footer fijo (CMP-PAT-01).
 * Stateless: el estado (abierto/cerrado) lo gobierna el caller vía [isOpen].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterFullScreenDialog(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onApply: () -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit = { DefaultFilterSections() }
) {
    if (!isOpen) return
    val s = LocalSpacing.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                TopAppBar(
                    title = { Text(text = "Filtros", style = MaterialTheme.typography.titleLarge) },
                    navigationIcon = {
                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Cerrar filtros")
                        }
                    }
                )
            },
            bottomBar = { FilterDialogFooter(onClearAll = onClearAll, onApply = onApply) }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = s.md, vertical = s.sm),
                verticalArrangement = Arrangement.spacedBy(s.lg)
            ) {
                content()
            }
        }
    }
}

/** Footer anclado al fondo: nunca hace scroll, el pulgar lo alcanza sin recorrer la lista. */
@Composable
private fun FilterDialogFooter(onClearAll: () -> Unit, onApply: () -> Unit) {
    val s = LocalSpacing.current
    Surface(tonalElevation = 3.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(s.md),
            horizontalArrangement = Arrangement.spacedBy(s.sm)
        ) {
            OutlinedButton(onClick = onClearAll, modifier = Modifier.weight(1f)) {
                Text(text = "Limpiar todos")
            }
            Button(onClick = onApply, modifier = Modifier.weight(1f)) {
                Text(text = "Aplicar filtros")
            }
        }
    }
}

/** Sección de filtros con título y contenido libre, alineada a la grilla del tema. */
@Composable
private fun FilterSection(
    modifier: Modifier = Modifier,
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    val s = LocalSpacing.current
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(s.sm)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        content()
    }
}

/** Secciones placeholder coherentes con mockups/catalog/catalog_filter_modal.html. */
@Composable
private fun DefaultFilterSections() {
    FilterSection(title = "Rango de precio") {
        Text(text = "Desde \$5.000 hasta \$60.000", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    FilterSection(title = "Categoría") {
        Text(text = "Cursos, Materiales, Publicaciones y Merchandising", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    FilterSection(title = "Disponibilidad") {
        Text(text = "Todo el catálogo, con envío nacional e internacional", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview(showBackground = true)
@Composable
private fun FilterFullScreenDialogPreview() {
    IberoMuseosTheme {
        FilterFullScreenDialog(
            isOpen = true,
            onDismiss = {},
            onApply = {},
            onClearAll = {}
        )
    }
}
