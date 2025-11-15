package com.cerulian.cerulian.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.cerulian.cerulian.data.mapper.toDbParams
import com.cerulian.cerulian.data.mapper.toDomain
import com.cerulian.cerulian.database.CerulianDatabase
import com.cerulian.cerulian.domain.model.UserProfile
import com.cerulian.cerulian.domain.repository.UserProfileRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implementation of UserProfileRepository using SQLDelight
 * Handles data persistence and mapping between database and domain models
 */
class UserProfileRepositoryImpl(
    private val database: CerulianDatabase
) : UserProfileRepository {

    private val queries = database.userProfileQueries

    override fun getUserProfile(): Flow<UserProfile?> {
        return queries.selectUserProfile()
            .asFlow()
            .mapToOneOrNull(Dispatchers.IO)
            .map { it?.toDomain() }
    }

    override suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        val params = profile.toDbParams()
        queries.insertOrReplaceUserProfile(
            id = params.id,
            heightCm = params.heightCm,
            bustCm = params.bustCm,
            waistCm = params.waistCm,
            hipsCm = params.hipsCm,
            sizeUS = params.sizeUS,
            sizeUK = params.sizeUK,
            sizeEU = params.sizeEU,
            shoeSize = params.shoeSize,
            ringSize = params.ringSize,
            underwearSize = params.underwearSize,
            bodyPhotoPath = params.bodyPhotoPath,
            blurFaceEnabled = params.blurFaceEnabled,
            createdAt = params.createdAt,
            updatedAt = params.updatedAt
        )
    }

    override suspend fun updateUserProfile(update: (UserProfile) -> UserProfile) = withContext(Dispatchers.IO) {
        val currentProfile = queries.selectUserProfile()
            .executeAsOneOrNull()
            ?.toDomain()
            ?: UserProfile() // Create new if doesn't exist

        val updatedProfile = update(currentProfile)
        saveUserProfile(updatedProfile)
    }

    override suspend fun deleteUserProfile() = withContext(Dispatchers.IO) {
        queries.deleteUserProfile()
    }

    override suspend fun hasUserProfile(): Boolean = withContext(Dispatchers.IO) {
        queries.hasUserProfile().executeAsOne()
    }
}
