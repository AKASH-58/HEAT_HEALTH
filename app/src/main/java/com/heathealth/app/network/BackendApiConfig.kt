package com.heathealth.app.network

import android.os.Build
import okhttp3.ConnectionPool
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Development & Production Network Configuration for HeatHealth Backend Integration.
 * Disables HTTP caching for weather synchronization and configures connection pooling.
 */
object BackendApiConfig {
    const val USB_REVERSE_BASE_URL = "http://127.0.0.1:8000/"
    const val EMULATOR_BASE_URL = "http://10.0.2.2:8000/"
    const val PHONE_WIFI_BASE_URL = "http://10.200.1.251:8000/"
    const val HOTSPOT_BASE_URL = "http://192.168.137.1:8000/"

    /**
     * Render Production Cloud Deployment Base URL (HTTPS).
     */
    const val PRODUCTION_BASE_URL = "https://heat-health.onrender.com/"

    const val OPEN_METEO_BASE_URL = "https://api.open-meteo.com/"

    const val HEALTH_ENDPOINT = "health"

    /**
     * Production mode flag: uses production HTTPS cloud backend URL (https://heat-health.onrender.com/).
     */
    var isProductionMode: Boolean = true

    private val noCacheInterceptor = Interceptor { chain ->
        val request = chain.request().newBuilder()
            .header("Cache-Control", "no-cache, no-store, must-revalidate")
            .header("Pragma", "no-cache")
            .build()
        chain.proceed(request)
    }

    // Singleton shared OkHttpClient configured with no-cache interceptor & 60s timeout for cloud cold starts
    private val sharedOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(noCacheInterceptor)
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    private val serviceCache = ConcurrentHashMap<String, HeatHealthApiService>()

    private val openMeteoService: OpenMeteoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(OPEN_METEO_BASE_URL)
            .client(sharedOkHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApiService::class.java)
    }

    fun isEmulator(): Boolean {
        return try {
            val brand = Build.BRAND ?: ""
            val device = Build.DEVICE ?: ""
            val fingerprint = Build.FINGERPRINT ?: ""
            val hardware = Build.HARDWARE ?: ""
            val model = Build.MODEL ?: ""
            val manufacturer = Build.MANUFACTURER ?: ""
            val product = Build.PRODUCT ?: ""

            (brand.startsWith("generic") && device.startsWith("generic"))
                    || fingerprint.startsWith("generic")
                    || fingerprint.startsWith("unknown")
                    || hardware.contains("goldfish")
                    || hardware.contains("ranchu")
                    || model.contains("google_sdk")
                    || model.contains("Emulator")
                    || model.contains("Android SDK built for x86")
                    || manufacturer.contains("Genymotion")
                    || product.contains("sdk_gphone")
                    || product.contains("google_sdk")
        } catch (e: Throwable) {
            false
        }
    }

    fun getCandidateBaseUrls(): List<String> {
        val cloudUrl = PRODUCTION_BASE_URL.trim()
        val localCandidates = if (isEmulator()) {
            listOf(EMULATOR_BASE_URL, USB_REVERSE_BASE_URL, PHONE_WIFI_BASE_URL, HOTSPOT_BASE_URL)
        } else {
            listOf(USB_REVERSE_BASE_URL, PHONE_WIFI_BASE_URL, HOTSPOT_BASE_URL, EMULATOR_BASE_URL)
        }

        val list = if (isProductionMode) {
            (listOf(cloudUrl) + localCandidates).distinct()
        } else {
            (localCandidates + listOf(cloudUrl)).distinct()
        }

        val current = try { baseUrl } catch (e: Throwable) { null }
        return if (!current.isNullOrEmpty() && list.contains(current)) {
            listOf(current) + (list - current)
        } else {
            list
        }
    }

    var baseUrl: String = getCandidateBaseUrls().first()

    fun createApiService(customBaseUrl: String = baseUrl): HeatHealthApiService {
        val url = if (customBaseUrl.endsWith("/")) customBaseUrl else "$customBaseUrl/"

        return serviceCache.getOrPut(url) {
            Retrofit.Builder()
                .baseUrl(url)
                .client(sharedOkHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(HeatHealthApiService::class.java)
        }
    }

    fun createOpenMeteoApiService(): OpenMeteoApiService {
        return openMeteoService
    }

    suspend fun verifyBackendHealth(customBaseUrl: String = baseUrl): Boolean {
        return try {
            val service = createApiService(customBaseUrl)
            val health = service.getHealth()
            health["status"] == "healthy"
        } catch (e: Throwable) {
            false
        }
    }
}
