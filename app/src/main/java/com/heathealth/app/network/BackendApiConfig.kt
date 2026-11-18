package com.heathealth.app.network

import android.os.Build
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Development & Production Network Configuration for HeatHealth Backend Integration.
 * Provides multi-endpoint candidate fallback logic (USB Reverse, Wi-Fi IP, Emulator Loopback, and Cloud Production).
 */
object BackendApiConfig {
    const val USB_REVERSE_BASE_URL = "http://127.0.0.1:8000/"
    const val EMULATOR_BASE_URL = "http://10.0.2.2:8000/"
    const val PHONE_WIFI_BASE_URL = "http://10.200.1.251:8000/"
    const val HOTSPOT_BASE_URL = "http://192.168.137.1:8000/"

    /**
     * Render Production Cloud Deployment Base URL (HTTPS).
     * Replace with your actual deployed Render URL e.g. "https://heathealth-backend.onrender.com/"
     */
    const val PRODUCTION_BASE_URL = "https://heathealth-backend.onrender.com/"

    const val HEALTH_ENDPOINT = "health"

    /**
     * Toggle to force production cloud endpoint over local development candidate fallback.
     */
    var isProductionMode: Boolean = false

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
        if (isProductionMode && PRODUCTION_BASE_URL.isNotBlank()) {
            return listOf(PRODUCTION_BASE_URL)
        }

        val devUrls = if (isEmulator()) {
            listOf(EMULATOR_BASE_URL, USB_REVERSE_BASE_URL, PHONE_WIFI_BASE_URL, HOTSPOT_BASE_URL)
        } else {
            listOf(USB_REVERSE_BASE_URL, PHONE_WIFI_BASE_URL, HOTSPOT_BASE_URL, EMULATOR_BASE_URL)
        }

        return if (PRODUCTION_BASE_URL.isNotBlank() && !PRODUCTION_BASE_URL.contains("your-render-app-name")) {
            listOf(PRODUCTION_BASE_URL) + devUrls
        } else {
            devUrls
        }
    }

    var baseUrl: String = getCandidateBaseUrls().first()

    fun createApiService(customBaseUrl: String = baseUrl): HeatHealthApiService {
        val url = if (customBaseUrl.endsWith("/")) customBaseUrl else "$customBaseUrl/"

        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(url)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HeatHealthApiService::class.java)
    }
}
