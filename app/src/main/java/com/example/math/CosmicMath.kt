package com.example.math

import androidx.compose.ui.geometry.Offset
import com.example.data.CosmicCatalog
import com.example.model.CameraState
import com.example.model.CoordinateReadout
import com.example.model.PinState
import com.example.model.Vec3
import com.example.model.Vec4
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.math.sqrt

data class ProjectedPoint(
    val screen: Offset,
    val depth: Float, // Larger = further from camera
    val scaleFactor: Float,
)

object CosmicMath {
    private const val DEG_TO_RAD = (PI / 180.0).toFloat()
    private const val RAD_TO_DEG = (180.0 / PI).toFloat()
    private const val CAMERA_DISTANCE = 148f

    // 16 vertices of a unit tesseract (±1 in X, Y, Z, W)
    val tesseractVertices: List<Vec4> = buildList {
        for (i in 0 until 16) {
            add(
                Vec4(
                    x = if ((i and 1) == 0) -1f else 1f,
                    y = if ((i and 2) == 0) -1f else 1f,
                    z = if ((i and 4) == 0) -1f else 1f,
                    w = if ((i and 8) == 0) -1f else 1f,
                ),
            )
        }
    }

    // 32 edges connecting vertices differing by exactly one bit
    val tesseractEdges: List<Pair<Int, Int>> = buildList {
        for (i in 0 until 16) {
            for (bit in listOf(1, 2, 4, 8)) {
                val j = i xor bit
                if (j > i) add(i to j)
            }
        }
    }

    // Sacred geometry inner Metatron diagonals across the cube
    val metatronDiagonals: List<Pair<Int, Int>> = listOf(
        0 to 7, 1 to 6, 2 to 5, 3 to 4,
        8 to 15, 9 to 14, 10 to 13, 11 to 12,
        0 to 15, 3 to 12,
    )

    fun rotate4DAndProjectTo3D(
        v: Vec4,
        xwDeg: Float,
        ywDeg: Float,
        cubeRadius: Float = 38f,
    ): Pair<Vec3, Float> {
        val ax = xwDeg * DEG_TO_RAD
        val ay = ywDeg * DEG_TO_RAD

        // Rotate in XW plane
        val cosX = cos(ax)
        val sinX = sin(ax)
        val x1 = v.x * cosX - v.w * sinX
        val w1 = v.x * sinX + v.w * cosX

        // Rotate in YW plane
        val cosY = cos(ay)
        val sinY = sin(ay)
        val y2 = v.y * cosY - w1 * sinY
        val w2 = v.y * sinY + w1 * cosY

        // 4D -> 3D perspective projection
        val dist4 = 3.1f
        val p = dist4 / (dist4 - w2)
        val vec3 = Vec3(
            x = x1 * p * cubeRadius * 0.72f,
            y = y2 * p * cubeRadius * 0.56f,
            z = v.z * p * cubeRadius * 0.72f,
        )
        return vec3 to w2
    }

    fun project3D(
        point: Vec3,
        camera: CameraState,
        orbitOffsetDeg: Float,
        viewportWidth: Float,
        viewportHeight: Float,
    ): ProjectedPoint {
        val yaw = (camera.yawDeg + orbitOffsetDeg) * DEG_TO_RAD
        val pitch = camera.pitchDeg * DEG_TO_RAD

        val cosY = cos(yaw)
        val sinY = sin(yaw)
        val x1 = point.x * cosY + point.z * sinY
        val z1 = -point.x * sinY + point.z * cosY

        val cosP = cos(pitch)
        val sinP = sin(pitch)
        val y2 = point.y * cosP - z1 * sinP
        val z2 = point.y * sinP + z1 * cosP

        val depth = (CAMERA_DISTANCE + z2).coerceAtLeast(18f)
        val baseScale = minOf(viewportWidth, viewportHeight) * 0.96f
        val perspective = (baseScale * camera.zoom) / depth

        return ProjectedPoint(
            screen = Offset(
                x = viewportWidth * 0.5f + x1 * perspective,
                y = viewportHeight * 0.5f - y2 * perspective,
            ),
            depth = depth,
            scaleFactor = perspective,
        )
    }

    /**
     * Converts a 2D tap point on the chart into a 3D coordinate on the Y=0 equatorial plane.
     * Clamps the dropped pin neatly inside the cosmic volume cylinder.
     */
    fun unprojectToEquatorialPlane(
        tap: Offset,
        camera: CameraState,
        orbitOffsetDeg: Float,
        viewportWidth: Float,
        viewportHeight: Float,
    ): Vec3 {
        val yaw = (camera.yawDeg + orbitOffsetDeg) * DEG_TO_RAD
        val pitch = camera.pitchDeg.coerceIn(-89f, 89f) * DEG_TO_RAD
        val baseScale = minOf(viewportWidth, viewportHeight) * 0.96f * camera.zoom

        val ndcX = (tap.x - viewportWidth * 0.5f) / baseScale
        val ndcY = -(tap.y - viewportHeight * 0.5f) / baseScale

        val sinP = sin(pitch)
        val cosP = cos(pitch)

        // Solve Y = 0 in rotated view space:
        // y2 = -z1 * sinP, z2 = z1 * cosP, depth = CAMERA_DISTANCE + z2
        // ndcY = y2 / depth = (-z1 * sinP) / (CAMERA_DISTANCE + z1 * cosP)
        val denom = sinP + ndcY * cosP
        val z1 = if (abs(denom) > 0.04f) {
            (-ndcY * CAMERA_DISTANCE) / denom
        } else {
            0f
        }
        val depth = (CAMERA_DISTANCE + z1 * cosP).coerceAtLeast(18f)
        val x1 = ndcX * depth

        // Inverse yaw
        val cosY = cos(yaw)
        val sinY = sin(yaw)
        var wx = x1 * cosY - z1 * sinY
        var wz = x1 * sinY + z1 * cosY

        val r = hypot(wx, wz)
        val maxR = CosmicCatalog.VOLUME_RADIUS * 0.96f
        if (r > maxR && r > 0f) {
            val f = maxR / r
            wx *= f
            wz *= f
        }
        return Vec3(
            x = roundHalf(wx),
            y = 0f,
            z = roundHalf(wz),
        )
    }

    /**
     * Converts Earth surface latitude/longitude into heliocentric Codex coordinates
     * inside the Solar System volume (Scale 6).
     */
    fun earthSurfaceToCodex(latDeg: Double, lonDeg: Double): PinState {
        val clampedLat = latDeg.coerceIn(-90.0, 90.0)
        val clampedLon = lonDeg.coerceIn(-180.0, 180.0)
        val earthObj = CosmicCatalog.earthRefForScale(6)

        val latRad = clampedLat * PI / 180.0
        val lonRad = clampedLon * PI / 180.0
        // Slight offset around Earth's map position (12.6, 0, 0) representing surface vector
        val radiusOffset = 1.6
        val dx = (radiusOffset * cos(latRad) * cos(lonRad)).toFloat()
        val dy = (radiusOffset * sin(latRad)).toFloat()
        val dz = (radiusOffset * cos(latRad) * sin(lonRad)).toFloat()
        val wSurf = ((clampedLat / 90.0) * 0.25).toFloat()

        return PinState(
            objectId = null,
            name = "Earth (${formatDeg(clampedLat, "N", "S")}, ${formatDeg(clampedLon, "E", "W")})",
            description = "Heliocentric surface marker on Earth projected into the Solar System volume (1.0000 AU + surface radius vector).",
            category = com.example.model.ObjectCategory.SURFACE,
            scaleIndex = 6,
            position = Vec3(
                x = earthObj.position.x + dx,
                y = earthObj.position.y + dy,
                z = earthObj.position.z + dz,
            ),
            wDepth = wSurf,
            isEarthRef = true,
            earthLat = clampedLat,
            earthLon = clampedLon,
            actualAuOverride = 1.0,
        )
    }

    fun buildReadout(pin: PinState, wSlice: Float): CoordinateReadout {
        val scale = CosmicCatalog.scales[pin.scaleIndex]
        val earthRef = CosmicCatalog.earthRefForScale(pin.scaleIndex)
        val dx = pin.position.x - earthRef.position.x
        val dy = pin.position.y - earthRef.position.y
        val dz = pin.position.z - earthRef.position.z
        val mapDist = sqrt(dx * dx + dy * dy + dz * dz)

        // Codex string
        val codexStr = String.format(
            Locale.US,
            "⟨%+.1f, %+.1f, %+.1f, %+.2f⟩",
            pin.position.x,
            pin.position.y,
            pin.position.z,
            pin.wDepth,
        )

        // Distance from Sol / Earth
        val distUnits = (mapDist / CosmicCatalog.VOLUME_RADIUS) * scale.mapRadiusInUnits
        val distanceFromSol = when {
            pin.distanceOverride != null -> pin.distanceOverride
            pin.actualAuOverride != null -> String.format(Locale.US, "%.2f AU", pin.actualAuOverride)
            pin.isEarthRef && mapDist < 0.05f -> "0 ${scale.unitName} (origin)"
            scale.unitName == "AU" -> String.format(Locale.US, "%.2f AU", distUnits)
            scale.unitName == "ly" && distUnits >= 1000 -> String.format(Locale.US, "%,.0f ly", distUnits)
            else -> String.format(Locale.US, "%.2f %s", distUnits, scale.unitName)
        }

        // Direction RA / Dec
        val raRad = atan2(dz.toDouble(), dx.toDouble())
        val raHours = ((raRad * 180.0 / PI) + 360.0) % 360.0 / 15.0
        val raH = raHours.toInt()
        val raM = ((raHours - raH) * 60.0).toInt()
        val decDeg = if (mapDist > 0.001f) {
            (90.0 - acos((dy / mapDist).coerceIn(-1f, 1f).toDouble()) * RAD_TO_DEG)
        } else {
            0.0
        }
        val raDecStr = String.format(Locale.US, "RA %02dh %02dm · Dec %+.1f°", raH, raM, decDeg)

        // Light-travel time
        val ltt = when {
            pin.isEarthRef && mapDist < 0.05f && pin.earthLat == null -> "0 s (here)"
            pin.earthLat != null -> "0.021 s (Earth radius)"
            pin.actualAuOverride != null -> {
                val minutes = pin.actualAuOverride * 8.3167
                if (minutes >= 60.0) String.format(Locale.US, "%.2f light-hours", minutes / 60.0)
                else String.format(Locale.US, "%.2f light-minutes", minutes)
            }
            scale.unitName == "AU" -> {
                val minutes = distUnits * 8.3167
                if (minutes >= 60.0) String.format(Locale.US, "%.2f light-hours", minutes / 60.0)
                else String.format(Locale.US, "%.2f light-minutes", minutes)
            }
            scale.unitName == "Gly" -> String.format(Locale.US, "%.2f billion yr", distUnits)
            scale.unitName == "Mly" -> String.format(Locale.US, "%.2f million yr", distUnits)
            else -> String.format(Locale.US, "%,.1f yr", distUnits)
        }

        val wDelta = abs(pin.wDepth - wSlice)
        val wSliceDepth = String.format(
            Locale.US,
            "W = %+.2f (Δ %.2f from slice)",
            pin.wDepth,
            wDelta,
        )

        val cartesian = String.format(
            Locale.US,
            "X %+.1f · Y %+.1f · Z %+.1f",
            pin.position.x,
            pin.position.y,
            pin.position.z,
        )

        val cosmicAddressPath = buildCosmicAddressPath(pin)

        return CoordinateReadout(
            name = pin.name,
            description = pin.description,
            categoryLabel = pin.category.label,
            scaleName = scale.name,
            codexFormatted = codexStr,
            distanceFromSol = distanceFromSol,
            cartesianFormatted = cartesian,
            raDecFormatted = raDecStr,
            lightTravelTime = ltt,
            wSliceDepth = wSliceDepth,
            wDeltaFromSlice = wDelta,
            cosmicAddressPath = cosmicAddressPath,
        )
    }

    private fun buildCosmicAddressPath(pin: PinState): String {
        val base = listOf(
            "Observable Universe",
            "Laniakea Supercluster",
            "Virgo Supercluster",
            "Local Group",
            "Milky Way Galaxy",
            "Orion-Cygnus Spur",
            "Solar System",
        )
        return when {
            pin.isEarthRef && pin.earthLat != null ->
                (base + "Earth (${formatDeg(pin.earthLat, "N", "S")}, ${formatDeg(pin.earthLon ?: 0.0, "E", "W")})").joinToString(" › ")
            pin.isEarthRef -> (base + "Earth").joinToString(" › ")
            else -> (base.take(pin.scaleIndex + 1) + pin.name).joinToString(" › ")
        }
    }

    fun formatDeg(value: Double, pos: String, neg: String): String {
        val dir = if (value >= 0) pos else neg
        return String.format(Locale.US, "%.2f°%s", abs(value), dir)
    }

    private fun roundHalf(v: Float): Float = (kotlin.math.round(v * 2f) / 2f)
}
