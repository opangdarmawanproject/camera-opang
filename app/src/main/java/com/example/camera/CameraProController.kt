package com.example.camera

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.display.DisplayManager
import android.os.Build
import android.util.Log
import android.view.Display
import android.view.Surface
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.model.CameraAspectRatio
import com.example.model.FlashSetting
import com.example.model.HardwareExtensionMode
import com.example.model.SensorTelemetry
import java.io.File
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.roundToInt
import kotlinx.coroutines.suspendCancellableCoroutine

class CameraProController(private val context: Context) {

    private var cameraProvider: ProcessCameraProvider? = null
    private var extensionsManager: ExtensionsManager? = null
    private var boundCamera: Camera? = null
    private var imageCapture: ImageCapture? = null
    private var previewUseCase: Preview? = null

    suspend fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        lensFacing: Int,
        aspectRatio: CameraAspectRatio,
        flashSetting: FlashSetting,
        requestedExtension: HardwareExtensionMode,
        onTelemetryUpdated: (SensorTelemetry) -> Unit,
        onZoomChanged: (Float) -> Unit
    ) {
        val provider = getOrInitCameraProvider()
        val extManager = getOrInitExtensionsManager(provider)

        val baseSelector = CameraSelector.Builder()
            .requireLensFacing(lensFacing)
            .build()

        // Query real OEM hardware extensions available on this device (e.g. Realme 13 Pro+ HDR/Night/Bokeh)
        val availableExtensions = buildList {
            add(HardwareExtensionMode.NONE)
            if (extManager != null) {
                if (safeIsExtensionAvailable(extManager, baseSelector, ExtensionMode.AUTO)) add(HardwareExtensionMode.AUTO)
                if (safeIsExtensionAvailable(extManager, baseSelector, ExtensionMode.HDR)) add(HardwareExtensionMode.HDR)
                if (safeIsExtensionAvailable(extManager, baseSelector, ExtensionMode.NIGHT)) add(HardwareExtensionMode.NIGHT)
                if (safeIsExtensionAvailable(extManager, baseSelector, ExtensionMode.BOKEH)) add(HardwareExtensionMode.BOKEH)
            }
        }

        val activeExt = if (requestedExtension in availableExtensions) requestedExtension else HardwareExtensionMode.NONE
        val finalSelector = if (activeExt != HardwareExtensionMode.NONE && extManager != null) {
            runCatching {
                extManager.getExtensionEnabledCameraSelector(baseSelector, activeExt.toCameraXMode())
            }.getOrDefault(baseSelector)
        } else {
            baseSelector
        }

        val targetAspect = when (aspectRatio) {
            CameraAspectRatio.RATIO_4_3 -> AspectRatio.RATIO_4_3
            CameraAspectRatio.RATIO_16_9 -> AspectRatio.RATIO_16_9
        }

        val resolutionSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(
                AspectRatioStrategy(targetAspect, AspectRatioStrategy.FALLBACK_RULE_AUTO)
            )
            .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
            .build()

        val displayRotation = getCurrentDisplayRotation()

        val preview = Preview.Builder()
            .setResolutionSelector(resolutionSelector)
            .setTargetRotation(displayRotation)
            .build().apply {
                surfaceProvider = previewView.surfaceProvider
            }

        val captureBuilder = ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .setJpegQuality(100)
            .setResolutionSelector(resolutionSelector)
            .setTargetRotation(displayRotation)
            .setFlashMode(flashSetting.toCameraXFlashMode())

        val capture = captureBuilder.build()

        provider.unbindAll()
        val camera = provider.bindToLifecycle(
            lifecycleOwner,
            finalSelector,
            preview,
            capture
        )

        boundCamera = camera
        previewUseCase = preview
        imageCapture = capture

        // Apply torch if selected
        if (camera.cameraInfo.hasFlashUnit()) {
            camera.cameraControl.enableTorch(flashSetting == FlashSetting.TORCH)
        }

        // Extract genuine hardware telemetry from Camera2CameraInfo
        val telemetry = extractSensorTelemetry(camera, availableExtensions, capture)
        onTelemetryUpdated(telemetry)

        // Observe live hardware zoom ratio
        camera.cameraInfo.zoomState.observe(lifecycleOwner) { zoomState ->
            if (zoomState != null) {
                onZoomChanged(zoomState.zoomRatio)
            }
        }
    }

    fun setZoomRatio(ratio: Float) {
        val camera = boundCamera ?: return
        val zoomState = camera.cameraInfo.zoomState.value
        val clamped = if (zoomState != null) {
            ratio.coerceIn(zoomState.minZoomRatio, zoomState.maxZoomRatio)
        } else {
            ratio.coerceIn(1f, 8f)
        }
        camera.cameraControl.setZoomRatio(clamped)
    }

    fun scaleZoomBy(factor: Float) {
        val camera = boundCamera ?: return
        val zoomState = camera.cameraInfo.zoomState.value ?: return
        val target = (zoomState.zoomRatio * factor).coerceIn(zoomState.minZoomRatio, zoomState.maxZoomRatio)
        camera.cameraControl.setZoomRatio(target)
    }

    fun setExposureCompensationIndex(index: Int) {
        val camera = boundCamera ?: return
        val expState = camera.cameraInfo.exposureState
        if (!expState.isExposureCompensationSupported) return
        val range = expState.exposureCompensationRange
        camera.cameraControl.setExposureCompensationIndex(index.coerceIn(range.lower, range.upper))
    }

    fun setFlashSetting(setting: FlashSetting) {
        imageCapture?.flashMode = setting.toCameraXFlashMode()
        val camera = boundCamera ?: return
        if (camera.cameraInfo.hasFlashUnit()) {
            camera.cameraControl.enableTorch(setting == FlashSetting.TORCH)
        }
    }

    fun tapToFocus(previewView: PreviewView, x: Float, y: Float) {
        val camera = boundCamera ?: return
        val point = previewView.meteringPointFactory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
            .setAutoCancelDuration(4, TimeUnit.SECONDS)
            .build()
        camera.cameraControl.startFocusAndMetering(action)
    }

    suspend fun captureRawNativeJpegToFile(tempFile: File): File = suspendCancellableCoroutine { cont ->
        val capture = imageCapture
        if (capture == null) {
            cont.resumeWithException(IllegalStateException("Kamera belum siap"))
            return@suspendCancellableCoroutine
        }
        capture.targetRotation = getCurrentDisplayRotation()
        val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
        capture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    if (cont.isActive) cont.resume(tempFile)
                }

                override fun onError(exception: ImageCaptureException) {
                    Log.e(TAG, "Image capture failed", exception)
                    if (cont.isActive) cont.resumeWithException(exception)
                }
            }
        )
    }

    fun release() {
        runCatching { cameraProvider?.unbindAll() }
        boundCamera = null
        imageCapture = null
        previewUseCase = null
    }

    private fun getCurrentDisplayRotation(): Int {
        val dm = context.getSystemService(DisplayManager::class.java)
        return dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0
    }

    private suspend fun getOrInitCameraProvider(): ProcessCameraProvider {
        cameraProvider?.let { return it }
        return suspendCancellableCoroutine { cont ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener({
                try {
                    val provider = future.get()
                    cameraProvider = provider
                    if (cont.isActive) cont.resume(provider)
                } catch (e: Exception) {
                    if (cont.isActive) cont.resumeWithException(e)
                }
            }, ContextCompat.getMainExecutor(context))
        }
    }

    private suspend fun getOrInitExtensionsManager(provider: ProcessCameraProvider): ExtensionsManager? {
        extensionsManager?.let { return it }
        return suspendCancellableCoroutine { cont ->
            val future = ExtensionsManager.getInstanceAsync(context, provider)
            future.addListener({
                val manager = runCatching { future.get() }.getOrNull()
                extensionsManager = manager
                if (cont.isActive) cont.resume(manager)
            }, ContextCompat.getMainExecutor(context))
        }
    }

    private fun safeIsExtensionAvailable(
        manager: ExtensionsManager,
        selector: CameraSelector,
        mode: Int
    ): Boolean = runCatching { manager.isExtensionAvailable(selector, mode) }.getOrDefault(false)

    @OptIn(ExperimentalCamera2Interop::class)
    private fun extractSensorTelemetry(
        camera: Camera,
        availableExtensions: List<HardwareExtensionMode>,
        capture: ImageCapture
    ): SensorTelemetry {
        val info = camera.cameraInfo
        val zoom = info.zoomState.value
        val minZ = zoom?.minZoomRatio ?: 1.0f
        val maxZ = zoom?.maxZoomRatio ?: 6.0f
        val curZ = zoom?.zoomRatio ?: 1.0f

        val presets = buildList {
            if (minZ <= 0.65f) add(0.6f)
            add(1.0f)
            if (maxZ >= 2.0f) add(2.0f)
            if (maxZ >= 3.0f) add(3.0f)
            if (maxZ >= 6.0f) add(6.0f)
        }

        val exp = info.exposureState
        val expMin = if (exp.isExposureCompensationSupported) exp.exposureCompensationRange.lower else 0
        val expMax = if (exp.isExposureCompensationSupported) exp.exposureCompensationRange.upper else 0
        val expIdx = if (exp.isExposureCompensationSupported) exp.exposureCompensationIndex else 0
        val expStep = if (exp.isExposureCompensationSupported) exp.exposureCompensationStep.toFloat() else 0.33f

        var mpLabel = "Native Max"
        var maxResLabel = "Sensor Asli"
        var apertureLabel = "f/1.9"
        var focalLabel = "24mm"
        var hwLevelLabel = "Camera2 Pro"

        runCatching {
            val c2 = Camera2CameraInfo.from(info)
            val activeArray = c2.getCameraCharacteristic(CameraCharacteristics.SENSOR_INFO_ACTIVE_ARRAY_SIZE)
            if (activeArray != null && activeArray.width() > 0 && activeArray.height() > 0) {
                val mp = (activeArray.width().toLong() * activeArray.height().toLong()) / 1_000_000.0
                mpLabel = "${mp.roundToInt()}MP"
                maxResLabel = "${activeArray.width()}×${activeArray.height()}"
            }
            val apertures = c2.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_APERTURES)
            if (apertures != null && apertures.isNotEmpty()) {
                apertureLabel = String.format(Locale.US, "f/%.1f", apertures[0])
            }
            val focals = c2.getCameraCharacteristic(CameraCharacteristics.LENS_INFO_AVAILABLE_FOCAL_LENGTHS)
            if (focals != null && focals.isNotEmpty()) {
                focalLabel = String.format(Locale.US, "%.1fmm", focals[0])
            }
            val level = c2.getCameraCharacteristic(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL)
            hwLevelLabel = when (level) {
                CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> "LEVEL 3 PRO"
                CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> "FULL RAW/HAL"
                CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> "LIMITED HAL"
                else -> "Camera2 Native"
            }
        }

        // Also inspect bound capture resolution if already resolved
        capture.resolutionInfo?.resolution?.let { res ->
            val mp = (res.width.toLong() * res.height.toLong()) / 1_000_000.0
            if (mp >= 1.0) {
                maxResLabel = "${res.width}×${res.height}"
                mpLabel = String.format(Locale.US, "%.0fMP", mp)
            }
        }

        val supportsUltraHdr = runCatching {
            val caps = ImageCapture.getImageCaptureCapabilities(info)
            caps.supportedOutputFormats.contains(ImageCapture.OUTPUT_FORMAT_JPEG_ULTRA_HDR)
        }.getOrDefault(false)

        val modelName = buildString {
            val brand = Build.BRAND?.replaceFirstChar { it.uppercase() }.orEmpty()
            val model = Build.MODEL.orEmpty()
            if (model.startsWith(brand, ignoreCase = true)) append(model)
            else append("$brand $model".trim())
        }.ifBlank { "Android Camera" }

        return SensorTelemetry(
            deviceModel = modelName,
            sensorMegapixels = mpLabel,
            maxResolutionLabel = maxResLabel,
            apertureLabel = apertureLabel,
            focalLengthLabel = focalLabel,
            hardwareLevelLabel = hwLevelLabel,
            supportsUltraHdr = supportsUltraHdr,
            minZoom = minZ,
            maxZoom = maxZ,
            currentZoom = curZ,
            zoomPresets = presets,
            exposureIndex = expIdx,
            exposureMin = expMin,
            exposureMax = expMax,
            exposureStep = expStep,
            availableExtensions = availableExtensions
        )
    }

    private fun FlashSetting.toCameraXFlashMode(): Int = when (this) {
        FlashSetting.AUTO -> ImageCapture.FLASH_MODE_AUTO
        FlashSetting.ON -> ImageCapture.FLASH_MODE_ON
        FlashSetting.OFF, FlashSetting.TORCH -> ImageCapture.FLASH_MODE_OFF
    }

    private fun HardwareExtensionMode.toCameraXMode(): Int = when (this) {
        HardwareExtensionMode.NONE -> ExtensionMode.NONE
        HardwareExtensionMode.AUTO -> ExtensionMode.AUTO
        HardwareExtensionMode.HDR -> ExtensionMode.HDR
        HardwareExtensionMode.NIGHT -> ExtensionMode.NIGHT
        HardwareExtensionMode.BOKEH -> ExtensionMode.BOKEH
    }

    companion object {
        private const val TAG = "CameraProController"
    }
}
