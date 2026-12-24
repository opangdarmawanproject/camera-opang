package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.MovieThemesCatalog
import com.example.ui.components.InteractiveStickerLayer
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

@Composable
fun StudioEditorScreen(
    uiState: CineLensUiState,
    viewModel: CineLensViewModel,
    onBack: () -> Unit,
    onSharePhoto: (Uri) -> Unit
) {
    BackHandler(onBack = onBack)

    var showVault by remember { mutableStateOf(false) }
    var showExifCard by remember { mutableStateOf(false) }
    var comparingOriginal by remember { mutableStateOf(false) }

    val photoUri = uiState.studioPhotoUri
    val exif = uiState.studioExifInfo
    val photoAspect = remember(exif.width, exif.height) {
        if (exif.width > 0 && exif.height > 0) {
            (exif.width.toFloat() / exif.height.toFloat()).coerceIn(0.45f, 2.2f)
        } else 3f / 4f
    }

    val selectedSticker = remember(uiState.studioStickers, uiState.studioSelectedStickerId) {
        uiState.studioStickers.firstOrNull { it.instanceId == uiState.studioSelectedStickerId }
    }
    val hasStudioEdits = uiState.studioStickers.isNotEmpty() || uiState.studioFrameEnabled
    val activeTheme = uiState.studioTheme
    val themeColor = Color(activeTheme.primaryColorArgb)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaObsidian)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Studio Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("studio_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.label_studio_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        val resText = if (exif.width > 0) {
                            "${exif.width}×${exif.height} • ${exif.megapixels} • ${exif.fileSizeMb}"
                        } else {
                            "Resolusi Penuh Asli (JPEG 100%)"
                        }
                        Text(
                            text = resText,
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaEmerald
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showExifCard = !showExifCard },
                        modifier = Modifier.testTag("studio_exif_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "Lihat metadata EXIF asli",
                            tint = if (showExifCard) CinemaGold else Color.White
                        )
                    }
                    if (photoUri != null) {
                        IconButton(
                            onClick = { onSharePhoto(photoUri) },
                            modifier = Modifier.testTag("studio_share_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.cd_share_photo),
                                tint = Color.White
                            )
                        }
                    }
                }
            }

            // Expandable EXIF Proof Strip
            AnimatedVisibility(visible = showExifCard) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CinemaSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .border(1.dp, CinemaOutline, RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = CinemaEmerald,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Bukti Metadata EXIF & Sensor Asli",
                                style = MaterialTheme.typography.titleSmall,
                                color = CinemaEmerald
                            )
                        }
                        val details = listOfNotNull(
                            exif.cameraModel.takeIf { it.isNotBlank() },
                            "${exif.width}×${exif.height} (${exif.megapixels})".takeIf { exif.width > 0 },
                            exif.fileSizeMb.takeIf { it.isNotBlank() },
                            exif.aperture.takeIf { it.isNotBlank() },
                            exif.focalLength.takeIf { it.isNotBlank() },
                            exif.iso.takeIf { it.isNotBlank() },
                            exif.shutterSpeed.takeIf { it.isNotBlank() }
                        ).joinToString(" • ")
                        Text(
                            text = details.ifBlank { "Foto resolusi penuh siap diedit tanpa penurunan resolusi." },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Center Photo + Exact Aspect-Matched Sticker Canvas
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                if (photoUri != null) {
                    Box(
                        modifier = Modifier
                            .aspectRatio(photoAspect, matchHeightConstraintsFirst = photoAspect < 1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.Black)
                    ) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Pratinjau foto studio",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )

                        InteractiveStickerLayer(
                            stickers = uiState.studioStickers,
                            selectedStickerId = uiState.studioSelectedStickerId,
                            activeFrameStyle = uiState.studioFrameStyle,
                            activeTheme = uiState.studioTheme,
                            hideOverlaysTemporarily = comparingOriginal,
                            onSelectSticker = { id -> viewModel.selectSticker(id, forStudio = true) },
                            onTransformSticker = { id, dx, dy, zoom, rot ->
                                viewModel.transformSticker(id, dx, dy, zoom, rot, forStudio = true)
                            }
                        )
                    }
                }

                // Hold to Compare Original Pill
                if (hasStudioEdits) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CinemaSurface.copy(alpha = 0.88f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .border(1.dp, CinemaOutline, RoundedCornerShape(50))
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        comparingOriginal = true
                                        tryAwaitRelease()
                                        comparingOriginal = false
                                    }
                                )
                            }
                            .testTag("studio_compare_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Compare,
                                contentDescription = stringResource(R.string.cd_compare_original),
                                tint = CinemaGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (comparingOriginal) "Asli" else "Tahan: Asli",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }

                // Floating Selected Sticker Inspector
                androidx.compose.animation.AnimatedVisibility(
                    visible = selectedSticker != null,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                ) {
                    selectedSticker?.let { st ->
                        StickerInspectorBar(
                            sticker = st,
                            onFlip = { viewModel.flipSticker(st.instanceId, forStudio = true) },
                            onDuplicate = { viewModel.duplicateSticker(st.instanceId, forStudio = true) },
                            onDelete = { viewModel.deleteSticker(st.instanceId, forStudio = true) },
                            onOpacityChange = { v -> viewModel.updateStickerOpacity(st.instanceId, v, forStudio = true) },
                            onGlowChange = { v -> viewModel.updateStickerGlow(st.instanceId, v, forStudio = true) },
                            onDone = { viewModel.selectSticker(null, forStudio = true) }
                        )
                    }
                }

                // Status confirmation toast
                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.statusBanner != null,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CinemaSurface.copy(alpha = 0.94f),
                        modifier = Modifier.border(1.dp, CinemaEmerald, RoundedCornerShape(50))
                    ) {
                        Text(
                            text = uiState.statusBanner.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Studio Theme & Sticker Picker Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CinemaSurface)
                    .padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Surface(
                            onClick = { showVault = true },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .border(1.dp, CinemaGold, RoundedCornerShape(12.dp))
                                .testTag("studio_open_vault_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MovieFilter,
                                    contentDescription = null,
                                    tint = CinemaGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text("20 Tema", style = MaterialTheme.typography.labelLarge, color = CinemaGold)
                            }
                        }
                    }

                    items(MovieThemesCatalog.themes, key = { it.id }) { theme ->
                        val isSelected = theme.id == activeTheme.id
                        val c = Color(theme.primaryColorArgb)
                        Surface(
                            onClick = { viewModel.selectTheme(theme.id, forStudio = true) },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) c.copy(alpha = 0.22f) else CinemaSurfaceVariant,
                            modifier = Modifier.border(1.dp, if (isSelected) c else CinemaOutline, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(c))
                                Text(
                                    text = "${theme.number}. ${theme.title}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) c else Color.White
                                )
                            }
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .size(width = 74.dp, height = 66.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (uiState.studioFrameEnabled) themeColor.copy(alpha = 0.24f) else CinemaObsidian)
                                .border(1.dp, if (uiState.studioFrameEnabled) themeColor else CinemaOutline, RoundedCornerShape(12.dp))
                                .clickable { viewModel.toggleFrameOverlay(forStudio = true) }
                                .padding(4.dp)
                                .testTag("studio_frame_toggle")
                        ) {
                            Icon(
                                imageVector = if (uiState.studioFrameEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.CropFree,
                                contentDescription = stringResource(R.string.cd_toggle_frame),
                                tint = if (uiState.studioFrameEnabled) themeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (uiState.studioFrameEnabled) "Bingkai ON" else "Bingkai",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (uiState.studioFrameEnabled) themeColor else MaterialTheme.colorScheme.onSurfaceVariant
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
                                .clickable { viewModel.addSticker(sticker, forStudio = true) }
                                .padding(4.dp)
                        ) {
                            StickerThumbnailCanvas(template = sticker, modifier = Modifier.size(42.dp))
                            Text(
                                text = sticker.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Bottom Save Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (hasStudioEdits) {
                        IconButton(
                            onClick = { viewModel.clearAllStickers(forStudio = true) },
                            modifier = Modifier.testTag("studio_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteSweep,
                                contentDescription = stringResource(R.string.cd_clear_stickers),
                                tint = CinemaCrimson
                            )
                        }
                    }

                    Button(
                        onClick = viewModel::saveStudioComposition,
                        enabled = !uiState.isSavingStudio && hasStudioEdits,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CinemaGold,
                            contentColor = CinemaObsidian
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("studio_save_button")
                    ) {
                        if (uiState.isSavingStudio) {
                            CircularProgressIndicator(
                                color = CinemaObsidian,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Save,
                                contentDescription = stringResource(R.string.cd_save_studio),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.size(8.dp))
                            Text(
                                text = "Simpan Resolusi Asli (JPEG 100%)",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
        }
    }

    if (showVault) {
        ThemeVaultSheet(
            activeThemeId = uiState.studioThemeId,
            frameOverlayEnabled = uiState.studioFrameEnabled,
            onSelectThemeAndFrame = { id, enable ->
                viewModel.selectTheme(id, forStudio = true)
                if (uiState.studioFrameEnabled != enable) {
                    viewModel.toggleFrameOverlay(forStudio = true)
                }
            },
            onAddSticker = { tpl -> viewModel.addSticker(tpl, forStudio = true) },
            onDismiss = { showVault = false }
        )
    }
}
