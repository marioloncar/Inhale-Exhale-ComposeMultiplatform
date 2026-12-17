package com.autogenie.inhaleexhale.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.autogenie.inhaleexhale.feature.exercise.ExerciseViewModel
import com.autogenie.inhaleexhale.feature.exercise.navigation.ExerciseRoute
import com.autogenie.inhaleexhale.feature.exercise.ui.ExerciseScreen
import com.autogenie.inhaleexhale.feature.home.HomeViewModel
import com.autogenie.inhaleexhale.feature.home.navigation.HomeRoute
import com.autogenie.inhaleexhale.feature.home.ui.HomeScreen
import com.autogenie.inhaleexhale.feature.settings.SettingsViewModel
import com.autogenie.inhaleexhale.feature.settings.navigation.SettingsRoute
import com.autogenie.inhaleexhale.feature.settings.ui.SettingsScreen
import com.autogenie.inhaleexhale.feature.tutorial.navigation.TutorialRoute
import com.autogenie.inhaleexhale.feature.tutorial.ui.TutorialScreen
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController, startDestination = HomeRoute) {

        // koinViewModel() scopes each ViewModel to its back stack entry, so it survives
        // rotation and is cleared when the screen is popped.
        composable<HomeRoute> {
            val viewModel = koinViewModel<HomeViewModel>()

            HomeScreen(
                viewModel = viewModel,
                onExerciseClick = { id -> navController.navigate(ExerciseRoute(id)) },
                onSettingsClick = { navController.navigate(SettingsRoute) },
                onGetStartedClick = { navController.navigate(TutorialRoute) },
                onCategoryClick = { viewModel.onCategoryClicked(it) }
            )
        }

        composable<ExerciseRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ExerciseRoute>()
            val viewModel = koinViewModel<ExerciseViewModel> { parametersOf(route.id) }

            ExerciseScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<SettingsRoute> {
            SettingsScreen(
                viewModel = koinViewModel<SettingsViewModel>(),
                onBackClick = { navController.popBackStack() }
            )
        }

        composable<TutorialRoute> {
            TutorialScreen(onBackClick = { navController.popBackStack() })
        }
    }
}
