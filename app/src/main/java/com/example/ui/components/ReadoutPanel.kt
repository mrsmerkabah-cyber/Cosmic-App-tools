package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CosmicCatalog
import com.example.math.CosmicMath
import com.example.model.CosmicObject
import com.example.model.CosmicUiState
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CodexAmber
import com.example.ui.theme.CodexOkMint
import com.example.ui.theme.EarthPinRedBright

@Composable
fun ReadoutPanel(
    state: CosmicUiState,
    onCopyAddress: () -> Unit,
    onSelectObject: (CosmicObject) -> Unit,
    modifier: Modifier = Modifier,
) {
    val readout = CosmicMath.buildReadout(state.pin, state.hypercube.wSlice)
    val scaleObjects = CosmicCatalog.objectsForScale(state.currentScaleIndex)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Primary Coordinates Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (state.pin.isEarthRef) MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
                else MaterialTheme.colorScheme.outline,
            ),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.pin.isEarthRef) EarthPinRedBright else CodexAmber,
                                ),
                        )
                        Text(
                            text = readout.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (state.pin.isEarthRef) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                    ) {
                        Text(
                            text = readout.categoryLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.pin.isEarthRef) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            },
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }

                Text(
                    text = readout.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                // Prominent Codex Address banner
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(
                            text = "CODEX ⟨X, Y, Z, W⟩",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = readout.codexFormatted,
                            style = MaterialTheme.typography.titleLarge,
                            color = CodexAmber,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                // Telemetry Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReadoutMetricBox(
                        label = "DISTANCE FROM SOL",
                        value = readout.distanceFromSol,
                        modifier = Modifier.weight(1f),
                    )
                    ReadoutMetricBox(
                        label = "LIGHT-TRAVEL TIME",
                        value = readout.lightTravelTime,
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ReadoutMetricBox(
                        label = "DIRECTION (RA / DEC)",
                        value = readout.raDecFormatted,
                        modifier = Modifier.weight(1f),
                    )
                    ReadoutMetricBox(
                        label = "W-SLICE DEPTH",
                        value = readout.wSliceDepth,
                        modifier = Modifier.weight(1f),
                    )
                }

                ReadoutMetricBox(
                    label = "CARTESIAN (MAP UNITS)",
                    value = readout.cartesianFormatted,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Full Cosmic Address Path
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = stringResource(R.string.label_cosmic_path).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = readout.cosmicAddressPath,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }

                // Copy Action
                Button(
                    onClick = onCopyAddress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("copy_codex_button"),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.copiedFeedback) CodexOkMint.copy(alpha = 0.22f)
                        else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (state.copiedFeedback) CodexOkMint
                        else MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (state.copiedFeedback) CodexOkMint else MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                    ),
                ) {
                    Icon(
                        imageVector = if (state.copiedFeedback) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(
                            if (state.copiedFeedback) R.string.action_copied else R.string.action_copy_address,
                        ),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }

        // Objects in Current Scale Quick Picker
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
                    text = "IN ${CosmicCatalog.scales[state.currentScaleIndex].name.uppercase()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CelestialCyan,
                )
                Spacer(modifier = Modifier.height(4.dp))
                scaleObjects.forEachIndexed { idx, obj ->
                    val selected = state.pin.objectId == obj.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.surfaceContainerHigh
                                else MaterialTheme.colorScheme.surface,
                            )
                            .clickable { onSelectObject(obj) }
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                            .testTag("scale_object_${obj.id}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = if (obj.isEarthRef) Icons.Rounded.Public else Icons.Rounded.MyLocation,
                                contentDescription = null,
                                tint = when {
                                    obj.isEarthRef -> EarthPinRedBright
                                    selected -> CodexAmber
                                    else -> CelestialCyan.copy(alpha = 0.75f)
                                },
                                modifier = Modifier.size(18.dp),
                            )
                            Column {
                                Text(
                                    text = obj.name,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (selected) CodexAmber else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = obj.category.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Text(
                            text = String.format(java.util.Locale.US, "W %+.2f", obj.wDepth),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (idx < scaleObjects.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ReadoutMetricBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun GuideAndPlatesPanel(modifier: Modifier = Modifier) {
    val isInspection = LocalInspectionMode.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = CelestialCyan,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(R.string.label_guide_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                GuideBullet("Drag to orbit the cylindrical cosmic volume; pinch with two fingers to zoom.")
                GuideBullet("Tap any star, galaxy, or planet to inspect it. Tap empty space to drop a custom coordinate pin.")
                GuideBullet("Crimson markers always track Earth / Sol so you stay oriented across all 7 nested scales.")
                GuideBullet("The rotating Metatron Hypercube projects a 4D tesseract (XW / YW rotation). Adjust W-slice to highlight objects near that 4D depth.")
                GuideBullet("Use the Codex editor to script multi-step jumps using seals like PINPOINT(), SCALE(), SLICE_W(), and EARTH_LAT_LON().")
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                Text(
                    text = stringResource(R.string.disclaimer_simulation),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_plates_title).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = CodexAmber,
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isInspection) {
                        Image(
                            painter = painterResource(R.drawable.img_cosmic_address),
                            contentDescription = stringResource(R.string.cd_plate_cosmic_address),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.small),
                        )
                    } else {
                        AsyncImage(
                            model = R.drawable.img_cosmic_address,
                            contentDescription = stringResource(R.string.cd_plate_cosmic_address),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.small),
                        )
                    }
                    Text(
                        text = "Plate I — Nested Cosmic Address Scales (Solar System → Observable Universe)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isInspection) {
                        Image(
                            painter = painterResource(R.drawable.img_observable_universe),
                            contentDescription = stringResource(R.string.cd_plate_observable_universe),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.small),
                        )
                    } else {
                        AsyncImage(
                            model = R.drawable.img_observable_universe,
                            contentDescription = stringResource(R.string.cd_plate_observable_universe),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .clip(MaterialTheme.shapes.small),
                        )
                    }
                    Text(
                        text = "Plate II — Observable Universe Cosmic Web Volume (~93 billion light-years)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun GuideBullet(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "•",
            style = MaterialTheme.typography.bodyMedium,
            color = CodexAmber,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
