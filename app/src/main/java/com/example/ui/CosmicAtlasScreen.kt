package com.example.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Radar
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.CosmicCatalog
import com.example.model.CosmicUiState
import com.example.model.WorkspaceTab
import com.example.ui.components.CodexPanel
import com.example.ui.components.ControlsPanels
import com.example.ui.components.GuideAndPlatesPanel
import com.example.ui.components.ReadoutPanel
import com.example.ui.components.StarChartCanvas
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CodexAmber
import com.example.ui.theme.EarthPinRedBright

@Composable
fun CosmicAtlasScreen(
    viewModel: CosmicViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // 60fps animation frame tick for 4D hypercube rotation and optional auto-orbit
    val shouldTick = (state.hypercube.enabled && state.hypercube.isPlaying) || state.autoOrbit
    LaunchedEffect(shouldTick) {
        if (!shouldTick) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.tickAnimation(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    // Back gesture collapses expanded viewport or returns from secondary tabs to Readout
    if (state.isViewportExpanded) {
        BackHandler { viewModel.toggleViewportExpanded() }
    } else if (state.activeTab != WorkspaceTab.READOUT) {
        BackHandler { viewModel.selectTab(WorkspaceTab.READOUT) }
    }

    val copyAddress: () -> Unit = {
        val payload = viewModel.formatCopyPayload()
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText("Cosmic Codex Address", payload))
        viewModel.markAddressCopied()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isExpandedLayout = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!isExpandedLayout && !state.isViewportExpanded) {
                    CosmicBottomBar(
                        activeTab = state.activeTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                CosmicTopHeader(state = state)

                if (isExpandedLayout) {
                    ExpandedObservatoryLayout(
                        state = state,
                        viewModel = viewModel,
                        onCopyAddress = copyAddress,
                    )
                } else {
                    CompactObservatoryLayout(
                        state = state,
                        viewModel = viewModel,
                        onCopyAddress = copyAddress,
                    )
                }
            }
        }
    }
}

@Composable
private fun CosmicTopHeader(state: CosmicUiState) {
    val scale = CosmicCatalog.scales[state.currentScaleIndex]
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(EarthPinRedBright),
            )
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(R.string.subtitle_4d_chart),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }
        }

        Surface(
            shape = MaterialTheme.shapes.small,
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Text(
                text = "S${scale.index} · ${scale.shortName}",
                style = MaterialTheme.typography.labelMedium,
                color = CodexAmber,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun CompactObservatoryLayout(
    state: CosmicUiState,
    viewModel: CosmicViewModel,
    onCopyAddress: () -> Unit,
) {
    val viewportWeight by animateFloatAsState(
        targetValue = if (state.isViewportExpanded) 1f else 0.44f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "viewport_weight",
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        StarChartCanvas(
            state = state,
            onOrbit = viewModel::orbitBy,
            onZoom = viewModel::zoomBy,
            onTapObject = { viewModel.pinpointObject(it) },
            onTapEmptyPlane = { viewModel.dropCustomPin(it, state.hypercube.wSlice) },
            onResetView = viewModel::resetView,
            onAscend = viewModel::ascendScale,
            onDive = viewModel::diveScale,
            onGoToEarth = viewModel::goToEarth,
            onTogglePlay4D = viewModel::toggleHypercubePlay,
            onToggleExpand = viewModel::toggleViewportExpanded,
            modifier = Modifier
                .fillMaxWidth()
                .weight(viewportWeight)
                .padding(bottom = if (state.isViewportExpanded) 10.dp else 0.dp),
        )

        if (!state.isViewportExpanded) {
            val scrollState = rememberScrollState()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f - viewportWeight),
            ) {
                AnimatedContent(
                    targetState = state.activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "workspace_tab",
                ) { tab ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .padding(bottom = 12.dp),
                    ) {
                        when (tab) {
                            WorkspaceTab.READOUT -> ReadoutPanel(
                                state = state,
                                onCopyAddress = onCopyAddress,
                                onSelectObject = { viewModel.pinpointObject(it) },
                            )

                            WorkspaceTab.LOCATE -> ControlsPanels(
                                state = state,
                                onSelectScale = { viewModel.selectScale(it) },
                                onAscend = viewModel::ascendScale,
                                onDive = viewModel::diveScale,
                                onSearchChange = viewModel::updateSearchQuery,
                                onSelectObject = { viewModel.pinpointObject(it) },
                                onEarthLatChange = viewModel::updateEarthLat,
                                onEarthLonChange = viewModel::updateEarthLon,
                                onLocateEarth = { lat, lon -> viewModel.locateEarthSurface(lat, lon) },
                                onCustomXChange = viewModel::updateCustomX,
                                onCustomYChange = viewModel::updateCustomY,
                                onCustomZChange = viewModel::updateCustomZ,
                                onCustomWChange = viewModel::updateCustomW,
                                onApplyCustomPin = viewModel::applyCustomPinFromSliders,
                                onToggleHypercube = viewModel::toggleHypercube,
                                onToggleLabels = viewModel::toggleLabels,
                                onToggleAutoOrbit = viewModel::toggleAutoOrbit,
                                onResetView = viewModel::resetView,
                                onTopView = { viewModel.setTopView() },
                                onSideView = { viewModel.setSideView() },
                            )

                            WorkspaceTab.CODEX -> CodexPanel(
                                state = state,
                                onWSliceChange = { viewModel.setWSlice(it) },
                                onXwChange = viewModel::setXwRotation,
                                onTogglePlay = viewModel::toggleHypercubePlay,
                                onGoToEarth = viewModel::goToEarth,
                                onScriptChange = viewModel::updateCodexScript,
                                onRunCodex = { viewModel.runCodexScript() },
                                onRestoreDemo = viewModel::restoreDemoCodex,
                                onRunPreset = viewModel::runCodexSnippet,
                            )

                            WorkspaceTab.GUIDE -> GuideAndPlatesPanel()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandedObservatoryLayout(
    state: CosmicUiState,
    viewModel: CosmicViewModel,
    onCopyAddress: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(PaddingValues(horizontal = 16.dp, vertical = 6.dp)),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Left column: Controls & Ladder
        Column(
            modifier = Modifier
                .width(300.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
        ) {
            ControlsPanels(
                state = state,
                onSelectScale = { viewModel.selectScale(it) },
                onAscend = viewModel::ascendScale,
                onDive = viewModel::diveScale,
                onSearchChange = viewModel::updateSearchQuery,
                onSelectObject = { viewModel.pinpointObject(it) },
                onEarthLatChange = viewModel::updateEarthLat,
                onEarthLonChange = viewModel::updateEarthLon,
                onLocateEarth = { lat, lon -> viewModel.locateEarthSurface(lat, lon) },
                onCustomXChange = viewModel::updateCustomX,
                onCustomYChange = viewModel::updateCustomY,
                onCustomZChange = viewModel::updateCustomZ,
                onCustomWChange = viewModel::updateCustomW,
                onApplyCustomPin = viewModel::applyCustomPinFromSliders,
                onToggleHypercube = viewModel::toggleHypercube,
                onToggleLabels = viewModel::toggleLabels,
                onToggleAutoOrbit = viewModel::toggleAutoOrbit,
                onResetView = viewModel::resetView,
                onTopView = { viewModel.setTopView() },
                onSideView = { viewModel.setSideView() },
            )
        }

        // Center column: Hero 4D Viewport + Codex
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StarChartCanvas(
                state = state,
                onOrbit = viewModel::orbitBy,
                onZoom = viewModel::zoomBy,
                onTapObject = { viewModel.pinpointObject(it) },
                onTapEmptyPlane = { viewModel.dropCustomPin(it, state.hypercube.wSlice) },
                onResetView = viewModel::resetView,
                onAscend = viewModel::ascendScale,
                onDive = viewModel::diveScale,
                onGoToEarth = viewModel::goToEarth,
                onTogglePlay4D = viewModel::toggleHypercubePlay,
                onToggleExpand = viewModel::toggleViewportExpanded,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(440.dp),
            )

            CodexPanel(
                state = state,
                onWSliceChange = { viewModel.setWSlice(it) },
                onXwChange = viewModel::setXwRotation,
                onTogglePlay = viewModel::toggleHypercubePlay,
                onGoToEarth = viewModel::goToEarth,
                onScriptChange = viewModel::updateCodexScript,
                onRunCodex = { viewModel.runCodexScript() },
                onRestoreDemo = viewModel::restoreDemoCodex,
                onRunPreset = viewModel::runCodexSnippet,
            )
        }

        // Right column: Readout & Plates
        Column(
            modifier = Modifier
                .width(320.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ReadoutPanel(
                state = state,
                onCopyAddress = onCopyAddress,
                onSelectObject = { viewModel.pinpointObject(it) },
            )
            GuideAndPlatesPanel()
        }
    }
}

@Composable
private fun CosmicBottomBar(
    activeTab: WorkspaceTab,
    onSelectTab: (WorkspaceTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 0.dp,
    ) {
        WorkspaceTab.entries.forEach { tab ->
            val selected = tab == activeTab
            val icon = when (tab) {
                WorkspaceTab.READOUT -> if (selected) Icons.Rounded.Radar else Icons.Outlined.Radar
                WorkspaceTab.LOCATE -> if (selected) Icons.Rounded.Explore else Icons.Outlined.Explore
                WorkspaceTab.CODEX -> if (selected) Icons.Rounded.Code else Icons.Outlined.Code
                WorkspaceTab.GUIDE -> if (selected) Icons.Rounded.Info else Icons.Outlined.Info
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CelestialCyan,
                    selectedTextColor = CelestialCyan,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
            )
        }
    }
}
