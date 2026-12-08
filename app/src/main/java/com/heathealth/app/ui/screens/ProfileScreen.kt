package com.heathealth.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.ui.components.HeatHealthCard
import com.heathealth.app.ui.components.HeatHealthLogo
import com.heathealth.app.ui.components.ScreenHeader
import com.heathealth.app.ui.components.bounceClick
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import com.heathealth.app.util.LanguageManager
import com.heathealth.app.util.NotificationHelper
import com.heathealth.app.viewmodel.StudentProfileViewModel

private data class RoutineOption(
    val canonicalValue: String,
    val labelResId: Int,
    val subtitle: String,
    val icon: ImageVector
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: StudentProfileViewModel = viewModel(),
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: () -> Unit = {},
    onNavigateToAlerts: () -> Unit = {}
) {
    val colors = HeatHealthTheme.colors
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(uiState.successMessage) {
        uiState.successMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSuccessMessage()
        }
    }

    val activityOptions = listOf(
        RoutineOption("Mostly indoors", R.string.activity_indoors, "AC labs, libraries & dorms", Icons.Default.Person),
        RoutineOption("Regular commuting", R.string.activity_commuting, "Walks between campus buildings", Icons.Default.DirectionsWalk),
        RoutineOption("Frequent outdoor activities", R.string.activity_outdoor, "Sports, fieldwork & transit", Icons.Default.DirectionsRun)
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = colors.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader(
                title = stringResource(R.string.student_profile_preferences),
                subtitle = stringResource(R.string.customize_activity_language_hydration),
                icon = Icons.Default.Person,
                onNavigateToAlerts = onNavigateToAlerts,
                extraAction = {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(1.dp, colors.border, CircleShape)
                            .bounceClick(onClick = onToggleTheme),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Mode" else "Switch to Dark Mode",
                            tint = if (isDarkTheme) colors.sunAccent else colors.brandPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            // Student Hero Avatar & Gamified Quick Stats Card
            HeatHealthCard(containerColor = colors.surface) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(colors.brandGradient)
                                .border(2.dp, colors.borderStrong, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (uiState.nickname.isNotBlank()) uiState.nickname.take(1).uppercase() else "S",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                color = colors.onBrandPrimary
                            )
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (uiState.nickname.isNotBlank()) uiState.nickname else "Student User",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.surfaceAccent)
                                        .border(1.dp, colors.borderStrong, CircleShape)
                                        .padding(horizontal = 9.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Student",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.brandPrimary
                                    )
                                }
                            }
                            Text(
                                text = uiState.activityType,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    // Quick Stats Tonal Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surfaceTonal)
                            .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Water Goal", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text("${uiState.hydrationTargetMlText} mL", style = MaterialTheme.typography.titleSmall.withTabularNums(), fontWeight = FontWeight.ExtraBold, color = colors.hydrationText)
                        }
                        Box(modifier = Modifier.height(24.dp).width(1.dp).background(colors.border))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Reminders", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text(
                                text = if (uiState.remindersEnabled) "Every ${uiState.reminderFrequencyHours}h" else "Off",
                                style = MaterialTheme.typography.titleSmall.withTabularNums(),
                                fontWeight = FontWeight.Bold,
                                color = colors.brandPrimary
                            )
                        }
                        Box(modifier = Modifier.height(24.dp).width(1.dp).background(colors.border))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Language", style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                            Text(
                                text = LanguageManager.SUPPORTED_LANGUAGES.find {
                                    it.code.equals(uiState.preferredLanguage, ignoreCase = true) ||
                                        it.englishName.equals(uiState.preferredLanguage, ignoreCase = true)
                                }?.nativeName ?: "English",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.brandPrimary
                            )
                        }
                    }
                }
            }

            // Appearance / Theme Switcher Card (Light & Dark Mode)
            HeatHealthCard(containerColor = colors.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = if (isDarkTheme) colors.brandPrimary else colors.sunAccent,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "App Appearance",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Switch between Light Mode and Dark Mode",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ThemeOptionTile(
                            label = "Light Mode",
                            subtitle = "Crisp Alabaster",
                            icon = Icons.Default.LightMode,
                            iconTint = colors.sunAccent,
                            isSelected = !isDarkTheme,
                            onClick = { if (isDarkTheme) onToggleTheme() },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeOptionTile(
                            label = "Dark Mode",
                            subtitle = "Midnight Obsidian",
                            icon = Icons.Default.DarkMode,
                            iconTint = colors.brandPrimary,
                            isSelected = isDarkTheme,
                            onClick = { if (!isDarkTheme) onToggleTheme() },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Personal Details Card
            HeatHealthCard(containerColor = colors.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.personal_details_optional),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )

                    OutlinedTextField(
                        value = uiState.nickname,
                        onValueChange = { viewModel.onNicknameChanged(it) },
                        label = { Text(stringResource(R.string.nickname_display_name)) },
                        placeholder = { Text("e.g. Alex") },
                        leadingIcon = { Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = colors.brandPrimary) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }

            // Interactive Routine Selector Cards (Gamified Selection)
            HeatHealthCard(containerColor = colors.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.daily_activity_pattern),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = stringResource(R.string.select_typical_routine),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        activityOptions.forEach { option ->
                            val isSelected = uiState.activityType == option.canonicalValue
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (isSelected) colors.surfaceAccent else colors.surfaceTonal)
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) colors.brandPrimary else colors.border,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                    .bounceClick { viewModel.onActivityTypeChanged(option.canonicalValue) }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSelected) colors.brandPrimary else colors.surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = option.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) colors.onBrandPrimary else colors.brandPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(option.labelResId),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = option.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }

                                if (isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(colors.brandPrimary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Visual 6-Language Switcher Grid (2-Column Responsive Grid — Zero Truncation)
            HeatHealthCard(containerColor = colors.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Language, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(22.dp))
                        Text(
                            text = stringResource(R.string.preferred_language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    val currentCode = LanguageManager.getCurrentLanguageCode()
                    val languagePairs = LanguageManager.SUPPORTED_LANGUAGES.chunked(2)

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        languagePairs.forEach { rowLangs ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                rowLangs.forEach { lang ->
                                    val isSelected = lang.code == currentCode ||
                                        lang.code.equals(uiState.preferredLanguage, ignoreCase = true) ||
                                        lang.englishName.equals(uiState.preferredLanguage, ignoreCase = true)

                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 62.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(if (isSelected) colors.surfaceAccent else colors.surfaceTonal)
                                            .border(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) colors.brandPrimary else colors.border,
                                                shape = RoundedCornerShape(18.dp)
                                            )
                                            .bounceClick {
                                                viewModel.onPreferredLanguageChanged(lang.code)
                                                LanguageManager.applyLanguage(context, lang.code)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(end = 6.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = lang.nativeName,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                                color = if (isSelected) colors.brandPrimary else colors.textPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = lang.englishName,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textSecondary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.brandPrimary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Selected",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                if (rowLangs.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Hydration Goal Chips (2000–3500 mL) & Reminder Interval Pills
            HeatHealthCard(containerColor = colors.surface) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(imageVector = Icons.Default.WaterDrop, contentDescription = null, tint = colors.hydrationCyan, modifier = Modifier.size(22.dp))
                        Text(
                            text = stringResource(R.string.daily_hydration_reference_target),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2000, 2500, 3000, 3500).forEach { preset ->
                            val isSelected = uiState.hydrationTargetMlText == preset.toString()
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onHydrationTargetChanged(preset.toString()) },
                                label = {
                                    Text(
                                        text = "$preset mL",
                                        style = MaterialTheme.typography.labelLarge.withTabularNums(),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                shape = CircleShape,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colors.hydrationCyan,
                                    selectedLabelColor = Color.White,
                                    selectedLeadingIconColor = Color.White,
                                    containerColor = colors.hydrationContainer.copy(alpha = 0.6f),
                                    labelColor = colors.hydrationText
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = colors.hydrationCyan.copy(alpha = 0.25f),
                                    selectedBorderColor = colors.hydrationCyan
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = uiState.hydrationTargetMlText,
                        onValueChange = { viewModel.onHydrationTargetChanged(it) },
                        label = { Text(stringResource(R.string.daily_water_goal)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        isError = uiState.targetValidationError != null,
                        supportingText = {
                            if (uiState.targetValidationError != null) {
                                Text(text = uiState.targetValidationError!!, color = MaterialTheme.colorScheme.error)
                            } else {
                                Text(stringResource(R.string.suggested_guideline))
                            }
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                            Text(text = stringResource(R.string.hydration_reminders), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Text(text = stringResource(R.string.save_preference_periodic_water), style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }

                        Switch(
                            checked = uiState.remindersEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                    !NotificationHelper.hasNotificationPermission(context)
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }
                                viewModel.onRemindersToggled(enabled)
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = colors.onBrandPrimary, checkedTrackColor = colors.brandPrimary)
                        )
                    }

                    AnimatedVisibility(visible = uiState.remindersEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = stringResource(R.string.reminder_interval), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(1, 2, 3, 4).forEach { hours ->
                                    val isSelected = uiState.reminderFrequencyHours == hours
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { viewModel.onReminderFrequencyChanged(hours) },
                                        label = {
                                            Text(
                                                text = "Every $hours hr${if (hours > 1) "s" else ""}",
                                                style = MaterialTheme.typography.labelMedium.withTabularNums(),
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        shape = CircleShape,
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.brandPrimary,
                                            selectedLabelColor = colors.onBrandPrimary,
                                            containerColor = colors.surfaceTonal,
                                            labelColor = colors.textPrimary
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // General Guidelines Disclaimer Card
            HeatHealthCard(containerColor = colors.surfaceTonal, cornerRadius = 20.dp, elevation = 0.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                    Text(text = stringResource(R.string.non_medical_notice), style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
            }

            // Save & Reset Buttons (FlowRow safe for long translations)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.saveProfile() },
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .defaultMinSize(minHeight = 50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.brandGradientStart,
                        contentColor = colors.onBrandPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    shape = CircleShape
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_save_profile), fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { viewModel.resetToDefaults() },
                    modifier = Modifier.defaultMinSize(minHeight = 50.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colors.borderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surfaceAccent.copy(alpha = 0.55f),
                        contentColor = colors.brandPrimary
                    )
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_reset), fontWeight = FontWeight.Bold)
                }
            }

            // App Info Card
            HeatHealthCard(containerColor = colors.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HeatHealthLogo(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, colors.borderStrong, RoundedCornerShape(14.dp))
                    )

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.surfaceAccent)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(text = "v1.0", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.brandPrimary)
                            }
                        }
                        Text(text = stringResource(R.string.app_description), style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun ThemeOptionTile(
    label: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HeatHealthTheme.colors
    Row(
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (isSelected) colors.surfaceAccent else colors.surfaceTonal)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) colors.brandPrimary else colors.border,
                shape = RoundedCornerShape(18.dp)
            )
            .bounceClick(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(colors.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                color = if (isSelected) colors.brandPrimary else colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isSelected) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colors.brandPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}
