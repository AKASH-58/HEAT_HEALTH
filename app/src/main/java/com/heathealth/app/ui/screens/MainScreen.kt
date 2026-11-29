package com.heathealth.app.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.heathealth.app.R
import com.heathealth.app.ui.theme.BorderLight
import com.heathealth.app.ui.theme.DarkTeal
import com.heathealth.app.ui.theme.MutedText
import com.heathealth.app.ui.theme.PaleAqua
import com.heathealth.app.ui.theme.SoftMint
import com.heathealth.app.ui.theme.SurfaceWhite
import com.heathealth.app.ui.theme.TextPrimary
import com.heathealth.app.ui.theme.TextSecondary
import com.heathealth.app.viewmodel.DashboardViewModel

sealed class BottomNavItem(
    val route: String,
    val titleResId: Int,
    val icon: ImageVector
) {
    object Home : BottomNavItem("home", R.string.nav_home, Icons.Default.Home)
    object Hydration : BottomNavItem("hydration", R.string.nav_hydration, Icons.Default.WaterDrop)
    object RiskMap : BottomNavItem("risk_map", R.string.nav_cool_map, Icons.Default.Map)
    object Alerts : BottomNavItem("alerts", R.string.nav_alerts, Icons.Default.Notifications)
    object Safety : BottomNavItem("safety", R.string.nav_safety, Icons.Default.HealthAndSafety)
    object Profile : BottomNavItem("profile", R.string.nav_profile, Icons.Default.Person)
}

@Composable
fun MainScreen(
    viewModel: DashboardViewModel = viewModel(),
    initialRoute: String = BottomNavItem.Home.route,
    selectedLanguage: String = "en",
    onLanguageSelected: (String) -> Unit = {}
) {
    val navController = rememberNavController()
    var isFullscreenMap by remember { mutableStateOf(false) }

    val navItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Hydration,
        BottomNavItem.RiskMap,
        BottomNavItem.Safety,
        BottomNavItem.Profile
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val validStartDestination = if (navItems.any { it.route == initialRoute }) initialRoute else BottomNavItem.Home.route

    Scaffold(
        containerColor = SoftMint,
        bottomBar = {
            if (!isFullscreenMap) {
                BubbleBottomNavigation(
                    navItems = navItems,
                    currentRoute = currentRoute ?: validStartDestination,
                    onItemClick = { item ->
                        if (currentRoute != item.route) {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = validStartDestination,
            modifier = Modifier.padding(if (isFullscreenMap) PaddingValues(0.dp) else innerPadding)
        ) {
            composable(BottomNavItem.Home.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToCoolMap = {
                        navController.navigate(BottomNavItem.RiskMap.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToRiskHistory = {
                        navController.navigate("risk_history")
                    },
                    onNavigateToAlerts = {
                        navController.navigate("alerts")
                    },
                    onNavigateToAcademicWellbeing = {
                        navController.navigate("academic_wellbeing")
                    },
                    onNavigateToEarlyWarningDashboard = {
                        navController.navigate("early_warning_dashboard")
                    },
                    onNavigateToInterventions = {
                        navController.navigate("personalized_interventions")
                    }
                )
            }
            composable("academic_wellbeing") {
                AcademicWellbeingScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("early_warning_dashboard") {
                EarlyWarningDashboardScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("personalized_interventions") {
                PersonalizedInterventionsScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }
            composable("risk_history") {
                RiskHistoryScreen(
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToAlerts = { navController.navigate("alerts") }
                )
            }
            composable(BottomNavItem.Hydration.route) {
                WaterTrackerScreen(
                    onNavigateToAlerts = { navController.navigate("alerts") }
                )
            }
            composable(BottomNavItem.RiskMap.route) {
                CampusCoolMapScreen(
                    onFullscreenStateChanged = { isFullscreenMap = it },
                    onNavigateToAlerts = { navController.navigate("alerts") }
                )
            }
            composable("alerts") {
                AlertsScreen()
            }
            composable(BottomNavItem.Safety.route) {
                SafetyScreen(
                    onNavigateToAlerts = { navController.navigate("alerts") }
                )
            }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    onNavigateToAlerts = { navController.navigate("alerts") }
                )
            }
        }
    }
}

@Composable
fun BubbleBottomNavigation(
    navItems: List<BottomNavItem>,
    currentRoute: String,
    onItemClick: (BottomNavItem) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = DarkTeal.copy(alpha = 0.12f),
                    spotColor = DarkTeal.copy(alpha = 0.15f)
                ),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    val labelText = stringResource(item.titleResId)

                    val pillBgColor by animateColorAsState(
                        targetValue = if (isSelected) DarkTeal else SurfaceWhite,
                        animationSpec = tween(durationMillis = 200),
                        label = "pillBgColor"
                    )

                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) SurfaceWhite else TextSecondary,
                        animationSpec = tween(durationMillis = 200),
                        label = "iconTint"
                    )

                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) DarkTeal else TextSecondary,
                        animationSpec = tween(durationMillis = 200),
                        label = "textColor"
                    )

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onItemClick(item) }
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(CircleShape)
                                .background(pillBgColor)
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = labelText,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
}
