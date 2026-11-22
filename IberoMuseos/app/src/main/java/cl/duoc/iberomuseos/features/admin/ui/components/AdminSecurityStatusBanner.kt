// @pca:start
// @id(feature.admin.securitybanner)
// @kind(component)
// @limit(lines: 125)
// @contract(composable: AdminSecurityStatusBanner(security, onRefreshToken, modifier))
// @relates(feature.admin.model, core.theme)
// @desc(Banner visual de seguridad para módulos admin: estado online-only, vigencia de token y revalidación manual)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.iberomuseos.core.theme.spacing
import cl.duoc.iberomuseos.features.admin.model.AdminSessionSecurityState

/** Muestra feedback visual claro de verificación en línea, TTL del token y estado de bloqueo. */
@Composable
fun AdminSecurityStatusBanner(
    security: AdminSessionSecurityState,
    onRefreshToken: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isHealthy = security.isOnline && security.isTokenValid && security.tokenRemainingSeconds > 0
    var liveRemainingSeconds by remember(security.tokenRemainingSeconds, isHealthy) {
        mutableIntStateOf(security.tokenRemainingSeconds)
    }
    LaunchedEffect(isHealthy, security.tokenRemainingSeconds) {
        if (!isHealthy) return@LaunchedEffect
        while (liveRemainingSeconds > 0) {
            kotlinx.coroutines.delay(1000L)
            liveRemainingSeconds--
        }
    }
    val containerColor = when {
        !security.isOnline -> MaterialTheme.colorScheme.errorContainer
        isHealthy -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.tertiaryContainer
    }
    val contentColor = when {
        !security.isOnline -> MaterialTheme.colorScheme.onErrorContainer
        isHealthy -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onTertiaryContainer
    }
    val statusTitle = when {
        !security.isOnline -> "Sin conexión · Acceso administrativo bloqueado"
        isHealthy -> "Sesión verificada en línea · Solo online"
        else -> "Token por expirar o vencido · Revalidación requerida"
    }
    val minutes = liveRemainingSeconds / 60
    val seconds = liveRemainingSeconds % 60
    val ttlText = if (isHealthy) {
        "Vigencia token: %02d:%02d · Supervisor: %s".format(
            minutes,
            seconds,
            security.verifiedSupervisorEmail.ifBlank { "Verificado" }
        )
    } else {
        "Última verificación: ${security.lastVerifiedAtUtc.ifBlank { "Pendiente" }}"
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = spacing.sm, vertical = spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(spacing.xs),
        ) {
            Icon(
                imageVector = if (isHealthy) Icons.Default.Lock else Icons.Default.Warning,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(18.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                )
                Text(
                    text = ttlText,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor,
                )
            }
            IconButton(onClick = onRefreshToken, enabled = security.isOnline) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Revalidar token de sesión",
                    tint = contentColor,
                )
            }
        }
    }
}
