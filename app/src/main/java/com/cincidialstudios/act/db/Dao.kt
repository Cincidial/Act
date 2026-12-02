package com.cincidialstudios.act.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.datetime.LocalDateTime

@Dao
interface Dao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutine(routine: Routine)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExercise(exercise: Exercise)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTag(tag: Tag)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: Log)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoutineExerciseMapping(mapping: RoutineExerciseMap)

    @Update
    suspend fun updateRoutine(routine: Routine)

    @Update
    suspend fun updateExercise(exercise: Exercise)

    @Update
    suspend fun updateNote(note: Note)

    @Update
    suspend fun updateTag(tag: Tag)

    @Update
    suspend fun updateLog(log: Log)

    @Delete
    suspend fun deleteRoutine(routine: Routine)

    @Delete
    suspend fun deleteExercise(exercise: Exercise)

    @Delete
    suspend fun deleteNote(note: Note)

    @Delete
    suspend fun deleteTag(tag: Tag)

    @Delete
    suspend fun deleteLog(log: Log)

    @Query("DELETE FROM RoutineExerciseMap WHERE routineId = :routineId AND exerciseId = :exerciseId")
    suspend fun deleteRoutineExerciseMapping(routineId: Int, exerciseId: Int)

    @Query("SELECT DISTINCT Tag.tag FROM Tag")
    suspend fun getAllTags() : List<String>

    @Query(""" 
        SELECT Routine.*, Tag.*
        FROM Routine
        LEFT JOIN RoutineExerciseMap ON RoutineExerciseMap.routineId = Routine.id
        LEFT JOIN Tag ON Tag.exerciseId = RoutineExerciseMap.exerciseId
    """)
    suspend fun getAllRoutinesWithExerciseTags() : Map<Routine, List<Tag>>

    @Query(""" 
        SELECT Routine.*
        FROM Routine
        WHERE Routine.id = :id
    """)
    suspend fun getRoutine(id: Int) : Routine

    data class GetRoutineExercisesResult(
        val mappingId: Int,
        val exerciseId: Int,
        val name: String,
        val date: LocalDateTime?,
        val note: String?,
        val sets: Int?,
        val reps: Int?,
        val weight: Float?,
        val seconds: Int?,
        val tag: String?
    )
    @Query(""" 
        SELECT RoutineExerciseMap.id AS mappingId,
            Exercise.id AS exerciseId,
            Exercise.name,
            Log.date,
            Log.note,
            Log.sets,
            Log.reps,
            Log.weight,
            Log.seconds,
            Tag.tag
        FROM RoutineExerciseMap
        INNER JOIN Exercise ON Exercise.id = RoutineExerciseMap.exerciseId
        LEFT JOIN Tag ON Tag.exerciseId = RoutineExerciseMap.exerciseId
        LEFT JOIN 
        (
            SELECT Log.exerciseId, MAX(Log.id) AS logId
            FROM RoutineExerciseMap
            INNER JOIN Log ON Log.exerciseId = RoutineExerciseMap.exerciseId
            WHERE RoutineExerciseMap.routineId = :id
            GROUP BY Log.exerciseId
        ) AS LatestLog ON LatestLog.exerciseId = Exercise.id
        LEFT JOIN Log ON Log.id = LatestLog.logId
        WHERE RoutineExerciseMap.routineId = :id
    """)
    suspend fun getRoutineExercises(id: Int) : List<GetRoutineExercisesResult>

    data class GetAllExercisesWithTagsAndLastDateResult(
        val id: Int,
        val name: String,
        val tag: String?,
        val date: LocalDateTime?
    )
    @Query(""" 
        SELECT Exercise.id, Exercise.name, Tag.tag, MAX(Log.date) AS date
        FROM Exercise
        LEFT JOIN Tag ON Tag.exerciseId = Exercise.id
        LEFT JOIN Log ON Log.exerciseId = Exercise.id
        GROUP BY Exercise.id, Exercise.name, Tag.tag
    """)
    suspend fun getAllExercisesWithTagsAndLastDate() : List<GetAllExercisesWithTagsAndLastDateResult>

    @Query(""" 
        SELECT Exercise.*
        FROM Exercise
        WHERE Exercise.id = :id
    """)
    suspend fun getExercise(id: Int) : Exercise

    @Query(""" 
        SELECT Tag.*
        FROM Tag
        WHERE Tag.exerciseId = :exerciseId
    """)
    suspend fun getExerciseTags(exerciseId: Int) : List<Tag>

    @Query(""" 
        SELECT Log.*
        FROM Log
        WHERE Log.exerciseId = :exerciseId
        ORDER BY Log.date DESC
    """)
    suspend fun getExerciseLogs(exerciseId: Int) : List<Log>

    @Query("DELETE FROM Log WHERE exerciseId = :exerciseId")
    suspend fun deleteExerciseLogs(exerciseId: Int)

    @Query(""" 
        SELECT Note.*
        FROM Note
        WHERE Note.exerciseId = :exerciseId
    """)
    suspend fun getExerciseNotes(exerciseId: Int) : List<Note>
}