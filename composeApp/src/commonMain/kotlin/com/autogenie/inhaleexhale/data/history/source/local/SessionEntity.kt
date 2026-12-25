package com.autogenie.inhaleexhale.data.history.source.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sessions",
    indices = [Index("completedAtEpochMs")],
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trainingId: String,
    /** Stored as well as the id, so history still reads well if a generated training is later evicted. */
    val trainingName: String,
    val completedAtEpochMs: Long,
    val durationSeconds: Int,
)
