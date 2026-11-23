// @pca:start
// @id(feature.admin.homepanel)
// @kind(component)
// @limit(lines: 115)
// @contract(composable: HomeAdminOverviewPanel(summary, security, onOpenRequests, onRefreshToken, modifier))
// @relates(feature.admin.model, feature.admin.securitybanner, core.theme)
// @desc(Panel exclusivo de Inicio para miembros administrativos sin alterar los paneles públicos existentes)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.admin.model.AdminDashboardSummary
import cl.duoc.iberomuseos.features.admin.model.AdminSessionSecurityState

/**
 * Panel compacto maquetado para integrarse en HomeScreen únicamente cuando la sesión
 * administrativa está verificada, conservando intactos el resto de paneles del Inicio.
 */
@Composable
fun HomeAdminOverviewPanel(
    summary: AdminDashboardSummary,
    security: AdminSessionSecurityState,
    onOpenRequests: () -> Unit,
    onRefreshToken: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenCatalogCrud: () -> Unit = {},
    diagnosticMessage: String? = null,
) {
    val canOperate = security.isOnline && security.isTokenValid && security.tokenRemainingSeconds > 0
    val canNavigateOnline = security.isOnline
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacing.md),
            verticalArrangement = Arrangement.spacedBy(spacing.sm),
        ) {
            Text(
                text = "Supervisión y Roles · Ecosistema Interno",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            AdminSecurityStatusBanner(
                security = security,
                onRefreshToken = onRefreshToken,
            )
            if (!diagnosticMessage.isNullOrBlank()) {
                Text(
                    text = diagnosticMessage,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MetricPill(label = "Pendientes", value = summary.pendingCount.toString())
                MetricPill(label = "Aprobadas hoy", value = summary.approvedTodayCount.toString())
                MetricPill(label = "Rechazadas hoy", value = summary.rejectedTodayCount.toString())
            }
            Button(
                onClick = onOpenRequests,
                enabled = canNavigateOnline,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(if (canOperate) "Revisar solicitudes de rol" else if (canNavigateOnline) "Abrir solicitudes (revalidar)" else "Sin conexión")
            }
            OutlinedButton(
                onClick = onOpenCatalogCrud,
                enabled = canNavigateOnline,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Gestionar Catálogo (CRUD)")
            }
        }
    }
}

@Composable
private fun MetricPill(label: String, value: String) {
    Column {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
