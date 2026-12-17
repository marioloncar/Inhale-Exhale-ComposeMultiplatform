package com.autogenie.inhaleexhale.domain.trainings

import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import kotlinx.coroutines.flow.Flow

interface TrainingsRepository {

    /** Built-in trainings plus saved AI-generated ones (newest first). */
    fun trainings(): Flow<List<Training>>

    fun training(id: String): Flow<Training?>

    fun categories(): Flow<List<Category>>

    /**
     * Creates a training for the described mood. New AI-generated trainings are saved and
     * appear in [trainings]. Returns null if no generator could produce one.
     */
    suspend fun generateTraining(mood: String): GeneratedExercise?
}
