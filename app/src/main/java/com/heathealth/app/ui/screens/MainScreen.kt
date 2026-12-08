package com.heathealth.app.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.heathealth.app.R
import com.heathealth.app.ui.theme.HeatHealthTheme
import com.heathealth.app.viewmodel.DashboardViewModel

sealed class BottomNavItem(
    val route: String,
    val titleResId: Int,
    val icon: ImageVector,
    val unselectedIcon: ImageVector = icon
) {
    object Home : BottomNavItem("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home)
    object Hydration : BottomNavItem("hydration", R.string.nav_hydration, Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop)
    object RiskMap : BottomNavItem("risk_map", R.string.nav_cool_map, Icons.Filled.Map, Icons.Outlined.Map)
    object Alerts : BottomNavItem("alerts", R.string.nav_alerts, Icons.Filled.Notifications, Icons.Outlined.Notifications)
    object Safety : BottomNavItem("safety", R.string.nav_safety, Icons.Filled.HealthAndSafety, Icons.Outlined.HealthAndSafety)
    object Profile : BottomNavItem("profile", R.string.nav_profile, Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun MainScreen(
    viewModel: DashboardViewModel = viewModel(),
    initialRoute: String = BottomNavItem.Home.route,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: () -> Unit = {},
    selectedLanguage: String = "en",
    onLanguageSelected: (String) -> Unit = {}
) {
    val colors = HeatHealthTheme.colors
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

    LaunchedEffect(initialRoute) {
        if (initialRoute == "alerts" && navController.currentDestination?.route != "alerts") {
            navController.navigate("alerts") {
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = colors.background,
        bottomBar = {
            if (!isFullscreenMap) {
                HeatHealthNavigationBar(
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
            modifier = Modifier.padding(if (isFullscreenMap) PaddingValues(0.dp) else innerPadding),
            enterTransition = { fadeIn(animationSpec = tween(220)) },
            exitTransition = { fadeOut(animationSpec = tween(180)) },
            popEnterTransition = { fadeIn(animationSpec = tween(220)) },
            popExitTransition = { fadeOut(animationSpec = tween(180)) }
        ) {
            composable(BottomNavItem.Home.route) {
                DashboardScreen(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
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
                AlertsScreen(
                    onNavigateHome = {
                        val poppedToHome = navController.popBackStack(
                            route = BottomNavItem.Home.route,
                            inclusive = false
                        )
                        if (!poppedToHome) {
                            navController.navigate(BottomNavItem.Home.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
            composable(BottomNavItem.Safety.route) {
                SafetyScreen(
                    onNavigateToAlerts = { navController.navigate("alerts") }
                )
            }
            composable(BottomNavItem.Profile.route) {
                ProfileScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onNavigateToAlerts = { navController.navigate("alerts") }
                )
            }
        }
    }
}

@Composable
fun HeatHealthNavigationBar(
    navItems: List<BottomNavItem>,
    currentRoute: String,
    onItemClick: (BottomNavItem) -> Unit
) {
    val colors = HeatHealthTheme.colors
    Column {
        HorizontalDivider(color = colors.border, thickness = 1.dp)
        NavigationBar(
            containerColor = colors.navBarContainer,
            tonalElevation = 2.dp
        ) {
            navItems.forEach { item ->
                val isSelected = currentRoute == item.route
                val labelText = stringResource(item.titleResId)
                NavigationBarItem(
                    selected = isSelected,
                    onClick = { onItemClick(item) },
                    icon = {
                        Icon(
                            imageVector = if (isSelected) item.icon else item.unselectedIcon,
                            contentDescription = labelText,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = colors.brandPrimary,
                        selectedTextColor = colors.brandPrimary,
                        indicatorColor = colors.navIndicator,
                        unselectedIconColor = colors.textSecondary,
                        unselectedTextColor = colors.textSecondary
                    )
                )
            }
        }
    }
}
