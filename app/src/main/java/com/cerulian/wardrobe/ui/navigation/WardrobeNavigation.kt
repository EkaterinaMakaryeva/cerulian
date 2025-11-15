package com.cerulian.wardrobe.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.cerulian.wardrobe.ui.onboarding.BodySetupScreen
import com.cerulian.wardrobe.ui.onboarding.OnboardingViewModel
import com.cerulian.wardrobe.ui.onboarding.PrivacyNoticeScreen
import com.cerulian.wardrobe.ui.onboarding.WelcomeScreen

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object BodySetup : Screen("body_setup")
    object Privacy : Screen("privacy")
    object Home : Screen("home")
}

@Composable
fun WardrobeNavigation(
    viewModel: OnboardingViewModel,
    startDestination: String = Screen.Welcome.route,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onGetStarted = {
                    navController.navigate(Screen.BodySetup.route)
                }
            )
        }

        composable(Screen.BodySetup.route) {
            BodySetupScreen(
                uiState = uiState,
                onHeightChange = viewModel::updateHeight,
                onBustChange = viewModel::updateBust,
                onWaistChange = viewModel::updateWaist,
                onHipsChange = viewModel::updateHips,
                onBodyPhotoSelected = viewModel::setBodyPhotoUri,
                onBodyPhotoSave = viewModel::saveBodyPhoto,
                onSizeUSChange = viewModel::updateSizeUS,
                onSizeUKChange = viewModel::updateSizeUK,
                onSizeEUChange = viewModel::updateSizeEU,
                onShoeSizeChange = viewModel::updateShoeSize,
                onRingSizeChange = viewModel::updateRingSize,
                onUnderwearSizeChange = viewModel::updateUnderwearSize,
                onBack = {
                    navController.popBackStack()
                },
                onContinue = {
                    navController.navigate(Screen.Privacy.route)
                }
            )
        }

        composable(Screen.Privacy.route) {
            PrivacyNoticeScreen(
                blurFaceEnabled = uiState.blurFaceEnabled,
                onBlurFaceChange = viewModel::setBlurFaceEnabled,
                onBack = {
                    navController.popBackStack()
                },
                onAcceptContinue = {
                    viewModel.completeOnboarding {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                        }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen()
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    // Placeholder for the main home screen
    androidx.compose.foundation.layout.Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = "Welcome to Cerulian!\nYour wardrobe awaits...",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}
