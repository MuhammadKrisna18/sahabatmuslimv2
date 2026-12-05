package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.repository.QuranRepository

class ToggleAyahBookmarkUseCase(
    private val quranRepository: QuranRepository
) {
    suspend operator fun invoke(surahNumber: Int, ayahNumber: Int) {
        quranRepository.toggleBookmark(surahNumber, ayahNumber)
    }
}
