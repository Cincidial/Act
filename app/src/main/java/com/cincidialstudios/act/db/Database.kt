package com.cincidialstudios.act.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.concurrent.Volatile

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): LocalDateTime? {
        return value?.let { Instant.fromEpochMilliseconds(it).toLocalDateTime(TimeZone.UTC) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime?): Long? {
        return date?.toInstant(TimeZone.UTC)?.toEpochMilliseconds()
    }
}

@Database(entities = [Exercise::class, Log::class, Note::class, Routine::class, RoutineExerciseMap::class, Tag::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): Dao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun buildDb(context: Context) {
            if (this.INSTANCE == null) {
                synchronized(AppDatabase::class) {
                    this.INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "act.db"
                    ).build()
                }
            }
        }

        fun getDao(): Dao {
            return INSTANCE!!.dao()
        }
    }
}