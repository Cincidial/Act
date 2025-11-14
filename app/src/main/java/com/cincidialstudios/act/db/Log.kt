package com.cincidialstudios.act.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(foreignKeys = [
    ForeignKey(entity = Exercise::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = CASCADE)
])
data class Log (
    @PrimaryKey(autoGenerate = true) val id: Int,
    @ColumnInfo(index = true) val exerciseId: Int,
    @ColumnInfo val date: LocalDateTime,
    @ColumnInfo val sets: Int,
    @ColumnInfo val reps: Int,
    @ColumnInfo val weight: Float,
    @ColumnInfo val seconds: Int,
    @ColumnInfo val note: String,
)