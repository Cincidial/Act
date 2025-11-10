package com.cincidialstudios.act.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time?.toLong()
    }
}

@Database(entities = [Exercise::class, Log::class, Note::class, Routine::class, RoutineExerciseMap::class, Tag::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): Dao

    companion object {
        private var INSTANCE: AppDatabase? = null

        fun getDb(context: Context): AppDatabase {
            if (this.INSTANCE == null) {
                synchronized(AppDatabase::class) {
                    this.INSTANCE = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "act.db"
                    ).build()
                }
            }

            return this.INSTANCE!!
        }
    }
}