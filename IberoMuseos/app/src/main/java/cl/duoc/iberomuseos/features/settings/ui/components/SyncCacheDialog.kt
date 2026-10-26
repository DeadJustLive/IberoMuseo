// @pca:start
// @id(settings.synccachedialog)
// @kind(component)
// @limit(lines: 155)
// @contract(composable: SyncCacheDialog(onDismiss, modifier))
// @relates(data.local.sync)
// @relates(data.local.db)
// @relates(core.network.connectivity)
// @relates(core.theme)
// @desc(Diálogo modal de sincronización Offline-First con Room SQLite y diagnóstico de conectividad)
// @pca:end
package cl.duoc.iberomuseos.features.settings.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.network.ConnectivityObserver
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.data.local.MuseoDatabase
import cl.duoc.iberomuseos.data.local.OfflineFirstSyncManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SyncCacheDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isOffline by ConnectivityObserver.isOfflineFlow.collectAsStateWithLifecycle()

    var isSyncing by remember { mutableStateOf(false) }
    var itemCount by remember { mutableIntStateOf(0) }
    var syncMessage by remember { mutableStateOf("Consultando base de datos Room...") }

    fun runSync() {
        coroutineScope.launch {
            isSyncing = true
            withContext(Dispatchers.IO) {
                val db = MuseoDatabase.getInstance(context)
                OfflineFirstSyncManager.syncCatalogIfNeeded(
                    catalogDao = db.catalogDao(),
                    isOffline = isOffline,
                )
                val count = db.catalogDao().count()
                withContext(Dispatchers.Main) {
                    itemCount = count
                    syncMessage = if (isOffline) {
                        "Modo Offline: $count ítems disponibles en Room SQLite"
                    } else {
                        "Catálogo sincronizado en Room SQLite ($count ítems activos)"
                    }
                    isSyncing = false
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        runSync()
    }

    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = { Text(text = stringResource(R.string.settings_sync_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(spacing.sm),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.sm),
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = if (isSyncing) "Sincronizando Room SQLite…" else syncMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(spacing.xxs))
                Text(
                    text = if (isOffline) {
                        "Conectividad: Modo Offline (sin red o simulado). Operando sobre caché persistente."
                    } else {
                        "Conectividad: En línea. Datos sincronizados con el repositorio y validados."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { runSync() },
                enabled = !isSyncing,
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(text = " " + stringResource(R.string.settings_sync_btn))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = stringResource(R.string.settings_btn_close))
            }
        },
    )
}
