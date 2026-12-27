package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.codex.CodexCommand
import com.example.codex.CodexInterpreter
import com.example.data.CosmicCatalog
import com.example.math.CosmicMath
import com.example.model.CameraState
import com.example.model.CodexLogEntry
import com.example.model.CodexLogType
import com.example.model.CosmicObject
import com.example.model.CosmicUiState
import com.example.model.ObjectCategory
import com.example.model.PinState
import com.example.model.Vec3
import com.example.model.WorkspaceTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale

class CosmicViewModel : ViewModel() {
    private var logSeq = 1L

    private val defaultEarth = CosmicCatalog.earthRefForScale(CosmicCatalog.DEFAULT_SCALE_INDEX)

    private val _uiState = MutableStateFlow(
        CosmicUiState(
            currentScaleIndex = CosmicCatalog.DEFAULT_SCALE_INDEX,
            pin = defaultEarth.toPinState(),
            customX = defaultEarth.position.x,
            customY = defaultEarth.position.y,
            customZ = defaultEarth.position.z,
            customW = defaultEarth.wDepth,
            codexLog = listOf(
                CodexLogEntry(
                    id = logSeq++,
                    type = CodexLogType.OK,
                    text = "Atlas booted at Milky Way Galaxy (~100,000 ly).",
                ),
                CodexLogEntry(
                    id = logSeq++,
                    type = CodexLogType.GEN,
                    text = "SCALE(4) · PINPOINT(\"Earth / Sol (Orion Spur)\")",
                ),
            ),
        ),
    )
    val uiState: StateFlow<CosmicUiState> = _uiState.asStateFlow()

    fun tickAnimation(deltaSeconds: Float) {
        val clampedDt = deltaSeconds.coerceIn(0f, 0.1f)
        _uiState.update { state ->
            val h = state.hypercube
            val shouldRotateCube = h.enabled && h.isPlaying
            val shouldOrbit = state.autoOrbit
            if (!shouldRotateCube && !shouldOrbit) return@update state

            state.copy(
                hypercube = if (shouldRotateCube) {
                    h.copy(
                        xwDeg = (h.xwDeg + clampedDt * 12f) % 360f,
                        ywDeg = (h.ywDeg + clampedDt * 7.5f) % 360f,
                    )
                } else {
                    h
                },
                orbitAngleOffsetDeg = if (shouldOrbit) {
                    (state.orbitAngleOffsetDeg + clampedDt * 10f) % 360f
                } else {
                    state.orbitAngleOffsetDeg
                },
            )
        }
    }

    fun selectTab(tab: WorkspaceTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun toggleViewportExpanded() {
        _uiState.update { it.copy(isViewportExpanded = !it.isViewportExpanded) }
    }

    fun selectScale(scaleIndex: Int, logGenerated: Boolean = true) {
        val clamped = scaleIndex.coerceIn(0, CosmicCatalog.scales.lastIndex)
        val earth = CosmicCatalog.earthRefForScale(clamped)
        _uiState.update { state ->
            val nextPin = if (state.pin.scaleIndex == clamped) state.pin else earth.toPinState()
            state.copy(
                currentScaleIndex = clamped,
                pin = nextPin,
                customX = nextPin.position.x,
                customY = nextPin.position.y,
                customZ = nextPin.position.z,
                customW = nextPin.wDepth,
                codexLog = if (logGenerated) {
                    appendLog(state.codexLog, CodexLogType.GEN, "SCALE($clamped) // ${CosmicCatalog.scales[clamped].shortName}")
                } else {
                    state.codexLog
                },
            )
        }
    }

    fun ascendScale() {
        val current = _uiState.value.currentScaleIndex
        if (current > 0) selectScale(current - 1)
    }

    fun diveScale() {
        val current = _uiState.value.currentScaleIndex
        if (current < CosmicCatalog.scales.lastIndex) selectScale(current + 1)
    }

    fun goToEarth() {
        val scaleIdx = _uiState.value.currentScaleIndex
        val earth = CosmicCatalog.earthRefForScale(scaleIdx)
        _uiState.update { state ->
            state.copy(
                pin = earth.toPinState(),
                customX = earth.position.x,
                customY = earth.position.y,
                customZ = earth.position.z,
                customW = earth.wDepth,
                camera = CameraState(yawDeg = 28f, pitchDeg = 24f, zoom = 1.05f),
                orbitAngleOffsetDeg = 0f,
                codexLog = appendLog(state.codexLog, CodexLogType.GEN, "PINPOINT(\"Earth\")"),
            )
        }
    }

    fun pinpointObject(obj: CosmicObject, logGenerated: Boolean = true) {
        _uiState.update { state ->
            state.copy(
                currentScaleIndex = obj.scaleIndex,
                pin = obj.toPinState(),
                customX = obj.position.x,
                customY = obj.position.y,
                customZ = obj.position.z,
                customW = obj.wDepth,
                searchQuery = "",
                codexLog = if (logGenerated) {
                    appendLog(state.codexLog, CodexLogType.GEN, "PINPOINT(\"${obj.name}\")")
                } else {
                    state.codexLog
                },
            )
        }
    }

    fun dropCustomPin(pos: Vec3, wDepth: Float, label: String = "Custom Pin", logGenerated: Boolean = true) {
        val scaleIdx = _uiState.value.currentScaleIndex
        val clamped = Vec3(
            x = pos.x.coerceIn(-45f, 45f),
            y = pos.y.coerceIn(-26f, 26f),
            z = pos.z.coerceIn(-45f, 45f),
        )
        val clampedW = wDepth.coerceIn(-1f, 1f)
        val pin = PinState(
            objectId = null,
            name = label,
            description = "User-placed coordinate marker inside the ${CosmicCatalog.scales[scaleIdx].name} volume.",
            category = ObjectCategory.CUSTOM,
            scaleIndex = scaleIdx,
            position = clamped,
            wDepth = clampedW,
        )
        _uiState.update { state ->
            val msg = String.format(
                Locale.US,
                "PIN_CUSTOM(%.1f, %.1f, %.1f, %.2f)",
                clamped.x,
                clamped.y,
                clamped.z,
                clampedW,
            )
            state.copy(
                pin = pin,
                customX = clamped.x,
                customY = clamped.y,
                customZ = clamped.z,
                customW = clampedW,
                codexLog = if (logGenerated) appendLog(state.codexLog, CodexLogType.GEN, msg) else state.codexLog,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateEarthLat(value: String) {
        _uiState.update { it.copy(earthLatInput = value) }
    }

    fun updateEarthLon(value: String) {
        _uiState.update { it.copy(earthLonInput = value) }
    }

    fun locateEarthSurface(latOverride: Double? = null, lonOverride: Double? = null, logGenerated: Boolean = true) {
        val state = _uiState.value
        val lat = latOverride ?: state.earthLatInput.trim().toDoubleOrNull()
        val lon = lonOverride ?: state.earthLonInput.trim().toDoubleOrNull()
        if (lat == null || lon == null) {
            _uiState.update {
                it.copy(
                    codexLog = appendLog(
                        it.codexLog,
                        CodexLogType.ERR,
                        "Invalid latitude/longitude. Use decimal degrees (e.g. 51.48, 0.00).",
                    ),
                )
            }
            return
        }
        val pin = CosmicMath.earthSurfaceToCodex(lat, lon)
        _uiState.update { curr ->
            val codeLine = String.format(Locale.US, "EARTH_LAT_LON(%.2f, %.2f)", pin.earthLat ?: lat, pin.earthLon ?: lon)
            curr.copy(
                currentScaleIndex = 6,
                pin = pin,
                earthLatInput = String.format(Locale.US, "%.2f", pin.earthLat ?: lat),
                earthLonInput = String.format(Locale.US, "%.2f", pin.earthLon ?: lon),
                customX = pin.position.x,
                customY = pin.position.y,
                customZ = pin.position.z,
                customW = pin.wDepth,
                codexLog = if (logGenerated) appendLog(curr.codexLog, CodexLogType.GEN, codeLine) else curr.codexLog,
            )
        }
    }

    fun updateCustomX(value: Float) = _uiState.update { it.copy(customX = value.coerceIn(-45f, 45f)) }
    fun updateCustomY(value: Float) = _uiState.update { it.copy(customY = value.coerceIn(-26f, 26f)) }
    fun updateCustomZ(value: Float) = _uiState.update { it.copy(customZ = value.coerceIn(-45f, 45f)) }
    fun updateCustomW(value: Float) = _uiState.update { it.copy(customW = value.coerceIn(-1f, 1f)) }

    fun applyCustomPinFromSliders() {
        val s = _uiState.value
        dropCustomPin(Vec3(s.customX, s.customY, s.customZ), s.customW, label = "Custom Codex Pin")
    }

    fun orbitBy(deltaYawDeg: Float, deltaPitchDeg: Float) {
        _uiState.update { state ->
            val cam = state.camera
            state.copy(
                camera = cam.copy(
                    yawDeg = (cam.yawDeg + deltaYawDeg) % 360f,
                    pitchDeg = (cam.pitchDeg + deltaPitchDeg).coerceIn(-85f, 85f),
                ),
            )
        }
    }

    fun zoomBy(factor: Float) {
        _uiState.update { state ->
            state.copy(
                camera = state.camera.copy(
                    zoom = (state.camera.zoom * factor).coerceIn(0.55f, 2.8f),
                ),
            )
        }
    }

    fun resetView() {
        _uiState.update { state ->
            state.copy(
                camera = CameraState(yawDeg = 28f, pitchDeg = 24f, zoom = 1.0f),
                orbitAngleOffsetDeg = 0f,
                codexLog = appendLog(state.codexLog, CodexLogType.GEN, "RESET_VIEW()"),
            )
        }
    }

    fun setTopView(logGenerated: Boolean = true) {
        _uiState.update { state ->
            state.copy(
                camera = state.camera.copy(pitchDeg = 82f, yawDeg = 0f),
                orbitAngleOffsetDeg = 0f,
                codexLog = if (logGenerated) appendLog(state.codexLog, CodexLogType.GEN, "TOP_VIEW()") else state.codexLog,
            )
        }
    }

    fun setSideView(logGenerated: Boolean = true) {
        _uiState.update { state ->
            state.copy(
                camera = state.camera.copy(pitchDeg = 4f, yawDeg = 0f),
                orbitAngleOffsetDeg = 0f,
                codexLog = if (logGenerated) appendLog(state.codexLog, CodexLogType.GEN, "SIDE_VIEW()") else state.codexLog,
            )
        }
    }

    fun toggleHypercube() {
        _uiState.update { state ->
            val next = !state.hypercube.enabled
            val label = if (next) "ON" else "OFF"
            state.copy(
                hypercube = state.hypercube.copy(enabled = next),
                codexLog = appendLog(state.codexLog, CodexLogType.GEN, "HYPERCUBE($label)"),
            )
        }
    }

    fun toggleLabels() {
        _uiState.update { it.copy(showLabels = !it.showLabels) }
    }

    fun toggleAutoOrbit() {
        _uiState.update { it.copy(autoOrbit = !it.autoOrbit) }
    }

    fun toggleHypercubePlay() {
        _uiState.update { state ->
            state.copy(hypercube = state.hypercube.copy(isPlaying = !state.hypercube.isPlaying))
        }
    }

    fun setWSlice(w: Float, logGenerated: Boolean = false) {
        val clamped = w.coerceIn(-1f, 1f)
        _uiState.update { state ->
            state.copy(
                hypercube = state.hypercube.copy(wSlice = clamped),
                codexLog = if (logGenerated) {
                    appendLog(state.codexLog, CodexLogType.GEN, String.format(Locale.US, "SLICE_W(%.2f)", clamped))
                } else {
                    state.codexLog
                },
            )
        }
    }

    fun setXwRotation(deg: Float) {
        val norm = ((deg % 360f) + 360f) % 360f
        _uiState.update { state ->
            state.copy(hypercube = state.hypercube.copy(xwDeg = norm, isPlaying = false))
        }
    }

    fun updateCodexScript(script: String) {
        _uiState.update { it.copy(codexScript = script) }
    }

    fun restoreDemoCodex() {
        _uiState.update { state ->
            state.copy(
                codexScript = CosmicUiState.DEFAULT_CODEX_SCRIPT,
                codexLog = appendLog(state.codexLog, CodexLogType.OK, "Restored demo Codex seal."),
            )
        }
    }

    fun runCodexSnippet(code: String) {
        _uiState.update { it.copy(codexScript = code) }
        runCodexScript(code)
    }

    fun runCodexScript(scriptOverride: String? = null) {
        val script = scriptOverride ?: _uiState.value.codexScript
        val results = CodexInterpreter.parseScript(script)
        if (results.isEmpty()) {
            _uiState.update {
                it.copy(codexLog = appendLog(it.codexLog, CodexLogType.ERR, "Codex editor is empty."))
            }
            return
        }

        val entries = mutableListOf<CodexLogEntry>()
        for (res in results) {
            if (res.error != null) {
                entries += CodexLogEntry(logSeq++, CodexLogType.ERR, res.error)
                continue
            }
            when (val cmd = res.command ?: continue) {
                is CodexCommand.Pinpoint -> {
                    val found = CosmicCatalog.findByName(cmd.target)
                    if (found == null) {
                        entries += CodexLogEntry(logSeq++, CodexLogType.ERR, "No object matching '${cmd.target}'")
                    } else {
                        pinpointObject(found, logGenerated = false)
                        entries += CodexLogEntry(logSeq++, CodexLogType.OK, "PINPOINT(\"${found.name}\") → scale ${found.scaleIndex}")
                    }
                }

                is CodexCommand.Scale -> {
                    val scale = CosmicCatalog.findScaleByArg(cmd.scaleArg)
                    if (scale != null) {
                        selectScale(scale.index, logGenerated = false)
                        entries += CodexLogEntry(logSeq++, CodexLogType.OK, "SCALE(${scale.index}) → ${scale.shortName}")
                    }
                }

                is CodexCommand.SliceW -> {
                    setWSlice(cmd.w, logGenerated = false)
                    entries += CodexLogEntry(logSeq++, CodexLogType.OK, String.format(Locale.US, "SLICE_W(%.2f)", cmd.w))
                }

                is CodexCommand.RotateXw -> {
                    _uiState.update { it.copy(hypercube = it.hypercube.copy(xwDeg = cmd.degrees, isPlaying = false)) }
                    entries += CodexLogEntry(logSeq++, CodexLogType.OK, String.format(Locale.US, "ROTATE_XW(%.0f°)", cmd.degrees))
                }

                is CodexCommand.RotateYw -> {
                    _uiState.update { it.copy(hypercube = it.hypercube.copy(ywDeg = cmd.degrees, isPlaying = false)) }
                    entries += CodexLogEntry(logSeq++, CodexLogType.OK, String.format(Locale.US, "ROTATE_YW(%.0f°)", cmd.degrees))
                }

                is CodexCommand.Hypercube -> {
                    _uiState.update { it.copy(hypercube = it.hypercube.copy(enabled = cmd.enabled)) }
                    entries += CodexLogEntry(logSeq++, CodexLogType.OK, "HYPERCUBE(${if (cmd.enabled) "ON" else "OFF"})")
                }

                CodexCommand.ZoomIn -> {
                    zoomBy(1.25f)
                    entries += CodexLogEntry(logSeq++, CodexLogType.OK, "ZOOM_IN()")
                }

                CodexCommand.ZoomOut -> {
                    zoomBy(0.8f)
                    entries += CodexLogEntry(logSeq++, CodexLogType.OK, "ZOOM_OUT()")
                }

                is CodexCommand.EarthLatLon -> {
                    locateEarthSurface(cmd.lat, cmd.lon, logGenerated = false)
                    entries += CodexLogEntry(
                        logSeq++,
                        CodexLogType.OK,
                        String.format(Locale.US, "EARTH_LAT_LON(%.2f, %.2f)", cmd.lat, cmd.lon),
                    )
                }

                CodexCommand.TopView -> {
                    setTopView(logGenerated = false)
                    entries += CodexLogEntry(logSeq++, CodexLogType.OK, "TOP_VIEW()")
                }

                CodexCommand.SideView -> {
                    setSideView(logGenerated = false)
                    entries += CodexLogEntry(logSeq++, CodexLogType.OK, "SIDE_VIEW()")
                }
            }
        }

        _uiState.update { state ->
            state.copy(codexLog = (entries.reversed() + state.codexLog).take(40))
        }
    }

    fun markAddressCopied() {
        _uiState.update { it.copy(copiedFeedback = true) }
        viewModelScope.launch {
            delay(1800)
            _uiState.update { it.copy(copiedFeedback = false) }
        }
    }

    fun formatCopyPayload(): String {
        val state = _uiState.value
        val readout = CosmicMath.buildReadout(state.pin, state.hypercube.wSlice)
        return buildString {
            appendLine(readout.name)
            appendLine("Codex: ${readout.codexFormatted}")
            appendLine("Distance: ${readout.distanceFromSol}")
            appendLine("Direction: ${readout.raDecFormatted}")
            appendLine("Light Travel: ${readout.lightTravelTime}")
            appendLine("Address: ${readout.cosmicAddressPath}")
        }.trim()
    }

    private fun appendLog(current: List<CodexLogEntry>, type: CodexLogType, text: String): List<CodexLogEntry> {
        return (listOf(CodexLogEntry(logSeq++, type, text)) + current).take(40)
    }

    private fun CosmicObject.toPinState(): PinState = PinState(
        objectId = id,
        name = name,
        description = description,
        category = category,
        scaleIndex = scaleIndex,
        position = position,
        wDepth = wDepth,
        isEarthRef = isEarthRef,
        actualAuOverride = actualAu,
        distanceOverride = distanceLabelOverride,
    )
}
