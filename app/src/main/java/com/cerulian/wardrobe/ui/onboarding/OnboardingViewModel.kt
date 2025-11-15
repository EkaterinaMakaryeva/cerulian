package com.cerulian.wardrobe.ui.onboarding

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cerulian.wardrobe.data.local.UserPreferencesRepository
import com.cerulian.wardrobe.data.local.UserProfileDao
import com.cerulian.wardrobe.data.model.BodyMeasurements
import com.cerulian.wardrobe.data.model.ClothingSizes
import com.cerulian.wardrobe.data.model.UserProfile
import com.cerulian.wardrobe.data.repository.ImageStorageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val measurements: BodyMeasurements = BodyMeasurements(),
    val sizes: ClothingSizes = ClothingSizes(),
    val bodyPhotoUri: Uri? = null,
    val bodyPhotoPath: String? = null,
    val blurFaceEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class OnboardingViewModel(
    private val userProfileDao: UserProfileDao,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val imageStorageRepository: ImageStorageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    // Measurements
    fun updateHeight(height: String) {
        val value = height.toIntOrNull() ?: 0
        _uiState.value = _uiState.value.copy(
            measurements = _uiState.value.measurements.copy(heightCm = value)
        )
    }

    fun updateBust(bust: String) {
        val value = bust.toIntOrNull() ?: 0
        _uiState.value = _uiState.value.copy(
            measurements = _uiState.value.measurements.copy(bustCm = value)
        )
    }

    fun updateWaist(waist: String) {
        val value = waist.toIntOrNull() ?: 0
        _uiState.value = _uiState.value.copy(
            measurements = _uiState.value.measurements.copy(waistCm = value)
        )
    }

    fun updateHips(hips: String) {
        val value = hips.toIntOrNull() ?: 0
        _uiState.value = _uiState.value.copy(
            measurements = _uiState.value.measurements.copy(hipsCm = value)
        )
    }

    // Body Photo
    fun setBodyPhotoUri(uri: Uri?) {
        _uiState.value = _uiState.value.copy(bodyPhotoUri = uri)
    }

    fun saveBodyPhoto(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val path = imageStorageRepository.saveBodyPhoto(
                    uri = uri,
                    blurFace = _uiState.value.blurFaceEnabled
                )
                _uiState.value = _uiState.value.copy(
                    bodyPhotoPath = path,
                    bodyPhotoUri = uri,
                    isLoading = false,
                    errorMessage = if (path == null) "Failed to save photo" else null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }

    // Sizes
    fun updateSizeUS(size: String) {
        _uiState.value = _uiState.value.copy(
            sizes = _uiState.value.sizes.copy(sizeUS = size)
        )
    }

    fun updateSizeUK(size: String) {
        _uiState.value = _uiState.value.copy(
            sizes = _uiState.value.sizes.copy(sizeUK = size)
        )
    }

    fun updateSizeEU(size: String) {
        _uiState.value = _uiState.value.copy(
            sizes = _uiState.value.sizes.copy(sizeEU = size)
        )
    }

    fun updateShoeSize(size: String) {
        _uiState.value = _uiState.value.copy(
            sizes = _uiState.value.sizes.copy(shoeSize = size)
        )
    }

    fun updateRingSize(size: String) {
        _uiState.value = _uiState.value.copy(
            sizes = _uiState.value.sizes.copy(ringSize = size)
        )
    }

    fun updateUnderwearSize(size: String) {
        _uiState.value = _uiState.value.copy(
            sizes = _uiState.value.sizes.copy(underwearSize = size)
        )
    }

    // Privacy
    fun setBlurFaceEnabled(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(blurFaceEnabled = enabled)
        viewModelScope.launch {
            userPreferencesRepository.setBlurFaceEnabled(enabled)
        }
    }

    // Complete onboarding
    fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            try {
                val state = _uiState.value
                val profile = UserProfile(
                    heightCm = state.measurements.heightCm.takeIf { it > 0 },
                    bustCm = state.measurements.bustCm.takeIf { it > 0 },
                    waistCm = state.measurements.waistCm.takeIf { it > 0 },
                    hipsCm = state.measurements.hipsCm.takeIf { it > 0 },
                    bodyPhotoPath = state.bodyPhotoPath,
                    sizeUS = state.sizes.sizeUS.takeIf { it.isNotBlank() },
                    sizeUK = state.sizes.sizeUK.takeIf { it.isNotBlank() },
                    sizeEU = state.sizes.sizeEU.takeIf { it.isNotBlank() },
                    shoeSize = state.sizes.shoeSize.takeIf { it.isNotBlank() },
                    ringSize = state.sizes.ringSize.takeIf { it.isNotBlank() },
                    underwearSize = state.sizes.underwearSize.takeIf { it.isNotBlank() },
                    blurFaceEnabled = state.blurFaceEnabled
                )

                userProfileDao.insertOrUpdateProfile(profile)
                userPreferencesRepository.setOnboardingCompleted(true)

                _uiState.value = _uiState.value.copy(isLoading = false)
                onComplete()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message
                )
            }
        }
    }
}
