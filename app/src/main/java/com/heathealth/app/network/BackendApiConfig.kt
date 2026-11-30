package com.heathealth.app.network

import android.os.Build
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

/**
 * Development & Production Network Configuration for HeatHealth Backend Integration.
 * Provides multi-endpoint candidate fallback logic and shared connection pooling.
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
     * Toggle to force production cloud endpoint over local development candidate fallback.
     */
    var isProductionMode: Boolean = true

    // Singleton shared OkHttpClient to reuse connection pool and threads
    private val sharedOkHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .connectTimeout(45, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .writeTimeout(45, TimeUnit.SECONDS)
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
        val isCloudConfigured = cloudUrl.startsWith("https://") && !cloudUrl.contains("your-render-app-name")

        if (isProductionMode || isCloudConfigured) {
            return listOf(cloudUrl)
        }

        return if (isEmulator()) {
            listOf(EMULATOR_BASE_URL, USB_REVERSE_BASE_URL, PHONE_WIFI_BASE_URL, HOTSPOT_BASE_URL)
        } else {
            listOf(USB_REVERSE_BASE_URL, PHONE_WIFI_BASE_URL, HOTSPOT_BASE_URL, EMULATOR_BASE_URL)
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
}
