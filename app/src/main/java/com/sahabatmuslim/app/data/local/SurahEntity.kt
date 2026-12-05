package com.sahabatmuslim.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "surahs")
data class SurahEntity(
    @PrimaryKey
    val number: Int,
    val name: String,
    val arabicName: String,
    val translationName: String,
    val revelationType: String,
    val ayahCount: Int
)
