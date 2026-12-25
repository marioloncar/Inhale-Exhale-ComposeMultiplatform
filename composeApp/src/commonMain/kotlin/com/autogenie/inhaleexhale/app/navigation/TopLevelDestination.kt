package com.autogenie.inhaleexhale.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Air
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.autogenie.inhaleexhale.feature.home.navigation.HomeRoute
import com.autogenie.inhaleexhale.feature.progress.navigation.ProgressRoute
import com.autogenie.inhaleexhale.feature.settings.navigation.SettingsRoute
import kotlin.reflect.KClass

/** The tabs in the bottom navigation bar. Every other screen opens full-screen on top of them. */
enum class TopLevelDestination(
    val route: Any,
    val routeClass: KClass<*>,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    Breathe(HomeRoute, HomeRoute::class, "Breathe", Icons.Filled.Air, Icons.Outlined.Air),
    Progress(ProgressRoute, ProgressRoute::class, "Progress", Icons.Filled.Insights, Icons.Outlined.Insights),
    Settings(SettingsRoute, SettingsRoute::class, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings),
}
