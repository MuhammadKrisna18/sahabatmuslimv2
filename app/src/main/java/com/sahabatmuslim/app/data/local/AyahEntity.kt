package com.sahabatmuslim.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ayahs",
    indices = [Index(value = ["surahNumber"])]
)
data class AyahEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val indonesianTranslation: String,
    val isBookmarked: Boolean = false
)
