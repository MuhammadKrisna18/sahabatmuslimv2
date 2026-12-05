package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.repository.QuranRepository

class InitializeQuranUseCase(
    private val quranRepository: QuranRepository
) {
    suspend operator fun invoke() {
        quranRepository.ensureInitialized()
    }
}
