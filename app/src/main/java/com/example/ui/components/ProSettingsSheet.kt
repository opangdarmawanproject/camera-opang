package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Camera
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CameraAspectRatio
import com.example.model.GridOverlayMode
import com.example.model.HardwareExtensionMode
import com.example.model.SensorTelemetry
import com.example.ui.theme.CinemaEmerald
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.CinemaObsidian
import com.example.ui.theme.CinemaOutline
import com.example.ui.theme.CinemaSurface
import com.example.ui.theme.CinemaSurfaceVariant

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ProSettingsSheet(
    telemetry: SensorTelemetry,
    dualSaveEnabled: Boolean,
    gridMode: GridOverlayMode,
    aspectRatio: CameraAspectRatio,
    activeExtension: HardwareExtensionMode,
    onDualSaveChanged: (Boolean) -> Unit,
    onGridModeChanged: (GridOverlayMode) -> Unit,
    onAspectRatioChanged: (CameraAspectRatio) -> Unit,
    onExtensionChanged: (HardwareExtensionMode) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CinemaSurface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 4.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            imageVector = Icons.Rounded.Camera,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Mesin Kamera Native 2026",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "100% Gratis • Offline • Tanpa Token • Tanpa API Key",
                            style = MaterialTheme.typography.bodySmall,
                            color = CinemaEmerald
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_settings_button")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            // Detected Real Hardware Telemetry Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CinemaSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = CinemaEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.label_sensor_info),
                            style = MaterialTheme.typography.titleSmall,
                            color = CinemaEmerald
                        )
                    }
                    TelemetryRow("Perangkat", telemetry.deviceModel)
                    TelemetryRow("Sensor & Resolusi", "${telemetry.sensorMegapixels} (${telemetry.maxResolutionLabel})")
                    TelemetryRow("Optik & Bukaan", "${telemetry.focalLengthLabel} • ${telemetry.apertureLabel}")
                    TelemetryRow("Level Hardware", telemetry.hardwareLevelLabel)
                    TelemetryRow("Kualitas Output", "MAXIMIZE_QUALITY • JPEG 100% • EXIF Utuh")
                    if (telemetry.supportsUltraHdr) {
                        TelemetryRow("Ultra HDR Sensor", "Didukung oleh Perangkat")
                    }
                }
            }

            // OEM Hardware Extensions (auto-detected from CameraX ExtensionsManager)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Mode Pemrosesan Sensor Hardware (OEM)",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Menggunakan pipeline asli pabrikan (Realme/Camera2) bila tersedia di perangkat.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    telemetry.availableExtensions.forEach { ext ->
                        FilterChip(
                            selected = activeExtension == ext,
                            onClick = { onExtensionChanged(ext) },
                            label = { Text(ext.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaGold,
                                selectedLabelColor = CinemaObsidian
                            ),
                            modifier = Modifier.testTag("ext_chip_${ext.name.lowercase()}")
                        )
                    }
                }
            }

            // Dual Save Toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CinemaSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CinemaOutline, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = stringResource(R.string.label_dual_save),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.label_dual_save_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = dualSaveEnabled,
                        onCheckedChange = onDualSaveChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = CinemaObsidian,
                            checkedTrackColor = CinemaGold
                        ),
                        modifier = Modifier.testTag("dual_save_switch")
                    )
                }
            }

            // Aspect Ratio
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Rasio Aspek Sensor", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CameraAspectRatio.entries.forEach { ratio ->
                        FilterChip(
                            selected = aspectRatio == ratio,
                            onClick = { onAspectRatioChanged(ratio) },
                            label = { Text(ratio.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaGold,
                                selectedLabelColor = CinemaObsidian
                            ),
                            modifier = Modifier.testTag("ratio_chip_${ratio.name.lowercase()}")
                        )
                    }
                }
            }

            // Composition Grid
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Panduan Komposisi Viewfinder", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GridOverlayMode.entries.forEach { mode ->
                        FilterChip(
                            selected = gridMode == mode,
                            onClick = { onGridModeChanged(mode) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CinemaGold,
                                selectedLabelColor = CinemaObsidian
                            ),
                            modifier = Modifier.testTag("grid_chip_${mode.name.lowercase()}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
