package com.autogenie.inhaleexhale.data.trainings.mapper

import com.autogenie.inhaleexhale.data.trainings.source.generator.GENERATED_TRAINING_ID_PREFIX
import com.autogenie.inhaleexhale.data.trainings.source.local.CUSTOM_TRAINING_ID_PREFIX
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.CategoryDto
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.StepDto
import com.autogenie.inhaleexhale.data.trainings.source.local.dto.TrainingDto
import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.StepType
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import com.autogenie.inhaleexhale.domain.trainings.model.TrainingStep

internal fun TrainingDto.toDomain(): Training = Training(
    id = id,
    name = name,
    summary = summary,
    category = category.toDomain(),
    description = description,
    cycles = cycles,
    steps = steps.map { it.toDomain() },
    isGenerated = id.startsWith(GENERATED_TRAINING_ID_PREFIX),
    isCustom = id.startsWith(CUSTOM_TRAINING_ID_PREFIX),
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
