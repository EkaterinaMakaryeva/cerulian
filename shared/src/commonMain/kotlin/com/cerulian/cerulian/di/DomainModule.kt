package com.cerulian.cerulian.di

import com.cerulian.cerulian.domain.usecase.*
import org.koin.dsl.module

/**
 * Domain layer Koin module
 * Provides use cases (business logic)
 */
fun domainModule() = module {
    // User Profile Use Cases
    factory { GetUserProfileUseCase(get()) }
    factory { SaveUserProfileUseCase(get()) }
    factory { UpdateBodyMeasurementsUseCase(get()) }
    factory { UpdateClothingSizesUseCase(get()) }

    // Image Use Cases
    factory { SaveBodyPhotoUseCase(get(), get(), get()) }

    // Preferences Use Cases
    factory { UpdateBlurFacePreferenceUseCase(get()) }

    // Onboarding Use Cases
    factory { CompleteOnboardingUseCase(get(), get()) }
}
