package cl.duoc.iberomuseos.features.admin.viewmodel

import cl.duoc.iberomuseos.core.network.api.*
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.admin.model.RoleRequestStatus
import cl.duoc.iberomuseos.features.admin.ui.AdminRequestsUiState
import cl.duoc.iberomuseos.features.auth.model.UserRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class AdminRequestsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        UserSessionStore.resetAllToDefaults()
        UserSessionStore.updateSession(
            name = "Supervisor",
            email = "admin@iberomuseos.cl",
            role = UserRole.ADMIN,
            authToken = "valid-access-token",
            refreshToken = "valid-refresh-token",
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `verifyAndLoad bloquea modulo cuando dispositivo esta offline`() = runTest {
        val vm = AdminRequestsViewModel(
            backendApi = FakeAdminApi(),
            sessionStore = UserSessionStore,
            isOfflineProvider = { true },
            ioDispatcher = testDispatcher,
        )
        vm.verifyAndLoad()
        advanceUntilIdle()
        assertTrue(vm.uiState.value is AdminRequestsUiState.OfflineLocked)
    }

    @Test
    fun `decideRequest ante HTTP 401 transiciona a SessionExpired`() = runTest {
        val api = FakeAdminApi(failDecisionWith401 = true)
        val vm = AdminRequestsViewModel(
            backendApi = api,
            sessionStore = UserSessionStore,
            isOfflineProvider = { false },
            ioDispatcher = testDispatcher,
        )
        vm.verifyAndLoad()
        advanceUntilIdle()
        assertTrue(vm.uiState.value is AdminRequestsUiState.Ready)

        vm.decideRequest("1", RoleRequestStatus.APPROVED, "Verificado")
        advanceUntilIdle()
        assertTrue(vm.uiState.value is AdminRequestsUiState.SessionExpired)
    }

    @Test
    fun `decideRequest aprobado actualiza estado en lista con auditoria`() = runTest {
        val vm = AdminRequestsViewModel(
            backendApi = FakeAdminApi(),
            sessionStore = UserSessionStore,
            isOfflineProvider = { false },
            ioDispatcher = testDispatcher,
        )
        vm.verifyAndLoad()
        advanceUntilIdle()

        vm.decideRequest("1", RoleRequestStatus.APPROVED, "Respaldo Duoc OK")
        advanceUntilIdle()

        val ready = vm.uiState.value as AdminRequestsUiState.Ready
        assertEquals(RoleRequestStatus.APPROVED, ready.requests.first().status)
        assertEquals("Respaldo Duoc OK", ready.requests.first().lastAudit?.reason)
    }

    private class FakeAdminApi(
        private val failDecisionWith401: Boolean = false,
    ) : IberoMuseosApiService {
        private val pendingItem = RemoteRoleRequestDto(
            requestId = "1",
            requesterName = "Camila Rojas",
            requesterEmail = "c.rojas@duocuc.cl",
            requestedRole = "STUDENT",
            institutionName = "Duoc UC",
            affiliationCode = "MAT-2026",
            requestedAtUtc = "2026-11-22T20:00:00Z",
            status = "PENDING",
        )

        override suspend fun verifyToken(bearerToken: String) = TokenVerifyResponseDto(
            valid = true,
            email = "admin@iberomuseos.cl",
            rol = "ADMIN",
            remainingSeconds = 900,
            verifiedAtUtc = "2026-11-22T20:05:00Z",
        )

        override suspend fun getAdminRoleRequests(bearerToken: String, status: String?) = listOf(pendingItem)

        override suspend fun decideRoleRequest(bearerToken: String, requestId: String, request: RoleDecisionRequestDto): RoleDecisionResponseDto {
            if (failDecisionWith401) {
                throw HttpException(Response.error<Any>(401, "Unauthorized".toResponseBody("text/plain".toMediaType())))
            }
            val audit = RoleAuditDto("AUD-1", "admin@iberomuseos.cl", "admin@iberomuseos.cl", request.decision, "2026-11-22T20:10:00Z", "IP:127.0.0.1", request.reason)
            return RoleDecisionResponseDto(request = pendingItem.copy(status = request.decision, lastAudit = audit), audit = audit, message = "OK")
        }

        override suspend fun refreshToken(bearerToken: String) = TokenRefreshResponseDto(token = "new-token")
        override suspend fun getIdentityRoles(): List<Map<String, Any>> = emptyList()
        override suspend fun login(request: LoginRequestDto) = AuthResponseDto()
        override suspend fun register(request: RegisterRequestDto) = AuthResponseDto()
        override suspend fun updateUser(id: Long, request: UpdateUserRequestDto) = AuthUserDto()
        override suspend fun deleteUser(id: Long): Map<String, Any> = emptyMap()
        override suspend fun getCatalogProducts(category: String?): List<RemoteCatalogItemDto> = emptyList()
        override suspend fun getCatalogVersion(): Map<String, Any> = emptyMap()
        override suspend fun createCatalogProduct(bearerToken: String, request: CatalogProductRequestDto) = RemoteCatalogItemDto()
        override suspend fun updateCatalogProduct(bearerToken: String, id: Long, request: CatalogProductRequestDto) = RemoteCatalogItemDto()
        override suspend fun deleteCatalogProduct(bearerToken: String, id: Long): Map<String, Any> = emptyMap()
        override suspend fun uploadCatalogProductImageFile(bearerToken: String, id: Long, file: okhttp3.MultipartBody.Part) = RemoteCatalogItemDto()
        override suspend fun uploadCatalogProductImageUrl(bearerToken: String, id: Long, imageUrl: String) = RemoteCatalogItemDto()
        override suspend fun getMuseums(country: String?): List<RemoteMuseumDto> = emptyList()
        override suspend fun createMuseum(request: MuseumRequestDto) = RemoteMuseumDto()
        override suspend fun updateMuseum(id: String, request: MuseumRequestDto) = RemoteMuseumDto()
        override suspend fun deleteMuseum(id: String): Map<String, Any> = emptyMap()
        override suspend fun getOrders(): List<RemoteOrderDto> = emptyList()
        override suspend fun getOrdersByEmail(email: String): List<RemoteOrderDto> = emptyList()
        override suspend fun createOrder(idempotencyKey: String, request: CreateOrderRequestDto) = RemoteOrderDto()
        override suspend fun updateOrderStatus(id: Long, request: UpdateOrderStatusRequestDto) = RemoteOrderDto()
        override suspend fun deleteOrder(id: Long): Map<String, Any> = emptyMap()
        override suspend fun getShippingQuote(request: ShippingQuoteRequestDto) = ShippingQuoteResponseDto()
        override suspend fun createFlowPayment(request: FlowCreatePaymentRequestDto) = FlowCreatePaymentResponseDto()
        override suspend fun getFlowPaymentStatus(token: String) = FlowStatusResponseDto()
        override suspend fun getExternalArtworks(limit: Int) = ExternalArtworksResponseDto()
    }
}
