package cl.duoc.iberomuseos.core.network.api

import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface IberoMuseosApiService {

    // Identity
    @GET("api/v1/identity/roles")
    suspend fun getIdentityRoles(): List<Map<String, Any>>

    @POST("api/v1/identity/auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("api/v1/identity/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @PUT("api/v1/identity/users/{id}")
    suspend fun updateUser(
        @Path("id") id: Long,
        @Body request: UpdateUserRequestDto,
    ): AuthUserDto

    @DELETE("api/v1/identity/users/{id}")
    suspend fun deleteUser(@Path("id") id: Long): Map<String, Any>

    @GET("api/v1/identity/admin/role-requests")
    suspend fun getAdminRoleRequests(
        @Header("Authorization") bearerToken: String,
        @Query("status") status: String? = null,
    ): List<RemoteRoleRequestDto>

    @POST("api/v1/identity/admin/role-requests/{id}/decision")
    suspend fun decideRoleRequest(
        @Header("Authorization") bearerToken: String,
        @Path("id") requestId: String,
        @Body request: RoleDecisionRequestDto,
    ): RoleDecisionResponseDto

    @POST("api/v1/identity/auth/token/refresh")
    suspend fun refreshToken(
        @Header("Authorization") bearerToken: String,
    ): TokenRefreshResponseDto

    @GET("api/v1/identity/auth/token/verify")
    suspend fun verifyToken(
        @Header("Authorization") bearerToken: String,
    ): TokenVerifyResponseDto

    // Catalog & Museums
    @GET("api/v1/catalog/products")
    suspend fun getCatalogProducts(
        @Query("category") category: String? = null,
    ): List<RemoteCatalogItemDto>

    @GET("api/v1/catalog/version")
    suspend fun getCatalogVersion(): Map<String, Any>

    @POST("api/v1/catalog/products")
    suspend fun createCatalogProduct(
        @Header("Authorization") bearerToken: String,
        @Body request: CatalogProductRequestDto,
    ): RemoteCatalogItemDto

    @PUT("api/v1/catalog/products/{id}")
    suspend fun updateCatalogProduct(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
        @Body request: CatalogProductRequestDto,
    ): RemoteCatalogItemDto

    @DELETE("api/v1/catalog/products/{id}")
    suspend fun deleteCatalogProduct(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
    ): Map<String, Any>

    @Multipart
    @POST("api/v1/catalog/products/{id}/image")
    suspend fun uploadCatalogProductImageFile(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
        @Part file: MultipartBody.Part,
    ): RemoteCatalogItemDto

    @POST("api/v1/catalog/products/{id}/image")
    suspend fun uploadCatalogProductImageUrl(
        @Header("Authorization") bearerToken: String,
        @Path("id") id: Long,
        @Query("imageUrl") imageUrl: String,
    ): RemoteCatalogItemDto

    @GET("api/v1/museums")
    suspend fun getMuseums(
        @Query("country") country: String? = null,
    ): List<RemoteMuseumDto>

    @POST("api/v1/museums")
    suspend fun createMuseum(@Body request: MuseumRequestDto): RemoteMuseumDto

    @PUT("api/v1/museums/{id}")
    suspend fun updateMuseum(
        @Path("id") id: String,
        @Body request: MuseumRequestDto,
    ): RemoteMuseumDto

    @DELETE("api/v1/museums/{id}")
    suspend fun deleteMuseum(@Path("id") id: String): Map<String, Any>

    // Orders CRUD
    @GET("api/v1/orders")
    suspend fun getOrders(): List<RemoteOrderDto>

    @GET("api/v1/orders/email/{email}")
    suspend fun getOrdersByEmail(@Path("email") email: String): List<RemoteOrderDto>

    @POST("api/v1/orders")
    suspend fun createOrder(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: CreateOrderRequestDto,
    ): RemoteOrderDto

    @PATCH("api/v1/orders/{id}/status")
    suspend fun updateOrderStatus(
        @Path("id") id: Long,
        @Body request: UpdateOrderStatusRequestDto,
    ): RemoteOrderDto

    @DELETE("api/v1/orders/{id}")
    suspend fun deleteOrder(@Path("id") id: Long): Map<String, Any>

    // Flow Payment Gateway
    @POST("api/v1/payments/flow/create")
    suspend fun createFlowPayment(@Body request: FlowPaymentCreateRequestDto): FlowPaymentCreateResponseDto

    @GET("api/v1/payments/flow/status/{token}")
    suspend fun getFlowPaymentStatus(@Path("token") token: String): FlowPaymentStatusDto

    @GET("api/v1/payments/flow/diagnostics")
    suspend fun getPaymentDiagnostics(): Map<String, Any>
}
