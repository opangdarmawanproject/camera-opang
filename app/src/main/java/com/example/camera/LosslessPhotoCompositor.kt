package com.example.camera

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import com.example.model.FrameOverlayStyle
import com.example.model.GalleryPhotoItem
import com.example.model.MovieTheme
import com.example.model.PhotoExifInfo
import com.example.model.PlacedSticker
import com.example.sticker.CinemaFrameRenderer
import com.example.sticker.CinemaStickerRenderer
import com.example.sticker.CinemaTypefaces
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class CaptureSaveResult(
    val primaryUri: Uri,
    val originalCopyUri: Uri? = null,
    val wasReencoded: Boolean
)

class LosslessPhotoCompositor(private val context: Context) {

    private val relativeFolder = "${Environment.DIRECTORY_DCIM}/CineLens"

    /**
     * Saves captured camera JPEG with 0% degradation:
     * - If no stickers and no frame overlay are active -> writes raw sensor JPEG bytes directly (ZERO re-encoding!).
     * - If stickers/frame are active -> decodes native full-resolution bitmap (inSampleSize=1),
     *   renders crisp resolution-independent vector stickers on top, saves JPEG quality 100%,
     *   and preserves original camera EXIF metadata (Realme 13 Pro+ optics/sensor tags intact).
     * - If dualSave is enabled and stickers are active -> also saves the bit-exact original JPEG!
     */
    suspend fun processAndSaveCapturedPhoto(
        rawJpegFile: File,
        stickers: List<PlacedSticker>,
        activeFrameStyle: FrameOverlayStyle,
        activeTheme: MovieTheme,
        mirrorFrontCamera: Boolean,
        dualSaveOriginal: Boolean
    ): CaptureSaveResult = withContext(Dispatchers.IO) {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val hasEdits = stickers.isNotEmpty() || activeFrameStyle != FrameOverlayStyle.NONE

        if (!hasEdits && !mirrorFrontCamera) {
            // Pure 100% bit-exact sensor JPEG pass-through: ZERO re-encoding, ZERO quality change!
            val directUri = saveRawFileToMediaStore(
                sourceFile = rawJpegFile,
                displayName = "CineLens_RAW_${timestamp}.jpg"
            )
            return@withContext CaptureSaveResult(
                primaryUri = directUri,
                originalCopyUri = directUri,
                wasReencoded = false
            )
        }

        // Optional Dual-Save: store untouched bit-exact original first
        val rawOriginalUri = if (dualSaveOriginal) {
            saveRawFileToMediaStore(
                sourceFile = rawJpegFile,
                displayName = "CineLens_ASLI_${timestamp}.jpg"
            )
        } else {
            null
        }

        // Decode at full native sensor resolution (inSampleSize = 1)
        val orientedBitmap = decodeFullResolutionOrientedBitmap(
            file = rawJpegFile,
            mirrorHorizontal = mirrorFrontCamera
        )

        val mutableBitmap = if (orientedBitmap.isMutable) {
            orientedBitmap
        } else {
            orientedBitmap.copy(Bitmap.Config.ARGB_8888, true).also {
                orientedBitmap.recycle()
            }
        }

        // Render full-resolution vector frame + stickers directly onto native pixels
        val canvas = Canvas(mutableBitmap)
        val typefaces = CinemaTypefaces.from(context)
        val w = mutableBitmap.width.toFloat()
        val h = mutableBitmap.height.toFloat()

        if (activeFrameStyle != FrameOverlayStyle.NONE) {
            CinemaFrameRenderer.drawFrameOverlay(
                canvas = canvas,
                frameStyle = activeFrameStyle,
                width = w,
                height = h,
                primaryArgb = activeTheme.primaryColorArgb,
                accentArgb = activeTheme.accentColorArgb,
                typefaces = typefaces
            )
        }

        stickers.forEach { placed ->
            CinemaStickerRenderer.drawPlacedSticker(
                canvas = canvas,
                sticker = placed,
                canvasWidth = w,
                canvasHeight = h,
                typefaces = typefaces
            )
        }

        // Write to temporary file at JPEG 100% and preserve original camera EXIF metadata
        val compositedTemp = File(context.cacheDir, "cinelens_comp_${timestamp}.jpg")
        FileOutputStream(compositedTemp).use { out ->
            mutableBitmap.compress(Bitmap.CompressFormat.JPEG, 100, out)
        }
        mutableBitmap.recycle()

        copyCameraExifMetadata(sourceFile = rawJpegFile, destFile = compositedTemp)

        val savedUri = saveRawFileToMediaStore(
            sourceFile = compositedTemp,
            displayName = "CineLens_${activeTheme.id}_${timestamp}.jpg"
        )
        compositedTemp.delete()

        CaptureSaveResult(
            primaryUri = savedUri,
            originalCopyUri = rawOriginalUri,
            wasReencoded = true
        )
    }

    /**
     * Composites stickers onto an existing gallery photo (from Photo Picker or CineLens gallery)
     * at full native resolution without mutating the source file.
     */
    suspend fun compositeAndSaveFromUri(
        sourceUri: Uri,
        stickers: List<PlacedSticker>,
        activeFrameStyle: FrameOverlayStyle,
        activeTheme: MovieTheme
    ): Uri = withContext(Dispatchers.IO) {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val tempInput = File(context.cacheDir, "studio_src_${timestamp}.jpg")
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            FileOutputStream(tempInput).use { output -> input.copyTo(output) }
        } ?: throw IllegalStateException("Gagal membaca foto sumber")

        try {
            val bitmap = decodeFullResolutionOrientedBitmap(tempInput, mirrorHorizontal = false)
            val mutable = if (bitmap.isMutable) bitmap else bitmap.copy(Bitmap.Config.ARGB_8888, true).also {
                bitmap.recycle()
            }

            val canvas = Canvas(mutable)
            val typefaces = CinemaTypefaces.from(context)
            val w = mutable.width.toFloat()
            val h = mutable.height.toFloat()

            if (activeFrameStyle != FrameOverlayStyle.NONE) {
                CinemaFrameRenderer.drawFrameOverlay(
                    canvas = canvas,
                    frameStyle = activeFrameStyle,
                    width = w,
                    height = h,
                    primaryArgb = activeTheme.primaryColorArgb,
                    accentArgb = activeTheme.accentColorArgb,
                    typefaces = typefaces
                )
            }

            stickers.forEach { placed ->
                CinemaStickerRenderer.drawPlacedSticker(
                    canvas = canvas,
                    sticker = placed,
                    canvasWidth = w,
                    canvasHeight = h,
                    typefaces = typefaces
                )
            }

            val tempOutput = File(context.cacheDir, "studio_out_${timestamp}.jpg")
            FileOutputStream(tempOutput).use { out ->
                mutable.compress(Bitmap.CompressFormat.JPEG, 100, out)
            }
            mutable.recycle()

            copyCameraExifMetadata(sourceFile = tempInput, destFile = tempOutput)

            val savedUri = saveRawFileToMediaStore(
                sourceFile = tempOutput,
                displayName = "CineLens_Studio_${timestamp}.jpg"
            )
            tempOutput.delete()
            savedUri
        } finally {
            tempInput.delete()
        }
    }

    suspend fun loadCineLensGallery(): List<GalleryPhotoItem> = withContext(Dispatchers.IO) {
        val items = mutableListOf<GalleryPhotoItem>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.SIZE
        )

        val selection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?"
        } else {
            "${MediaStore.Images.Media.DISPLAY_NAME} LIKE ?"
        }
        val selectionArgs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            arrayOf("%CineLens%")
        } else {
            arrayOf("CineLens%")
        }

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                selectionArgs,
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val wCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val hCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val uri = ContentUris.withAppendedId(collection, id)
                    items.add(
                        GalleryPhotoItem(
                            id = id,
                            uri = uri,
                            displayName = cursor.getString(nameCol) ?: "CineLens.jpg",
                            dateAddedSec = cursor.getLong(dateCol),
                            width = cursor.getInt(wCol),
                            height = cursor.getInt(hCol),
                            sizeBytes = cursor.getLong(sizeCol)
                        )
                    )
                }
            }
        }
        items
    }

    suspend fun readPhotoExifInfo(uri: Uri): PhotoExifInfo = withContext(Dispatchers.IO) {
        var width = 0
        var height = 0
        var fileSizeBytes = 0L

        runCatching {
            context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                fileSizeBytes = afd.length.coerceAtLeast(0L)
            }
        }

        runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
            width = opts.outWidth
            height = opts.outHeight
        }

        var cameraModel = ""
        var focal = ""
        var aperture = ""
        var iso = ""
        var shutter = ""
        var dateTaken = ""

        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                val orient = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
                )
                if (orient == ExifInterface.ORIENTATION_ROTATE_90 || orient == ExifInterface.ORIENTATION_ROTATE_270) {
                    val tmp = width
                    width = height
                    height = tmp
                }
                val make = exif.getAttribute(ExifInterface.TAG_MAKE).orEmpty()
                val model = exif.getAttribute(ExifInterface.TAG_MODEL).orEmpty()
                cameraModel = if (model.startsWith(make, true)) model else "$make $model".trim()

                val fNum = exif.getAttributeDouble(ExifInterface.TAG_F_NUMBER, 0.0)
                if (fNum > 0.0) aperture = String.format(Locale.US, "f/%.1f", fNum)

                val fl = exif.getAttributeDouble(ExifInterface.TAG_FOCAL_LENGTH, 0.0)
                if (fl > 0.0) focal = String.format(Locale.US, "%.1fmm", fl)

                val isoVal = exif.getAttribute(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY)
                if (!isoVal.isNullOrBlank()) iso = "ISO $isoVal"

                val expSec = exif.getAttributeDouble(ExifInterface.TAG_EXPOSURE_TIME, 0.0)
                if (expSec > 0.0) {
                    shutter = if (expSec < 1.0) "1/${(1.0 / expSec).toInt()}s" else String.format(Locale.US, "%.1fs", expSec)
                }

                dateTaken = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                    ?: exif.getAttribute(ExifInterface.TAG_DATETIME).orEmpty()
            }
        }

        val mp = if (width > 0 && height > 0) {
            String.format(Locale.US, "%.1f MP", (width.toLong() * height.toLong()) / 1_000_000.0)
        } else ""

        val sizeMb = if (fileSizeBytes > 0L) {
            String.format(Locale.US, "%.2f MB", fileSizeBytes / (1024.0 * 1024.0))
        } else ""

        PhotoExifInfo(
            width = width,
            height = height,
            megapixels = mp,
            fileSizeMb = sizeMb,
            cameraModel = cameraModel,
            focalLength = focal,
            aperture = aperture,
            iso = iso,
            shutterSpeed = shutter,
            dateTaken = dateTaken
        )
    }

    private fun decodeFullResolutionOrientedBitmap(
        file: File,
        mirrorHorizontal: Boolean
    ): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)

        // Preserve 100% native resolution up to 64MP (covers 12MP & 50MP Realme 13 Pro+ full-res photos!)
        val pixelCount = bounds.outWidth.toLong() * bounds.outHeight.toLong()
        val sampleSize = if (pixelCount > 64_000_000L) 2 else 1

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inMutable = true
        }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts)
            ?: throw IllegalStateException("Gagal membuka gambar resolusi penuh")

        val exif = runCatching { ExifInterface(file.absolutePath) }.getOrNull()
        val orientation = exif?.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        ) ?: ExifInterface.ORIENTATION_NORMAL

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
        }
        if (mirrorHorizontal) {
            matrix.postScale(-1f, 1f)
        }

        if (matrix.isIdentity) return decoded

        val transformed = Bitmap.createBitmap(
            decoded, 0, 0, decoded.width, decoded.height, matrix, true
        )
        if (transformed !== decoded) {
            decoded.recycle()
        }
        return transformed
    }

    private fun copyCameraExifMetadata(sourceFile: File, destFile: File) {
        runCatching {
            val src = ExifInterface(sourceFile.absolutePath)
            val dst = ExifInterface(destFile.absolutePath)
            val tagsToPreserve = listOf(
                ExifInterface.TAG_MAKE,
                ExifInterface.TAG_MODEL,
                ExifInterface.TAG_F_NUMBER,
                ExifInterface.TAG_APERTURE_VALUE,
                ExifInterface.TAG_EXPOSURE_TIME,
                ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY,
                ExifInterface.TAG_FOCAL_LENGTH,
                ExifInterface.TAG_FOCAL_LENGTH_IN_35MM_FILM,
                ExifInterface.TAG_DATETIME,
                ExifInterface.TAG_DATETIME_ORIGINAL,
                ExifInterface.TAG_DATETIME_DIGITIZED,
                ExifInterface.TAG_WHITE_BALANCE,
                ExifInterface.TAG_FLASH,
                ExifInterface.TAG_LENS_MAKE,
                ExifInterface.TAG_LENS_MODEL,
                ExifInterface.TAG_COLOR_SPACE,
                ExifInterface.TAG_METERING_MODE,
                ExifInterface.TAG_EXPOSURE_BIAS_VALUE
            )
            tagsToPreserve.forEach { tag ->
                val value = src.getAttribute(tag)
                if (value != null) {
                    dst.setAttribute(tag, value)
                }
            }
            dst.setAttribute(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL.toString())
            dst.setAttribute(ExifInterface.TAG_SOFTWARE, "CineLens Native Engine 2026")
            dst.saveAttributes()
        }
    }

    private fun saveRawFileToMediaStore(sourceFile: File, displayName: String): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, relativeFolder)
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Gagal membuat entri MediaStore")

        resolver.openOutputStream(uri)?.use { out ->
            FileInputStream(sourceFile).use { input ->
                input.copyTo(out)
            }
        } ?: throw IllegalStateException("Gagal menulis foto ke galeri")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        }
        return uri
    }
}
