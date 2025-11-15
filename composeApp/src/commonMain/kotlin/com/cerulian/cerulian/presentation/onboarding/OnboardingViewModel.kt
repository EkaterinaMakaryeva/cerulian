package com.cerulian.cerulian.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cerulian.cerulian.domain.model.BodyMeasurements
import com.cerulian.cerulian.domain.model.ClothingSizes
import com.cerulian.cerulian.domain.usecase.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the onboarding flow
 * Manages UI state and coordinates business logic through use cases
 *
 * Follows MVVM pattern and Single Responsibility Principle
 */
class OnboardingViewModel(
    private val updateBodyMeasurementsUseCase: UpdateBodyMeasurementsUseCase,
    private val updateClothingSizesUseCase: UpdateClothingSizesUseCase,
    private val saveBodyPhotoUseCase: SaveBodyPhotoUseCase,
    private val updateBlurFacePreferenceUseCase: UpdateBlurFacePreferenceUseCase,
    private val completeOnboardingUseCase: CompleteOnboardingUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    // Measurements
    fun updateHeight(height: Int?) {
        _uiState.update { it.copy(
            measurements = it.measurements.copy(heightCm = height)
        )}
    }

    fun updateBust(bust: Int?) {
        _uiState.update { it.copy(
            measurements = it.measurements.copy(bustCm = bust)
        )}
    }

    fun updateWaist(waist: Int?) {
        _uiState.update { it.copy(
            measurements = it.measurements.copy(waistCm = waist)
        )}
    }

    fun updateHips(hips: Int?) {
        _uiState.update { it.copy(
            measurements = it.measurements.copy(hipsCm = hips)
        )}
    }

    fun saveMeasurements() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            updateBodyMeasurementsUseCase(_uiState.value.measurements)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )}
                }
        }
    }

    // Sizes
    fun updateSizeUS(size: String) {
        _uiState.update { it.copy(
            sizes = it.sizes.copy(sizeUS = size.takeIf { it.isNotBlank() })
        )}
    }

    fun updateSizeUK(size: String) {
        _uiState.update { it.copy(
            sizes = it.sizes.copy(sizeUK = size.takeIf { it.isNotBlank() })
        )}
    }

    fun updateSizeEU(size: String) {
        _uiState.update { it.copy(
            sizes = it.sizes.copy(sizeEU = size.takeIf { it.isNotBlank() })
        )}
    }

    fun updateShoeSize(size: String) {
        _uiState.update { it.copy(
            sizes = it.sizes.copy(shoeSize = size.takeIf { it.isNotBlank() })
        )}
    }

    fun updateRingSize(size: String) {
        _uiState.update { it.copy(
            sizes = it.sizes.copy(ringSize = size.takeIf { it.isNotBlank() })
        )}
    }

    fun updateUnderwearSize(size: String) {
        _uiState.update { it.copy(
            sizes = it.sizes.copy(underwearSize = size.takeIf { it.isNotBlank() })
        )}
    }

    fun saveSizes() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            updateClothingSizesUseCase(_uiState.value.sizes)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )}
                }
        }
    }

    // Body Photo
    fun saveBodyPhoto(imageData: ByteArray) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            saveBodyPhotoUseCase(imageData)
                .onSuccess { photoPath ->
                    _uiState.update { it.copy(
                        bodyPhotoPath = photoPath,
                        isLoading = false,
                        errorMessage = null
                    )}
                }
                .onFailure { error ->
                    _uiState.update { it.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )}
                }
        }
    }

    // Privacy
    fun setBlurFaceEnabled(enabled: Boolean) {
        _uiState.update { it.copy(blurFaceEnabled = enabled) }
        viewModelScope.launch {
            updateBlurFacePreferenceUseCase(enabled)
        }
    }

    // Complete Onboarding
    fun completeOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            completeOnboardingUseCase()
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                    onComplete()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(
                        isLoading = false,
                        errorMessage = error.message
                    )}
                }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}

/**
 * UI State for the onboarding flow
 * Immutable data class following unidirectional data flow
 */
data class OnboardingUiState(
    val measurements: BodyMeasurements = BodyMeasurements(),
    val sizes: ClothingSizes = ClothingSizes(),
    val bodyPhotoPath: String? = null,
    val blurFaceEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
