package com.example.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.components.LaunchingOverlay
import com.example.ui.screens.about.AboutScreen
import com.example.ui.screens.achievement.AchievementScreen
import com.example.ui.screens.assistant.AiAssistantScreen
import com.example.ui.screens.dashboard.DashboardScreen
import com.example.ui.screens.debug.DebugModeScreen
import com.example.ui.screens.developer.DeveloperCenterScreen
import com.example.ui.screens.gallery.GalleryScreen
import com.example.ui.screens.gamingmode.GamingModeScreen
import com.example.ui.screens.library.LibraryScreen
import com.example.ui.screens.performance.PerformanceScreen
import com.example.ui.screens.profile.GameProfileScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.social.FollowSocialMediaScreen
import com.example.ui.screens.splash.SplashScreen
import com.example.ui.viewmodel.GameSpaceViewModel

import com.example.ui.screens.about.AboutScreen
import com.example.ui.screens.debug.DebugModeScreen
import com.example.ui.screens.splash.SplashScreen

@Composable
fun MainAppNavigation(
    viewModel: GameSpaceViewModel,
    initialShortcutRoute: String? = null
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val launchState by viewModel.launchState.collectAsStateWithLifecycle()

    // Handle Toast snackbar notifications
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: NavRoute.Splash.route
    val isSplashScreen = currentRoute == NavRoute.Splash.route

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!isSplashScreen) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.primary,
                        tonalElevation = 8.dp,
                        modifier = Modifier
                            .navigationBarsPadding()
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.outline
                            )
                    ) {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentRoute == item.route
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    if (currentRoute != item.route) {
                                        navController.navigate(item.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.title,
                                        fontSize = 11.sp
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = NavRoute.Splash.route,
                modifier = Modifier.padding(if (isSplashScreen) androidx.compose.foundation.layout.PaddingValues(0.dp) else paddingValues)
            ) {
                composable(
                    route = NavRoute.Splash.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    SplashScreen(
                        onSplashFinished = {
                            val target = initialShortcutRoute ?: NavRoute.Dashboard.route
                            navController.navigate(target) {
                                popUpTo(NavRoute.Splash.route) { inclusive = true }
                            }
                        }
                    )
                }

                composable(
                    route = NavRoute.Dashboard.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    DashboardScreen(
                        viewModel = viewModel,
                        onNavigateToLibrary = { navController.navigate(NavRoute.Library.route) },
                        onNavigateToSpecs = { navController.navigate(NavRoute.Performance.route) }
                    )
                }

                composable(
                    route = NavRoute.GamingMode.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    GamingModeScreen(viewModel = viewModel)
                }

                composable(
                    route = NavRoute.AiAssistant.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    AiAssistantScreen(viewModel = viewModel)
                }

                composable(
                    route = NavRoute.Performance.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    PerformanceScreen(viewModel = viewModel)
                }

                composable(
                    route = NavRoute.Gallery.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    GalleryScreen(viewModel = viewModel)
                }

                composable(
                    route = NavRoute.Achievements.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    AchievementScreen(viewModel = viewModel)
                }

                composable(
                    route = NavRoute.GameProfile.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    GameProfileScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoute.Library.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    LibraryScreen(viewModel = viewModel)
                }

                composable(
                    route = NavRoute.Settings.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    SettingsScreen(
                        viewModel = viewModel,
                        onNavigateToAbout = { navController.navigate(NavRoute.About.route) },
                        onNavigateToDebug = { navController.navigate(NavRoute.DebugMode.route) },
                        onNavigateToDeveloper = { navController.navigate(NavRoute.DeveloperCenter.route) },
                        onNavigateToSocial = { navController.navigate(NavRoute.SocialMedia.route) }
                    )
                }

                composable(
                    route = NavRoute.About.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    AboutScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoute.DeveloperCenter.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    DeveloperCenterScreen(
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() },
                        onOpenSocialMedia = { navController.navigate(NavRoute.SocialMedia.route) }
                    )
                }

                composable(
                    route = NavRoute.SocialMedia.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    FollowSocialMediaScreen(
                        viewModel = viewModel,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                composable(
                    route = NavRoute.DebugMode.route,
                    enterTransition = { fadeIn(tween(300)) },
                    exitTransition = { fadeOut(tween(300)) }
                ) {
                    DebugModeScreen(
                        viewModel = viewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }
            }
        }

        // Game Launch Animation Overlay
        LaunchingOverlay(
            state = launchState,
            onDismiss = { viewModel.dismissLaunchOverlay() }
        )
    }
}
