package com.autogenie.inhaleexhale.core.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector
import com.autogenie.inhaleexhale.domain.trainings.model.Category

val Category.label: String
    get() = when (this) {
        Category.Sleep -> "Sleep"
        Category.StressRelief -> "Stress Relief"
        Category.Focus -> "Focus"
        Category.Energy -> "Energy"
        Category.QuickBreak -> "Quick Break"
    }

val Category.icon: ImageVector
    get() = when (this) {
        Category.Sleep -> Icons.Default.Nightlight
        Category.StressRelief -> Icons.Default.Spa
        Category.Focus -> Icons.Default.SelfImprovement
        Category.Energy -> Icons.Default.Bolt
        Category.QuickBreak -> Icons.Default.Timer
    }
