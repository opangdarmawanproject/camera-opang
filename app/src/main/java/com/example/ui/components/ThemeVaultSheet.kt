package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CropFree
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.MovieGenre
import com.example.model.MovieTheme
import com.example.model.MovieThemesCatalog
import com.example.model.StickerTemplate
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaObsidian
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThemeVaultSheet(
    activeThemeId: String,
    frameOverlayEnabled: Boolean,
    onSelectThemeAndFrame: (themeId: String, enableFrame: Boolean) -> Unit,
    onAddSticker: (StickerTemplate) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedGenre by remember { mutableStateOf(MovieGenre.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredThemes = remember(selectedGenre, searchQuery) {
        MovieThemesCatalog.themes.filter { theme ->
            val genreMatch = selectedGenre == MovieGenre.ALL || theme.genre == selectedGenre
            val queryMatch = searchQuery.isBlank() ||
                theme.title.contains(searchQuery, ignoreCase = true) ||
                theme.subtitle.contains(searchQuery, ignoreCase = true) ||
                theme.inspirationTag.contains(searchQuery, ignoreCase = true) ||
                theme.stickers.any { it.name.contains(searchQuery, ignoreCase = true) }
            genreMatch && queryMatch
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CinemaSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MovieFilter,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stringResource(R.string.label_themes_vault),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "100+ Stiker Vektor Tajam & 20 Bingkai Sinema • 100% Gratis",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_vault_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close)
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // Search box
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.label_search_themes),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = CinemaGold
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CinemaGold,
                    unfocusedBorderColor = CinemaOutline,
                    focusedContainerColor = CinemaSurfaceVariant,
                    unfocusedContainerColor = CinemaSurfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("theme_search_input")
            )

            Spacer(Modifier.height(10.dp))

            // Genre filter chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MovieGenre.entries) { genre ->
                    FilterChip(
                        selected = selectedGenre == genre,
                        onClick = { selectedGenre = genre },
                        label = { Text(genre.labelId) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CinemaGold,
                            selectedLabelColor = CinemaObsidian
                        ),
                        modifier = Modifier.testTag("genre_chip_${genre.name.lowercase()}")
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // 20 Movie Theme Cards
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
            ) {
                items(filteredThemes, key = { it.id }) { theme ->
                    val isSelectedTheme = theme.id == activeThemeId
                    MovieThemeVaultCard(
                        theme = theme,
                        isActiveTheme = isSelectedTheme,
                        isFrameEnabled = isSelectedTheme && frameOverlayEnabled,
                        onToggleFrame = {
                            val nextEnable = if (isSelectedTheme) !frameOverlayEnabled else true
                            onSelectThemeAndFrame(theme.id, nextEnable)
                        },
                        onStickerClick = { sticker ->
                            onAddSticker(sticker)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieThemeVaultCard(
    theme: MovieTheme,
    isActiveTheme: Boolean,
    isFrameEnabled: Boolean,
    onToggleFrame: () -> Unit,
    onStickerClick: (StickerTemplate) -> Unit
) {
    val primaryColor = Color(theme.primaryColorArgb)
    val accentColor = Color(theme.accentColorArgb)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CinemaSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isActiveTheme) 1.5.dp else 1.dp,
                brush = if (isActiveTheme) {
                    Brush.horizontalGradient(listOf(primaryColor, accentColor))
                } else {
                    Brush.horizontalGradient(listOf(CinemaOutline, CinemaOutline))
                },
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("theme_card_${theme.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(primaryColor, accentColor))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = theme.number.toString().padStart(2, '0'),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.Black
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = theme.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = theme.inspirationTag,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // 1-Tap Cinema Frame Toggle Pill
                Surface(
                    onClick = onToggleFrame,
                    shape = RoundedCornerShape(12.dp),
                    color = if (isFrameEnabled) primaryColor.copy(alpha = 0.22f) else CinemaObsidian.copy(alpha = 0.7f),
                    modifier = Modifier
                        .border(
                            1.dp,
                            if (isFrameEnabled) primaryColor else CinemaOutline,
                            RoundedCornerShape(12.dp)
                        )
                        .testTag("theme_frame_toggle_${theme.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isFrameEnabled) Icons.Rounded.CheckCircle else Icons.Rounded.CropFree,
                            contentDescription = "Aktifkan bingkai ${theme.frameLabel}",
                            tint = if (isFrameEnabled) primaryColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Bingkai",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isFrameEnabled) primaryColor else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 5 live-rendered vector stickers per theme
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(theme.stickers, key = { it.id }) { sticker ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(82.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CinemaObsidian.copy(alpha = 0.75f))
                            .border(1.dp, CinemaOutline, RoundedCornerShape(14.dp))
                            .clickable { onStickerClick(sticker) }
                            .padding(6.dp)
                            .testTag("vault_sticker_${sticker.id}")
                    ) {
                        StickerThumbnailCanvas(
                            template = sticker,
                            modifier = Modifier
                                .size(64.dp)
                                .padding(2.dp)
                        )
                        Text(
                            text = sticker.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
