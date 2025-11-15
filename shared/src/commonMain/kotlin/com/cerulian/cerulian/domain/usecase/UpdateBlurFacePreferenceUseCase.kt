package com.cerulian.cerulian.domain.usecase

import com.cerulian.cerulian.domain.repository.PreferencesRepository

/**
 * Use case for updating face blur preference
 *
 * Single Responsibility: Update blur face setting
 */
class UpdateBlurFacePreferenceUseCase(
    private val preferencesRepository: PreferencesRepository
) {
    suspend operator fun invoke(enabled: Boolean): Result<Unit> = runCatching {
        preferencesRepository.setBlurFaceEnabled(enabled)
    }
}
