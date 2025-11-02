package com.cincidialstudios.act.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Note (
    @PrimaryKey val id: Int,
    @ColumnInfo val exerciseId: Int,
    @ColumnInfo val note: String,
)