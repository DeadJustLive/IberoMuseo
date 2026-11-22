// @pca:start
// @id(settings.viewmodel)
// @kind(component)
// @limit(lines: 270)
// @contract(state: StateFlow<SettingsUiState>)
// @relates(settings.uistate)
// @relates(settings.sampledata)
// @relates(settings.models)
// @relates(core.i18n.language)
// @relates(data.local.sync)
// @relates(data.local.session)
// @desc(ViewModel de Configuración: expone estado, notificaciones, perfil, despacho, unidades y reseteo reactivo)
// @pca:end
package cl.duoc.iberomuseos.features.settings.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.R
import cl.duoc.iberomuseos.core.i18n.AppLanguage
import cl.duoc.iberomuseos.core.i18n.LanguageManager
import cl.duoc.iberomuseos.core.network.NetworkClient
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.api.UpdateUserRequestDto
import cl.duoc.iberomuseos.core.network.error.safeApiCall
import cl.duoc.iberomuseos.data.local.CartSessionStore
import cl.duoc.iberomuseos.data.local.UserSessionData
import cl.duoc.iberomuseos.data.local.UserSessionStore
import cl.duoc.iberomuseos.features.settings.data.SettingsSampleData
import cl.duoc.iberomuseos.features.settings.model.BackendDiagnosticsState
import cl.duoc.iberomuseos.features.settings.model.PersonalShippingData
import cl.duoc.iberomuseos.features.settings.model.ServiceProbeResult
import cl.duoc.iberomuseos.features.settings.model.SettingsLanguageOption
import cl.duoc.iberomuseos.features.settings.model.UnitSystem
import cl.duoc.iberomuseos.features.settings.model.calculateInitials
import cl.duoc.iberomuseos.features.settings.ui.SettingsUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SettingsViewModel(
    private val backendApi: IberoMuseosApiService = NetworkClient.backendApi,
) : ViewModel() {

    private val initialPrefs = UserSessionStore.preferencesFlow.value
    private val initialSession = UserSessionStore.sessionFlow.value

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            profile = SettingsSampleData.profile.copy(
                name = initialSession.userName,
                email = initialSession.userEmail,
                phone = initialSession.phone,
                initials = calculateInitials(initialSession.userName),
            ),
            shippingData = PersonalShippingData(
                street = initialPrefs.shippingStreet,
                number = initialPrefs.shippingNumber,
                city = initialPrefs.shippingCity,
                region = initialPrefs.shippingRegion,
                phone = initialPrefs.shippingPhone,
            ),
            unitSystem = UnitSystem.entries.firstOrNull { it.name == initialPrefs.unitSystemName }
                ?: SettingsSampleData.defaultUnitSystem,
            notificationsEnabled = initialPrefs.notificationsEnabled,
            isDebugBuild = BuildConfig.DEBUG,
            appVersion = BuildConfig.VERSION_NAME,
            buildLabel = SettingsSampleData.BUILD_LABEL,
            selectedLanguage = SettingsLanguageOption.entries.firstOrNull {
                it.code == initialPrefs.languageCode
            } ?: SettingsLanguageOption.ES,
        ),
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _backendDiagnostics = MutableStateFlow(BackendDiagnosticsState())
    val backendDiagnostics: StateFlow<BackendDiagnosticsState> = _backendDiagnostics.asStateFlow()

    fun checkBackendConnectivity() {
        viewModelScope.launch {
            _backendDiagnostics.update { it.copy(isChecking = true) }
            val results = coroutineScope {
                listOf(
                    async {
                        probeService("Identity + BD (8081)", "api/v1/identity/roles") {
                            val roles = backendApi.getIdentityRoles()
                            "${roles.size} roles en BD"
                        }
                    },
                    async {
                        probeService("Catalog + BD (8082)", "api/v1/catalog/version") {
                            val ver = backendApi.getCatalogVersion()
                            val total = (ver["totalItems"] as? Number)?.toInt() ?: 0
                            "$total ítems en BD"
                        }
                    },
                    async {
                        probeService("Orders + BD (8083)", "api/v1/orders") {
                            val orders = backendApi.getOrders()
                            "${orders.size} órdenes en BD"
                        }
                    },
                    async {
                        probeService("Payments Flow (8084)", "api/v1/payments/flow/diagnostics") {
                            val diag = backendApi.getPaymentDiagnostics()
                            val realCreds = diag["configuredWithRealCredentials"] == true
                            if (realCreds) "Flow Sandbox Real" else "Simulador Local"
                        }
                    },
                ).awaitAll()
            }
            val now = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
            _backendDiagnostics.value = BackendDiagnosticsState(
                gatewayUrl = BuildConfig.GATEWAY_BASE_URL,
                isChecking = false,
                lastCheckedLabel = "Última prueba: $now",
                services = results,
            )
        }
    }

    private suspend fun probeService(
        name: String,
        endpoint: String,
        call: suspend () -> String,
    ): ServiceProbeResult {
        val start = System.currentTimeMillis()
        val result = safeApiCall(Dispatchers.IO) { call() }
        val elapsed = System.currentTimeMillis() - start
        return result.fold(
            onSuccess = { summary ->
                ServiceProbeResult(name, endpoint, connected = true, latencyMs = elapsed, detail = "HTTP 200 · ${elapsed} ms · $summary")
            },
            onFailure = { err ->
                val msg = err.message ?: "Sin respuesta del servidor"
                ServiceProbeResult(name, endpoint, connected = false, latencyMs = elapsed, detail = msg)
            },
        )
    }

    fun syncSession(session: UserSessionData) {
        _uiState.update { current ->
            current.copy(
                profile = current.profile.copy(
                    name = session.userName,
                    email = session.userEmail,
                    phone = session.phone,
                    role = if (session.institutionOrUniversity.isNotBlank()) {
                        "${session.role.label} · ${session.institutionOrUniversity}"
                    } else {
                        session.role.label
                    },
                    initials = calculateInitials(session.userName),
                ),
            )
        }
    }

    fun onNotificationsChange(enabled: Boolean) {
        _uiState.update { it.copy(notificationsEnabled = enabled) }
        UserSessionStore.updatePreferences { copy(notificationsEnabled = enabled) }
    }

    fun onLanguageChange(language: SettingsLanguageOption) {
        _uiState.update { it.copy(selectedLanguage = language) }
        val target = AppLanguage.entries.firstOrNull { it.code == language.code } ?: AppLanguage.ES
        LanguageManager.setLanguage(target)
        UserSessionStore.updatePreferences { copy(languageCode = language.code) }
    }

    fun updateProfile(name: String, role: String, email: String, phone: String) {
        val initials = calculateInitials(name)
        _uiState.update {
            it.copy(
                profile = it.profile.copy(
                    name = name,
                    role = role,
                    email = email,
                    phone = phone,
                    initials = initials,
                ),
            )
        }
        UserSessionStore.updateProfileDetails(name = name, email = email, phone = phone)
        syncRemoteUser()
    }

    fun updateShippingData(street: String, number: String, city: String, region: String, phone: String) {
        _uiState.update {
            it.copy(
                shippingData = PersonalShippingData(
                    street = street,
                    number = number,
                    city = city,
                    region = region,
                    phone = phone,
                ),
            )
        }
        UserSessionStore.updatePreferences {
            copy(
                shippingStreet = street,
                shippingNumber = number,
                shippingCity = city,
                shippingRegion = region,
                shippingPhone = phone,
            )
        }
        syncRemoteUser()
    }

    private fun syncRemoteUser() {
        val remoteId = UserSessionStore.sessionFlow.value.remoteUserId ?: return
        val state = _uiState.value
        val shipping = state.shippingData
        viewModelScope.launch {
            safeApiCall(Dispatchers.IO) {
                backendApi.updateUser(
                    id = remoteId,
                    request = UpdateUserRequestDto(
                        nombre = state.profile.name,
                        telefono = state.profile.phone.ifBlank { shipping.phone },
                        calle = "${shipping.street} ${shipping.number}".trim(),
                        comuna = shipping.city,
                        region = shipping.region,
                    ),
                )
            }
        }
    }

    fun updateUnitSystem(unit: UnitSystem) {
        _uiState.update { it.copy(unitSystem = unit) }
        UserSessionStore.updatePreferences { copy(unitSystemName = unit.name) }
    }

    fun resetData(context: Context, onResetDone: () -> Unit = {}) {
        viewModelScope.launch {
            CartSessionStore.clear()
            UserSessionStore.resetAllToDefaults()
            LanguageManager.setLanguage(AppLanguage.ES)
            _uiState.update {
                it.copy(
                    profile = SettingsSampleData.profile,
                    shippingData = SettingsSampleData.shippingData,
                    unitSystem = SettingsSampleData.defaultUnitSystem,
                    notificationsEnabled = SettingsSampleData.NOTIFICATIONS_ENABLED_DEFAULT,
                    selectedLanguage = SettingsLanguageOption.ES,
                )
            }
            withContext(Dispatchers.Main) {
                Toast.makeText(
                    context,
                    context.getString(R.string.settings_reset_toast_success),
                    Toast.LENGTH_SHORT,
                ).show()
                onResetDone()
            }
        }
    }
}
