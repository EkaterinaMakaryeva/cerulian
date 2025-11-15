package com.cerulian.cerulian.domain.usecase

import com.cerulian.cerulian.domain.model.BodyMeasurements
import com.cerulian.cerulian.domain.model.UserProfile
import com.cerulian.cerulian.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertEquals

/**
 * Unit tests for UpdateBodyMeasurementsUseCase
 * Demonstrates testing pattern for use cases
 */
class UpdateBodyMeasurementsUseCaseTest {

    private lateinit var fakeRepository: FakeUserProfileRepository
    private lateinit var useCase: UpdateBodyMeasurementsUseCase

    @BeforeTest
    fun setup() {
        fakeRepository = FakeUserProfileRepository()
        useCase = UpdateBodyMeasurementsUseCase(fakeRepository)
    }

    @Test
    fun `updating valid measurements succeeds`() = runTest {
        // Given
        val measurements = BodyMeasurements(
            heightCm = 170,
            bustCm = 90,
            waistCm = 70,
            hipsCm = 95
        )

        // When
        val result = useCase(measurements)

        // Then
        assertTrue(result.isSuccess, "Update should succeed")
        assertTrue(fakeRepository.updateCalled, "Repository update should be called")
    }

    @Test
    fun `updating measurements without height fails`() = runTest {
        // Given
        val invalidMeasurements = BodyMeasurements(
            heightCm = null, // Invalid: height is required
            bustCm = 90,
            waistCm = 70,
            hipsCm = 95
        )

        // When
        val result = useCase(invalidMeasurements)

        // Then
        assertTrue(result.isFailure, "Update should fail for invalid measurements")
    }

    @Test
    fun `updating measurements with zero height fails`() = runTest {
        // Given
        val invalidMeasurements = BodyMeasurements(
            heightCm = 0, // Invalid: height must be positive
            bustCm = 90
        )

        // When
        val result = useCase(invalidMeasurements)

        // Then
        assertTrue(result.isFailure, "Update should fail for zero height")
    }

    @Test
    fun `updating measurements updates timestamp`() = runTest {
        // Given
        val measurements = BodyMeasurements(heightCm = 170)
        val initialProfile = UserProfile(updatedAt = 1000L)
        fakeRepository.profile = initialProfile

        // When
        useCase(measurements)

        // Then
        val updatedProfile = fakeRepository.updatedProfile
        assertTrue(
            updatedProfile.updatedAt > initialProfile.updatedAt,
            "Timestamp should be updated"
        )
        assertEquals(measurements, updatedProfile.measurements)
    }
}

/**
 * Fake repository for testing
 * Implements repository interface without actual database
 */
class FakeUserProfileRepository : UserProfileRepository {
    var profile = UserProfile()
    var updatedProfile = UserProfile()
    var updateCalled = false

    override fun getUserProfile() = flowOf(profile)

    override suspend fun saveUserProfile(profile: UserProfile) {
        this.profile = profile
    }

    override suspend fun updateUserProfile(update: (UserProfile) -> UserProfile) {
        updateCalled = true
        updatedProfile = update(profile)
        profile = updatedProfile
    }

    override suspend fun deleteUserProfile() {
        profile = UserProfile()
    }

    override suspend fun hasUserProfile(): Boolean = true
}
