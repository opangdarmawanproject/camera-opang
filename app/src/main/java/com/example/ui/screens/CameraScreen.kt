package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.view.HapticFeedbackConstants
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Exposure
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Timer10
import androidx.compose.material.icons.rounded.Timer3
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppDestination
import com.example.model.FlashSetting
import com.example.model.GridOverlayMode
import com.example.model.HardwareExtensionMode
import com.example.model.MovieThemesCatalog
import com.example.model.TimerSetting
import com.example.ui.components.InteractiveStickerLayer
import com.example.ui.components.ProSettingsSheet
import com.example.ui.components.StickerInspectorBar
import com.example.ui.components.StickerThumbnailCanvas
import com.example.ui.components.ThemeVaultSheet
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaEmerald
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaObsidian
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant
import com.example.viewmodel.CineLensUiState
import com.example.viewmodel.CineLensViewModel
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun CameraScreen(
    uiState: CineLensUiState,
    viewModel: CineLensViewModel,
    onLaunchPhotoPicker: () -> Unit
) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var permissionDeniedOnce by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) permissionDeniedOnce = true
    }

    if (!hasCameraPermission) {
        CameraPermissionWelcomeScreen(
            permanentlyDeniedHint = permissionDeniedOnce,
            onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            onOpenSettings = {
                val intent = Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
                context.startActivity(intent)
            },
            onImportFromGallery = onLaunchPhotoPicker
        )
        return
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    val view = LocalView.current

    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var showThemeVault by remember { mutableStateOf(false) }
    var showProSettings by remember { mutableStateOf(false) }
    var showExposureSlider by remember { mutableStateOf(false) }
    var focusRingPoint by remember { mutableStateOf<Offset?>(null) }
    var bindError by remember { mutableStateOf<String?>(null) }

    // Shutter flash alpha animation
    val flashAlpha = remember { Animatable(0f) }
    LaunchedEffect(uiState.shutterFlashTick) {
        if (uiState.shutterFlashTick > 0L) {
            flashAlpha.snapTo(0.75f)
            flashAlpha.animateTo(0f, animationSpec = tween(220))
        }
    }

    // Clear tap-to-focus ring automatically
    LaunchedEffect(focusRingPoint) {
        if (focusRingPoint != null) {
            delay(1300L)
            focusRingPoint = null
        }
    }

    // Bind native CameraX Pro pipeline whenever camera configuration changes
    LaunchedEffect(
        previewViewRef,
        uiState.lensFacing,
        uiState.aspectRatio,
        uiState.activeExtension
    ) {
        val pv = previewViewRef ?: return@LaunchedEffect
        bindError = null
        try {
            viewModel.cameraController.bindCamera(
                lifecycleOwner = lifecycleOwner,
                previewView = pv,
                lensFacing = uiState.lensFacing,
                aspectRatio = uiState.aspectRatio,
                flashSetting = uiState.flashSetting,
                requestedExtension = uiState.activeExtension,
                onTelemetryUpdated = viewModel::onTelemetryUpdated,
                onZoomChanged = viewModel::onLiveZoomUpdated
            )
        } catch (e: Exception) {
            bindError = e.localizedMessage ?: "Kamera tidak tersedia pada perangkat ini"
        }
    }

    val selectedSticker = remember(uiState.placedStickers, uiState.selectedStickerId) {
        uiState.placedStickers.firstOrNull { it.instanceId == uiState.selectedStickerId }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaObsidian)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Pro Camera Telemetry & Control Bar
            CameraTopBar(
                uiState = uiState,
                onCycleFlash = viewModel::cycleFlash,
                onCycleTimer = viewModel::cycleTimer,
                onOpenSettings = { showProSettings = true }
            )

            // Center Aspect-Accurate Native Viewfinder + Interactive 20-Theme Sticker Engine
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(uiState.aspectRatio.ratioValue, matchHeightConstraintsFirst = false)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black)
                ) {
                    AndroidView(
                        factory = { ctx ->
                            PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FIT_CENTER
                                implementationMode = PreviewView.ImplementationMode.PERFORMANCE
                                previewViewRef = this
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Composition Guide Grid
                    CompositionGridOverlay(
                        mode = uiState.gridMode,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Live Interactive Multi-Touch Cinema Sticker & Frame Layer
                    InteractiveStickerLayer(
                        stickers = uiState.placedStickers,
                        selectedStickerId = uiState.selectedStickerId,
                        activeFrameStyle = uiState.activeFrameStyle,
                        activeTheme = uiState.activeTheme,
                        onSelectSticker = { id -> viewModel.selectSticker(id, forStudio = false) },
                        onTransformSticker = { id, dx, dy, zoom, rot ->
                            viewModel.transformSticker(id, dx, dy, zoom, rot, forStudio = false)
                        },
                        onPinchEmptyCanvas = { zoomFactor ->
                            viewModel.scaleZoomBy(zoomFactor)
                        },
                        onTapEmptyCanvas = { tapOffset ->
                            previewViewRef?.let { pv ->
                                viewModel.cameraController.tapToFocus(pv, tapOffset.x, tapOffset.y)
                                focusRingPoint = tapOffset
                            }
                        }
                    )

                    // Tap-to-Focus Animated Golden Reticle
                    focusRingPoint?.let { pt ->
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = CinemaGold,
                                radius = 38.dp.toPx(),
                                center = pt,
                                style = Stroke(width = 2.dp.toPx())
                            )
                            drawCircle(
                                color = CinemaGold,
                                radius = 3.dp.toPx(),
                                center = pt
                            )
                        }
                    }

                    // Shutter Flash Feedback
                    if (flashAlpha.value > 0.01f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = flashAlpha.value))
                        )
                    }

                    // Bind error notice if running without physical camera hardware
                    bindError?.let { err ->
                        Surface(
                            color = CinemaSurface.copy(alpha = 0.88f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Pratinjau Sensor Tidak Terdeteksi",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CinemaGold
                                )
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                OutlinedButton(onClick = onLaunchPhotoPicker) {
                                    Text("Edit Foto Galeri dengan 20 Tema")
                                }
                            }
                        }
                    }

                    // Countdown Overlay
                    if (uiState.countdownRemaining > 0) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.countdownRemaining.toString(),
                                style = MaterialTheme.typography.displayLarge,
                                color = CinemaGold
                            )
                        }
                    }

                    // Floating Zoom + EV Strip inside bottom of viewfinder
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AnimatedVisibility(
                            visible = selectedSticker != null,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            selectedSticker?.let { st ->
                                StickerInspectorBar(
                                    sticker = st,
                                    onFlip = { viewModel.flipSticker(st.instanceId) },
                                    onDuplicate = { viewModel.duplicateSticker(st.instanceId) },
                                    onDelete = { viewModel.deleteSticker(st.instanceId) },
                                    onOpacityChange = { v -> viewModel.updateStickerOpacity(st.instanceId, v) },
                                    onGlowChange = { v -> viewModel.updateStickerGlow(st.instanceId, v) },
                                    onDone = { viewModel.selectSticker(null) }
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = showExposureSlider && uiState.telemetry.exposureMin < uiState.telemetry.exposureMax,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CinemaSurface.copy(alpha = 0.88f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp)
                                    .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "EV",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CinemaGold
                                    )
                                    Slider(
                                        value = uiState.telemetry.exposureIndex.toFloat(),
                                        onValueChange = { viewModel.setExposureIndex(it.toInt()) },
                                        valueRange = uiState.telemetry.exposureMin.toFloat()..uiState.telemetry.exposureMax.toFloat(),
                                        modifier = Modifier.weight(1f),
                                        colors = SliderDefaults.colors(
                                            thumbColor = CinemaGold,
                                            activeTrackColor = CinemaGold
                                        )
                                    )
                                    val evVal = uiState.telemetry.exposureIndex * uiState.telemetry.exposureStep
                                    Text(
                                        text = String.format(Locale.US, "%+.1f", evVal),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        if (selectedSticker == null) {
                            ZoomAndExtensionBar(
                                uiState = uiState,
                                showExposureSlider = showExposureSlider,
                                onSelectZoom = viewModel::setZoomRatio,
                                onToggleExposure = { showExposureSlider = !showExposureSlider },
                                onCycleExtension = {
                                    val list = uiState.telemetry.availableExtensions
                                    if (list.size > 1) {
                                        val nextIdx = (list.indexOf(uiState.activeExtension) + 1) % list.size
                                        viewModel.setHardwareExtension(list[nextIdx])
                                    }
                                }
                            )
                        }
                    }
                }

                // Floating Capture Confirmation Banner
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.statusBanner != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 12.dp, start = 16.dp, end = 16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CinemaSurface.copy(alpha = 0.94f),
                        modifier = Modifier.border(1.dp, CinemaEmerald.copy(alpha = 0.65f), RoundedCornerShape(50))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = CinemaEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = uiState.statusBanner.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            // Quick 20-Theme Sticker & Frame Dock
            QuickCinemaStickerDock(
                uiState = uiState,
                onSelectTheme = { id -> viewModel.selectTheme(id, forStudio = false) },
                onToggleFrame = { viewModel.toggleFrameOverlay(forStudio = false) },
                onAddSticker = { tpl -> viewModel.addSticker(tpl, forStudio = false) },
                onOpenVault = { showThemeVault = true }
            )

            // Ergonomic Bottom Pro Shutter Deck
            CameraShutterDeck(
                uiState = uiState,
                onOpenGallery = { viewModel.navigateTo(AppDestination.GALLERY) },
                onShutterClick = {
                    view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    viewModel.triggerCapture()
                },
                onSwitchLens = viewModel::toggleLensFacing,
                onClearAll = { viewModel.clearAllStickers(forStudio = false) },
                onImportPhoto = onLaunchPhotoPicker
            )
        }
    }

    if (showThemeVault) {
        ThemeVaultSheet(
            activeThemeId = uiState.activeThemeId,
            frameOverlayEnabled = uiState.frameOverlayEnabled,
            onSelectThemeAndFrame = { id, enable ->
                viewModel.selectTheme(id, forStudio = false)
                if (uiState.frameOverlayEnabled != enable) {
                    viewModel.toggleFrameOverlay(forStudio = false)
                }
            },
            onAddSticker = { tpl -> viewModel.addSticker(tpl, forStudio = false) },
            onDismiss = { showThemeVault = false }
        )
    }

    if (showProSettings) {
        ProSettingsSheet(
            telemetry = uiState.telemetry,
            dualSaveEnabled = uiState.dualSaveEnabled,
            gridMode = uiState.gridMode,
            aspectRatio = uiState.aspectRatio,
            activeExtension = uiState.activeExtension,
            onDualSaveChanged = viewModel::setDualSaveEnabled,
            onGridModeChanged = viewModel::setGridMode,
            onAspectRatioChanged = viewModel::setAspectRatio,
            onExtensionChanged = viewModel::setHardwareExtension,
            onDismiss = { showProSettings = false }
        )
    }
}

@Composable
private fun CameraTopBar(
    uiState: CineLensUiState,
    onCycleFlash: () -> Unit,
    onCycleTimer: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onCycleFlash,
                modifier = Modifier.testTag("camera_flash_button")
            ) {
                Icon(
                    imageVector = when (uiState.flashSetting) {
                        FlashSetting.AUTO -> Icons.Rounded.FlashAuto
                        FlashSetting.ON -> Icons.Rounded.FlashOn
                        FlashSetting.OFF -> Icons.Rounded.FlashOff
                        FlashSetting.TORCH -> Icons.Rounded.FlashlightOn
                    },
                    contentDescription = stringResource(R.string.cd_flash_mode),
                    tint = if (uiState.flashSetting == FlashSetting.OFF) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else CinemaGold
                )
            }

            IconButton(
                onClick = onCycleTimer,
                modifier = Modifier.testTag("camera_timer_button")
            ) {
                Icon(
                    imageVector = when (uiState.timerSetting) {
                        TimerSetting.OFF -> Icons.Rounded.Timer
                        TimerSetting.THREE -> Icons.Rounded.Timer3
                        TimerSetting.TEN -> Icons.Rounded.Timer10
                    },
                    contentDescription = stringResource(R.string.cd_timer_mode),
                    tint = if (uiState.timerSetting == TimerSetting.OFF) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else CinemaGold
                )
            }
        }

        // Real Hardware Quality Pill (clickable to inspect sensor specs)
        Surface(
            onClick = onOpenSettings,
            shape = RoundedCornerShape(50),
            color = CinemaSurfaceVariant,
            modifier = Modifier
                .border(1.dp, CinemaOutline, RoundedCornerShape(50))
                .testTag("sensor_telemetry_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(CinemaEmerald)
                )
                Text(
                    text = "${uiState.telemetry.sensorMegapixels} • ${uiState.telemetry.apertureLabel} • ASLI 100%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }

        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("camera_settings_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Tune,
                contentDescription = stringResource(R.string.cd_pro_settings),
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ZoomAndExtensionBar(
    uiState: CineLensUiState,
    showExposureSlider: Boolean,
    onSelectZoom: (Float) -> Unit,
    onToggleExposure: () -> Unit,
    onCycleExtension: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(horizontal = 12.dp)
    ) {
        // Real Hardware Optical/Hybrid Zoom Presets
        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.62f),
            modifier = Modifier.border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                uiState.telemetry.zoomPresets.forEach { preset ->
                    val isSelected = kotlin.math.abs(uiState.telemetry.currentZoom - preset) < 0.25f
                    val label = if (preset == preset.toInt().toFloat()) {
                        "${preset.toInt()}x"
                    } else {
                        String.format(Locale.US, "%.1fx", preset)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(if (isSelected) CinemaGold else Color.Transparent)
                            .clickable { onSelectZoom(preset) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("zoom_preset_$label")
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isSelected) CinemaObsidian else Color.White
                        )
                    }
                }
            }
        }

        // EV Compensation quick toggle
        if (uiState.telemetry.exposureMin < uiState.telemetry.exposureMax) {
            Surface(
                onClick = onToggleExposure,
                shape = CircleShape,
                color = if (showExposureSlider || uiState.telemetry.exposureIndex != 0) {
                    CinemaGold.copy(alpha = 0.25f)
                } else Color.Black.copy(alpha = 0.62f),
                modifier = Modifier
                    .border(
                        1.dp,
                        if (showExposureSlider) CinemaGold else Color.White.copy(alpha = 0.14f),
                        CircleShape
                    )
                    .testTag("ev_toggle_button")
            ) {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Exposure,
                        contentDescription = "Atur kompensasi eksposur EV",
                        tint = if (showExposureSlider || uiState.telemetry.exposureIndex != 0) CinemaGold else Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // OEM Hardware Extension Mode Pill (if Realme/device exposes HDR/Night/Bokeh/Auto)
        if (uiState.telemetry.availableExtensions.size > 1) {
            Surface(
                onClick = onCycleExtension,
                shape = RoundedCornerShape(50),
                color = if (uiState.activeExtension != HardwareExtensionMode.NONE) {
                    CinemaGold
                } else Color.Black.copy(alpha = 0.62f),
                modifier = Modifier
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(50))
                    .testTag("extension_mode_pill")
            ) {
                Text(
                    text = uiState.activeExtension.shortLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (uiState.activeExtension != HardwareExtensionMode.NONE) CinemaObsidian else Color.White,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp)
                )
            }
        }
    }
}

@Composable
private fun QuickCinemaStickerDock(
    uiState: CineLensUiState,
    onSelectTheme: (String) -> Unit,
    onToggleFrame: () -> Unit,
    onAddSticker: (com.example.model.StickerTemplate) -> Unit,
    onOpenVault: () -> Unit
) {
    val activeTheme = uiState.activeTheme
    val themeColor = Color(activeTheme.primaryColorArgb)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CinemaSurface.copy(alpha = 0.94f))
            .padding(top = 8.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Row 1: Quick 20-Theme selector chips + "20 Tema" Vault button
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Surface(
                    onClick = onOpenVault,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .border(1.dp, CinemaGold, RoundedCornerShape(12.dp))
                        .testTag("open_20_themes_vault_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MovieFilter,
                            contentDescription = stringResource(R.string.cd_open_stickers),
                            tint = CinemaGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "20 Tema",
                            style = MaterialTheme.typography.labelLarge,
                            color = CinemaGold
                        )
                    }
                }
            }

            items(MovieThemesCatalog.themes, key = { it.id }) { theme ->
                val isSelected = theme.id == activeTheme.id
                val chipColor = Color(theme.primaryColorArgb)
                Surface(
                    onClick = { onSelectTheme(theme.id) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) chipColor.copy(alpha = 0.22f) else CinemaSurfaceVariant,
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (isSelected) chipColor else CinemaOutline,
                            RoundedCornerShape(12.dp)
                        )
                        .testTag("quick_theme_${theme.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(chipColor)
                        )
                        Text(
                            text = "${theme.number}. ${theme.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) chipColor else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Row 2: Active Theme's 1-tap Cinema Frame toggle + 5 live vector stickers
        LazyRow(
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .size(width = 74.dp, height = 66.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (uiState.frameOverlayEnabled) themeColor.copy(alpha = 0.24f)
                            else CinemaObsidian
                        )
                        .border(
                            1.2.dp,
                            if (uiState.frameOverlayEnabled) themeColor else CinemaOutline,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable(onClick = onToggleFrame)
                        .padding(4.dp)
                        .testTag("quick_frame_toggle")
                ) {
                    Icon(
                        imageVector = if (uiState.frameOverlayEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.CropFree,
                        contentDescription = stringResource(R.string.cd_toggle_frame),
                        tint = if (uiState.frameOverlayEnabled) themeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = if (uiState.frameOverlayEnabled) "Bingkai ON" else "Bingkai",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (uiState.frameOverlayEnabled) themeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }

            items(activeTheme.stickers, key = { it.id }) { sticker ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .size(width = 74.dp, height = 66.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(CinemaObsidian)
                        .border(1.dp, CinemaOutline, RoundedCornerShape(12.dp))
                        .clickable { onAddSticker(sticker) }
                        .padding(4.dp)
                        .testTag("quick_sticker_${sticker.id}")
                ) {
                    StickerThumbnailCanvas(
                        template = sticker,
                        modifier = Modifier.size(42.dp)
                    )
                    Text(
                        text = sticker.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CameraShutterDeck(
    uiState: CineLensUiState,
    onOpenGallery: () -> Unit,
    onShutterClick: () -> Unit,
    onSwitchLens: () -> Unit,
    onClearAll: () -> Unit,
    onImportPhoto: () -> Unit
) {
    val shutterScale by animateFloatAsState(
        targetValue = if (uiState.isCapturing) 0.88f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "shutter_scale"
    )
    val hasActiveOverlays = uiState.placedStickers.isNotEmpty() || uiState.frameOverlayEnabled

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CinemaObsidian)
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left cluster: Latest captured photo thumbnail + Photo Picker import
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CinemaSurfaceVariant)
                    .border(1.5.dp, CinemaOutline, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenGallery)
                    .testTag("open_gallery_button")
            ) {
                if (uiState.lastCapturedUri != null) {
                    AsyncImage(
                        model = uiState.lastCapturedUri,
                        contentDescription = stringResource(R.string.cd_open_gallery),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = stringResource(R.string.cd_open_gallery),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            IconButton(
                onClick = onImportPhoto,
                modifier = Modifier.testTag("camera_import_photo_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = stringResource(R.string.cd_import_photo),
                    tint = CinemaGold
                )
            }
        }

        // Center: Pro Brushed-Gold Shutter Button
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(78.dp)
                .scale(shutterScale)
                .clip(CircleShape)
                .border(
                    width = 3.5.dp,
                    brush = Brush.sweepGradient(listOf(CinemaGold, Color.White, CinemaGold)),
                    shape = CircleShape
                )
                .clickable(enabled = !uiState.isCapturing, onClick = onShutterClick)
                .padding(7.dp)
                .testTag("camera_shutter_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        if (uiState.countdownRemaining > 0) CinemaCrimson else Color.White
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (uiState.isCapturing) {
                    CircularProgressIndicator(
                        color = CinemaObsidian,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(28.dp)
                    )
                } else if (uiState.countdownRemaining > 0) {
                    Text(
                        text = "${uiState.countdownRemaining}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
            }
        }

        // Right cluster: Clear Stickers (when active) + Switch Rear/Front Lens
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (hasActiveOverlays) {
                IconButton(
                    onClick = onClearAll,
                    modifier = Modifier.testTag("clear_stickers_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = stringResource(R.string.cd_clear_stickers),
                        tint = CinemaCrimson
                    )
                }
            } else {
                Spacer(Modifier.size(48.dp))
            }

            Surface(
                onClick = onSwitchLens,
                shape = CircleShape,
                color = CinemaSurfaceVariant,
                modifier = Modifier
                    .size(50.dp)
                    .border(1.dp, CinemaOutline, CircleShape)
                    .testTag("switch_camera_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Cameraswitch,
                        contentDescription = stringResource(R.string.cd_switch_camera),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompositionGridOverlay(
    mode: GridOverlayMode,
    modifier: Modifier = Modifier
) {
    if (mode == GridOverlayMode.OFF) return
    Canvas(modifier = modifier) {
        val lineColor = Color.White.copy(alpha = 0.28f)
        val stroke = 1.dp.toPx()
        when (mode) {
            GridOverlayMode.OFF -> Unit
            GridOverlayMode.RULE_OF_THIRDS -> {
                for (i in 1..2) {
                    val x = size.width * i / 3f
                    val y = size.height * i / 3f
                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), stroke)
                    drawLine(lineColor, Offset(0f, y), Offset(size.width, y), stroke)
                }
            }
            GridOverlayMode.GOLDEN_RATIO -> {
                val r1 = 0.382f
                val r2 = 0.618f
                drawLine(lineColor, Offset(size.width * r1, 0f), Offset(size.width * r1, size.height), stroke)
                drawLine(lineColor, Offset(size.width * r2, 0f), Offset(size.width * r2, size.height), stroke)
                drawLine(lineColor, Offset(0f, size.height * r1), Offset(size.width, size.height * r1), stroke)
                drawLine(lineColor, Offset(0f, size.height * r2), Offset(size.width, size.height * r2), stroke)
            }
            GridOverlayMode.CINEMA_239 -> {
                val barH = size.height * 0.14f
                drawLine(CinemaGold.copy(alpha = 0.65f), Offset(0f, barH), Offset(size.width, barH), stroke * 1.4f)
                drawLine(CinemaGold.copy(alpha = 0.65f), Offset(0f, size.height - barH), Offset(size.width, size.height - barH), stroke * 1.4f)
            }
        }
    }
}

@Composable
private fun CameraPermissionWelcomeScreen(
    permanentlyDeniedHint: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onImportFromGallery: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF141824), CinemaObsidian, Color(0xFF07080B))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.dp, CinemaGold, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    tint = CinemaGold,
                    modifier = Modifier.size(44.dp)
                )
            }

            Text(
                text = "CineLens Pro 2026",
                style = MaterialTheme.typography.displayLarge,
                color = CinemaGold,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.permission_camera_title),
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.permission_camera_desc),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CinemaSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "• 20 Tema Film Dunia (100+ Stiker Vektor & 20 Bingkai)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                    Text(
                        text = "• Sensor Asli Penuh (MAXIMIZE_QUALITY • JPEG 100% • EXIF Utuh)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaEmerald
                    )
                    Text(
                        text = "• 100% Gratis • Offline • Tanpa Token, Registrasi, atau API Key",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CinemaGold
                    )
                }
            }

            Button(
                onClick = if (permanentlyDeniedHint) onOpenSettings else onRequestPermission,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CinemaGold,
                    contentColor = CinemaObsidian
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("grant_camera_permission_button")
            ) {
                Text(
                    text = if (permanentlyDeniedHint) {
                        stringResource(R.string.permission_settings_button)
                    } else {
                        stringResource(R.string.permission_camera_button)
                    },
                    style = MaterialTheme.typography.titleMedium
                )
            }

            OutlinedButton(
                onClick = onImportFromGallery,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("welcome_import_gallery_button")
            ) {
                Text(
                    text = stringResource(R.string.permission_import_gallery),
                    color = Color.White
                )
            }
        }
    }
}
