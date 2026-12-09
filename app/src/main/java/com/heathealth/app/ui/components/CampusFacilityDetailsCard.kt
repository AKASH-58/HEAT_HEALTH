package com.heathealth.app.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.location.Location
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Accessible
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.heathealth.app.R
import com.heathealth.app.data.model.CampusFacility
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.ui.theme.withTabularNums
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CampusFacilityDetailsContent(
    facility: CampusFacility,
    referenceLat: Double? = null,
    referenceLng: Double? = null,
    onDismiss: (() -> Unit)? = null,
    onEditFacilityClicked: (() -> Unit)? = null,
    onReportProblemClicked: (() -> Unit)? = null,
    onViewHistoryClicked: (() -> Unit)? = null,
    onDeleteFacilityClicked: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val colors = HeatHealthTheme.colors
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = {
                Text(
                    text = "Delete Facility",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete '${facility.name}'? This facility will be permanently removed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmation = false
                        onDeleteFacilityClicked?.invoke()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.statusDanger,
                        contentColor = Color.White
                    ),
                    shape = CircleShape
                ) {
                    Text("Delete", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteConfirmation = false },
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Text("Cancel", color = colors.textPrimary)
                }
            },
            containerColor = colors.surface,
            shape = RoundedCornerShape(24.dp)
        )
    }

    val categoryColor = colors.facilityCategoryColor(facility.category)

    val statusColor = when (facility.status.lowercase()) {
        "operational", "available" -> colors.statusSuccess
        "closed", "unavailable" -> colors.statusDanger
        else -> colors.statusWarning
    }

    val distanceLabel = remember(facility.id, facility.latitude, facility.longitude, referenceLat, referenceLng) {
        if (facility.latitude != null && facility.longitude != null && referenceLat != null && referenceLng != null) {
            val results = FloatArray(1)
            Location.distanceBetween(referenceLat, referenceLng, facility.latitude, facility.longitude, results)
            val meters = results[0]
            if (meters < 1000f) {
                "${meters.toInt()} m away"
            } else {
                String.format(Locale.US, "%.1f km away", meters / 1000f)
            }
        } else {
            null
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Colored Category Header Surface + Badges & Title
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(categoryColor.copy(alpha = if (colors.isDark) 0.14f else 0.08f))
                .border(1.dp, categoryColor.copy(alpha = 0.28f), RoundedCornerShape(20.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(categoryColor)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = facility.category.getLocalizedName(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(statusColor.copy(alpha = 0.16f))
                                .border(1.dp, statusColor.copy(alpha = 0.35f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = facility.status.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = statusColor
                            )
                        }

                        if (facility.isVerified) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.statusSuccess.copy(alpha = 0.14f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = colors.statusSuccess,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "VERIFIED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.statusSuccess
                                )
                            }
                        }

                        if (distanceLabel != null) {
                            Row(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(colors.surfaceAccent)
                                    .border(1.dp, colors.borderStrong, CircleShape)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NearMe,
                                    contentDescription = null,
                                    tint = colors.brandPrimary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = distanceLabel,
                                    style = MaterialTheme.typography.labelSmall.withTabularNums(),
                                    fontWeight = FontWeight.Bold,
                                    color = colors.brandPrimary
                                )
                            }
                        }
                    }

                    Text(
                        text = facility.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }

                if (onDismiss != null) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                            .border(1.dp, colors.border, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        Text(
            text = facility.description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        // Indoor Location & Operating Hours Tonal Container
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(colors.surfaceTonal)
                .border(1.dp, colors.border, RoundedCornerShape(18.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = colors.brandPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "${facility.buildingName}${if (!facility.blockWing.isNullOrBlank()) " (${facility.blockWing})" else ""} • ${facility.floorNumber}${if (!facility.roomNumber.isNullOrBlank()) " • ${facility.roomNumber}" else ""}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary
                )
            }

            if (!facility.nearbyLandmark.isNullOrBlank()) {
                Text(
                    text = "Landmark: ${facility.nearbyLandmark}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            if (!facility.detailedDirections.isNullOrBlank()) {
                Text(
                    text = "Directions: ${facility.detailedDirections}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = colors.brandPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Hours: ${facility.openingHours ?: "Standard Campus Hours (08:00 AM – 08:00 PM)"}",
                    style = MaterialTheme.typography.bodySmall.withTabularNums(),
                    color = colors.textPrimary
                )
            }

            if (!facility.accessibilityInfo.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Accessible,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = facility.accessibilityInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }

            if (!facility.contactInfo.isNullOrBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Call,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = facility.contactInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            }
        }

        // Quick Actions (Directions, Edit, Report Issue, Edit History, Delete)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = { openDirectionsIntent(context, facility) },
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 46.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.brandPrimary,
                    contentColor = colors.onBrandPrimary
                ),
                shape = CircleShape
            ) {
                Icon(
                    imageVector = Icons.Default.Directions,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(stringResource(R.string.btn_directions), fontWeight = FontWeight.Bold)
            }

            if (onEditFacilityClicked != null) {
                OutlinedButton(
                    onClick = onEditFacilityClicked,
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colors.borderStrong),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surfaceAccent.copy(alpha = 0.55f),
                        contentColor = colors.brandPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.btn_edit), fontWeight = FontWeight.Bold)
                }
            }
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (onReportProblemClicked != null) {
                OutlinedButton(
                    onClick = onReportProblemClicked,
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .defaultMinSize(minHeight = 42.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surfaceTonal,
                        contentColor = colors.textPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.ReportProblem,
                        contentDescription = null,
                        tint = colors.statusWarning,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        stringResource(R.string.btn_report_issue),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (onViewHistoryClicked != null) {
                OutlinedButton(
                    onClick = onViewHistoryClicked,
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .defaultMinSize(minHeight = 42.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colors.border),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surfaceTonal,
                        contentColor = colors.brandPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = colors.brandPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "View History",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (onDeleteFacilityClicked != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirmation = true },
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .defaultMinSize(minHeight = 42.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, colors.statusDanger.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.statusDanger.copy(alpha = 0.08f),
                        contentColor = colors.statusDanger
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Facility",
                        tint = colors.statusDanger,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Delete Facility",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.statusDanger
                    )
                }
            }
        }
    }
}

@Composable
fun CampusFacilityDetailsCard(
    facility: CampusFacility,
    onDismiss: (() -> Unit)? = null,
    onEditFacilityClicked: (() -> Unit)? = null,
    onReportProblemClicked: (() -> Unit)? = null,
    onViewHistoryClicked: (() -> Unit)? = null,
    onDeleteFacilityClicked: (() -> Unit)? = null
) {
    val colors = HeatHealthTheme.colors
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, colors.border),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        CampusFacilityDetailsContent(
            facility = facility,
            onDismiss = onDismiss,
            onEditFacilityClicked = onEditFacilityClicked,
            onReportProblemClicked = onReportProblemClicked,
            onViewHistoryClicked = onViewHistoryClicked,
            onDeleteFacilityClicked = onDeleteFacilityClicked,
            modifier = Modifier.padding(20.dp)
        )
    }
}

private fun openDirectionsIntent(context: Context, facility: CampusFacility) {
    if (facility.latitude != null && facility.longitude != null) {
        val geoUri = Uri.parse(
            "geo:${facility.latitude},${facility.longitude}?q=${facility.latitude},${facility.longitude}(${Uri.encode(facility.name)})"
        )
        val intent = Intent(Intent.ACTION_VIEW, geoUri)

        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${facility.latitude},${facility.longitude}")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri)
            try {
                context.startActivity(webIntent)
            } catch (ex: Exception) {
                Toast.makeText(context, "No maps app or browser available", Toast.LENGTH_SHORT).show()
            }
        }
    } else {
        Toast.makeText(
            context,
            "Coordinates unavailable for ${facility.name}. Location: ${facility.buildingName}, ${facility.floorNumber}",
            Toast.LENGTH_LONG
        ).show()
    }
}
