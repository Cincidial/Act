package com.cincidialstudios.act.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.Companion.CASCADE
import androidx.room.PrimaryKey

@Entity(foreignKeys = [
    ForeignKey(entity = Exercise::class, parentColumns = ["id"], childColumns = ["exerciseId"], onDelete = CASCADE)
])
data class Tag (
    @PrimaryKey(autoGenerate = true) val id: Int,
    @ColumnInfo(index = true) val exerciseId: Int,
    @ColumnInfo val tag: String,
)