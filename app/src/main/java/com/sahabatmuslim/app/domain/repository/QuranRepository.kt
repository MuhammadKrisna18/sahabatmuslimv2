package com.sahabatmuslim.app.domain.repository

import com.sahabatmuslim.app.domain.model.Ayah
import com.sahabatmuslim.app.domain.model.Surah
import kotlinx.coroutines.flow.Flow

interface QuranRepository {
    suspend fun ensureInitialized()
    fun observeSurahs(query: String): Flow<List<Surah>>
    fun observeSurahAyahs(surahNumber: Int): Flow<List<Ayah>>
    fun observeBookmarkedAyahs(): Flow<List<Ayah>>
    suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int)
}
