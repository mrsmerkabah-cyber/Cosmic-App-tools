package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.codex.CodexInterpreter
import com.example.model.CodexLogType
import com.example.model.CosmicUiState
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CodexAmber
import com.example.ui.theme.CodexOkMint
import com.example.ui.theme.EarthPinRedBright
import java.util.Locale

@Composable
fun CodexPanel(
    state: CosmicUiState,
    onWSliceChange: (Float) -> Unit,
    onXwChange: (Float) -> Unit,
    onTogglePlay: () -> Unit,
    onGoToEarth: () -> Unit,
    onScriptChange: (String) -> Unit,
    onRunCodex: () -> Unit,
    onRestoreDemo: () -> Unit,
    onRunPreset: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 4D Hypercube Controls
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_hypercube_controls).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CodexAmber,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("W-Slice Depth", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = String.format(Locale.US, "%+.2f", state.hypercube.wSlice),
                        style = MaterialTheme.typography.labelLarge,
                        color = CodexAmber,
                    )
                }
                Slider(
                    value = state.hypercube.wSlice,
                    onValueChange = onWSliceChange,
                    valueRange = -1f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = CodexAmber,
                        activeTrackColor = CodexAmber,
                    ),
                    modifier = Modifier.testTag("slider_w_slice"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("XW Rotation", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = String.format(Locale.US, "%.0f°", state.hypercube.xwDeg),
                        style = MaterialTheme.typography.labelLarge,
                        color = CelestialCyan,
                    )
                }
                Slider(
                    value = state.hypercube.xwDeg,
                    onValueChange = onXwChange,
                    valueRange = 0f..360f,
                    colors = SliderDefaults.colors(
                        thumbColor = CelestialCyan,
                        activeTrackColor = CelestialCyan,
                    ),
                    modifier = Modifier.testTag("slider_xw_rotation"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onTogglePlay,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("hypercube_play_button"),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        ),
                        border = BorderStroke(1.dp, CodexAmber.copy(alpha = 0.55f)),
                    ) {
                        Icon(
                            imageVector = if (state.hypercube.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(
                                if (state.hypercube.isPlaying) R.string.action_pause_4d else R.string.action_play_4d,
                            ),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    OutlinedButton(
                        onClick = onGoToEarth,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("codex_go_earth_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = EarthPinRedBright,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_earth), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Metatron Hypercube Codex Editor
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Code,
                        contentDescription = null,
                        tint = CelestialCyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.label_codex_editor).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CelestialCyan,
                    )
                }

                // Quick Preset Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CodexInterpreter.quickPresets.forEach { preset ->
                        FilterChip(
                            selected = false,
                            onClick = { onRunPreset(preset.code) },
                            label = {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                labelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("preset_${preset.label.lowercase().replace(" ", "_")}"),
                        )
                    }
                }

                OutlinedTextField(
                    value = state.codexScript,
                    onValueChange = onScriptChange,
                    textStyle = MaterialTheme.typography.labelLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    minLines = 5,
                    maxLines = 9,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CodexAmber,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    ),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("codex_script_editor"),
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onRunCodex,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("run_codex_button"),
                        shape = MaterialTheme.shapes.small,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        border = BorderStroke(1.dp, CelestialCyan.copy(alpha = 0.65f)),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_run_codex), style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onRestoreDemo,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("restore_demo_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_restore_demo), style = MaterialTheme.typography.labelMedium)
                    }
                }

                // Execution Log
                Text(
                    text = stringResource(R.string.label_codex_log).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    state.codexLog.take(12).forEach { entry ->
                        val color = when (entry.type) {
                            CodexLogType.OK -> CodexOkMint
                            CodexLogType.ERR -> EarthPinRedBright
                            CodexLogType.GEN -> CodexAmber
                        }
                        Text(
                            text = CodexInterpreter.formatOutcome(entry.type, entry.text),
                            style = MaterialTheme.typography.labelSmall,
                            color = color,
                        )
                    }
                }
            }
        }
    }
}
