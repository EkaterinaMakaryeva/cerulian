package com.cerulian.wardrobe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cerulian.wardrobe.ui.navigation.Screen
import com.cerulian.wardrobe.ui.navigation.WardrobeNavigation
import com.cerulian.wardrobe.ui.onboarding.OnboardingViewModel
import com.cerulian.wardrobe.ui.theme.CerulianTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val application = application as WardrobeApplication
        val container = application.container

        setContent {
            CerulianTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Create ViewModel with factory
                    val viewModel: OnboardingViewModel = viewModel(
                        factory = OnboardingViewModelFactory(
                            userProfileDao = container.database.userProfileDao(),
                            userPreferencesRepository = container.userPreferencesRepository,
                            imageStorageRepository = container.imageStorageRepository
                        )
                    )

                    // Check if onboarding is completed
                    val isOnboardingCompleted by container.userPreferencesRepository
                        .isOnboardingCompleted
                        .collectAsState(initial = false)

                    val startDestination = if (isOnboardingCompleted) {
                        Screen.Home.route
                    } else {
                        Screen.Welcome.route
                    }

                    WardrobeNavigation(
                        viewModel = viewModel,
                        startDestination = startDestination
                    )
                }
            }
        }
    }
}

// ViewModel Factory
class OnboardingViewModelFactory(
    private val userProfileDao: com.cerulian.wardrobe.data.local.UserProfileDao,
    private val userPreferencesRepository: com.cerulian.wardrobe.data.local.UserPreferencesRepository,
    private val imageStorageRepository: com.cerulian.wardrobe.data.repository.ImageStorageRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OnboardingViewModel::class.java)) {
            return OnboardingViewModel(
                userProfileDao,
                userPreferencesRepository,
                imageStorageRepository
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
