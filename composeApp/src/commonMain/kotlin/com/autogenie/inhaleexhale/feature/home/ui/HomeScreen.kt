package com.autogenie.inhaleexhale.feature.home.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autogenie.inhaleexhale.core.ui.component.AmbientBackground
import com.autogenie.inhaleexhale.core.ui.component.BreathWave
import com.autogenie.inhaleexhale.core.ui.util.toColor
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import com.autogenie.inhaleexhale.feature.home.HomeViewModel
import com.autogenie.inhaleexhale.feature.home.model.durationLabel
import com.autogenie.inhaleexhale.feature.home.model.icon
import com.autogenie.inhaleexhale.feature.home.model.label
import com.autogenie.inhaleexhale.feature.home.model.rhythm

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onExerciseClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    onGetStartedClick: () -> Unit,
    onCategoryClick: (Category) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.generatedExerciseId) {
        uiState.generatedExerciseId?.let { id ->
            viewModel.onGeneratedExerciseOpened()
            onExerciseClick(id)
        }
    }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val primaryColor = uiState.trainings.firstOrNull()?.color?.toColor()
        ?: MaterialTheme.colorScheme.primary

    Box(modifier = Modifier.fillMaxSize()) {
        AmbientBackground(primaryColor = primaryColor)

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = Color.Transparent,
            topBar = {
                MinimalFloatingTopBar(
                    title = "Inhale - Exhale",
                    onSettingsClick = onSettingsClick,
                    scrollBehavior = scrollBehavior
                )
            }
        ) { paddingValues ->
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding() + 16.dp,
                    bottom = 32.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxSize()
            ) {

                item(span = { GridItemSpan(2) }) {
                    AiMoodPrompt(
                        primaryColor = primaryColor,
                        isGenerating = uiState.isGenerating,
                        message = uiState.generationMessage,
                        onGenerate = viewModel::onGenerateExercise,
                    )
                }

                item(span = { GridItemSpan(2) }) {
                    FloatingGetStartedAction(
                        primaryColor = primaryColor,
                        onClick = onGetStartedClick
                    )
                }

                item(span = { GridItemSpan(2) }) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        MoodGoalSelectionRow(
                            categories = uiState.moodCategories,
                            selectedCategory = uiState.selectedCategory,
                            onCategoryClick = onCategoryClick
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        SectionTitle(title = "Breathing Flow")
                    }
                }

                items(uiState.trainings) { training ->
                    val index = uiState.trainings.indexOf(training)
                    val isLeftColumn = index % 2 == 0

                    Box(
                        modifier = Modifier.padding(
                            start = if (isLeftColumn) 20.dp else 8.dp,
                            end = if (isLeftColumn) 8.dp else 20.dp
                        )
                    ) {
                        FlowExerciseCard(
                            training = training.training,
                            color = training.color.toColor(),
                            onClick = { onExerciseClick(training.training.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GoalChip(
    category: Category,
    isSelected: Boolean,
    onClick: (Category) -> Unit
) {
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = if (isSelected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .clickable { onClick(category) }
            .background(
                color = backgroundColor,
                shape = CircleShape
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = category.icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = contentColor
        )
        Text(
            text = category.label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Medium,
            color = contentColor
        )
    }
}

@Composable
fun MoodGoalSelectionRow(
    categories: List<Category>,
    selectedCategory: Category?,
    onCategoryClick: (Category) -> Unit
) {
    SectionTitle(title = "Breathe for Your Mood")

    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(modifier = Modifier.width(16.dp))

        categories.forEach { category ->
            val isSelected = category == selectedCategory
            GoalChip(
                category = category,
                isSelected = isSelected,
                onClick = onCategoryClick
            )
        }

        Spacer(modifier = Modifier.width(16.dp))
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun MinimalFloatingTopBar(
    title: String,
    onSettingsClick: () -> Unit,
    scrollBehavior: TopAppBarScrollBehavior
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        },
        actions = {
            IconButton(onClick = onSettingsClick) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.Transparent,
            scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
        ),
        scrollBehavior = scrollBehavior
    )
}

@Composable
fun FloatingGetStartedAction(primaryColor: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .clickable { onClick() }
            .graphicsLayer {
                shadowElevation = 8f
                shape = RoundedCornerShape(24.dp)
                clip = true
            },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.95f),
                            primaryColor.copy(alpha = 0.7f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Book,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Breathing Tutorial & Guide",
                        color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Learn the basics and how to use the app.",
                        color = Color.White.copy(alpha = 0.8f),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun FlowExerciseCard(
    training: Training,
    color: Color,
    onClick: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(color, color.copy(alpha = 0.62f), color.copy(alpha = 0.38f)),
        start = Offset.Zero,
        end = Offset(0f, Float.POSITIVE_INFINITY),
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(28.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
        ) {
            // Soft light in the corner gives the flat gradient some depth.
            Box(
                modifier = Modifier
                    .size(160.dp)
                    .offset(x = 70.dp, y = (-60).dp)
                    .align(Alignment.TopEnd)
                    .background(
                        Brush.radialGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)),
                        CircleShape
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (training.isGenerated) Icons.Default.AutoAwesome else training.category.icon,
                        contentDescription = if (training.isGenerated) "Created by AI" else training.category.label,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = training.durationLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.22f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                // The exercise's rhythm, drawn as a wave that runs edge to edge.
                BreathWave(
                    steps = training.steps,
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                )

                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = training.rhythm,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = training.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = training.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier.padding(horizontal = 24.dp, vertical = 8.dp)
    )
}
