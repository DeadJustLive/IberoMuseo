// @pca:start
// @id(feature.admin.model)
// @kind(model)
// @limit(lines: 95)
// @contract(models: RoleRequestStatus, RoleRequestItem, RoleAuditEntry, AdminSessionSecurityState, AdminDashboardSummary)
// @relates(feature.auth.model)
// @desc(Modelos inmutables de solicitudes de rol, auditoría de decisiones y seguridad de sesión administrativa)
// @pca:end
package cl.duoc.iberomuseos.features.admin.model

import androidx.compose.runtime.Immutable
import cl.duoc.iberomuseos.features.auth.model.UserRole

/** Estado del ciclo de vida de una solicitud de cambio o asignación de rol. */
enum class RoleRequestStatus(val label: String) {
    PENDING("Pendiente"),
    APPROVED("Aprobada"),
    REJECTED("Rechazada"),
}

/** Solicitud de rol enviada al crear una cuenta nueva o desde el perfil. */
@Immutable
data class RoleRequestItem(
    val requestId: String,
    val requesterName: String,
    val requesterEmail: String,
    val requestedRole: UserRole,
    val institutionName: String,
    val affiliationCode: String,
    val requestedAtUtc: String,
    val status: RoleRequestStatus = RoleRequestStatus.PENDING,
    val lastAudit: RoleAuditEntry? = null,
)

/** Registro inmutable de quién autorizó/rechazó, cuándo, desde dónde y por qué. */
@Immutable
data class RoleAuditEntry(
    val auditId: String,
    val supervisorName: String,
    val supervisorEmail: String,
    val decision: RoleRequestStatus,
    val decidedAtUtc: String,
    val originContext: String,
    val reason: String,
)

/** Estado de seguridad en tiempo real para módulos exclusivos de administración. */
@Immutable
data class AdminSessionSecurityState(
    val isOnline: Boolean = true,
    val isTokenValid: Boolean = false,
    val tokenRemainingSeconds: Int = 0,
    val lastVerifiedAtUtc: String = "",
    val verifiedSupervisorEmail: String = "",
)

/** Resumen compacto para mostrar en el panel exclusivo de HomeScreen. */
@Immutable
data class AdminDashboardSummary(
    val pendingCount: Int,
    val approvedTodayCount: Int,
    val rejectedTodayCount: Int,
)
