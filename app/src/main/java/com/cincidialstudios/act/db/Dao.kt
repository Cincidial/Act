package com.cincidialstudios.act.db

import androidx.room.Dao
import androidx.room.Query

@Dao
interface Dao {
    @Query(""" 
        SELECT DISTINCT Routine.*, Tag.*
        FROM Routine
        LEFT JOIN RoutineExerciseMap ON RoutineExerciseMap.routineId = Routine.id
        LEFT JOIN Tag ON Tag.exerciseId = RoutineExerciseMap.exerciseId
    """)
    fun getAllRoutinesWithExerciseTags() : Map<Routine, List<Tag>>
}