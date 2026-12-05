package com.sahabatmuslim.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT COUNT(*) FROM surahs")
    suspend fun getSurahCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSurahs(surahs: List<SurahEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<AyahEntity>)

    @Transaction
    suspend fun insertFullQuran(surahs: List<SurahEntity>, ayahs: List<AyahEntity>) {
        insertSurahs(surahs)
        insertAyahs(ayahs)
    }

    @Query(
        "SELECT * FROM surahs WHERE :query = '' OR name LIKE '%' || :query || '%' OR translationName LIKE '%' || :query || '%' ORDER BY number ASC"
    )
    fun observeSurahs(query: String): Flow<List<SurahEntity>>

    @Query("SELECT * FROM ayahs WHERE surahNumber = :surahNumber ORDER BY ayahNumber ASC")
    fun observeAyahsBySurah(surahNumber: Int): Flow<List<AyahEntity>>

    @Query("SELECT * FROM ayahs WHERE isBookmarked = 1 ORDER BY surahNumber ASC, ayahNumber ASC")
    fun observeBookmarkedAyahs(): Flow<List<AyahEntity>>

    @Query(
        "UPDATE ayahs SET isBookmarked = NOT isBookmarked WHERE surahNumber = :surahNumber AND ayahNumber = :ayahNumber"
    )
    suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int)
}
