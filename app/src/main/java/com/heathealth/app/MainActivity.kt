package com.heathealth.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.heathealth.app.data.local.datastore.UserPreferences
import com.heathealth.app.data.local.datastore.UserPreferencesRepository
import com.heathealth.app.ui.screens.MainScreen
import com.heathealth.app.ui.screens.SplashScreen
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.util.LanguageManager
import com.heathealth.app.util.NotificationHelper
import com.heathealth.app.worker.WorkManagerScheduler
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private var pendingNavigateTo by mutableStateOf("home")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.createNotificationChannels(applicationContext)

        pendingNavigateTo = intent?.getStringExtra("navigate_to") ?: "home"
        val showSplashInitially = pendingNavigateTo == "home"

        val userPrefsRepository = UserPreferencesRepository(applicationContext)

        setContent {
            val userPrefs by userPrefsRepository.userPreferencesFlow.collectAsState(
                initial = UserPreferences()
            )
            val context = LocalContext.current
            val scope = rememberCoroutineScope()

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (userPrefs.themeMode.lowercase()) {
                "light" -> false
                "dark" -> true
                else -> systemDark
            }

            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    )
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            LaunchedEffect(userPrefs.selectedLanguage) {
                LanguageManager.applyLanguage(context, userPrefs.selectedLanguage)
            }

            LaunchedEffect(
                userPrefs.heatAlertsEnabled,
                userPrefs.hydrationRemindersEnabled,
                userPrefs.reminderFrequencyHours,
                userPrefs.notificationsEnabled
            ) {
                if (userPrefs.heatAlertsEnabled && userPrefs.notificationsEnabled) {
                    WorkManagerScheduler.scheduleHeatAlertChecks(applicationContext)
                }
                if (userPrefs.hydrationRemindersEnabled && userPrefs.notificationsEnabled) {
                    WorkManagerScheduler.scheduleHydrationReminders(
                        context = applicationContext,
                        intervalHours = userPrefs.reminderFrequencyHours,
                        replaceExisting = false
                    )
                }
            }

            HeatHealthTheme(darkTheme = isDarkTheme) {
                var showSplash by remember { mutableStateOf(showSplashInitially) }

                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = { showSplash = false }
                    )
                } else {
                    MainScreen(
                        initialRoute = pendingNavigateTo,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = {
                            val nextMode = if (isDarkTheme) "light" else "dark"
                            scope.launch {
                                userPrefsRepository.updateThemeMode(nextMode)
                            }
                        },
                        selectedLanguage = userPrefs.selectedLanguage,
                        onLanguageSelected = { langCode ->
                            LanguageManager.applyLanguage(context, langCode)
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val newTarget = intent.getStringExtra("navigate_to")
        if (!newTarget.isNullOrBlank()) {
            pendingNavigateTo = newTarget
        }
    }
}
