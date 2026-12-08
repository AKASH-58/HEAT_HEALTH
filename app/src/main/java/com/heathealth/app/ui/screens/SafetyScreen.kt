package com.heathealth.app.ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.NotificationsActive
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.heathealth.app.R
import com.heathealth.app.data.model.RiskLevel
import com.heathealth.app.ui.components.getLocalizedName
import com.heathealth.app.ui.theme.BorderLight
import com.heathealth.app.ui.theme.DarkTeal
import com.heathealth.app.ui.theme.HeatAmber
import com.heathealth.app.ui.theme.HeatGreen
import com.heathealth.app.ui.theme.HeatOrange
import com.heathealth.app.ui.theme.HeatRed
import com.heathealth.app.ui.theme.LightMint
import com.heathealth.app.ui.theme.PaleAqua
import com.heathealth.app.ui.theme.SoftMint
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary
import com.heathealth.app.viewmodel.SafetyCenterViewModel

@Composable
fun SafetyScreen(
    viewModel: SafetyCenterViewModel = viewModel(),
    onNavigateToAlerts: () -> Unit = {}
) {
    val context = LocalContext.current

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

    // Dialer Confirm Dialog state
    var callConfirmNumber by remember { mutableStateOf<String?>(null) }
    var callConfirmName by remember { mutableStateOf<String?>(null) }

    // Edit Contacts state
    var isEditingContacts by remember { mutableStateOf(false) }
    var editCampusName by remember { mutableStateOf(emergencyContacts.campusHealthName) }
    var editCampusPhone by remember { mutableStateOf(emergencyContacts.campusHealthPhone) }
    var editPersonalName by remember { mutableStateOf(emergencyContacts.personalContactName) }
    var editPersonalPhone by remember { mutableStateOf(emergencyContacts.personalContactPhone) }
    var editError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = SoftMint,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceWhite)
                    .padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(PaleAqua),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HealthAndSafety,
                                contentDescription = "Safety Center",
                                tint = DarkTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column {
                            Text(
                                text = stringResource(R.string.student_heat_safety_center),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stringResource(R.string.student_heat_safety_center_sub),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onNavigateToAlerts,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(PaleAqua)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = stringResource(R.string.smart_heat_alerts),
                            tint = DarkTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Scrollable Tab Row with 16dp edge padding
                ScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = SurfaceWhite,
                    contentColor = DarkTeal,
                    edgePadding = 16.dp,
                    indicator = { tabPositions ->
                        if (selectedTabIndex < tabPositions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                color = DarkTeal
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
                                    color = if (selectedTabIndex == index) DarkTeal else TextSecondary,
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
                    riskLevel = uiState.guidance.riskLevel,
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

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    // Call Confirmation Dialog
    if (callConfirmNumber != null) {
        AlertDialog(
            onDismissRequest = { callConfirmNumber = null },
            shape = RoundedCornerShape(28.dp),
            containerColor = SurfaceWhite,
            icon = { Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = DarkTeal) },
            title = { Text(text = "Confirm Phone Call", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Do you want to launch dialer to call ${callConfirmName ?: "Contact"} at $callConfirmNumber?",
                    style = MaterialTheme.typography.bodyMedium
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
                    colors = ButtonDefaults.buttonColors(containerColor = DarkTeal),
                    shape = CircleShape
                ) {
                    Text(text = "Call Now", color = SurfaceWhite, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { callConfirmNumber = null }) {
                    Text(text = "Cancel", color = TextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun SafetyOverviewTabContent(
    completedChecklistCount: Int,
    totalChecklistCount: Int,
    riskLevel: RiskLevel,
    campusPhoneConfigured: Boolean,
    onSelectTab: (Int) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Student Health & Safety Features",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        // Sub-Screen 1 Card: Safety Guidance & Precautions
        SafetyFeatureSummaryCard(
            title = "Safety Guidance & Precautions",
            subtitle = "Personalized Protocols",
            description = "Contextual heat precautions tailored for student activity (commutes, sports, outdoor classes).",
            statusBadge = "Active Guidance",
            statusColor = DarkTeal,
            icon = Icons.Default.HealthAndSafety,
            onClick = { onSelectTab(1) }
        )

        // Sub-Screen 2 Card: Daily Safety Checklist
        SafetyFeatureSummaryCard(
            title = "Daily Safety Checklist",
            subtitle = "Daily Health Actions",
            description = "Track essential daily precautions including hydration, sunscreen, and shaded breaks.",
            statusBadge = "$completedChecklistCount of $totalChecklistCount Completed",
            statusColor = HeatGreen,
            icon = Icons.Default.ListAlt,
            onClick = { onSelectTab(2) }
        )

        // Sub-Screen 3 Card: Heat Illness First Aid
        SafetyFeatureSummaryCard(
            title = "Heat Illness First Aid Guide",
            subtitle = "Emergency Medical Protocols",
            description = "Immediate first-aid instructions for heat exhaustion and heatstroke medical emergencies.",
            statusBadge = "Emergency Protocols",
            statusColor = HeatAmber,
            icon = Icons.Default.MedicalServices,
            onClick = { onSelectTab(3) }
        )

        // Sub-Screen 4 Card: Emergency Contacts & Hotlines
        SafetyFeatureSummaryCard(
            title = "Emergency Contacts & Hotlines",
            subtitle = "Instant Support Dialer",
            description = "Quick dialer access to campus medical center, trusted contacts, and national 112 helpline.",
            statusBadge = if (campusPhoneConfigured) "Configured" else "Setup Required",
            statusColor = if (campusPhoneConfigured) DarkTeal else HeatOrange,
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
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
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
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(PaleAqua),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = DarkTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = statusBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = statusColor,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Open Feature",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = DarkTeal
                    )
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = DarkTeal,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SafetyGuidanceTabContent(
    uiState: com.heathealth.app.viewmodel.SafetyCenterUiState,
    onSelectProfile: (String) -> Unit
) {
    val profiles = listOf("Campus Commuter", "Student Athlete", "Outdoor Class", "Regular Student")

    // Live / Cached Heat Risk Banner
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (uiState.isLiveRiskAvailable) {
                getRiskColor(uiState.guidance.riskLevel).copy(alpha = 0.10f)
            } else {
                LightMint
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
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
                        tint = if (uiState.isLiveRiskAvailable) getRiskColor(uiState.guidance.riskLevel) else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (uiState.isLiveRiskAvailable) {
                            "Risk Level: ${uiState.guidance.riskLevel.getLocalizedName()}"
                        } else {
                            "Heat-Safety Guidance"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (uiState.isLiveRiskAvailable) getRiskColor(uiState.guidance.riskLevel) else DarkTeal)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (uiState.isLiveRiskAvailable) "Active Guidance" else "Safety Protocols",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = SurfaceWhite,
                        maxLines = 1
                    )
                }
            }

            Text(
                text = uiState.guidance.overviewMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }

    // Profile Context Selection Header & FlowRow Chips
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Select Student Activity Context:",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            profiles.forEach { prof ->
                val isSelected = prof == uiState.selectedProfile
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (isSelected) DarkTeal else PaleAqua)
                        .clickable { onSelectProfile(prof) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = prof,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) SurfaceWhite else DarkTeal
                    )
                }
            }
        }
    }

    Text(
        text = "Tailored Activity Protocols",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )

    uiState.guidance.activityGuidances.forEach { act ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderLight, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier.size(32.dp).clip(CircleShape).background(PaleAqua),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = DarkTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = act.activityName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                SafetyBulletItem("Recommended Action", act.recommendedAction)
                SafetyBulletItem("Hydration Tip", act.hydrationTip)
            }
        }
    }
}

@Composable
private fun DailyChecklistTabContent(
    items: List<com.heathealth.app.viewmodel.SafetyChecklistItem>,
    onToggleItem: (String, Boolean) -> Unit
) {
    val completedCount = items.count { it.isCompleted }
    val totalCount = items.size
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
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
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(PaleAqua),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.ListAlt, contentDescription = null, tint = DarkTeal, modifier = Modifier.size(20.dp))
                    }
                    Text(
                        text = "Today's Safety Actions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "$completedCount of $totalCount completed",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = DarkTeal,
                    maxLines = 1
                )
            }

            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
                color = DarkTeal,
                trackColor = PaleAqua
            )

            Text(
                text = "Progress is saved automatically on your device and resets each local calendar day at midnight.",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }

    Text(
        text = "Practical Safety Checklist:",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    )

    items.forEach { item ->
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderLight, RoundedCornerShape(18.dp)),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (item.isCompleted) PaleAqua.copy(alpha = 0.5f) else SurfaceWhite
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Checkbox(
                    checked = item.isCompleted,
                    onCheckedChange = { isChecked -> onToggleItem(item.id, isChecked) },
                    colors = CheckboxDefaults.colors(checkedColor = DarkTeal)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun FirstAidTabContent(
    onTriggerEmergencyCall: (String, String) -> Unit
) {
    // Critical Medical Warning Box
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, HeatRed, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = HeatRed.copy(alpha = 0.10f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(HeatRed.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = HeatRed, modifier = Modifier.size(20.dp))
                }
                Text(
                    text = "CRITICAL MEDICAL EMERGENCY NOTICE",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = HeatRed
                )
            }

            Text(
                text = "Suspected heatstroke is a life-threatening medical emergency! Seek immediate emergency medical assistance. Do NOT wait for symptoms to improve or rely on this app for treatment.",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = TextPrimary
            )

            Button(
                onClick = { onTriggerEmergencyCall("National Emergency Helpline", "112") },
                colors = ButtonDefaults.buttonColors(containerColor = HeatRed),
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Call Emergency Helpline (112 / 108)", color = SurfaceWhite, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Heat Exhaustion Protocol
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(HeatAmber.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null, tint = HeatAmber, modifier = Modifier.size(20.dp))
                }
                Text(text = "Heat Exhaustion (Early Warning Stage)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            Text(
                text = "Warning Signs: Heavy sweating, dizziness, headache, nausea, rapid pulse, muscle cramps, weakness, or feeling faint.",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            Text(
                text = "Immediate First-Aid Actions:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = HeatAmber
            )
            SafetyBulletItem("Environment", "Move immediately to a cool, shaded, or air-conditioned space.")
            SafetyBulletItem("Hydration", "Sip cool water or electrolyte drinks slowly.")
            SafetyBulletItem("Cooling", "Loosen tight clothing and apply cool, damp cloths to forehead and neck.")
        }
    }

    // Heatstroke Emergency Protocol
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(HeatRed.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = Icons.Default.LocalHospital, contentDescription = null, tint = HeatRed, modifier = Modifier.size(20.dp))
                }
                Text(text = "Suspected Heatstroke (Medical Emergency)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
            }

            Text(
                text = "Warning Signs: High body temperature (>40°C / 104°F), confusion, altered mental state, slurred speech, unconsciousness, hot dry skin or heavy sweating, vomiting, or seizures.",
                style = MaterialTheme.typography.bodySmall,
                color = TextPrimary
            )

            Text(
                text = "Immediate Cooling Protocols:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = HeatRed
            )
            SafetyBulletItem("Call Help", "Call emergency services (112 / 108) or campus medical triage right away.")
            SafetyBulletItem("Cool Body", "Move person to shade and cool rapidly with cool water, wet towels, ice packs, or aggressive fanning.")
            SafetyBulletItem("SAFETY WARNING", "Do NOT give fluids (water or drinks) to anyone who is confused, unconscious, having seizures, or unable to swallow safely.")
        }
    }
}

@Composable
private fun EmergencyContactsTabContent(
    contacts: com.heathealth.app.data.repository.EmergencyContactsData,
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
    if (isEditing) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(text = "Configure Emergency Contacts", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)

                if (editError != null) {
                    Text(text = editError, style = MaterialTheme.typography.bodySmall, color = HeatRed, fontWeight = FontWeight.Bold)
                }

                OutlinedTextField(
                    value = editCampusName,
                    onValueChange = onCampusNameChange,
                    label = { Text("Campus Health Center Name") },
                    placeholder = { Text("e.g. Campus Health Center") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = editCampusPhone,
                    onValueChange = onCampusPhoneChange,
                    label = { Text("Campus Health Phone") },
                    placeholder = { Text("e.g. +91 80 1234 5678") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                HorizontalDivider(color = BorderLight)

                OutlinedTextField(
                    value = editPersonalName,
                    onValueChange = onPersonalNameChange,
                    label = { Text("Trusted Personal Contact Name") },
                    placeholder = { Text("e.g. Warden / Parent / Friend") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                OutlinedTextField(
                    value = editPersonalPhone,
                    onValueChange = onPersonalPhoneChange,
                    label = { Text("Trusted Personal Phone") },
                    placeholder = { Text("e.g. +91 98765 43210") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onCancelEdit) {
                        Text(text = "Cancel", color = TextSecondary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = onSave,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkTeal),
                        shape = CircleShape
                    ) {
                        Icon(imageVector = Icons.Default.Save, contentDescription = null, tint = SurfaceWhite, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = "Save Contacts", color = SurfaceWhite, fontWeight = FontWeight.Bold)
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
                color = TextPrimary
            )
            OutlinedButton(
                onClick = onStartEdit,
                shape = CircleShape,
                colors = ButtonDefaults.outlinedButtonColors(containerColor = PaleAqua, contentColor = DarkTeal)
            ) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = DarkTeal, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(text = "Edit", color = DarkTeal, fontWeight = FontWeight.Bold)
            }
        }

        // Campus Health Center Contact Card
        ContactCardItem(
            title = if (contacts.campusHealthName.isNotEmpty()) contacts.campusHealthName else "Campus Health Center",
            phoneNumber = if (contacts.campusHealthPhone.isNotEmpty()) contacts.campusHealthPhone else "Not Configured (Tap Edit to set)",
            category = "Campus Medical Facility",
            color = DarkTeal,
            isConfigured = contacts.campusHealthPhone.isNotEmpty(),
            onCall = { onCallRequested(contacts.campusHealthName, contacts.campusHealthPhone) }
        )

        // Trusted Personal Contact Card
        ContactCardItem(
            title = if (contacts.personalContactName.isNotEmpty()) contacts.personalContactName else "Trusted Personal Contact",
            phoneNumber = if (contacts.personalContactPhone.isNotEmpty()) contacts.personalContactPhone else "Not Configured (Tap Edit to set)",
            category = "Personal Emergency Contact",
            color = HeatOrange,
            isConfigured = contacts.personalContactPhone.isNotEmpty(),
            onCall = { onCallRequested(contacts.personalContactName, contacts.personalContactPhone) }
        )

        // Official Emergency Helpline Card
        ContactCardItem(
            title = contacts.publicHelplineName,
            phoneNumber = contacts.publicHelplinePhone,
            category = "Regional Public Emergency Services",
            color = HeatRed,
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderLight, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Badges FlowRow
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = color
                    )
                }

                if (isOfficial) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(color)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "PUBLIC HELPLINE",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = SurfaceWhite
                        )
                    }
                }
            }

            // Title, Phone & Call Button Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )

                    Text(
                        text = phoneNumber,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isConfigured) TextSecondary else HeatOrange,
                        fontWeight = if (isConfigured) FontWeight.Medium else FontWeight.Bold
                    )
                }

                Button(
                    onClick = onCall,
                    enabled = isConfigured,
                    modifier = Modifier.height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = color,
                        disabledContainerColor = Color.LightGray
                    ),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Call $title",
                        tint = SurfaceWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Call",
                        color = SurfaceWhite,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SafetyBulletItem(label: String, text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(PaleAqua),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = DarkTeal,
                modifier = Modifier.size(14.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = DarkTeal
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}

private fun getRiskColor(level: RiskLevel): Color {
    return when (level) {
        RiskLevel.LOW -> HeatGreen
        RiskLevel.MODERATE -> HeatAmber
        RiskLevel.HIGH -> HeatOrange
        RiskLevel.EXTREME -> HeatRed
        else -> DarkTeal
    }
}
