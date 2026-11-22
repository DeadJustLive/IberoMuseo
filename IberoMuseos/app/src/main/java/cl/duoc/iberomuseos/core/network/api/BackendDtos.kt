package cl.duoc.iberomuseos.core.network.api

import com.google.gson.annotations.SerializedName

data class LoginRequestDto(
    val email: String,
    val password: String,
)

data class RegisterRequestDto(
    val nombre: String,
    val apellidos: String = "",
    val email: String,
    val password: String,
    val rol: String,
    val institutionOrUniversity: String = "",
    val careerOrId: String = "",
)

data class AuthUserDto(
    val id: Long? = null,
    val nombre: String = "",
    val apellidos: String? = null,
    val email: String = "",
    val rol: String = "GENERAL",
    val institutionOrUniversity: String? = null,
    val careerOrId: String? = null,
    val discountPercentage: Int? = null,
)

data class AuthResponseDto(
    val token: String? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresInSeconds: Long? = null,
    val expiresAtEpochMs: Long? = null,
    val usuario: AuthUserDto? = null,
    val roleRequest: RemoteRoleRequestDto? = null,
    val mensaje: String? = null,
)

data class RoleAuditDto(
    val auditId: String = "",
    val supervisorName: String = "",
    val supervisorEmail: String = "",
    val decision: String = "",
    val decidedAtUtc: String = "",
    val originContext: String = "",
    val reason: String = "",
)

data class RemoteRoleRequestDto(
    val requestId: String = "",
    val requesterName: String = "",
    val requesterEmail: String = "",
    val requestedRole: String = "GENERAL",
    val institutionName: String = "",
    val affiliationCode: String = "",
    val requestedAtUtc: String = "",
    val status: String = "PENDING",
    val lastAudit: RoleAuditDto? = null,
)

data class RoleDecisionRequestDto(
    val decision: String,
    val reason: String,
)

data class RoleDecisionResponseDto(
    val request: RemoteRoleRequestDto? = null,
    val audit: RoleAuditDto? = null,
    val message: String? = null,
)

data class TokenRefreshResponseDto(
    val token: String? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val expiresInSeconds: Long? = null,
    val expiresAtEpochMs: Long? = null,
)

data class TokenVerifyResponseDto(
    val valid: Boolean = false,
    val email: String = "",
    val rol: String = "",
    val expiresAtEpochMs: Long? = null,
    val remainingSeconds: Int = 0,
    val verifiedAtUtc: String = "",
)

data class UpdateUserRequestDto(
    val nombre: String = "",
    val apellidos: String = "",
    val telefono: String = "",
    val calle: String = "",
    val comuna: String = "",
    val region: String = "",
)

data class MuseumRequestDto(
    val id: String = "",
    val name: String = "",
    val city: String = "",
    val country: String = "",
    val countryCode: String = "",
    val typology: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val description: String = "",
    val virtualVisitUrl: String = "",
    val imageUrl: String = "",
)

data class RemoteCatalogItemDto(
    val id: Long = 0L,
    val code: String = "",
    val name: String = "",
    val description: String = "",
    val category: String = "",
    val modality: String = "VIRTUAL",
    val priceClp: Int = 0,
    val weightKg: Double = 0.0,
    val isVirtual: Boolean = false,
    val imageUrl: String = "",
    val barcode: String? = null,
    val meta: String? = null,
    val featured: Boolean = false,
    val available: Boolean = true,
)

data class CatalogProductRequestDto(
    val code: String,
    val name: String,
    val description: String,
    val category: String,
    val modality: String,
    val priceClp: Int,
    val weightKg: Double,
    val isVirtual: Boolean,
    val imageUrl: String,
    val barcode: String? = null,
    val meta: String? = null,
    val featured: Boolean = false,
    val available: Boolean = true,
)

data class RemoteMuseumDto(
    val id: String = "",
    val name: String = "",
    val city: String = "",
    val country: String = "",
    val countryCode: String = "",
    val typology: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val description: String = "",
    val virtualVisitUrl: String = "",
    val imageUrl: String = "",
)

data class OrderItemRequestDto(
    val productId: Long? = null,
    val nombre: String,
    val cantidad: Int,
    val precio: Long,
    val subtotal: Long,
    val imagen: String = "",
    val variacion: String = "",
)

data class CreateOrderRequestDto(
    val trackingCode: String? = null,
    val idempotencyKey: String,
    val cliente: String,
    val email: String,
    val telefono: String = "",
    val rut: String = "",
    val tipoEntrega: String,
    val courierLabel: String,
    val totalWeightKg: Double,
    val direccion: String = "",
    val region: String = "",
    val comuna: String = "",
    val subtotal: Long,
    val descuento: Long,
    val costoEnvio: Long,
    val total: Long,
    val metodoPago: String = "FLOW_WEBPAY",
    val flowOrder: String? = null,
    val paymentToken: String? = null,
    val itemsSummary: String = "",
    val items: List<OrderItemRequestDto> = emptyList(),
)

data class RemoteOrderDto(
    val id: Long = 0L,
    val trackingCode: String = "",
    val idempotencyKey: String? = null,
    val cliente: String = "",
    val email: String = "",
    val tipoEntrega: String = "",
    val courierLabel: String? = null,
    val totalWeightKg: Double? = null,
    val subtotal: Long = 0L,
    val descuento: Long = 0L,
    val costoEnvio: Long = 0L,
    val total: Long = 0L,
    val estado: String = "PENDIENTE",
    val itemsSummary: String? = null,
    val fecha: String? = null,
    val fechaEntregaEstimada: String? = null,
)

data class UpdateOrderStatusRequestDto(
    val newStatus: String,
)

data class FlowPaymentCreateRequestDto(
    val idempotencyKey: String,
    val orderId: String,
    val subject: String,
    val amount: Long,
    val email: String,
)

data class FlowPaymentCreateResponseDto(
    val success: Boolean = false,
    val checkoutUrl: String? = null,
    val paymentToken: String? = null,
    val orderId: String? = null,
    val message: String? = null,
    val mode: String? = null,
)

data class FlowPaymentStatusDto(
    val success: Boolean = false,
    val status: String = "",
    val orderId: String? = null,
    val gatewayTransactionId: String? = null,
    val amount: Long? = null,
    val message: String? = null,
)
