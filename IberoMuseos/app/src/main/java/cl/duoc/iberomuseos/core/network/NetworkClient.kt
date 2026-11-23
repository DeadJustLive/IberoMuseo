package cl.duoc.iberomuseos.core.network

import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.external.ArticMuseumApiService
import cl.duoc.iberomuseos.core.network.external.ExchangeRateApiService
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.TimeUnit

/**
 * Proveedor centralizado de clientes Retrofit:
 * 1) Microservicios propios Spring Boot vía API Gateway (auto-detecta Emulador 10.0.2.2 o USB adb reverse 127.0.0.1).
 * 2) APIs externas públicas (ExchangeRate-API y Art Institute of Chicago).
 */
object NetworkClient {

    private val GATEWAY_BASE_URL: String = BuildConfig.GATEWAY_BASE_URL
    private const val EXCHANGE_RATE_BASE_URL = "https://open.er-api.com/"
    private const val ARTIC_MUSEUM_BASE_URL = "https://api.artic.edu/api/v1/"

    @Volatile
    private var cachedGatewayHost: String? = null

    fun activeGatewayBaseUrl(): String {
        val host = cachedGatewayHost
        if (!host.isNullOrBlank()) return "http://$host:8080"
        return GATEWAY_BASE_URL.trimEnd('/')
    }

    private val gatewayHostInterceptor = Interceptor { chain ->
        val original = chain.request()
        val resolvedHost = resolveReachableGatewayHost(original.url.host, original.url.port)
        val request = if (resolvedHost != original.url.host) {
            original.newBuilder()
                .url(original.url.newBuilder().host(resolvedHost).build())
                .build()
        } else {
            original
        }
        try {
            chain.proceed(request)
        } catch (ex: IOException) {
            cachedGatewayHost = null
            throw ex
        }
    }

    private fun resolveReachableGatewayHost(defaultHost: String, port: Int): String {
        cachedGatewayHost?.let { return it }
        return synchronized(this) {
            cachedGatewayHost?.let { return@synchronized it }
            val candidates = listOf(defaultHost, "127.0.0.1", "10.0.2.2").distinct()
            val winner = candidates.firstOrNull { isTcpReachable(it, port) } ?: defaultHost
            cachedGatewayHost = winner
            winner
        }
    }

    private fun isTcpReachable(host: String, port: Int): Boolean = try {
        Socket().use { socket ->
            socket.connect(InetSocketAddress(host, port), 400)
            true
        }
    } catch (_: Exception) {
        false
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private val backendOkHttpClient: OkHttpClient by lazy {
        okHttpClient.newBuilder()
            .addInterceptor(gatewayHostInterceptor)
            .build()
    }

    private fun buildRetrofit(baseUrl: String, client: OkHttpClient = okHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val backendApi: IberoMuseosApiService by lazy {
        buildRetrofit(GATEWAY_BASE_URL, backendOkHttpClient).create(IberoMuseosApiService::class.java)
    }

    val exchangeRateApi: ExchangeRateApiService by lazy {
        buildRetrofit(EXCHANGE_RATE_BASE_URL).create(ExchangeRateApiService::class.java)
    }

    val articMuseumApi: ArticMuseumApiService by lazy {
        buildRetrofit(ARTIC_MUSEUM_BASE_URL).create(ArticMuseumApiService::class.java)
    }
}
