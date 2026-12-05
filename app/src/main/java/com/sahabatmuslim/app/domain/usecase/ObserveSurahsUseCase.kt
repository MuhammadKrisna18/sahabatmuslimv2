package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.Surah
import com.sahabatmuslim.app.domain.repository.QuranRepository
import kotlinx.coroutines.flow.Flow

class ObserveSurahsUseCase(
    private val quranRepository: QuranRepository
) {
    operator fun invoke(query: String): Flow<List<Surah>> {
        return quranRepository.observeSurahs(query)
    }
}
