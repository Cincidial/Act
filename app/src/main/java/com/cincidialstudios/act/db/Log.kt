package com.cincidialstudios.act.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity
data class Log (
    @PrimaryKey(autoGenerate = true) val id: Int,
    @ColumnInfo val exerciseId: Int,
    @ColumnInfo val date: Date,
    @ColumnInfo val sets: Int,
    @ColumnInfo val reps: Int,
    @ColumnInfo val weight: Float,
    @ColumnInfo val seconds: Int,
    @ColumnInfo val note: String,
)