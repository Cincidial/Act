package com.cincidialstudios.act.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.datetime.LocalDateTime

@Dao
interface Dao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: Exercise)

    @Query(""" 
        SELECT Routine.*, Tag.*
        FROM Routine
        LEFT JOIN RoutineExerciseMap ON RoutineExerciseMap.routineId = Routine.id
        LEFT JOIN Tag ON Tag.exerciseId = RoutineExerciseMap.exerciseId
    """)
    suspend fun getAllRoutinesWithExerciseTags() : Map<Routine, List<Tag>>

    data class GetAllExercisesWithTagsAndLastDateResult(
        val id: Int,
        val name: String,
        val tag: String?,
        val date: LocalDateTime?
    )
    @Query(""" 
        SELECT Exercise.id, Exercise.name, Tag.tag, Log.date
        FROM Exercise
        LEFT JOIN Tag ON Tag.exerciseId = Exercise.id
        LEFT JOIN Log ON Log.exerciseId = Exercise.id
    """)
    suspend fun getAllExercisesWithTagsAndLastDate() : List<GetAllExercisesWithTagsAndLastDateResult>
}