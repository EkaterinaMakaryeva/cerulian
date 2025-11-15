package com.cerulian.wardrobe.ui.onboarding

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.cerulian.wardrobe.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BodySetupScreen(
    uiState: OnboardingUiState,
    onHeightChange: (String) -> Unit,
    onBustChange: (String) -> Unit,
    onWaistChange: (String) -> Unit,
    onHipsChange: (String) -> Unit,
    onBodyPhotoSelected: (Uri) -> Unit,
    onBodyPhotoSave: (Uri) -> Unit,
    onSizeUSChange: (String) -> Unit,
    onSizeUKChange: (String) -> Unit,
    onSizeEUChange: (String) -> Unit,
    onShoeSizeChange: (String) -> Unit,
    onRingSizeChange: (String) -> Unit,
    onUnderwearSizeChange: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.tab_measurements),
        stringResource(R.string.tab_photo),
        stringResource(R.string.tab_sizes)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.body_setup_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Subtitle
            Text(
                text = stringResource(R.string.body_setup_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
            )

            // Tabs
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title) }
                    )
                }
            }

            // Tab content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (selectedTabIndex) {
                    0 -> MeasurementsTab(
                        measurements = uiState.measurements,
                        onHeightChange = onHeightChange,
                        onBustChange = onBustChange,
                        onWaistChange = onWaistChange,
                        onHipsChange = onHipsChange
                    )
                    1 -> PhotoTab(
                        photoUri = uiState.bodyPhotoUri,
                        photoPath = uiState.bodyPhotoPath,
                        isLoading = uiState.isLoading,
                        onPhotoSelected = onBodyPhotoSelected,
                        onPhotoSave = onBodyPhotoSave
                    )
                    2 -> SizesTab(
                        sizes = uiState.sizes,
                        onSizeUSChange = onSizeUSChange,
                        onSizeUKChange = onSizeUKChange,
                        onSizeEUChange = onSizeEUChange,
                        onShoeSizeChange = onShoeSizeChange,
                        onRingSizeChange = onRingSizeChange,
                        onUnderwearSizeChange = onUnderwearSizeChange
                    )
                }
            }

            // Bottom buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onContinue,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.skip_button))
                }
                Button(
                    onClick = onContinue,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.continue_button))
                }
            }
        }
    }
}

@Composable
private fun MeasurementsTab(
    measurements: com.cerulian.wardrobe.data.model.BodyMeasurements,
    onHeightChange: (String) -> Unit,
    onBustChange: (String) -> Unit,
    onWaistChange: (String) -> Unit,
    onHipsChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MeasurementField(
            label = stringResource(R.string.height_label),
            value = if (measurements.heightCm > 0) measurements.heightCm.toString() else "",
            onValueChange = onHeightChange
        )
        MeasurementField(
            label = stringResource(R.string.bust_label),
            value = if (measurements.bustCm > 0) measurements.bustCm.toString() else "",
            onValueChange = onBustChange
        )
        MeasurementField(
            label = stringResource(R.string.waist_label),
            value = if (measurements.waistCm > 0) measurements.waistCm.toString() else "",
            onValueChange = onWaistChange
        )
        MeasurementField(
            label = stringResource(R.string.hips_label),
            value = if (measurements.hipsCm > 0) measurements.hipsCm.toString() else "",
            onValueChange = onHipsChange
        )
    }
}

@Composable
private fun MeasurementField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun PhotoTab(
    photoUri: Uri?,
    photoPath: String?,
    isLoading: Boolean,
    onPhotoSelected: (Uri) -> Unit,
    onPhotoSave: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            onPhotoSelected(it)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        // TODO: Convert bitmap to URI and save
        // For now, we'll just use gallery
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.body_photo_instructions),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Photo preview
        if (photoUri != null || photoPath != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            ) {
                AsyncImage(
                    model = photoUri ?: photoPath,
                    contentDescription = "Body photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No photo uploaded",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Upload buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = { galleryLauncher.launch("image/*") },
                modifier = Modifier.weight(1f),
                enabled = !isLoading
            ) {
                Icon(
                    imageVector = Icons.Outlined.Photo,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.upload_photo))
            }

            OutlinedButton(
                onClick = { /* TODO: Implement camera */ },
                modifier = Modifier.weight(1f),
                enabled = false // Disabled for now
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.take_photo))
            }
        }

        // Save button
        if (photoUri != null && photoPath == null) {
            Button(
                onClick = { onPhotoSave(photoUri) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Save Photo")
                }
            }
        }

        if (photoPath != null) {
            Text(
                text = stringResource(R.string.photo_uploaded),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun SizesTab(
    sizes: com.cerulian.wardrobe.data.model.ClothingSizes,
    onSizeUSChange: (String) -> Unit,
    onSizeUKChange: (String) -> Unit,
    onSizeEUChange: (String) -> Unit,
    onShoeSizeChange: (String) -> Unit,
    onRingSizeChange: (String) -> Unit,
    onUnderwearSizeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SizeField(
            label = stringResource(R.string.size_us_label),
            value = sizes.sizeUS,
            onValueChange = onSizeUSChange
        )
        SizeField(
            label = stringResource(R.string.size_uk_label),
            value = sizes.sizeUK,
            onValueChange = onSizeUKChange
        )
        SizeField(
            label = stringResource(R.string.size_eu_label),
            value = sizes.sizeEU,
            onValueChange = onSizeEUChange
        )
        SizeField(
            label = stringResource(R.string.shoe_size_label),
            value = sizes.shoeSize,
            onValueChange = onShoeSizeChange
        )
        SizeField(
            label = stringResource(R.string.ring_size_label),
            value = sizes.ringSize,
            onValueChange = onRingSizeChange
        )
        SizeField(
            label = stringResource(R.string.underwear_size_label),
            value = sizes.underwearSize,
            onValueChange = onUnderwearSizeChange
        )
    }
}

@Composable
private fun SizeField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = modifier.fillMaxWidth()
    )
}
