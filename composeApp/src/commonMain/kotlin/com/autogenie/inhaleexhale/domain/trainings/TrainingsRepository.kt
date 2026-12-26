package com.autogenie.inhaleexhale.domain.trainings

import com.autogenie.inhaleexhale.domain.trainings.model.Category
import com.autogenie.inhaleexhale.domain.trainings.model.GeneratedExercise
import com.autogenie.inhaleexhale.domain.trainings.model.Training
import kotlinx.coroutines.flow.Flow

interface TrainingsRepository {

    /** The user's own exercises, then saved AI-generated ones (newest first), then built-in ones. */
    fun trainings(): Flow<List<Training>>

    fun training(id: String): Flow<Training?>

    fun categories(): Flow<List<Category>>

    /**
     * Creates a training for the described mood. New AI-generated trainings are saved and
     * appear in [trainings]. Returns null if no generator could produce one.
     */
    suspend fun generateTraining(mood: String): GeneratedExercise?

    /**
     * Saves an exercise the user built. A blank [Training.id] creates a new exercise;
     * an existing id replaces it. Returns the saved exercise's id.
     */
    suspend fun saveCustomTraining(training: Training): String

    suspend fun deleteCustomTraining(id: String)

    /**
     * Downloads the latest exercise catalog. On any failure the current one (cached or bundled)
     * stays in use. Returns true if the catalog is now up to date.
     */
    suspend fun refreshCatalog(): Boolean
}
