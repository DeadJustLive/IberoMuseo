// @pca:start
// @id(feature.admin.catalog.screen)
// @kind(component)
// @limit(lines: 185)
// @contract(composable: AdminCatalogScreen(uiState, onSaveProduct, onDeleteProduct, onRefreshToken, onRetry, modifier))
// @relates(feature.admin.catalog.state, feature.admin.catalog.formdialog, feature.admin.securitybanner, core.theme)
// @desc(Pantalla administrativa CRUD de catálogo para ADMIN con validación online y confirmación de borrado)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import cl.duoc.iberomuseos.core.network.api.CatalogProductRequestDto
import cl.duoc.iberomuseos.core.network.api.RemoteCatalogItemDto
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.admin.ui.components.AdminCatalogFormDialog
import cl.duoc.iberomuseos.features.admin.ui.components.AdminSecurityStatusBanner

@Composable
fun AdminCatalogScreen(
    uiState: AdminCatalogUiState,
    onSaveProduct: (Long?, CatalogProductRequestDto, Uri?) -> Unit,
    onDeleteProduct: (Long, String) -> Unit,
    onRefreshToken: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<RemoteCatalogItemDto?>(null) }
    var pendingDelete by remember { mutableStateOf<RemoteCatalogItemDto?>(null) }

    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxSize().padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Gestión de Catálogo (Admin)",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                )
                if (uiState is AdminCatalogUiState.Ready) {
                    Button(onClick = { editingItem = null; showForm = true }, enabled = !uiState.isSaving) {
                        Text("+ Nuevo")
                    }
                }
            }

            when (uiState) {
                AdminCatalogUiState.VerifyingSession -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator()
                    Text("Verificando sesión administrativa...", modifier = Modifier.padding(top = spacing.sm))
                }

                is AdminCatalogUiState.OfflineLocked -> {
                    AdminSecurityStatusBanner(security = uiState.security, onRefreshToken = onRefreshToken)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Text(uiState.message)
                            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Reintentar conexión") }
                        }
                    }
                }

                is AdminCatalogUiState.SessionExpired -> {
                    AdminSecurityStatusBanner(security = uiState.security, onRefreshToken = onRefreshToken)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Text(uiState.message)
                            Button(onClick = onRefreshToken, modifier = Modifier.fillMaxWidth()) { Text("Revalidar sesión") }
                        }
                    }
                }

                is AdminCatalogUiState.Error -> {
                    AdminSecurityStatusBanner(security = uiState.security, onRefreshToken = onRefreshToken)
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(spacing.md), verticalArrangement = Arrangement.spacedBy(spacing.sm)) {
                            Text(uiState.message)
                            Button(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Reintentar") }
                        }
                    }
                }

                is AdminCatalogUiState.Ready -> {
                    AdminSecurityStatusBanner(security = uiState.security, onRefreshToken = onRefreshToken)
                    uiState.actionFeedback?.let { feedback ->
                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
                            Text(feedback, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(spacing.sm))
                        }
                    }
                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(spacing.xs)) {
                        items(uiState.items, key = { it.id }) { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(spacing.sm), verticalArrangement = Arrangement.spacedBy(spacing.xxs)) {
                                    Text("${item.code} · ${item.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    Text("${item.category} · ${item.modality} · $${item.priceClp} CLP", style = MaterialTheme.typography.bodySmall)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(spacing.xs)) {
                                        OutlinedButton(onClick = { editingItem = item; showForm = true }, enabled = !uiState.isSaving, modifier = Modifier.weight(1f)) {
                                            Text("Editar")
                                        }
                                        TextButton(onClick = { pendingDelete = item }, enabled = !uiState.isSaving, modifier = Modifier.weight(1f)) {
                                            Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        val isSaving = (uiState as? AdminCatalogUiState.Ready)?.isSaving ?: false
        AdminCatalogFormDialog(
            initialItem = editingItem,
            isSaving = isSaving,
            onSave = { req, uri ->
                onSaveProduct(editingItem?.id, req, uri)
                showForm = false
            },
            onDismiss = { showForm = false },
        )
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Eliminar ítem") },
            text = { Text("¿Seguro que deseas eliminar '${target.name}' (${target.code}) del catálogo?") },
            confirmButton = {
                Button(onClick = { onDeleteProduct(target.id, target.name); pendingDelete = null }) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancelar") }
            },
        )
    }
}
