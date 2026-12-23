package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.ui.PlateCheckUiState
import com.example.ui.PlateCheckViewModel
import com.example.ui.components.MealAnalysisView
import com.example.ui.components.MealScannerCard
import com.example.ui.components.MealSuggestionsCard
import com.example.ui.components.PlanSection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun CheckScreen(
    uiState: PlateCheckUiState,
    viewModel: PlateCheckViewModel,
    listState: LazyListState,
    isSignedIn: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val bitmap = loadMealBitmap(context, uri)
                if (bitmap != null) {
                    viewModel.setSelectedPhoto(uri, bitmap)
                } else {
                    viewModel.reportMessage("Could not read the captured photo.")
                }
            }
        }
    }

    val openCamera: () -> Unit = {
        try {
            val captureDir = File(context.cacheDir, "captures").apply { mkdirs() }
            val photoFile = File(captureDir, "plate_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } catch (_: Exception) {
            viewModel.reportMessage("Unable to open camera on this device.")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            openCamera()
        } else {
            viewModel.reportMessage("Camera permission is needed to photograph meals.")
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val bitmap = loadMealBitmap(context, uri)
                if (bitmap != null) {
                    viewModel.setSelectedPhoto(uri, bitmap)
                } else {
                    viewModel.reportMessage("Could not open the selected image.")
                }
            }
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val label = uri.lastPathSegment?.substringAfterLast('/') ?: "Meal video clip"
            viewModel.setSelectedVideo(uri, label)
        }
    }

    val handleAnalyze: () -> Unit = {
        val videoUri = uiState.selectedVideoUri
        if (videoUri != null) {
            scope.launch {
                val payload = withContext(Dispatchers.IO) {
                    val mimeType = context.contentResolver.getType(videoUri) ?: "video/mp4"
                    val bytes = context.contentResolver.openInputStream(videoUri)?.use { it.readBytes() }
                    if (bytes != null) bytes to mimeType else null
                }
                when {
                    payload == null -> viewModel.reportMessage("Could not read the selected video.")
                    payload.first.size > 18 * 1024 * 1024 ->
                        viewModel.reportMessage("Please choose a shorter video clip under 18 MB.")
                    else -> viewModel.analyzeSelectedVideo(payload.first, payload.second)
                }
            }
        } else {
            viewModel.analyzeSelectedPhoto()
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
        ) {
            item(key = "plan_section") {
                PlanSection(
                    maintenanceText = uiState.maintenanceText,
                    currentWeightText = uiState.currentWeightText,
                    targetWeightText = uiState.targetWeightText,
                    mealsPerDayText = uiState.mealsPerDayText,
                    dietPreference = uiState.userPlan.dietPreference,
                    targets = uiState.targets,
                    isSignedIn = isSignedIn,
                    isSavingPlan = uiState.isSavingPlan,
                    onMaintenanceChange = viewModel::updateMaintenanceCalories,
                    onCurrentWeightChange = viewModel::updateCurrentWeight,
                    onTargetWeightChange = viewModel::updateTargetWeight,
                    onMealsPerDayChange = viewModel::updateMealsPerDay,
                    onDietChange = viewModel::updateDietPreference,
                    onSavePlan = viewModel::savePlanToCloud
                )
            }

            item(key = "scanner_card") {
                MealScannerCard(
                    selectedImageUri = uiState.selectedImageUri,
                    selectedVideoLabel = uiState.selectedVideoLabel,
                    portionHint = uiState.portionHint,
                    analysisState = uiState.analysisState,
                    onTakePhoto = {
                        val hasCam = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasCam) openCamera()
                        else cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    },
                    onChooseGallery = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onChooseVideo = {
                        videoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                        )
                    },
                    onClearMedia = viewModel::clearSelectedMedia,
                    onPortionHintChange = viewModel::updatePortionHint,
                    onAnalyze = handleAnalyze
                )
            }

            item(key = "meal_analysis") {
                MealAnalysisView(
                    meal = uiState.currentMeal,
                    mealImageUri = uiState.currentMealImageUri,
                    targets = uiState.targets,
                    isSignedIn = isSignedIn,
                    isSavingMeal = uiState.isSavingMeal,
                    onSaveMeal = viewModel::saveCurrentMealToCloud
                )
            }

            item(key = "meal_suggestions") {
                MealSuggestionsCard(
                    notes = uiState.mealPlanNotes,
                    mealPlan = uiState.suggestedMealPlan,
                    mealPlanState = uiState.mealPlanState,
                    isSignedIn = isSignedIn,
                    isSavingMealPlan = uiState.isSavingMealPlan,
                    onNotesChange = viewModel::updateMealPlanNotes,
                    onSuggestMeals = viewModel::suggestDayOfMeals,
                    onSaveMealPlan = viewModel::saveSuggestedMealPlanToCloud
                )
            }

            item(key = "spacer") {
                Spacer(Modifier.height(12.dp))
            }
        }
    }
}

private suspend fun loadMealBitmap(context: Context, uri: Uri): Bitmap? =
    withContext(Dispatchers.IO) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val src = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(src) { decoder, _, _ ->
                    decoder.isMutableRequired = false
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                }
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
        } catch (_: Exception) {
            null
        }
    }
