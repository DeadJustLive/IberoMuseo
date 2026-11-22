// @pca:start
// @id(feature.admin.screen)
// @kind(component)
// @limit(lines: 185)
// @contract(composable: AdminRequestsScreen(uiState, onApprove, onReject, onRefreshToken, onRetry, modifier))
// @relates(feature.admin.state, feature.admin.model, feature.admin.securitybanner, core.theme)
// @desc(Pantalla stateless maquetada para gestionar solicitudes de rol con auditoría y bloqueo offline)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.admin.model.RoleRequestItem
import cl.duoc.iberomuseos.features.admin.model.RoleRequestStatus
import cl.duoc.iberomuseos.features.admin.ui.components.AdminSecurityStatusBanner

/** Bandeja administrativa maquetada: exige sesión online verificada y muestra trazabilidad de decisiones. */
@Composable
fun AdminRequestsScreen(
    uiState: AdminRequestsUiState,
    onApprove: (requestId: String, reason: String) -> Unit,
    onReject: (requestId: String, reason: String) -> Unit,
    onRefreshToken: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(modifier = modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Text(
                text = "Solicitudes de Rol y Auditoría",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )

            when (uiState) {
                AdminRequestsUiState.VerifyingSession -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = "Verificando vigencia de token y conexión en vivo...",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = spacing.sm),
                        )
                    }
                }

                is AdminRequestsUiState.OfflineLocked -> {
                    AdminSecurityStatusBanner(security = uiState.security, onRefreshToken = onRefreshToken)
                    LockedStateCard(title = "Acceso offline deshabilitado", message = uiState.message, onAction = onRetry, actionLabel = "Reintentar conexión")
                }

                is AdminRequestsUiState.SessionExpired -> {
                    AdminSecurityStatusBanner(security = uiState.security, onRefreshToken = onRefreshToken)
                    LockedStateCard(title = "Sesión expirada", message = uiState.message, onAction = onRefreshToken, actionLabel = "Revalidar token")
                }

                is AdminRequestsUiState.Error -> {
                    AdminSecurityStatusBanner(security = uiState.security, onRefreshToken = onRefreshToken)
                    LockedStateCard(title = "No se pudieron cargar las solicitudes", message = uiState.message, onAction = onRetry, actionLabel = "Reintentar")
                }

                is AdminRequestsUiState.Ready -> {
                    AdminSecurityStatusBanner(security = uiState.security, onRefreshToken = onRefreshToken)
                    uiState.lastActionFeedback?.let { feedback ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = feedback,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(spacing.sm),
                            )
                        }
                    }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(spacing.sm),
                    ) {
                        items(uiState.requests, key = { it.requestId }) { item ->
                            RoleRequestCard(
                                item = item,
                                isProcessing = uiState.processingRequestId == item.requestId,
                                onApprove = { onApprove(item.requestId, "Aprobación manual por supervisor") },
                                onReject = { onReject(item.requestId, "Respaldo institucional insuficiente") },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LockedStateCard(title: String, message: String, onAction: () -> Unit, actionLabel: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
            Button(onClick = onAction, modifier = Modifier.fillMaxWidth()) { Text(actionLabel) }
        }
    }
}

@Composable
private fun RoleRequestCard(
    item: RoleRequestItem,
    isProcessing: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Text(text = item.requesterName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(text = "${item.requesterEmail} · Solicita: ${item.requestedRole.label}", style = MaterialTheme.typography.bodySmall)
            Text(text = "${item.institutionName} (${item.affiliationCode})", style = MaterialTheme.typography.bodySmall)
            Text(text = "Estado: ${item.status.label} · ${item.requestedAtUtc}", style = MaterialTheme.typography.labelSmall)

            item.lastAudit?.let { audit ->
                Text(
                    text = "Auditoría: ${audit.decision.label} por ${audit.supervisorName} (${audit.decidedAtUtc}) · ${audit.originContext} · Motivo: ${audit.reason}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (item.status == RoleRequestStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = spacing.xs),
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    OutlinedButton(onClick = onReject, enabled = !isProcessing, modifier = Modifier.weight(1f)) {
                        Text("Rechazar")
                    }
                    Button(onClick = onApprove, enabled = !isProcessing, modifier = Modifier.weight(1f)) {
                        Text("Aprobar")
                    }
                }
            }
        }
    }
}
