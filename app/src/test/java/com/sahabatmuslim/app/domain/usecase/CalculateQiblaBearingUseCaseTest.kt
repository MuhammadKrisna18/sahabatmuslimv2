package com.sahabatmuslim.app.domain.usecase

import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateQiblaBearingUseCaseTest {

    @Test
    fun invoke_jakarta_returnsExpectedQiblaBearing() {
        val useCase = CalculateQiblaBearingUseCase()
        val bearing = useCase(latitude = -6.2088, longitude = 106.8456)
        assertTrue(bearing in 294f..296f)
    }
}
