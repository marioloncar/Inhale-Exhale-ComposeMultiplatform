package com.autogenie.inhaleexhale.app

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.autogenie.inhaleexhale.feature.exercise.ExerciseViewModel
import com.autogenie.inhaleexhale.feature.exercise.ui.ExerciseScreen
import com.autogenie.inhaleexhale.feature.home.HomeViewModel
import com.autogenie.inhaleexhale.feature.home.ui.HomeScreen
import com.autogenie.inhaleexhale.feature.settings.SettingsViewModel
import com.autogenie.inhaleexhale.feature.settings.ui.SettingsScreen
import com.autogenie.inhaleexhale.feature.splash.SplashScreen
import com.autogenie.inhaleexhale.feature.tutorial.ui.TutorialScreen
import com.autogenie.inhaleexhale.ui.theme.AppTheme
import kotlinx.serialization.Serializable
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Serializable
data object HomeRoute

@Serializable
data class ExerciseRoute(val id: String)

@Serializable
data object SettingsRoute

@Serializable
data object TutorialRoute

@Composable
fun App() {
    var showSplash by rememberSaveable { mutableStateOf(true) }

    AppTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Crossfade(targetState = showSplash, animationSpec = tween(500)) { isSplash ->
                if (isSplash) {
                    SplashScreen(onFinished = { showSplash = false })
                } else {
                    AppNavigation()
                }
            }
        }
    }
}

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
