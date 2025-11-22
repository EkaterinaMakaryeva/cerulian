package com.cerulian.cerulian.di

import com.cerulian.cerulian.presentation.onboarding.OnboardingViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

/**
 * Presentation layer Koin module
 * Provides ViewModels for UI layer
 */
fun presentationModule() = module {
    viewModel {
        OnboardingViewModel(
            updateBodyMeasurementsUseCase = get(),
            updateClothingSizesUseCase = get(),
            saveBodyPhotoUseCase = get(),
            updateBlurFacePreferenceUseCase = get(),
            completeOnboardingUseCase = get()
        )
    }
}
