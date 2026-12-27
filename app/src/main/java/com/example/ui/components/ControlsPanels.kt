package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CosmicCatalog
import com.example.model.CosmicObject
import com.example.model.CosmicUiState
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CodexAmber
import com.example.ui.theme.EarthPinRedBright
import java.util.Locale

@Composable
fun ControlsPanels(
    state: CosmicUiState,
    onSelectScale: (Int) -> Unit,
    onAscend: () -> Unit,
    onDive: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectObject: (CosmicObject) -> Unit,
    onEarthLatChange: (String) -> Unit,
    onEarthLonChange: (String) -> Unit,
    onLocateEarth: (Double?, Double?) -> Unit,
    onCustomXChange: (Float) -> Unit,
    onCustomYChange: (Float) -> Unit,
    onCustomZChange: (Float) -> Unit,
    onCustomWChange: (Float) -> Unit,
    onApplyCustomPin: () -> Unit,
    onToggleHypercube: () -> Unit,
    onToggleLabels: () -> Unit,
    onToggleAutoOrbit: () -> Unit,
    onResetView: () -> Unit,
    onTopView: () -> Unit,
    onSideView: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchResults = remember(state.searchQuery) {
        CosmicCatalog.searchObjects(state.searchQuery).take(7)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. Pinpoint by Name Search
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
                    text = stringResource(R.string.label_pinpoint_name).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CelestialCyan,
                )
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.label_search_hint),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = CelestialCyan,
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchChange("") },
                                modifier = Modifier.testTag("search_clear_button"),
                            ) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CelestialCyan,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    ),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_object_input"),
                )

                searchResults.forEachIndexed { i, obj ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectObject(obj) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("search_result_${obj.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = obj.name,
                                style = MaterialTheme.typography.bodyLarge,
                                color = if (obj.isEarthRef) EarthPinRedBright else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${CosmicCatalog.scales[obj.scaleIndex].shortName} · ${obj.category.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = "S${obj.scaleIndex}",
                            style = MaterialTheme.typography.labelMedium,
                            color = CodexAmber,
                        )
                    }
                    if (i < searchResults.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    }
                }
            }
        }

        // 2. Cosmic Address Ladder (7 nested scales)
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
                    text = stringResource(R.string.label_cosmic_ladder).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CelestialCyan,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onAscend,
                        enabled = state.currentScaleIndex > 0,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ladder_ascend_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_ascend), style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onDive,
                        enabled = state.currentScaleIndex < CosmicCatalog.scales.lastIndex,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("ladder_dive_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_dive), style = MaterialTheme.typography.labelLarge)
                    }
                }

                CosmicCatalog.scales.forEach { scale ->
                    val active = scale.index == state.currentScaleIndex
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(MaterialTheme.shapes.small)
                            .clickable { onSelectScale(scale.index) }
                            .testTag("scale_item_${scale.index}"),
                        shape = MaterialTheme.shapes.small,
                        color = if (active) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        },
                        border = BorderStroke(
                            1.dp,
                            if (active) CelestialCyan else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${scale.index} · ${scale.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (active) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                )
                                Text(
                                    text = scale.diameterLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (active) {
                                Text(
                                    text = "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CodexAmber,
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Earth Surface Locator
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
                        imageVector = Icons.Rounded.Public,
                        contentDescription = null,
                        tint = EarthPinRedBright,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.label_earth_locator).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = EarthPinRedBright,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = state.earthLatInput,
                        onValueChange = onEarthLatChange,
                        label = { Text("Lat (-90..90)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("earth_lat_input"),
                    )
                    OutlinedTextField(
                        value = state.earthLonInput,
                        onValueChange = onEarthLonChange,
                        label = { Text("Lon (-180..180)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("earth_lon_input"),
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        Triple("Greenwich", 51.48, 0.00),
                        Triple("NYC", 40.71, -74.00),
                        Triple("Tokyo", 35.68, 139.65),
                        Triple("Sydney", -33.87, 151.21),
                    ).forEach { (city, lat, lon) ->
                        FilterChip(
                            selected = false,
                            onClick = { onLocateEarth(lat, lon) },
                            label = { Text(city, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }

                Button(
                    onClick = { onLocateEarth(null, null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("locate_earth_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    ),
                    border = BorderStroke(1.dp, EarthPinRedBright.copy(alpha = 0.55f)),
                ) {
                    Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_locate_earth), style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        // 4. Custom Codex <X,Y,Z,W> Sliders
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_custom_coords).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CodexAmber,
                )
                CoordSliderRow("X", state.customX, -45f..45f, onCustomXChange, "slider_custom_x")
                CoordSliderRow("Y", state.customY, -26f..26f, onCustomYChange, "slider_custom_y")
                CoordSliderRow("Z", state.customZ, -45f..45f, onCustomZChange, "slider_custom_z")
                CoordSliderRow("W", state.customW, -1f..1f, onCustomWChange, "slider_custom_w", decimals = 2)

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onApplyCustomPin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("drop_custom_pin_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    ),
                    border = BorderStroke(1.dp, CodexAmber.copy(alpha = 0.6f)),
                ) {
                    val label = String.format(
                        Locale.US,
                        "Drop Pin at ⟨%+.1f, %+.1f, %+.1f, %+.2f⟩",
                        state.customX,
                        state.customY,
                        state.customZ,
                        state.customW,
                    )
                    Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        // 5. View Controls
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
                Text(
                    text = stringResource(R.string.label_view_controls).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CelestialCyan,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = state.hypercube.enabled,
                        onClick = onToggleHypercube,
                        label = { Text(stringResource(R.string.label_hypercube), maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("toggle_hypercube_chip"),
                    )
                    FilterChip(
                        selected = state.showLabels,
                        onClick = onToggleLabels,
                        label = { Text(stringResource(R.string.label_labels), maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("toggle_labels_chip"),
                    )
                    FilterChip(
                        selected = state.autoOrbit,
                        onClick = onToggleAutoOrbit,
                        label = { Text(stringResource(R.string.label_auto_orbit), maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("toggle_orbit_chip"),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onResetView,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("view_reset_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(stringResource(R.string.action_reset_view), style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onTopView,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("view_top_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(stringResource(R.string.action_top_view), style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = onSideView,
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("view_side_button"),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(stringResource(R.string.action_side_view), style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun CoordSliderRow(
    axis: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    testTag: String,
    decimals: Int = 1,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = axis,
            style = MaterialTheme.typography.labelLarge,
            color = if (axis == "W") CodexAmber else CelestialCyan,
            modifier = Modifier.width(18.dp),
        )
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = if (axis == "W") CodexAmber else CelestialCyan,
                activeTrackColor = if (axis == "W") CodexAmber else CelestialCyan,
            ),
            modifier = Modifier
                .weight(1f)
                .testTag(testTag),
        )
        Text(
            text = String.format(Locale.US, if (decimals == 2) "%+.2f" else "%+.1f", value),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(46.dp),
        )
    }
}
