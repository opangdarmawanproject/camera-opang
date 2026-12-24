package com.example

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppDestination
import com.example.ui.screens.CameraScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.StudioEditorScreen
import com.example.ui.theme.CineLensTheme
import com.example.viewmodel.CineLensViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            CineLensTheme {
                val viewModel: CineLensViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                // Zero-permission Android Photo Picker (Google Play compliant)
                val photoPickerLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.PickVisualMedia()
                ) { pickedUri: Uri? ->
                    if (pickedUri != null) {
                        viewModel.openPhotoInStudio(pickedUri)
                    }
                }

                val launchPhotoPicker: () -> Unit = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }

                val sharePhoto: (Uri) -> Unit = { uri ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "image/jpeg"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(shareIntent, "Bagikan Foto CineLens"))
                }

                when (uiState.destination) {
                    AppDestination.CAMERA -> CameraScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onLaunchPhotoPicker = launchPhotoPicker
                    )

                    AppDestination.STUDIO -> StudioEditorScreen(
                        uiState = uiState,
                        viewModel = viewModel,
                        onBack = { viewModel.navigateTo(AppDestination.CAMERA) },
                        onSharePhoto = sharePhoto
                    )

                    AppDestination.GALLERY -> GalleryScreen(
                        uiState = uiState,
                        onBack = { viewModel.navigateTo(AppDestination.CAMERA) },
                        onOpenPhoto = viewModel::openPhotoInStudio,
                        onImportFromPhotoPicker = launchPhotoPicker
                    )
                }
            }
        }
    }
}
