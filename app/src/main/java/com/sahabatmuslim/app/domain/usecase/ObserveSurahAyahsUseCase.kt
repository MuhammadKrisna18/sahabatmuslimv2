package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.Ayah
import com.sahabatmuslim.app.domain.repository.QuranRepository
import kotlinx.coroutines.flow.Flow

class ObserveSurahAyahsUseCase(
    private val quranRepository: QuranRepository
) {
    operator fun invoke(surahNumber: Int): Flow<List<Ayah>> {
        return quranRepository.observeSurahAyahs(surahNumber)
    }
}
