package com.heathealth.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.data.repository.EmergencyContactsData
import com.heathealth.app.ui.components.HeatHealthCard
import com.heathealth.app.ui.components.ScreenHeader
import com.heathealth.app.ui.components.getLocalizedName
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import com.heathealth.app.viewmodel.SafetyCenterUiState
import com.heathealth.app.viewmodel.SafetyCenterViewModel
import com.heathealth.app.viewmodel.SafetyChecklistItem

@Composable
fun SafetyScreen(
    viewModel: SafetyCenterViewModel = viewModel(),
    onNavigateToAlerts: () -> Unit = {}
) {
    val context = LocalContext.current
    val colors = HeatHealthTheme.colors

    val uiState by viewModel.uiState.collectAsState()
    val checklistItems by viewModel.checklistItems.collectAsState()
    val emergencyContacts by viewModel.emergencyContacts.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        "Overview",
        stringResource(R.string.tab_safety_guidance),
        stringResource(R.string.tab_daily_checklist),
        stringResource(R.string.tab_first_aid),
        stringResource(R.string.tab_emergency_contacts)
    )

    var callConfirmNumber by remember { mutableStateOf<String?>(null) }
    var callConfirmName by remember { mutableStateOf<String?>(null) }

    var isEditingContacts by remember { mutableStateOf(false) }
    var editCampusName by remember { mutableStateOf(emergencyContacts.campusHealthName) }
    var editCampusPhone by remember { mutableStateOf(emergencyContacts.campusHealthPhone) }
    var editPersonalName by remember { mutableStateOf(emergencyContacts.personalContactName) }
    var editPersonalPhone by remember { mutableStateOf(emergencyContacts.personalContactPhone) }
    var editError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(top = 14.dp, start = 16.dp, end = 16.dp, bottom = 2.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ScreenHeader(
                    title = stringResource(R.string.student_heat_safety_center),
                    subtitle = stringResource(R.string.student_heat_safety_center_sub),
                    icon = Icons.Default.HealthAndSafety,
                    onNavigateToAlerts = onNavigateToAlerts
                )

                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = colors.surface,
                    contentColor = colors.brandPrimary,
                    edgePadding = 8.dp,
                    indicator = { tabPositions ->
                        if (selectedTabIndex < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = colors.brandPrimary
                            )
                        }
                    }
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedTabIndex = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selectedTabIndex == index) colors.brandPrimary else colors.textSecondary,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTabIndex) {
                0 -> SafetyOverviewTabContent(
                    completedChecklistCount = checklistItems.count { it.isCompleted },
                    totalChecklistCount = checklistItems.size,
                    campusPhoneConfigured = emergencyContacts.campusHealthPhone.isNotEmpty(),
                    onSelectTab = { selectedTabIndex = it }
                )
                1 -> SafetyGuidanceTabContent(
                    uiState = uiState,
                    onSelectProfile = { viewModel.selectProfile(it) }
                )
                2 -> DailyChecklistTabContent(
                    items = checklistItems,
                    onToggleItem = { id, done -> viewModel.toggleChecklistItem(id, done) }
                )
                3 -> FirstAidTabContent(
                    onTriggerEmergencyCall = { name, phone ->
                        callConfirmName = name
                        callConfirmNumber = phone
                    }
                )
                4 -> EmergencyContactsTabContent(
                    contacts = emergencyContacts,
                    isEditing = isEditingContacts,
                    editCampusName = editCampusName,
                    editCampusPhone = editCampusPhone,
                    editPersonalName = editPersonalName,
                    editPersonalPhone = editPersonalPhone,
                    editError = editError,
                    onStartEdit = {
                        editCampusName = emergencyContacts.campusHealthName
                        editCampusPhone = emergencyContacts.campusHealthPhone
                        editPersonalName = emergencyContacts.personalContactName
                        editPersonalPhone = emergencyContacts.personalContactPhone
                        editError = null
                        isEditingContacts = true
                    },
                    onCampusNameChange = { editCampusName = it },
                    onCampusPhoneChange = { editCampusPhone = it },
                    onPersonalNameChange = { editPersonalName = it },
                    onPersonalPhoneChange = { editPersonalPhone = it },
                    onSave = {
                        val result = viewModel.saveEmergencyContacts(
                            editCampusName, editCampusPhone, editPersonalName, editPersonalPhone
                        )
                        result.fold(
                            onSuccess = {
                                editError = null
                                isEditingContacts = false
                            },
                            onFailure = { err ->
                                editError = err.localizedMessage ?: "Invalid phone number format."
                            }
                        )
                    },
                    onCancelEdit = { isEditingContacts = false },
                    onCallRequested = { name, phone ->
                        callConfirmName = name
                        callConfirmNumber = phone
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }

    if (callConfirmNumber != null) {
        AlertDialog(
            onDismissRequest = { callConfirmNumber = null },
            shape = RoundedCornerShape(28.dp),
            containerColor = colors.surface,
            icon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = colors.brandPrimary) },
            title = { Text(text = "Confirm Phone Call", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = {
                Text(
                    text = "Do you want to launch dialer to call ${callConfirmName ?: "Contact"} at $callConfirmNumber?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val num = callConfirmNumber ?: ""
                        callConfirmNumber = null
                        val sanitized = num.replace("[^0-9+]".toRegex(), "")
                        if (sanitized.isNotEmpty()) {
                            try {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
                                context.startActivity(intent)
                            } catch (e: ActivityNotFoundException) {
                                Toast.makeText(context, "No phone dialer app found on this device.", Toast.LENGTH_LONG).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Unable to initiate call: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary),
                    shape = CircleShape
                ) {
                    Text(text = "Call Now", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { callConfirmNumber = null }) {
                    Text(text = stringResource(R.string.btn_cancel), color = colors.textSecondary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SafetyOverviewTabContent(
    completedChecklistCount: Int,
    totalChecklistCount: Int,
    campusPhoneConfigured: Boolean,
    onSelectTab: (Int) -> Unit
) {
    val colors = HeatHealthTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            text = "Student Health & Safety Features",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        SafetyFeatureSummaryCard(
            title = stringResource(R.string.tab_safety_guidance),
            subtitle = "Personalized Protocols",
            description = "Contextual heat precautions tailored for commutes, sports, and outdoor classes.",
            statusBadge = stringResource(R.string.live_prediction_badge),
            statusColor = colors.brandPrimary,
            icon = Icons.Default.HealthAndSafety,
            onClick = { onSelectTab(1) }
        )

        SafetyFeatureSummaryCard(
            title = stringResource(R.string.tab_daily_checklist),
            subtitle = "Daily Health Actions",
            description = "Track daily precautions including hydration, sunscreen, and shaded breaks.",
            statusBadge = "$completedChecklistCount / $totalChecklistCount",
            statusColor = colors.statusSuccess,
            icon = Icons.Default.ListAlt,
            onClick = { onSelectTab(2) }
        )

        SafetyFeatureSummaryCard(
            title = stringResource(R.string.tab_first_aid),
            subtitle = "Emergency Medical Protocols",
            description = "Immediate first-aid instructions for heat exhaustion and heatstroke emergencies.",
            statusBadge = stringResource(R.string.offline_protocols_badge),
            statusColor = colors.statusWarning,
            icon = Icons.Default.MedicalServices,
            onClick = { onSelectTab(3) }
        )

        SafetyFeatureSummaryCard(
            title = stringResource(R.string.tab_emergency_contacts),
            subtitle = "Instant Support Dialer",
            description = "Quick dialer access to campus medical center, trusted contacts, and 112 helpline.",
            statusBadge = if (campusPhoneConfigured) "Configured" else "Setup Needed",
            statusColor = if (campusPhoneConfigured) colors.brandPrimary else colors.riskPalette(RiskLevel.HIGH).accent,
            icon = Icons.Default.Phone,
            onClick = { onSelectTab(4) }
        )
    }
}

@Composable
private fun SafetyFeatureSummaryCard(
    title: String,
    subtitle: String,
    description: String,
    statusBadge: String,
    statusColor: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(colors.surfaceAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = icon, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(20.dp))
                    }

                    Column {
                        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(text = statusBadge, style = MaterialTheme.typography.labelSmall.withTabularNums(), fontWeight = FontWeight.Bold, color = statusColor)
                }
            }

            Text(text = description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = stringResource(R.string.btn_view), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.brandPrimary)
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SafetyGuidanceTabContent(
    uiState: SafetyCenterUiState,
    onSelectProfile: (String) -> Unit
) {
    val colors = HeatHealthTheme.colors
    val profiles = listOf(
        "Campus Commuter" to R.string.profile_commuter,
        "Student Athlete" to R.string.profile_athlete,
        "Outdoor Class" to R.string.profile_outdoor_class,
        "Regular Student" to R.string.profile_regular
    )
    val palette = colors.riskPalette(uiState.guidance.riskLevel)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, if (uiState.isLiveRiskAvailable) palette.border else colors.border),
        colors = CardDefaults.cardColors(containerColor = if (uiState.isLiveRiskAvailable) palette.cardBg else colors.surfaceTonal)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Icon(
                        imageVector = if (uiState.isLiveRiskAvailable) Icons.Default.Warning else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (uiState.isLiveRiskAvailable) palette.accent else colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (uiState.isLiveRiskAvailable) {
                            stringResource(R.string.live_risk_label, uiState.guidance.riskLevel.getLocalizedName())
                        } else {
                            stringResource(R.string.offline_heat_safety_guidance)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (uiState.isLiveRiskAvailable) palette.badgeBg else colors.surfaceAccent)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (uiState.isLiveRiskAvailable) stringResource(R.string.live_prediction_badge) else stringResource(R.string.offline_protocols_badge),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (uiState.isLiveRiskAvailable) palette.onBadge else colors.brandPrimary
                    )
                }
            }

            Text(text = uiState.guidance.overviewMessage, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = stringResource(R.string.select_student_profile_context),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            profiles.forEach { (canonicalName, labelResId) ->
                val isSelected = canonicalName == uiState.selectedProfile
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectProfile(canonicalName) },
                    label = {
                        Text(
                            text = stringResource(labelResId),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    leadingIcon = if (isSelected) {
                        { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    } else null,
                    shape = CircleShape,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colors.brandPrimary,
                        selectedLabelColor = colors.onBrandPrimary,
                        selectedLeadingIconColor = colors.onBrandPrimary,
                        containerColor = colors.surface,
                        labelColor = colors.textPrimary
                    )
                )
            }
        }
    }

    Text(
        text = stringResource(R.string.tailored_activity_protocols),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
    )

    uiState.guidance.activityGuidances.forEach { act ->
        HeatHealthCard(containerColor = colors.surface, cornerRadius = 22.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.size(34.dp).clip(CircleShape).background(colors.surfaceAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(18.dp))
                    }
                    Text(text = act.activityName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                }

                SafetyBulletItem(stringResource(R.string.recommended_action), act.recommendedAction)
                SafetyBulletItem(stringResource(R.string.hydration_tip), act.hydrationTip)
            }
        }
    }
}

@Composable
private fun DailyChecklistTabContent(
    items: List<SafetyChecklistItem>,
    onToggleItem: (String, Boolean) -> Unit
) {
    val colors = HeatHealthTheme.colors
    val completedCount = items.count { it.isCompleted }
    val totalCount = items.size
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                ) {
                    Box(
                        modifier = Modifier.size(38.dp).clip(RoundedCornerShape(12.dp)).background(colors.surfaceAccent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.ListAlt, contentDescription = null, tint = colors.brandPrimary, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        text = stringResource(R.string.todays_safety_actions),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                Text(
                    text = "$completedCount / $totalCount",
                    style = MaterialTheme.typography.titleSmall.withTabularNums(),
                    fontWeight = FontWeight.Bold,
                    color = colors.brandPrimary
                )
            }

            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = colors.brandPrimary,
                trackColor = colors.surfaceAccent,
                strokeCap = StrokeCap.Round
            )

            Text(
                text = stringResource(R.string.checklist_progress_notice),
                style = MaterialTheme.typography.labelSmall,
                color = colors.textSecondary
            )
        }
    }

    Text(
        text = stringResource(R.string.practical_safety_checklist),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = colors.textPrimary
    )

    items.forEach { item ->
        HeatHealthCard(
            containerColor = if (item.isCompleted) colors.surfaceAccent.copy(alpha = 0.5f) else colors.surface,
            cornerRadius = 20.dp
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Checkbox(
                    checked = item.isCompleted,
                    onCheckedChange = { isChecked -> onToggleItem(item.id, isChecked) },
                    colors = CheckboxDefaults.colors(checkedColor = colors.brandPrimary)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text(text = item.description, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
            }
        }
    }
}

@Composable
private fun FirstAidTabContent(
    onTriggerEmergencyCall: (String, String) -> Unit
) {
    val colors = HeatHealthTheme.colors
    val dangerPalette = colors.riskPalette(RiskLevel.VERY_HIGH)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(2.dp, colors.statusDanger),
        colors = CardDefaults.cardColors(containerColor = dangerPalette.cardBg)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(dangerPalette.badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = colors.statusDanger, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = stringResource(R.string.critical_medical_emergency_notice),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = dangerPalette.onBadge
                )
            }

            Text(
                text = stringResource(R.string.heatstroke_emergency_warning),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary
            )

            Button(
                onClick = { onTriggerEmergencyCall("National Emergency Helpline", "112") },
                colors = ButtonDefaults.buttonColors(containerColor = colors.statusDanger, contentColor = Color.White),
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp)
            ) {
                Icon(imageVector = Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(R.string.btn_call_emergency_helpline), fontWeight = FontWeight.Bold)
            }
        }
    }

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.statusWarning.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null, tint = colors.statusWarning, modifier = Modifier.size(20.dp))
                }
                Text(text = stringResource(R.string.heat_exhaustion_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            }

            Text(text = stringResource(R.string.heat_exhaustion_warning_signs), style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            Text(text = stringResource(R.string.immediate_first_aid_actions), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.statusWarning)

            SafetyBulletItem("Environment", "Move immediately to a cool, shaded, or air-conditioned space.")
            SafetyBulletItem("Hydration", "Sip cool water or electrolyte drinks slowly.")
            SafetyBulletItem("Cooling", "Loosen tight clothing and apply cool, damp cloths to forehead and neck.")
        }
    }

    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(colors.statusDanger.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.LocalHospital, contentDescription = null, tint = colors.statusDanger, modifier = Modifier.size(20.dp))
                }
                Text(text = stringResource(R.string.heatstroke_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            }

            Text(text = stringResource(R.string.heatstroke_warning_signs), style = MaterialTheme.typography.bodySmall, color = colors.textPrimary)
            Text(text = stringResource(R.string.immediate_cooling_protocols), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.statusDanger)

            SafetyBulletItem("Call Help", "Call emergency services (112 / 108) or campus medical triage right away.")
            SafetyBulletItem("Cool Body", "Move person to shade and cool rapidly with cool water, wet towels, ice packs, or aggressive fanning.")
            SafetyBulletItem("SAFETY WARNING", "Do NOT give fluids to anyone who is confused, unconscious, having seizures, or unable to swallow safely.")
        }
    }
}

@Composable
private fun EmergencyContactsTabContent(
    contacts: EmergencyContactsData,
    isEditing: Boolean,
    editCampusName: String,
    editCampusPhone: String,
    editPersonalName: String,
    editPersonalPhone: String,
    editError: String?,
    onStartEdit: () -> Unit,
    onCampusNameChange: (String) -> Unit,
    onCampusPhoneChange: (String) -> Unit,
    onPersonalNameChange: (String) -> Unit,
    onPersonalPhoneChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancelEdit: () -> Unit,
    onCallRequested: (String, String) -> Unit
) {
    val colors = HeatHealthTheme.colors
    if (isEditing) {
        HeatHealthCard(containerColor = colors.surface) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(text = "Configure Emergency Contacts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = colors.textPrimary)

                if (editError != null) {
                    Text(text = editError, style = MaterialTheme.typography.bodySmall, color = colors.statusDanger, fontWeight = FontWeight.Bold)
                }

                OutlinedTextField(value = editCampusName, onValueChange = onCampusNameChange, label = { Text("Campus Health Center Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                OutlinedTextField(value = editCampusPhone, onValueChange = onCampusPhoneChange, label = { Text("Campus Health Phone") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                HorizontalDivider(color = colors.border)
                OutlinedTextField(value = editPersonalName, onValueChange = onPersonalNameChange, label = { Text("Trusted Personal Contact Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))
                OutlinedTextField(value = editPersonalPhone, onValueChange = onPersonalPhoneChange, label = { Text("Trusted Personal Phone") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onCancelEdit) {
                        Text(text = stringResource(R.string.btn_cancel), color = colors.textSecondary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.brandPrimary, contentColor = colors.onBrandPrimary),
                        shape = CircleShape
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.btn_save), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Emergency Support Numbers",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(
                onClick = onStartEdit,
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(containerColor = colors.surfaceAccent, contentColor = colors.brandPrimary)
            ) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = stringResource(R.string.btn_edit), fontWeight = FontWeight.Bold)
            }
        }

        ContactCardItem(
            title = if (contacts.campusHealthName.isNotEmpty()) contacts.campusHealthName else "Campus Health Center",
            phoneNumber = if (contacts.campusHealthPhone.isNotEmpty()) contacts.campusHealthPhone else "Not Configured (Tap Edit)",
            category = "Campus Medical Facility",
            color = colors.brandPrimary,
            isConfigured = contacts.campusHealthPhone.isNotEmpty(),
            onCall = { onCallRequested(contacts.campusHealthName, contacts.campusHealthPhone) }
        )

        ContactCardItem(
            title = if (contacts.personalContactName.isNotEmpty()) contacts.personalContactName else "Trusted Personal Contact",
            phoneNumber = if (contacts.personalContactPhone.isNotEmpty()) contacts.personalContactPhone else "Not Configured (Tap Edit)",
            category = "Personal Emergency Contact",
            color = colors.riskPalette(RiskLevel.HIGH).accent,
            isConfigured = contacts.personalContactPhone.isNotEmpty(),
            onCall = { onCallRequested(contacts.personalContactName, contacts.personalContactPhone) }
        )

        ContactCardItem(
            title = contacts.publicHelplineName,
            phoneNumber = contacts.publicHelplinePhone,
            category = "Regional Public Emergency Services",
            color = colors.statusDanger,
            isOfficial = true,
            isConfigured = true,
            onCall = { onCallRequested(contacts.publicHelplineName, contacts.publicHelplinePhone) }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ContactCardItem(
    title: String,
    phoneNumber: String,
    category: String,
    color: Color,
    isOfficial: Boolean = false,
    isConfigured: Boolean = true,
    onCall: () -> Unit
) {
    val colors = HeatHealthTheme.colors
    HeatHealthCard(containerColor = colors.surface) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.14f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(text = category, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = color)
                }

                if (isOfficial) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(color)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(text = "PUBLIC HELPLINE", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text(
                        text = phoneNumber,
                        style = MaterialTheme.typography.bodyMedium.withTabularNums(),
                        color = if (isConfigured) colors.textSecondary else colors.riskPalette(RiskLevel.HIGH).accent,
                        fontWeight = if (isConfigured) FontWeight.Medium else FontWeight.Bold
                    )
                }

                Button(
                    onClick = onCall,
                    enabled = isConfigured,
                    modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = color,
                        contentColor = Color.White,
                        disabledContainerColor = colors.border
                    ),
                    shape = CircleShape
                ) {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = "Call $title", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Call", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SafetyBulletItem(label: String, text: String) {
    val colors = HeatHealthTheme.colors
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(colors.surfaceAccent),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = colors.brandPrimary,
                modifier = Modifier.size(14.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = colors.brandPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = text, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }
}
