package com.autogenie.inhaleexhale.app.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.autogenie.inhaleexhale.core.network.NetworkMonitor
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.autogenie.inhaleexhale.feature.builder.BuilderViewModel
import com.autogenie.inhaleexhale.feature.builder.navigation.BuilderRoute
import com.autogenie.inhaleexhale.feature.builder.ui.BuilderScreen
import com.autogenie.inhaleexhale.feature.exercise.ExerciseViewModel
import com.autogenie.inhaleexhale.feature.exercise.navigation.ExerciseRoute
import com.autogenie.inhaleexhale.feature.exercise.ui.ExerciseScreen
import com.autogenie.inhaleexhale.feature.home.HomeViewModel
import com.autogenie.inhaleexhale.feature.home.navigation.HomeRoute
import com.autogenie.inhaleexhale.feature.home.ui.HomeScreen
import com.autogenie.inhaleexhale.feature.progress.ProgressViewModel
import com.autogenie.inhaleexhale.feature.progress.navigation.ProgressRoute
import com.autogenie.inhaleexhale.feature.progress.ui.ProgressScreen
import com.autogenie.inhaleexhale.feature.settings.SettingsViewModel
import com.autogenie.inhaleexhale.feature.settings.navigation.SettingsRoute
import com.autogenie.inhaleexhale.feature.settings.ui.SettingsScreen
import com.autogenie.inhaleexhale.feature.tutorial.navigation.TutorialRoute
import com.autogenie.inhaleexhale.feature.tutorial.ui.TutorialScreen
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val currentDestination = navController.currentBackStackEntryAsState().value?.destination
    val currentTab = TopLevelDestination.entries.firstOrNull { currentDestination.isOn(it) }

    val networkMonitor = koinInject<NetworkMonitor>()
    // Assume online until told otherwise, so the banner doesn't flash on start.
    val isOnline by remember(networkMonitor) { networkMonitor.isOnline() }.collectAsState(initial = true)

    Scaffold(
        // Each screen handles its own system bar insets; the outer padding is only the bar's height.
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            // Hidden during an exercise or the tutorial, so those stay distraction free.
            Column {
                AnimatedVisibility(
                    visible = !isOnline && currentTab != null,
                    enter = expandVertically(),
                    exit = shrinkVertically(),
                ) {
                    OfflineBanner()
                }
                AnimatedVisibility(
                    visible = currentTab != null,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it },
                ) {
                    AppNavigationBar(
                        currentTab = currentTab,
                        onTabClick = { navController.navigateToTab(it) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
        ) {

            // koinViewModel() scopes each ViewModel to its back stack entry, so it survives
            // rotation and is cleared when the screen is popped.
            composable<HomeRoute> {
                val viewModel = koinViewModel<HomeViewModel>()

                HomeScreen(
                    viewModel = viewModel,
                    onExerciseClick = { id -> navController.navigate(ExerciseRoute(id)) },
                    onTutorialClick = { navController.navigate(TutorialRoute) },
                    onCategoryClick = { viewModel.onCategoryClicked(it) },
                    onCreateExerciseClick = { navController.navigate(BuilderRoute()) },
                )
            }

            composable<ProgressRoute> {
                ProgressScreen(viewModel = koinViewModel<ProgressViewModel>())
            }

            composable<SettingsRoute> {
                SettingsScreen(viewModel = koinViewModel<SettingsViewModel>())
            }

            composable<ExerciseRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<ExerciseRoute>()
                val viewModel = koinViewModel<ExerciseViewModel> { parametersOf(route.id) }

                ExerciseScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    // Replace the finished exercise, so Back goes to the tabs rather than to it.
                    onStartExercise = { id ->
                        navController.navigate(ExerciseRoute(id)) {
                            popUpTo<ExerciseRoute> { inclusive = true }
                        }
                    },
                    // Replace the exercise, so its session (and voice cues) stop while editing.
                    onEditClick = { id ->
                        navController.navigate(BuilderRoute(id)) {
                            popUpTo<ExerciseRoute> { inclusive = true }
                        }
                    },
                )
            }

            composable<BuilderRoute> { backStackEntry ->
                val route = backStackEntry.toRoute<BuilderRoute>()
                val viewModel = koinViewModel<BuilderViewModel> { parametersOf(route.id) }

                BuilderScreen(
                    viewModel = viewModel,
                    onBackClick = { navController.popBackStack() },
                    // Open the saved exercise in place of the builder, so Back goes to the tabs.
                    onSaved = { id ->
                        navController.navigate(ExerciseRoute(id)) {
                            popUpTo<BuilderRoute> { inclusive = true }
                        }
                    },
                    onDeleted = { navController.popBackStack<HomeRoute>(inclusive = false) },
                )
            }

            composable<TutorialRoute> {
                TutorialScreen(onBackClick = { navController.popBackStack() })
            }
        }
    }
}

/** Everything in the app works offline; this only explains why the exercise list may not be the latest. */
@Composable
private fun OfflineBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.inverseSurface)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.inverseOnSurface,
            modifier = Modifier.size(16.dp),
        )
        Text(
            text = "You're offline · showing saved exercises",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.inverseOnSurface,
        )
    }
}

@Composable
private fun AppNavigationBar(
    currentTab: TopLevelDestination?,
    onTabClick: (TopLevelDestination) -> Unit,
) {
    NavigationBar {
        TopLevelDestination.entries.forEach { tab ->
            val selected = tab == currentTab
            NavigationBarItem(
                selected = selected,
                onClick = { onTabClick(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = null,
                    )
                },
                label = { Text(tab.label) },
            )
        }
    }
}

private fun NavDestination?.isOn(tab: TopLevelDestination): Boolean =
    this?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true

/**
 * Standard tab switching: keep a single copy of each tab, remember its scroll and state,
 * and make Back from any tab return to Breathe before leaving the app.
 */
private fun NavHostController.navigateToTab(tab: TopLevelDestination) {
    navigate(tab.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
