package cl.duoc.iberomuseos.core.network

import cl.duoc.iberomuseos.BuildConfig
import cl.duoc.iberomuseos.core.network.api.IberoMuseosApiService
import cl.duoc.iberomuseos.core.network.external.ArticMuseumApiService
import cl.duoc.iberomuseos.core.network.external.ExchangeRateApiService
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Proveedor centralizado de clientes Retrofit:
 * 1) Microservicios propios Spring Boot vía API Gateway (`10.0.2.2:8080`).
 * 2) APIs externas públicas (ExchangeRate-API y Art Institute of Chicago).
 */
object NetworkClient {

    private val GATEWAY_BASE_URL: String = BuildConfig.GATEWAY_BASE_URL
    private const val EXCHANGE_RATE_BASE_URL = "https://open.er-api.com/"
    private const val ARTIC_MUSEUM_BASE_URL = "https://api.artic.edu/api/v1/"

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun buildRetrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val backendApi: IberoMuseosApiService by lazy {
        buildRetrofit(GATEWAY_BASE_URL).create(IberoMuseosApiService::class.java)
    }

    val exchangeRateApi: ExchangeRateApiService by lazy {
        buildRetrofit(EXCHANGE_RATE_BASE_URL).create(ExchangeRateApiService::class.java)
    }

    val articMuseumApi: ArticMuseumApiService by lazy {
        buildRetrofit(ARTIC_MUSEUM_BASE_URL).create(ArticMuseumApiService::class.java)
    }
}
