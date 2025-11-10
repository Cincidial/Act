package com.cincidialstudios.act.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class RoutineExerciseMap (
    @PrimaryKey(autoGenerate = true) val id: Int,
    @ColumnInfo val routineId: Int,
    @ColumnInfo val exerciseId: Int,
)
