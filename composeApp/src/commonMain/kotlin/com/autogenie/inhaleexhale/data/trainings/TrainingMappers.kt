package com.autogenie.inhaleexhale.data.trainings

import com.autogenie.inhaleexhale.data.trainings.source.generator.GENERATED_TRAINING_ID_PREFIX
import com.autogenie.inhaleexhale.data.trainings.source.model.CategoryDto
import com.autogenie.inhaleexhale.data.trainings.source.model.StepDto
import com.autogenie.inhaleexhale.data.trainings.source.model.TrainingDto
import com.autogenie.inhaleexhale.domain.model.Category
import com.autogenie.inhaleexhale.domain.model.StepType
import com.autogenie.inhaleexhale.domain.model.Training
import com.autogenie.inhaleexhale.domain.model.TrainingStep

internal fun TrainingDto.toDomain(): Training = Training(
    id = id,
    name = name,
    summary = summary,
    category = category.toDomain(),
    description = description,
    cycles = cycles,
    steps = steps.map { it.toDomain() },
    isGenerated = id.startsWith(GENERATED_TRAINING_ID_PREFIX),
)

internal fun Training.toDto(): TrainingDto = TrainingDto(
    id = id,
    name = name,
    summary = summary,
    category = category.toDto(),
    description = description,
    cycles = cycles,
    steps = steps.map { StepDto(type = it.type.name.lowercase(), duration = it.duration) },
)

private fun StepDto.toDomain(): TrainingStep = TrainingStep(
    type = StepType.valueOf(type.uppercase()),
    duration = duration,
)

private fun CategoryDto.toDomain(): Category = when (this) {
    CategoryDto.Sleep -> Category.Sleep
    CategoryDto.StressRelief -> Category.StressRelief
    CategoryDto.Focus -> Category.Focus
    CategoryDto.Energy -> Category.Energy
    CategoryDto.QuickBreak -> Category.QuickBreak
}

private fun Category.toDto(): CategoryDto = when (this) {
    Category.Sleep -> CategoryDto.Sleep
    Category.StressRelief -> CategoryDto.StressRelief
    Category.Focus -> CategoryDto.Focus
    Category.Energy -> CategoryDto.Energy
    Category.QuickBreak -> CategoryDto.QuickBreak
}
