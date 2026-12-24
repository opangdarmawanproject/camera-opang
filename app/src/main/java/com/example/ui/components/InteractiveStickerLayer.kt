package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FrameOverlayStyle
import com.example.model.MovieTheme
import com.example.model.PlacedSticker
import com.example.model.StickerTemplate
import com.example.sticker.CinemaFrameRenderer
import com.example.sticker.CinemaStickerRenderer
import com.example.sticker.CinemaTypefaces
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSurface
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun InteractiveStickerLayer(
    stickers: List<PlacedSticker>,
    selectedStickerId: String?,
    activeFrameStyle: FrameOverlayStyle,
    activeTheme: MovieTheme,
    onSelectSticker: (String?) -> Unit,
    onTransformSticker: (id: String, dxNorm: Float, dyNorm: Float, zoom: Float, rotDeg: Float) -> Unit,
    modifier: Modifier = Modifier,
    hideOverlaysTemporarily: Boolean = false,
    onPinchEmptyCanvas: (Float) -> Unit = {},
    onTapEmptyCanvas: (Offset) -> Unit = {}
) {
    val context = LocalContext.current
    val typefaces = remember(context) { CinemaTypefaces.from(context) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val latestStickers by rememberUpdatedState(stickers)
    val latestSelectedId by rememberUpdatedState(selectedStickerId)

    Box(
        modifier = modifier
            .fillMaxSize()
            .onSizeChanged { canvasSize = it }
            .pointerInput(Unit) {
                detectTapGestures { tap ->
                    if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTapGestures
                    val hit = findTopHitSticker(
                        stickers = latestStickers,
                        tap = tap,
                        width = canvasSize.width.toFloat(),
                        height = canvasSize.height.toFloat()
                    )
                    if (hit != null) {
                        onSelectSticker(hit.instanceId)
                    } else {
                        if (latestSelectedId != null) {
                            onSelectSticker(null)
                        }
                        onTapEmptyCanvas(tap)
                    }
                }
            }
            .pointerInput(Unit) {
                detectTransformGestures { centroid, pan, zoom, rotation ->
                    if (canvasSize.width == 0 || canvasSize.height == 0) return@detectTransformGestures
                    val w = canvasSize.width.toFloat()
                    val h = canvasSize.height.toFloat()
                    val activeId = latestSelectedId
                        ?: findTopHitSticker(latestStickers, centroid, w, h)?.instanceId
                    if (activeId != null) {
                        if (latestSelectedId != activeId) {
                            onSelectSticker(activeId)
                        }
                        onTransformSticker(
                            activeId,
                            pan.x / w,
                            pan.y / h,
                            zoom,
                            rotation
                        )
                    } else if (abs(zoom - 1f) > 0.005f) {
                        onPinchEmptyCanvas(zoom)
                    }
                }
            }
    ) {
        if (!hideOverlaysTemporarily) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                if (activeFrameStyle != FrameOverlayStyle.NONE) {
                    CinemaFrameRenderer.drawFrameOverlay(
                        canvas = drawContext.canvas.nativeCanvas,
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
                        canvas = drawContext.canvas.nativeCanvas,
                        sticker = placed,
                        canvasWidth = w,
                        canvasHeight = h,
                        typefaces = typefaces
                    )

                    if (placed.instanceId == selectedStickerId) {
                        val baseDim = min(w, h) * placed.scale
                        val aspect = placed.template.aspectRatio.coerceIn(0.6f, 2.8f)
                        val drawW = if (aspect >= 1f) baseDim * aspect.coerceAtMost(1.85f) else baseDim
                        val drawH = if (aspect >= 1f) drawW / aspect else baseDim / aspect
                        val cx = placed.normX * w
                        val cy = placed.normY * h

                        rotate(degrees = placed.rotationDeg, pivot = Offset(cx, cy)) {
                            drawRect(
                                color = CinemaGold,
                                topLeft = Offset(cx - drawW / 2f - 6f, cy - drawH / 2f - 6f),
                                size = androidx.compose.ui.geometry.Size(drawW + 12f, drawH + 12f),
                                style = Stroke(
                                    width = 3.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                                )
                            )
                            val corners = listOf(
                                Offset(cx - drawW / 2f - 6f, cy - drawH / 2f - 6f),
                                Offset(cx + drawW / 2f + 6f, cy - drawH / 2f - 6f),
                                Offset(cx - drawW / 2f - 6f, cy + drawH / 2f + 6f),
                                Offset(cx + drawW / 2f + 6f, cy + drawH / 2f + 6f)
                            )
                            corners.forEach { pt ->
                                drawCircle(color = Color.Black, radius = 9f, center = pt)
                                drawCircle(color = CinemaGold, radius = 6f, center = pt)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun findTopHitSticker(
    stickers: List<PlacedSticker>,
    tap: Offset,
    width: Float,
    height: Float
): PlacedSticker? {
    for (i in stickers.lastIndex downTo 0) {
        val st = stickers[i]
        val baseDim = min(width, height) * st.scale
        val aspect = st.template.aspectRatio.coerceIn(0.6f, 2.8f)
        val drawW = if (aspect >= 1f) baseDim * aspect.coerceAtMost(1.85f) else baseDim
        val drawH = if (aspect >= 1f) drawW / aspect else baseDim / aspect
        val cx = st.normX * width
        val cy = st.normY * height

        val dx = tap.x - cx
        val dy = tap.y - cy
        val rad = Math.toRadians(-st.rotationDeg.toDouble())
        val localX = (dx * cos(rad) - dy * sin(rad)).toFloat()
        val localY = (dx * sin(rad) + dy * cos(rad)).toFloat()

        val pad = 28f
        if (abs(localX) <= drawW / 2f + pad && abs(localY) <= drawH / 2f + pad) {
            return st
        }
    }
    return null
}

@Composable
fun StickerThumbnailCanvas(
    template: StickerTemplate,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val typefaces = remember(context) { CinemaTypefaces.from(context) }

    Canvas(modifier = modifier) {
        val aspect = template.aspectRatio.coerceIn(0.75f, 2.1f)
        val pad = 4f
        val availW = (size.width - pad * 2).coerceAtLeast(1f)
        val availH = (size.height - pad * 2).coerceAtLeast(1f)
        val targetW: Float
        val targetH: Float
        if (availW / availH > aspect) {
            targetH = availH
            targetW = targetH * aspect
        } else {
            targetW = availW
            targetH = targetW / aspect
        }
        val dx = (size.width - targetW) / 2f
        val dy = (size.height - targetH) / 2f
        val native = drawContext.canvas.nativeCanvas
        native.save()
        native.translate(dx, dy)
        CinemaStickerRenderer.drawStickerTemplate(
            canvas = native,
            template = template,
            width = targetW,
            height = targetH,
            typefaces = typefaces,
            alpha = 1f,
            glow = 0.7f
        )
        native.restore()
    }
}

@Composable
fun StickerInspectorBar(
    sticker: PlacedSticker,
    onFlip: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onOpacityChange: (Float) -> Unit,
    onGlowChange: (Float) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSlider by remember { mutableStateOf("opacity") }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .border(1.dp, CinemaOutline, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        color = CinemaSurface.copy(alpha = 0.92f)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = sticker.template.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = CinemaGold,
                    modifier = Modifier.padding(start = 4.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { activeSlider = "opacity" },
                        modifier = Modifier.testTag("sticker_opacity_tab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Opacity,
                            contentDescription = "Atur transparansi",
                            tint = if (activeSlider == "opacity") CinemaGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { activeSlider = "glow" },
                        modifier = Modifier.testTag("sticker_glow_tab")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Atur intensitas cahaya neon",
                            tint = if (activeSlider == "glow") CinemaGold else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onFlip,
                        modifier = Modifier.testTag("sticker_flip_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Flip,
                            contentDescription = stringResource(R.string.cd_flip_sticker),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDuplicate,
                        modifier = Modifier.testTag("sticker_duplicate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.cd_duplicate_sticker),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("sticker_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_sticker),
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDone,
                        modifier = Modifier.testTag("sticker_done_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (activeSlider == "opacity") "Opasitas" else "Efek Glow",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Slider(
                    value = if (activeSlider == "opacity") sticker.opacity else sticker.glowIntensity,
                    onValueChange = { v ->
                        if (activeSlider == "opacity") onOpacityChange(v) else onGlowChange(v)
                    },
                    valueRange = if (activeSlider == "opacity") 0.25f..1f else 0f..1f,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = CinemaGold,
                        activeTrackColor = CinemaGold
                    )
                )
                Text(
                    text = "${(((if (activeSlider == "opacity") sticker.opacity else sticker.glowIntensity) * 100).toInt())}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = CinemaGold
                )
            }
        }
    }
}
