package com.example.model

import androidx.compose.runtime.Immutable

@Immutable
data class Vec3(
    val x: Float,
    val y: Float,
    val z: Float,
)

@Immutable
data class Vec4(
    val x: Float,
    val y: Float,
    val z: Float,
    val w: Float,
)

enum class ObjectCategory(val label: String) {
    EARTH_REF("Home Reference"),
    STAR("Star"),
    PLANET("Planet"),
    DWARF_PLANET("Dwarf Planet"),
    SPACECRAFT("Spacecraft"),
    NEBULA("Nebula"),
    BLACK_HOLE("Black Hole"),
    GALAXY("Galaxy"),
    CLUSTER("Galaxy Cluster"),
    SUPERCLUSTER("Supercluster"),
    VOID("Cosmic Void"),
    BOUNDARY("Cosmic Horizon"),
    CUSTOM("Custom Pin"),
    SURFACE("Earth Surface"),
}

@Immutable
data class CosmicObject(
    val id: String,
    val name: String,
    val scaleIndex: Int,
    val category: ObjectCategory,
    val position: Vec3, // Map units: X,Z in [-45,45], Y in [-26,26]
    val wDepth: Float,  // Hypercube W coordinate in [-1, 1]
    val description: String,
    val isEarthRef: Boolean = false,
    val orbitRadiusMap: Float? = null, // Optional ring radius for Solar System / orbital cues
    val actualAu: Double? = null,      // True distance in AU for Solar System scale
    val distanceLabelOverride: String? = null,
    val aliases: List<String> = emptyList(),
)

enum class ScaleVisualMode {
    COSMIC_WEB,
    SUPERCLUSTERS,
    LOCAL_SHEET,
    LOCAL_GROUP,
    SPIRAL_GALAXY,
    STAR_FIELD,
    SOLAR_SYSTEM,
}

@Immutable
data class CosmicScale(
    val index: Int,
    val name: String,
    val shortName: String,
    val diameterLabel: String,
    val scalebarLabel: String,
    val subtitle: String,
    val unitName: String,
    val mapRadiusInUnits: Double, // How many real units correspond to R=45 map units
    val visualMode: ScaleVisualMode,
)

@Immutable
data class PinState(
    val objectId: String?,
    val name: String,
    val description: String,
    val category: ObjectCategory,
    val scaleIndex: Int,
    val position: Vec3,
    val wDepth: Float,
    val isEarthRef: Boolean = false,
    val earthLat: Double? = null,
    val earthLon: Double? = null,
    val actualAuOverride: Double? = null,
    val distanceOverride: String? = null,
)

@Immutable
data class CoordinateReadout(
    val name: String,
    val description: String,
    val categoryLabel: String,
    val scaleName: String,
    val codexFormatted: String,
    val distanceFromSol: String,
    val cartesianFormatted: String,
    val raDecFormatted: String,
    val lightTravelTime: String,
    val wSliceDepth: String,
    val wDeltaFromSlice: Float,
    val cosmicAddressPath: String,
)

@Immutable
data class CameraState(
    val yawDeg: Float = 28f,
    val pitchDeg: Float = 24f,
    val zoom: Float = 1.0f,
)

@Immutable
data class HypercubeState(
    val enabled: Boolean = true,
    val wSlice: Float = 0.0f,
    val xwDeg: Float = 18f,
    val ywDeg: Float = 12f,
    val isPlaying: Boolean = true,
)

enum class CodexLogType {
    OK,
    ERR,
    GEN,
}

@Immutable
data class CodexLogEntry(
    val id: Long,
    val type: CodexLogType,
    val text: String,
)

enum class WorkspaceTab(val label: String) {
    READOUT("Readout"),
    LOCATE("Locate"),
    CODEX("4D & Codex"),
    GUIDE("Guide"),
}

@Immutable
data class CosmicUiState(
    val currentScaleIndex: Int = 4, // Default: Milky Way Galaxy
    val pin: PinState,
    val camera: CameraState = CameraState(),
    val hypercube: HypercubeState = HypercubeState(),
    val showLabels: Boolean = true,
    val autoOrbit: Boolean = false,
    val orbitAngleOffsetDeg: Float = 0f,
    val isViewportExpanded: Boolean = false,
    val searchQuery: String = "",
    val earthLatInput: String = "51.48",
    val earthLonInput: String = "0.00",
    val customX: Float = 0f,
    val customY: Float = 0f,
    val customZ: Float = 0f,
    val customW: Float = 0f,
    val codexScript: String = DEFAULT_CODEX_SCRIPT,
    val codexLog: List<CodexLogEntry> = emptyList(),
    val activeTab: WorkspaceTab = WorkspaceTab.READOUT,
    val copiedFeedback: Boolean = false,
) {
    companion object {
        const val DEFAULT_CODEX_SCRIPT = """// METATRON HYPERCUBE CODEX vΩ — try me
PINPOINT("Earth")
SLICE_W(-0.42)
SCALE(5)
ROTATE_XW(35)
EARTH_LAT_LON(40.71, -74.00)"""
    }
}
