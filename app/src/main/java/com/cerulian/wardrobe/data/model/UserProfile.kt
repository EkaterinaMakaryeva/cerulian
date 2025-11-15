package com.cerulian.wardrobe.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1, // Single user profile
    val heightCm: Int? = null,
    val bustCm: Int? = null,
    val waistCm: Int? = null,
    val hipsCm: Int? = null,
    val bodyPhotoPath: String? = null,
    val sizeUS: String? = null,
    val sizeUK: String? = null,
    val sizeEU: String? = null,
    val shoeSize: String? = null,
    val ringSize: String? = null,
    val underwearSize: String? = null,
    val blurFaceEnabled: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class BodyMeasurements(
    val heightCm: Int = 0,
    val bustCm: Int = 0,
    val waistCm: Int = 0,
    val hipsCm: Int = 0
)

data class ClothingSizes(
    val sizeUS: String = "",
    val sizeUK: String = "",
    val sizeEU: String = "",
    val shoeSize: String = "",
    val ringSize: String = "",
    val underwearSize: String = ""
)
