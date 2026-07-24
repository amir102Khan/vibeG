package com.vibe.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vibe.app.ui.screens.*
import com.vibe.app.ui.theme.*
import com.vibe.app.ui.viewmodel.VibeViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: VibeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VibeTheme {
                val navController = rememberNavController()
                MainAppLayout(navController, viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Explore : Screen("explore", "Explore", Icons.Default.Explore)
    object Squads : Screen("squads", "Squads", Icons.Default.Groups)
    object AICompanion : Screen("ai_companion", "AI Companion", Icons.Default.Forum)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Notifications : Screen("notifications", "Alerts", Icons.Default.Notifications)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainAppLayout(
    navController: NavHostController,
    viewModel: VibeViewModel
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Screen.Home.route,
        Screen.Explore.route,
        Screen.Squads.route,
        Screen.AICompanion.route,
        Screen.Profile.route,
        Screen.Notifications.route,
        Screen.Settings.route,
        "squad_hub",
        "create_editor"
    )

    val currentTabState by viewModel.currentTab.collectAsState()
    val isRadialExpanded by viewModel.isRadialMenuExpanded.collectAsState()
    val createType by viewModel.createType.collectAsState()
    val publishSuccess by viewModel.publishSuccessMessage.collectAsState()

    // Sync tab selection state with navigation actions
    LaunchedEffect(currentTabState) {
        if (currentRoute != currentTabState && currentTabState in listOf("home", "explore", "squads", "profile")) {
            navController.navigate(currentTabState) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBg)
    ) {
        Scaffold(
            bottomBar = {
                if (showBottomBar) {
                    VibeBottomNavBar(
                        currentRoute = currentRoute ?: "home",
                        onTabSelected = { tab ->
                            if (tab == "create") {
                                viewModel.setRadialMenuExpanded(!isRadialExpanded)
                            } else {
                                viewModel.navigateToTab(tab)
                            }
                        },
                        onOpenSettings = {
                            navController.navigate(Screen.Settings.route)
                        },
                        onOpenNotifications = {
                            navController.navigate(Screen.Notifications.route)
                        }
                    )
                }
            },
            containerColor = Color.Transparent
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = "splash",
                modifier = Modifier.padding(
                    bottom = if (showBottomBar) paddingValues.calculateBottomPadding() else 0.dp
                )
            ) {
                composable("splash") {
                    SplashScreen(
                        navController = navController,
                        viewModel = viewModel
                    )
                }
                composable("onboarding") {
                    OnboardingScreen(
                        navController = navController,
                        viewModel = viewModel
                    )
                }
                composable(Screen.Home.route) {
                    HomeFeedScreen(viewModel = viewModel)
                }
                composable(Screen.Explore.route) {
                    ExploreScreen(viewModel = viewModel)
                }
                composable(Screen.Squads.route) {
                    SquadsScreen(
                        viewModel = viewModel,
                        onOpenSquadHub = {
                            navController.navigate("squad_hub")
                        }
                    )
                }
                composable("squad_hub") {
                    SquadHubScreen(
                        viewModel = viewModel,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
                composable(Screen.AICompanion.route) {
                    AICompanionScreen(viewModel = viewModel)
                }
                composable(Screen.Profile.route) {
                    ProfileScreen(
                        viewModel = viewModel,
                        onOpenSettings = {
                            navController.navigate(Screen.Settings.route)
                        }
                    )
                }
                composable(Screen.Notifications.route) {
                    NotificationsScreen(
                        viewModel = viewModel,
                        onBack = {
                            navController.popBackStack()
                        }
                    )
                }
                composable(Screen.Settings.route) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onBack = {
                            navController.popBackStack()
                        },
                        onResetApp = {
                            viewModel.resetApp()
                            navController.navigate("splash") {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
                composable("create_editor") {
                    CreateEditorScreen(
                        viewModel = viewModel,
                        onPublish = {
                            viewModel.navigateToTab("home")
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Home.route) { inclusive = false }
                            }
                        },
                        onBack = {
                            viewModel.closeCreateScreen()
                            navController.popBackStack()
                        }
                    )
                }
            }
        }

        // Overlay Floating Radial Menu when Create clicked
        if (isRadialExpanded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .bounceClick(enabled = true, onClick = { viewModel.setRadialMenuExpanded(false) })
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 90.dp)
            ) {
                CreateRadialMenu(
                    onOptionSelected = { option ->
                        viewModel.openCreateScreen(option)
                        navController.navigate("create_editor")
                    },
                    onClose = {
                        viewModel.setRadialMenuExpanded(false)
                    }
                )
            }
        }

        // Successfully Dropped Notification Overlay
        AnimatedVisibility(
            visible = publishSuccess != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -100 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -100 }),
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 40.dp)
        ) {
            publishSuccess?.let { message ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .neonBorder(RoundedCornerShape(20.dp), colors = BlueToLime)
                        .background(CardBg)
                        .padding(horizontal = 24.dp, vertical = 12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⚡", style = Typography.titleLarge, color = NeonLime)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(message, style = Typography.bodyMedium, color = TextPrimary)
                    }
                }
            }
        }
    }
}

@Composable
fun VibeBottomNavBar(
    currentRoute: String,
    onTabSelected: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenNotifications: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .glassmorphic(RoundedCornerShape(24.dp), borderWidth = 1.dp, customBgAlpha = 0.15f)
            .padding(vertical = 8.dp, horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Home Tab
            BottomNavItem(
                icon = Icons.Default.Home,
                label = "Home",
                isSelected = currentRoute == Screen.Home.route,
                onClick = { onTabSelected("home") }
            )

            // Explore Tab
            BottomNavItem(
                icon = Icons.Default.Explore,
                label = "Explore",
                isSelected = currentRoute == Screen.Explore.route,
                onClick = { onTabSelected("explore") }
            )

            // Central Floating Create Button
            Box(
                modifier = Modifier
                    .offset(y = (-12).dp)
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(colors = PurpleToPink)
                    )
                    .bounceClick { onTabSelected("create") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Menu",
                    tint = TextPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            // Squads Tab
            BottomNavItem(
                icon = Icons.Default.Groups,
                label = "Squads",
                isSelected = currentRoute == Screen.Squads.route || currentRoute == "squad_hub",
                onClick = { onTabSelected("squads") }
            )

            // Profile Tab
            BottomNavItem(
                icon = Icons.Default.Person,
                label = "Profile",
                isSelected = currentRoute == Screen.Profile.route,
                onClick = { onTabSelected("profile") }
            )
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val tintColor = if (isSelected) NeonPurple else TextSecondary
    val scale = if (isSelected) 1.1f else 1.0f

    Box(
        modifier = Modifier
            .weight(1f)
            .bounceClick { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tintColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = Typography.labelSmall.copy(
                    color = tintColor
                )
            )
        }
    }
}
