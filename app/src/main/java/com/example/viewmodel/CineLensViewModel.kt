package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.camera.CameraProController
import com.example.camera.LosslessPhotoCompositor
import com.example.data.PreferencesRepository
import com.example.model.AppDestination
import com.example.model.CameraAspectRatio
import com.example.model.FlashSetting
import com.example.model.FrameOverlayStyle
import com.example.model.GalleryPhotoItem
import com.example.model.GridOverlayMode
import com.example.model.HardwareExtensionMode
import com.example.model.MovieTheme
import com.example.model.MovieThemesCatalog
import com.example.model.PhotoExifInfo
import com.example.model.PlacedSticker
import com.example.model.SensorTelemetry
import com.example.model.StickerTemplate
import com.example.model.TimerSetting
import java.io.File
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CineLensUiState(
    val destination: AppDestination = AppDestination.CAMERA,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val flashSetting: FlashSetting = FlashSetting.AUTO,
    val timerSetting: TimerSetting = TimerSetting.OFF,
    val gridMode: GridOverlayMode = GridOverlayMode.RULE_OF_THIRDS,
    val aspectRatio: CameraAspectRatio = CameraAspectRatio.RATIO_4_3,
    val activeExtension: HardwareExtensionMode = HardwareExtensionMode.NONE,
    val dualSaveEnabled: Boolean = false,
    val telemetry: SensorTelemetry = SensorTelemetry(),
    // Live camera sticker workspace
    val activeThemeId: String = MovieThemesCatalog.themes.first().id,
    val frameOverlayEnabled: Boolean = false,
    val placedStickers: List<PlacedSticker> = emptyList(),
    val selectedStickerId: String? = null,
    // Capture state
    val isCapturing: Boolean = false,
    val countdownRemaining: Int = 0,
    val shutterFlashTick: Long = 0L,
    val statusBanner: String? = null,
    val lastCapturedUri: Uri? = null,
    // Studio workspace
    val studioPhotoUri: Uri? = null,
    val studioExifInfo: PhotoExifInfo = PhotoExifInfo(),
    val studioThemeId: String = MovieThemesCatalog.themes.first().id,
    val studioFrameEnabled: Boolean = false,
    val studioStickers: List<PlacedSticker> = emptyList(),
    val studioSelectedStickerId: String? = null,
    val isSavingStudio: Boolean = false,
    // Gallery
    val galleryPhotos: List<GalleryPhotoItem> = emptyList(),
    val isLoadingGallery: Boolean = false
) {
    val activeTheme: MovieTheme get() = MovieThemesCatalog.findTheme(activeThemeId)
    val studioTheme: MovieTheme get() = MovieThemesCatalog.findTheme(studioThemeId)
    val activeFrameStyle: FrameOverlayStyle
        get() = if (frameOverlayEnabled) activeTheme.frameStyle else FrameOverlayStyle.NONE
    val studioFrameStyle: FrameOverlayStyle
        get() = if (studioFrameEnabled) studioTheme.frameStyle else FrameOverlayStyle.NONE
}

class CineLensViewModel(application: Application) : AndroidViewModel(application) {

    val cameraController = CameraProController(application.applicationContext)
    private val compositor = LosslessPhotoCompositor(application.applicationContext)
    private val preferencesRepo = PreferencesRepository(application.applicationContext)

    private val _uiState = MutableStateFlow(CineLensUiState())
    val uiState: StateFlow<CineLensUiState> = _uiState.asStateFlow()

    private var bannerJob: Job? = null
    private var timerJob: Job? = null

    init {
        viewModelScope.launch {
            preferencesRepo.preferencesFlow.collect { prefs ->
                _uiState.update { state ->
                    state.copy(
                        dualSaveEnabled = prefs.dualSaveEnabled,
                        gridMode = prefs.gridMode,
                        aspectRatio = prefs.aspectRatio,
                        activeThemeId = prefs.lastThemeId
                    )
                }
            }
        }
        refreshGallery()
    }

    fun navigateTo(destination: AppDestination) {
        _uiState.update { it.copy(destination = destination) }
        if (destination == AppDestination.GALLERY) {
            refreshGallery()
        }
    }

    fun openPhotoInStudio(uri: Uri) {
        _uiState.update {
            it.copy(
                destination = AppDestination.STUDIO,
                studioPhotoUri = uri,
                studioStickers = emptyList(),
                studioFrameEnabled = false,
                studioSelectedStickerId = null,
                studioThemeId = it.activeThemeId
            )
        }
        viewModelScope.launch {
            val exif = compositor.readPhotoExifInfo(uri)
            _uiState.update { it.copy(studioExifInfo = exif) }
        }
    }

    fun onTelemetryUpdated(telemetry: SensorTelemetry) {
        _uiState.update { state ->
            val validExt = if (state.activeExtension in telemetry.availableExtensions) {
                state.activeExtension
            } else {
                HardwareExtensionMode.NONE
            }
            state.copy(telemetry = telemetry, activeExtension = validExt)
        }
    }

    fun onLiveZoomUpdated(zoomRatio: Float) {
        _uiState.update { it.copy(telemetry = it.telemetry.copy(currentZoom = zoomRatio)) }
    }

    fun setZoomRatio(ratio: Float) {
        cameraController.setZoomRatio(ratio)
    }

    fun scaleZoomBy(factor: Float) {
        cameraController.scaleZoomBy(factor)
    }

    fun setExposureIndex(index: Int) {
        cameraController.setExposureCompensationIndex(index)
        _uiState.update { it.copy(telemetry = it.telemetry.copy(exposureIndex = index)) }
    }

    fun toggleLensFacing() {
        _uiState.update {
            val next = if (it.lensFacing == CameraSelector.LENS_FACING_BACK) {
                CameraSelector.LENS_FACING_FRONT
            } else {
                CameraSelector.LENS_FACING_BACK
            }
            it.copy(lensFacing = next, activeExtension = HardwareExtensionMode.NONE)
        }
    }

    fun cycleFlash() {
        val next = when (_uiState.value.flashSetting) {
            FlashSetting.AUTO -> FlashSetting.ON
            FlashSetting.ON -> FlashSetting.OFF
            FlashSetting.OFF -> FlashSetting.TORCH
            FlashSetting.TORCH -> FlashSetting.AUTO
        }
        cameraController.setFlashSetting(next)
        _uiState.update { it.copy(flashSetting = next) }
    }

    fun cycleTimer() {
        val next = when (_uiState.value.timerSetting) {
            TimerSetting.OFF -> TimerSetting.THREE
            TimerSetting.THREE -> TimerSetting.TEN
            TimerSetting.TEN -> TimerSetting.OFF
        }
        _uiState.update { it.copy(timerSetting = next) }
    }

    fun setGridMode(mode: GridOverlayMode) {
        _uiState.update { it.copy(gridMode = mode) }
        viewModelScope.launch { preferencesRepo.setGridMode(mode) }
    }

    fun setAspectRatio(ratio: CameraAspectRatio) {
        _uiState.update { it.copy(aspectRatio = ratio) }
        viewModelScope.launch { preferencesRepo.setAspectRatio(ratio) }
    }

    fun setHardwareExtension(mode: HardwareExtensionMode) {
        _uiState.update { it.copy(activeExtension = mode) }
    }

    fun setDualSaveEnabled(enabled: Boolean) {
        _uiState.update { it.copy(dualSaveEnabled = enabled) }
        viewModelScope.launch { preferencesRepo.setDualSave(enabled) }
    }

    // --- Theme & Sticker Workspace Actions (works for both Camera and Studio) ---

    fun selectTheme(themeId: String, forStudio: Boolean = false) {
        if (forStudio) {
            _uiState.update { it.copy(studioThemeId = themeId) }
        } else {
            _uiState.update { it.copy(activeThemeId = themeId) }
            viewModelScope.launch { preferencesRepo.setLastThemeId(themeId) }
        }
    }

    fun toggleFrameOverlay(forStudio: Boolean = false) {
        if (forStudio) {
            _uiState.update { it.copy(studioFrameEnabled = !it.studioFrameEnabled) }
        } else {
            _uiState.update { it.copy(frameOverlayEnabled = !it.frameOverlayEnabled) }
        }
    }

    fun addSticker(template: StickerTemplate, forStudio: Boolean = false) {
        val currentList = if (forStudio) _uiState.value.studioStickers else _uiState.value.placedStickers
        // Slight offset cascade so multiple added stickers never stack blindly on top of each other
        val offsetIndex = currentList.size % 5
        val jitterX = when (offsetIndex) {
            1 -> 0.08f
            2 -> -0.08f
            3 -> 0.06f
            4 -> -0.06f
            else -> 0f
        }
        val jitterY = when (offsetIndex) {
            1 -> -0.06f
            2 -> 0.07f
            3 -> 0.08f
            4 -> -0.07f
            else -> 0f
        }
        val placed = PlacedSticker(
            template = template,
            normX = (0.5f + jitterX).coerceIn(0.15f, 0.85f),
            normY = (0.48f + jitterY).coerceIn(0.15f, 0.85f),
            scale = if (template.aspectRatio > 1.8f) 0.34f else 0.30f
        )
        if (forStudio) {
            _uiState.update {
                it.copy(
                    studioThemeId = template.themeId,
                    studioStickers = it.studioStickers + placed,
                    studioSelectedStickerId = placed.instanceId
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    activeThemeId = template.themeId,
                    placedStickers = it.placedStickers + placed,
                    selectedStickerId = placed.instanceId
                )
            }
        }
    }

    fun selectSticker(instanceId: String?, forStudio: Boolean = false) {
        if (forStudio) {
            _uiState.update { state ->
                val reordered = if (instanceId != null) {
                    val target = state.studioStickers.firstOrNull { it.instanceId == instanceId }
                    if (target != null) state.studioStickers.filterNot { it.instanceId == instanceId } + target
                    else state.studioStickers
                } else state.studioStickers
                state.copy(studioStickers = reordered, studioSelectedStickerId = instanceId)
            }
        } else {
            _uiState.update { state ->
                val reordered = if (instanceId != null) {
                    val target = state.placedStickers.firstOrNull { it.instanceId == instanceId }
                    if (target != null) state.placedStickers.filterNot { it.instanceId == instanceId } + target
                    else state.placedStickers
                } else state.placedStickers
                state.copy(placedStickers = reordered, selectedStickerId = instanceId)
            }
        }
    }

    fun transformSticker(
        instanceId: String,
        dxNorm: Float,
        dyNorm: Float,
        zoomFactor: Float,
        rotationDeltaDeg: Float,
        forStudio: Boolean = false
    ) {
        updateStickerList(forStudio) { list ->
            list.map { item ->
                if (item.instanceId == instanceId) {
                    item.copy(
                        normX = (item.normX + dxNorm).coerceIn(0.05f, 0.95f),
                        normY = (item.normY + dyNorm).coerceIn(0.05f, 0.95f),
                        scale = (item.scale * zoomFactor).coerceIn(0.10f, 0.90f),
                        rotationDeg = item.rotationDeg + rotationDeltaDeg
                    )
                } else item
            }
        }
    }

    fun updateStickerOpacity(instanceId: String, opacity: Float, forStudio: Boolean = false) {
        updateStickerList(forStudio) { list ->
            list.map { if (it.instanceId == instanceId) it.copy(opacity = opacity.coerceIn(0.2f, 1f)) else it }
        }
    }

    fun updateStickerGlow(instanceId: String, glow: Float, forStudio: Boolean = false) {
        updateStickerList(forStudio) { list ->
            list.map { if (it.instanceId == instanceId) it.copy(glowIntensity = glow.coerceIn(0f, 1f)) else it }
        }
    }

    fun flipSticker(instanceId: String, forStudio: Boolean = false) {
        updateStickerList(forStudio) { list ->
            list.map { if (it.instanceId == instanceId) it.copy(flippedHorizontal = !it.flippedHorizontal) else it }
        }
    }

    fun duplicateSticker(instanceId: String, forStudio: Boolean = false) {
        val list = if (forStudio) _uiState.value.studioStickers else _uiState.value.placedStickers
        val source = list.firstOrNull { it.instanceId == instanceId } ?: return
        val copy = source.copy(
            instanceId = java.util.UUID.randomUUID().toString(),
            normX = (source.normX + 0.06f).coerceIn(0.1f, 0.9f),
            normY = (source.normY + 0.06f).coerceIn(0.1f, 0.9f)
        )
        if (forStudio) {
            _uiState.update { it.copy(studioStickers = it.studioStickers + copy, studioSelectedStickerId = copy.instanceId) }
        } else {
            _uiState.update { it.copy(placedStickers = it.placedStickers + copy, selectedStickerId = copy.instanceId) }
        }
    }

    fun deleteSticker(instanceId: String, forStudio: Boolean = false) {
        if (forStudio) {
            _uiState.update {
                it.copy(
                    studioStickers = it.studioStickers.filterNot { s -> s.instanceId == instanceId },
                    studioSelectedStickerId = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    placedStickers = it.placedStickers.filterNot { s -> s.instanceId == instanceId },
                    selectedStickerId = null
                )
            }
        }
    }

    fun clearAllStickers(forStudio: Boolean = false) {
        if (forStudio) {
            _uiState.update {
                it.copy(studioStickers = emptyList(), studioFrameEnabled = false, studioSelectedStickerId = null)
            }
        } else {
            _uiState.update {
                it.copy(placedStickers = emptyList(), frameOverlayEnabled = false, selectedStickerId = null)
            }
        }
    }

    private fun updateStickerList(forStudio: Boolean, transform: (List<PlacedSticker>) -> List<PlacedSticker>) {
        if (forStudio) {
            _uiState.update { it.copy(studioStickers = transform(it.studioStickers)) }
        } else {
            _uiState.update { it.copy(placedStickers = transform(it.placedStickers)) }
        }
    }

    // --- Shutter Capture Pipeline ---

    fun triggerCapture() {
        val state = _uiState.value
        if (state.isCapturing) return

        if (state.countdownRemaining > 0) {
            timerJob?.cancel()
            _uiState.update { it.copy(countdownRemaining = 0) }
            return
        }

        val delaySec = state.timerSetting.seconds
        if (delaySec > 0) {
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                for (sec in delaySec downTo 1) {
                    _uiState.update { it.copy(countdownRemaining = sec) }
                    delay(1000L)
                }
                _uiState.update { it.copy(countdownRemaining = 0) }
                executeCaptureNow()
            }
        } else {
            executeCaptureNow()
        }
    }

    private fun executeCaptureNow() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.update {
                it.copy(
                    isCapturing = true,
                    selectedStickerId = null,
                    shutterFlashTick = System.currentTimeMillis()
                )
            }
            val tempFile = File(getApplication<Application>().cacheDir, "raw_capture_${System.currentTimeMillis()}.jpg")
            try {
                cameraController.captureRawNativeJpegToFile(tempFile)
                val result = compositor.processAndSaveCapturedPhoto(
                    rawJpegFile = tempFile,
                    stickers = state.placedStickers,
                    activeFrameStyle = state.activeFrameStyle,
                    activeTheme = state.activeTheme,
                    mirrorFrontCamera = state.lensFacing == CameraSelector.LENS_FACING_FRONT,
                    dualSaveOriginal = state.dualSaveEnabled
                )
                _uiState.update {
                    it.copy(
                        isCapturing = false,
                        lastCapturedUri = result.primaryUri
                    )
                }
                val msg = when {
                    !result.wasReencoded -> "Foto asli sensor tersimpan (0% kompresi ulang)"
                    result.originalCopyUri != null -> "Simpan ganda: Foto Asli Murni + Foto Stiker (JPEG 100%)"
                    else -> "Foto stiker sinema resolusi penuh tersimpan di DCIM/CineLens"
                }
                showBanner(msg)
                refreshGallery()
            } catch (e: Exception) {
                _uiState.update { it.copy(isCapturing = false) }
                showBanner("Gagal mengambil foto: ${e.localizedMessage ?: "Kesalahan kamera"}")
            } finally {
                tempFile.delete()
            }
        }
    }

    fun saveStudioComposition() {
        val state = _uiState.value
        val sourceUri = state.studioPhotoUri ?: return
        if (state.isSavingStudio) return

        if (state.studioStickers.isEmpty() && !state.studioFrameEnabled) {
            showBanner("Tambahkan stiker atau bingkai sinema terlebih dahulu")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingStudio = true, studioSelectedStickerId = null) }
            try {
                val savedUri = compositor.compositeAndSaveFromUri(
                    sourceUri = sourceUri,
                    stickers = state.studioStickers,
                    activeFrameStyle = state.studioFrameStyle,
                    activeTheme = state.studioTheme
                )
                val newExif = compositor.readPhotoExifInfo(savedUri)
                _uiState.update {
                    it.copy(
                        isSavingStudio = false,
                        lastCapturedUri = savedUri,
                        studioPhotoUri = savedUri,
                        studioExifInfo = newExif,
                        studioStickers = emptyList(),
                        studioFrameEnabled = false
                    )
                }
                showBanner("Foto Studio resolusi asli (JPEG 100%) tersimpan di DCIM/CineLens")
                refreshGallery()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSavingStudio = false) }
                showBanner("Gagal menyimpan: ${e.localizedMessage ?: "Kesalahan penyimpanan"}")
            }
        }
    }

    fun refreshGallery() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingGallery = true) }
            val photos = compositor.loadCineLensGallery()
            _uiState.update {
                it.copy(
                    galleryPhotos = photos,
                    lastCapturedUri = it.lastCapturedUri ?: photos.firstOrNull()?.uri,
                    isLoadingGallery = false
                )
            }
        }
    }

    fun showBanner(message: String) {
        bannerJob?.cancel()
        _uiState.update { it.copy(statusBanner = message) }
        bannerJob = viewModelScope.launch {
            delay(3200L)
            _uiState.update { it.copy(statusBanner = null) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        cameraController.release()
    }
}
