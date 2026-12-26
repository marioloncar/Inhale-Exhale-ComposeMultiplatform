package com.autogenie.inhaleexhale.feature.builder.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.autogenie.inhaleexhale.core.ui.component.AmbientBackground
import com.autogenie.inhaleexhale.core.ui.component.BreathWave
import com.autogenie.inhaleexhale.core.ui.model.icon
import com.autogenie.inhaleexhale.core.ui.model.label
import com.autogenie.inhaleexhale.core.ui.util.toColor
import com.autogenie.inhaleexhale.domain.trainings.CustomExercise
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.feature.builder.BuilderPhase
import com.autogenie.inhaleexhale.feature.builder.BuilderPreset
import com.autogenie.inhaleexhale.feature.builder.BuilderUiState
import com.autogenie.inhaleexhale.feature.builder.BuilderViewModel

@Composable
fun BuilderScreen(
    viewModel: BuilderViewModel,
    onBackClick: () -> Unit,
    onSaved: (String) -> Unit,
    onDeleted: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.savedExerciseId) { uiState.savedExerciseId?.let(onSaved) }
    LaunchedEffect(uiState.isDeleted) { if (uiState.isDeleted) onDeleted() }

    BuilderContent(
        state = uiState,
        onBackClick = onBackClick,
        onNameChanged = viewModel::onNameChanged,
        onCategorySelected = viewModel::onCategorySelected,
        onSecondsChanged = viewModel::onSecondsChanged,
        onCyclesChanged = viewModel::onCyclesChanged,
        onPresetSelected = viewModel::onPresetSelected,
        onSave = viewModel::onSave,
        onDelete = viewModel::onDelete,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BuilderContent(
    state: BuilderUiState,
    onBackClick: () -> Unit,
    onNameChanged: (String) -> Unit,
    onCategorySelected: (Category) -> Unit,
    onSecondsChanged: (BuilderPhase, Int) -> Unit,
    onCyclesChanged: (Int) -> Unit,
    onPresetSelected: (BuilderPreset) -> Unit,
    onSave: () -> Unit,
    onDelete: () -> Unit,
) {
    val color = state.color.toColor()
    val training = state.training
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete \"${training.name}\"?") },
            text = { Text("Your session history is kept.") },
            confirmButton = {
                TextButton(onClick = { confirmDelete = false; onDelete() }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("Cancel") }
            },
        )
    }

    Box(Modifier.fillMaxSize()) {
        AmbientBackground(primaryColor = color)

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { Text(if (state.isEditing) "Edit exercise" else "New exercise") },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        if (state.isEditing) {
                            IconButton(onClick = { confirmDelete = true }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete exercise")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                )
            },
            bottomBar = {
                Button(
                    onClick = onSave,
                    enabled = state.isLoaded,
                    colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                        .height(56.dp),
                ) {
                    Text("Save & breathe", style = MaterialTheme.typography.titleMedium)
                }
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
            ) {
                PreviewCard(state, color, Modifier.padding(horizontal = 20.dp))

                Spacer(Modifier.height(24.dp))
                SectionLabel("Start from")
                ChipRow {
                    BuilderPreset.entries.forEach { preset ->
                        val selected = BuilderPhase.entries.map { state.seconds.getValue(it) } == preset.seconds
                        BuilderChip(preset.label, selected, color, onClick = { onPresetSelected(preset) })
                    }
                }

                Spacer(Modifier.height(24.dp))
                SectionLabel("Rhythm")
                Column(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
                        .padding(vertical = 4.dp),
                ) {
                    BuilderPhase.entries.forEach { phase ->
                        val seconds = state.seconds.getValue(phase)
                        Stepper(
                            label = phase.label,
                            value = seconds,
                            valueLabel = if (seconds == 0) "Skip" else "$seconds s",
                            range = phase.range,
                            color = color,
                            onValueChange = { onSecondsChanged(phase, it) },
                        )
                    }
                    Stepper(
                        label = "Cycles",
                        value = state.cycles,
                        valueLabel = "× ${state.cycles}",
                        range = CustomExercise.CYCLES,
                        color = color,
                        onValueChange = onCyclesChanged,
                    )
                }

                Spacer(Modifier.height(24.dp))
                SectionLabel("Details")
                OutlinedTextField(
                    value = state.name,
                    onValueChange = onNameChanged,
                    placeholder = { Text(CustomExercise.DEFAULT_NAME) },
                    label = { Text("Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = color,
                        focusedLabelColor = color,
                        cursorColor = color,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(12.dp))
                ChipRow {
                    Category.entries.forEach { category ->
                        BuilderChip(
                            text = category.label,
                            selected = category == state.category,
                            color = color,
                            onClick = { onCategorySelected(category) },
                            leading = {
                                Icon(category.icon, contentDescription = null, modifier = Modifier.size(18.dp))
                            },
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

/** Live preview styled like the exercise cards on Home. */
@Composable
private fun PreviewCard(state: BuilderUiState, color: Color, modifier: Modifier = Modifier) {
    val training = state.training
    val minutes = training.totalSeconds / 60
    val seconds = training.totalSeconds % 60
    val duration = if (minutes == 0) "$seconds s" else if (seconds == 0) "$minutes min" else "$minutes min $seconds s"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.55f))))
            .padding(20.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = training.name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = duration,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.22f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        BreathWave(
            steps = training.steps,
            color = Color.White,
            strokeWidth = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .semantics { contentDescription = "Breathing rhythm: ${training.description}" },
        )
        Spacer(Modifier.height(12.dp))
        Text(training.summary, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
    }
}

@Composable
private fun Stepper(
    label: String,
    value: Int,
    valueLabel: String,
    range: IntRange,
    color: Color,
    onValueChange: (Int) -> Unit,
) {
    val buttonColors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = color.copy(alpha = 0.15f),
        contentColor = color,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        FilledTonalIconButton(
            onClick = { onValueChange(value - 1) },
            enabled = value > range.first,
            colors = buttonColors,
        ) {
            Icon(Icons.Default.Remove, contentDescription = "Less $label")
        }
        Text(
            text = valueLabel,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (value == 0) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.widthIn(min = 56.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        FilledTonalIconButton(
            onClick = { onValueChange(value + 1) },
            enabled = value < range.last,
            colors = buttonColors,
        ) {
            Icon(Icons.Default.Add, contentDescription = "More $label")
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 24.dp, bottom = 8.dp),
    )
}

@Composable
private fun ChipRow(content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Spacer(Modifier.width(12.dp))
        content()
        Spacer(Modifier.width(12.dp))
    }
}

@Composable
private fun BuilderChip(
    text: String,
    selected: Boolean,
    color: Color,
    onClick: () -> Unit,
    leading: (@Composable () -> Unit)? = null,
) {
    val contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) color else MaterialTheme.colorScheme.surface.copy(alpha = 0.7f))
            .border(1.dp, if (selected) color else color.copy(alpha = 0.3f), CircleShape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (leading != null) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalContentColor provides contentColor,
                content = leading,
            )
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = contentColor)
    }
}
