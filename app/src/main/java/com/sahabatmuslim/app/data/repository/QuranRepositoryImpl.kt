package com.sahabatmuslim.app.data.repository

import com.sahabatmuslim.app.data.local.QuranDao
import com.sahabatmuslim.app.data.local.toDomain
import com.sahabatmuslim.app.data.quran.QuranAssetParser
import com.sahabatmuslim.app.domain.model.Ayah
import com.sahabatmuslim.app.domain.model.Surah
import com.sahabatmuslim.app.domain.repository.QuranRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class QuranRepositoryImpl(
    private val quranDao: QuranDao,
    private val assetParser: QuranAssetParser
) : QuranRepository {

    private val initMutex = Mutex()

    override suspend fun ensureInitialized() {
        initMutex.withLock {
            withContext(Dispatchers.IO) {
                if (quranDao.getSurahCount() == 0) {
                    val parsed = assetParser.parse()
                    quranDao.insertFullQuran(parsed.surahs, parsed.ayahs)
                }
            }
        }
    }

    override fun observeSurahs(query: String): Flow<List<Surah>> {
        return quranDao.observeSurahs(query.trim()).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeSurahAyahs(surahNumber: Int): Flow<List<Ayah>> {
        return quranDao.observeAyahsBySurah(surahNumber).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeBookmarkedAyahs(): Flow<List<Ayah>> {
        return quranDao.observeBookmarkedAyahs().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun toggleBookmark(surahNumber: Int, ayahNumber: Int) {
        quranDao.toggleBookmark(surahNumber, ayahNumber)
    }
}
