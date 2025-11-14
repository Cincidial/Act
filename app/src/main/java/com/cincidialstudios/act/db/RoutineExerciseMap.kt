package com.cincidialstudios.act.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.PrimaryKey

@Entity(foreignKeys = [
    ForeignKey(entity = Routine::class, parentColumns = ["id"], childColumns = ["routineId"], onDelete = CASCADE),
    ForeignKey(entity = Exercise::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = CASCADE)
])
data class RoutineExerciseMap (
    @PrimaryKey(autoGenerate = true) val id: Int,
    @ColumnInfo(index = true) val routineId: Int,
    @ColumnInfo(index = true) val exerciseId: Int,
)
