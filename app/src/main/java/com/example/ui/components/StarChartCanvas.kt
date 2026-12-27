package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import androidx.compose.ui.platform.LocalContext
import com.example.R
import com.example.data.CosmicCatalog
import com.example.math.CosmicMath
import com.example.model.CosmicObject
import com.example.model.CosmicUiState
import com.example.model.ScaleVisualMode
import com.example.model.Vec3
import com.example.ui.theme.CelestialCyan
import com.example.ui.theme.CelestialCyanBright
import com.example.ui.theme.CodexAmber
import com.example.ui.theme.CodexAmberBright
import com.example.ui.theme.CosmicBorder
import com.example.ui.theme.CosmicDeep
import com.example.ui.theme.CosmicSurface
import com.example.ui.theme.CosmicVoid
import com.example.ui.theme.EarthPinRed
import com.example.ui.theme.EarthPinRedBright
import com.example.ui.theme.EarthPinRedSoft
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class StarBackdropDot(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val alpha: Float,
    val phase: Float,
)

private data class SpiralParticle(
    val pos: Vec3,
    val color: Color,
    val size: Float,
    val alpha: Float,
)

@Composable
fun StarChartCanvas(
    state: CosmicUiState,
    onOrbit: (deltaYawDeg: Float, deltaPitchDeg: Float) -> Unit,
    onZoom: (factor: Float) -> Unit,
    onTapObject: (CosmicObject) -> Unit,
    onTapEmptyPlane: (Vec3) -> Unit,
    onResetView: () -> Unit,
    onAscend: () -> Unit,
    onDive: () -> Unit,
    onGoToEarth: () -> Unit,
    onTogglePlay4D: () -> Unit,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scale = CosmicCatalog.scales[state.currentScaleIndex]
    val scaleObjects = remember(state.currentScaleIndex) {
        CosmicCatalog.objectsForScale(state.currentScaleIndex)
    }

    val starfield = remember {
        val rng = Random(4207)
        List(140) {
            StarBackdropDot(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radius = 0.7f + rng.nextFloat() * 1.5f,
                alpha = 0.20f + rng.nextFloat() * 0.55f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
            )
        }
    }

    val galaxyParticles = remember {
        val rng = Random(1337)
        val arms = 4
        buildList {
            for (i in 0 until 260) {
                val arm = i % arms
                val t = rng.nextFloat()
                val r = 3.2f + t * 39f
                val angle = (arm * (2f * PI.toFloat() / arms)) + r * 0.135f + (rng.nextFloat() - 0.5f) * (0.45f + t * 0.4f)
                val y = (rng.nextFloat() - 0.5f) * (3.2f * (1f - t * 0.65f))
                val tint = lerp(CodexAmber, CelestialCyanBright, (t * 1.15f).coerceIn(0f, 1f))
                add(
                    SpiralParticle(
                        pos = Vec3(cos(angle) * r, y, sin(angle) * r),
                        color = tint,
                        size = 1.0f + rng.nextFloat() * 1.8f,
                        alpha = (0.28f + (1f - t) * 0.42f).coerceIn(0.15f, 0.75f),
                    ),
                )
            }
        }
    }

    val webNodes = remember {
        val rng = Random(7788)
        List(44) {
            val a = rng.nextFloat() * 2f * PI.toFloat()
            val r = 6f + rng.nextFloat() * 36f
            val y = (rng.nextFloat() - 0.5f) * 38f
            Vec3(cos(a) * r, y, sin(a) * r)
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "pin_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "pulse",
    )

    val context = LocalContext.current
    val density = LocalDensity.current
    val labelTypeface = remember(context) {
        ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
    }
    val labelPaint = remember(labelTypeface, density) {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = labelTypeface
            textSize = with(density) { 10.sp.toPx() }
            isSubpixelText = true
        }
    }
    val labelBgPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xCC030D16).toArgb()
            style = Paint.Style.FILL
        }
    }
    val labelBorderPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
    }

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val chartCd = stringResource(R.string.cd_star_chart)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF0A2033), CosmicDeep, CosmicVoid),
                    radius = 900f,
                ),
            )
            .border(1.dp, CosmicBorder, RoundedCornerShape(18.dp))
            .semantics { contentDescription = chartCd },
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .testTag("star_chart_canvas")
                .onSizeChanged { canvasSize = it }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        if (abs(pan.x) > 0.2f || abs(pan.y) > 0.2f) {
                            onOrbit(-pan.x * 0.28f, pan.y * 0.24f)
                        }
                        if (abs(zoom - 1f) > 0.005f) {
                            onZoom(zoom)
                        }
                    }
                }
                .pointerInput(state.currentScaleIndex, state.camera, state.orbitAngleOffsetDeg, canvasSize) {
                    detectTapGestures(
                        onDoubleTap = { onResetView() },
                        onTap = { tap ->
                            val w = canvasSize.width.toFloat()
                            val h = canvasSize.height.toFloat()
                            if (w <= 0f || h <= 0f) return@detectTapGestures

                            val hitRadius = with(density) { 26.dp.toPx() }
                            val hitObj = scaleObjects
                                .map { obj ->
                                    val p = CosmicMath.project3D(
                                        obj.position,
                                        state.camera,
                                        state.orbitAngleOffsetDeg,
                                        w,
                                        h,
                                    )
                                    obj to hypot(tap.x - p.screen.x, tap.y - p.screen.y)
                                }
                                .filter { it.second <= hitRadius }
                                .minByOrNull { it.second }
                                ?.first

                            if (hitObj != null) {
                                onTapObject(hitObj)
                            } else {
                                val worldPos = CosmicMath.unprojectToEquatorialPlane(
                                    tap,
                                    state.camera,
                                    state.orbitAngleOffsetDeg,
                                    w,
                                    h,
                                )
                                onTapEmptyPlane(worldPos)
                            }
                        },
                    )
                },
        ) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // 1. Twinkling deep-space starfield
            starfield.forEach { s ->
                val twinkle = 0.7f + 0.3f * sin(pulse * 2f * PI.toFloat() + s.phase)
                drawCircle(
                    color = CelestialCyanBright.copy(alpha = s.alpha * twinkle),
                    radius = s.radius,
                    center = Offset(s.xFrac * w, s.yFrac * h),
                )
            }

            // 2. Cylindrical cosmic volume wireframe
            drawCosmicCylinder(state, w, h)

            // 3. Scale-specific background features
            when (scale.visualMode) {
                ScaleVisualMode.COSMIC_WEB -> drawCosmicWeb(webNodes, state, w, h)
                ScaleVisualMode.SUPERCLUSTERS -> drawSuperclusterArcs(scaleObjects, state, w, h)
                ScaleVisualMode.LOCAL_SHEET -> drawEquatorialGrid(state, w, h)
                ScaleVisualMode.LOCAL_GROUP -> drawLocalGroupBridge(scaleObjects, state, w, h)
                ScaleVisualMode.SPIRAL_GALAXY -> drawMilkyWaySpiral(galaxyParticles, state, w, h)
                ScaleVisualMode.STAR_FIELD -> drawEquatorialGrid(state, w, h)
                ScaleVisualMode.SOLAR_SYSTEM -> drawSolarOrbits(scaleObjects, state, w, h)
            }

            // 4. Rotating 4D Metatron Hypercube / Tesseract
            if (state.hypercube.enabled) {
                drawMetatronHypercube(state, w, h)
            }

            // 5. Celestial objects & depth stems
            val projectedObjects = scaleObjects.map { obj ->
                obj to CosmicMath.project3D(obj.position, state.camera, state.orbitAngleOffsetDeg, w, h)
            }.sortedByDescending { it.second.depth }

            projectedObjects.forEach { (obj, proj) ->
                val wDelta = abs(obj.wDepth - state.hypercube.wSlice)
                val inSlice = wDelta < 0.22f
                val isSelected = state.pin.objectId == obj.id

                // Vertical stem down to Y=0 plane for parallax clarity
                if (abs(obj.position.y) > 0.6f) {
                    val base = CosmicMath.project3D(
                        Vec3(obj.position.x, 0f, obj.position.z),
                        state.camera,
                        state.orbitAngleOffsetDeg,
                        w,
                        h,
                    )
                    drawLine(
                        color = (if (obj.isEarthRef) EarthPinRedBright else CelestialCyan).copy(alpha = 0.28f),
                        start = proj.screen,
                        end = base.screen,
                        strokeWidth = 1.1f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f),
                    )
                    drawCircle(
                        color = CelestialCyan.copy(alpha = 0.25f),
                        radius = 2f,
                        center = base.screen,
                    )
                }

                // W-slice resonance ring
                if (inSlice && state.hypercube.enabled) {
                    val intensity = (1f - wDelta / 0.22f).coerceIn(0f, 1f)
                    drawCircle(
                        color = CodexAmber.copy(alpha = 0.16f + intensity * 0.35f),
                        radius = (11f + intensity * 6f) * (proj.scaleFactor / 3.2f).coerceIn(0.6f, 1.8f),
                        center = proj.screen,
                        style = Stroke(width = 1.4f),
                    )
                }

                val coreRadius = when {
                    obj.isEarthRef -> 6.0f
                    isSelected -> 5.5f
                    else -> 3.6f
                } * (proj.scaleFactor / 3.4f).coerceIn(0.7f, 1.55f)

                val coreColor = when {
                    obj.isEarthRef -> EarthPinRedBright
                    isSelected -> CodexAmberBright
                    obj.category.name == "BLACK_HOLE" -> CodexAmber
                    else -> CelestialCyanBright
                }

                // Soft glow halo
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(coreColor.copy(alpha = if (obj.isEarthRef) 0.55f else 0.35f), Color.Transparent),
                        center = proj.screen,
                        radius = coreRadius * 3.0f,
                    ),
                    radius = coreRadius * 3.0f,
                    center = proj.screen,
                )

                // Core dot
                drawCircle(
                    color = coreColor,
                    radius = coreRadius,
                    center = proj.screen,
                )

                // Earth crimson beacon pulse ring
                if (obj.isEarthRef) {
                    val ringR = coreRadius * (1.8f + pulse * 2.2f)
                    drawCircle(
                        color = EarthPinRedBright.copy(alpha = (1f - pulse) * 0.65f),
                        radius = ringR,
                        center = proj.screen,
                        style = Stroke(width = 1.5f),
                    )
                }
            }

            // 6. Active Pinpoint reticle (works for both catalog objects and custom empty-space pins)
            val pinProj = CosmicMath.project3D(state.pin.position, state.camera, state.orbitAngleOffsetDeg, w, h)
            val reticleColor = if (state.pin.isEarthRef) EarthPinRedBright else CodexAmberBright
            if (abs(state.pin.position.y) > 0.4f) {
                val base = CosmicMath.project3D(
                    Vec3(state.pin.position.x, 0f, state.pin.position.z),
                    state.camera,
                    state.orbitAngleOffsetDeg,
                    w,
                    h,
                )
                drawLine(
                    color = reticleColor.copy(alpha = 0.5f),
                    start = pinProj.screen,
                    end = base.screen,
                    strokeWidth = 1.4f,
                )
            }
            val reticleSize = 13f + pulse * 5f
            drawCircle(
                color = reticleColor.copy(alpha = 0.9f),
                radius = reticleSize,
                center = pinProj.screen,
                style = Stroke(width = 1.6f),
            )
            // Crosshair ticks
            val tickInner = reticleSize + 2f
            val tickOuter = reticleSize + 7f
            listOf(0f, 90f, 180f, 270f).forEach { deg ->
                val rad = deg * PI.toFloat() / 180f
                drawLine(
                    color = reticleColor,
                    start = Offset(pinProj.screen.x + cos(rad) * tickInner, pinProj.screen.y + sin(rad) * tickInner),
                    end = Offset(pinProj.screen.x + cos(rad) * tickOuter, pinProj.screen.y + sin(rad) * tickOuter),
                    strokeWidth = 1.6f,
                    cap = StrokeCap.Round,
                )
            }
            if (state.pin.objectId == null) {
                drawCircle(color = reticleColor, radius = 4.5f, center = pinProj.screen)
            }

            // 7. Projected labels
            if (state.showLabels) {
                val placedRects = mutableListOf<android.graphics.RectF>()
                val sortedForLabels = projectedObjects.sortedByDescending { (obj, _) ->
                    when {
                        state.pin.objectId == obj.id -> 100
                        obj.isEarthRef -> 90
                        else -> 10
                    }
                }
                sortedForLabels.forEach { (obj, proj) ->
                    val isSelected = state.pin.objectId == obj.id
                    val text = obj.name.substringBefore(" (")
                    val textW = labelPaint.measureText(text)
                    val padH = 6f
                    val padV = 4f
                    val lx = proj.screen.x + 10f
                    val ly = proj.screen.y - 8f
                    if (lx < 4f || lx + textW + padH * 2 > w - 4f || ly < 28f || ly > h - 52f) return@forEach

                    val rect = android.graphics.RectF(
                        lx - padH,
                        ly - labelPaint.textSize - padV * 0.5f,
                        lx + textW + padH,
                        ly + padV,
                    )
                    if (!isSelected && !obj.isEarthRef && placedRects.any { android.graphics.RectF.intersects(it, rect) }) {
                        return@forEach
                    }
                    placedRects += rect

                    labelBorderPaint.color = when {
                        obj.isEarthRef -> EarthPinRed.copy(alpha = 0.85f).toArgb()
                        isSelected -> CodexAmber.copy(alpha = 0.9f).toArgb()
                        else -> CosmicBorder.copy(alpha = 0.7f).toArgb()
                    }
                    labelPaint.color = when {
                        obj.isEarthRef -> EarthPinRedSoft.toArgb()
                        isSelected -> CodexAmberBright.toArgb()
                        else -> TextPrimary.toArgb()
                    }
                    drawContext.canvas.nativeCanvas.drawRoundRect(rect, 6f, 6f, labelBgPaint)
                    drawContext.canvas.nativeCanvas.drawRoundRect(rect, 6f, 6f, labelBorderPaint)
                    drawContext.canvas.nativeCanvas.drawText(text, lx, ly - 1f, labelPaint)
                }
            }
        }

        // Top-left scale HUD badge
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CosmicSurface.copy(alpha = 0.78f))
                .border(1.dp, CosmicBorder.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                text = "SCALE ${scale.index} · ${scale.name.uppercase()}",
                style = MaterialTheme.typography.labelSmall,
                color = CelestialCyan,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = scale.diameterLabel,
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
            )
        }

        // Top-right expand button (48dp touch target)
        IconButton(
            onClick = onToggleExpand,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .testTag("viewport_expand_button"),
        ) {
            Surface(
                shape = CircleShape,
                color = CosmicSurface.copy(alpha = 0.8f),
                border = androidx.compose.foundation.BorderStroke(1.dp, CosmicBorder),
            ) {
                Icon(
                    imageVector = if (state.isViewportExpanded) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                    contentDescription = stringResource(R.string.cd_expand_viewport),
                    tint = CelestialCyanBright,
                    modifier = Modifier.padding(7.dp).size(18.dp),
                )
            }
        }

        // Bottom-left scalebar
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 12.dp, bottom = 58.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.width(1.5.dp).height(6.dp).background(CelestialCyan))
                Box(modifier = Modifier.width(56.dp).height(1.5.dp).background(CelestialCyan.copy(alpha = 0.85f)))
                Box(modifier = Modifier.width(1.5.dp).height(6.dp).background(CelestialCyan))
            }
            Text(
                text = "${scale.scalebarLabel} · W=${String.format(java.util.Locale.US, "%+.2f", state.hypercube.wSlice)}",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )
        }

        // Bottom quick-action pill bar inside viewport
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                ViewportChipIcon(
                    icon = Icons.Rounded.ArrowUpward,
                    contentDescription = stringResource(R.string.action_ascend),
                    enabled = state.currentScaleIndex > 0,
                    testTag = "hud_ascend_button",
                    onClick = onAscend,
                )
                ViewportChipIcon(
                    icon = Icons.Rounded.ArrowDownward,
                    contentDescription = stringResource(R.string.action_dive),
                    enabled = state.currentScaleIndex < CosmicCatalog.scales.lastIndex,
                    testTag = "hud_dive_button",
                    onClick = onDive,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                ViewportChipIcon(
                    icon = Icons.Rounded.Public,
                    contentDescription = stringResource(R.string.action_earth),
                    tint = EarthPinRedSoft,
                    testTag = "hud_earth_button",
                    onClick = onGoToEarth,
                )
                ViewportChipIcon(
                    icon = if (state.hypercube.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (state.hypercube.isPlaying) {
                        stringResource(R.string.action_pause_4d)
                    } else {
                        stringResource(R.string.action_play_4d)
                    },
                    tint = CodexAmber,
                    testTag = "hud_play4d_button",
                    onClick = onTogglePlay4D,
                )
            }
        }
    }
}

@Composable
private fun ViewportChipIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true,
    tint: Color = CelestialCyanBright,
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.testTag(testTag),
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = CosmicSurface.copy(alpha = if (enabled) 0.85f else 0.45f),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                if (enabled) CosmicBorder else CosmicBorder.copy(alpha = 0.35f),
            ),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) tint else tint.copy(alpha = 0.35f),
                modifier = Modifier.padding(7.dp).size(18.dp),
            )
        }
    }
}

private fun DrawScope.drawCosmicCylinder(state: CosmicUiState, w: Float, h: Float) {
    val r = CosmicCatalog.VOLUME_RADIUS
    val halfH = CosmicCatalog.VOLUME_HALF_HEIGHT
    val segments = 36
    val levels = listOf(-halfH, 0f, halfH)

    levels.forEachIndexed { idx, y ->
        val path = Path()
        for (i in 0..segments) {
            val angle = (i.toFloat() / segments) * 2f * PI.toFloat()
            val p = CosmicMath.project3D(Vec3(cos(angle) * r, y, sin(angle) * r), state.camera, state.orbitAngleOffsetDeg, w, h)
            if (i == 0) path.moveTo(p.screen.x, p.screen.y) else path.lineTo(p.screen.x, p.screen.y)
        }
        drawPath(
            path = path,
            color = CelestialCyan.copy(alpha = if (idx == 1) 0.24f else 0.16f),
            style = Stroke(width = if (idx == 1) 1.3f else 1.0f),
        )
    }

    // Inner equatorial rings
    listOf(15f, 30f).forEach { innerR ->
        val path = Path()
        for (i in 0..segments) {
            val angle = (i.toFloat() / segments) * 2f * PI.toFloat()
            val p = CosmicMath.project3D(Vec3(cos(angle) * innerR, 0f, sin(angle) * innerR), state.camera, state.orbitAngleOffsetDeg, w, h)
            if (i == 0) path.moveTo(p.screen.x, p.screen.y) else path.lineTo(p.screen.x, p.screen.y)
        }
        drawPath(
            path = path,
            color = CelestialCyan.copy(alpha = 0.08f),
            style = Stroke(width = 0.9f),
        )
    }

    // 12 vertical spokes
    for (s in 0 until 12) {
        val angle = (s / 12f) * 2f * PI.toFloat()
        val top = CosmicMath.project3D(Vec3(cos(angle) * r, halfH, sin(angle) * r), state.camera, state.orbitAngleOffsetDeg, w, h)
        val bot = CosmicMath.project3D(Vec3(cos(angle) * r, -halfH, sin(angle) * r), state.camera, state.orbitAngleOffsetDeg, w, h)
        drawLine(
            color = CelestialCyan.copy(alpha = 0.11f),
            start = top.screen,
            end = bot.screen,
            strokeWidth = 0.9f,
        )
    }
}

private fun DrawScope.drawMetatronHypercube(state: CosmicUiState, w: Float, h: Float) {
    val projected4D = CosmicMath.tesseractVertices.map { v4 ->
        val (v3, wCoord) = CosmicMath.rotate4DAndProjectTo3D(
            v = v4,
            xwDeg = state.hypercube.xwDeg,
            ywDeg = state.hypercube.ywDeg,
            cubeRadius = 35f,
        )
        CosmicMath.project3D(v3, state.camera, state.orbitAngleOffsetDeg, w, h) to wCoord
    }

    // Sacred geometry inner diagonals (subtle amber)
    CosmicMath.metatronDiagonals.forEach { (a, b) ->
        val pa = projected4D[a]
        val pb = projected4D[b]
        drawLine(
            color = CodexAmber.copy(alpha = 0.13f),
            start = pa.first.screen,
            end = pb.first.screen,
            strokeWidth = 0.9f,
        )
    }

    // 32 tesseract edges shifting cyan <-> amber based on 4D W depth
    CosmicMath.tesseractEdges.forEach { (a, b) ->
        val pa = projected4D[a]
        val pb = projected4D[b]
        val avgW = ((pa.second + pb.second) * 0.5f + 1.4f) / 2.8f
        val edgeColor = lerp(CelestialCyan, CodexAmber, avgW.coerceIn(0f, 1f))
        val sliceHighlight = 1f - abs(((pa.second + pb.second) * 0.5f).coerceIn(-1f, 1f) - state.hypercube.wSlice) * 0.55f
        drawLine(
            color = edgeColor.copy(alpha = (0.18f + sliceHighlight * 0.28f).coerceIn(0.14f, 0.55f)),
            start = pa.first.screen,
            end = pb.first.screen,
            strokeWidth = 1.25f,
        )
    }

    // Vertex nodes
    projected4D.forEach { (p, wCoord) ->
        val color = lerp(CelestialCyanBright, CodexAmberBright, ((wCoord + 1.2f) / 2.4f).coerceIn(0f, 1f))
        drawCircle(
            color = color.copy(alpha = 0.65f),
            radius = 2.4f,
            center = p.screen,
        )
    }
}

private fun DrawScope.drawMilkyWaySpiral(particles: List<SpiralParticle>, state: CosmicUiState, w: Float, h: Float) {
    // Galactic core glow
    val core = CosmicMath.project3D(Vec3(0f, 0f, 0f), state.camera, state.orbitAngleOffsetDeg, w, h)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(CodexAmber.copy(alpha = 0.42f), CelestialCyan.copy(alpha = 0.08f), Color.Transparent),
            center = core.screen,
            radius = 65f * state.camera.zoom,
        ),
        radius = 65f * state.camera.zoom,
        center = core.screen,
    )
    particles.forEach { pt ->
        val p = CosmicMath.project3D(pt.pos, state.camera, state.orbitAngleOffsetDeg, w, h)
        drawCircle(
            color = pt.color.copy(alpha = pt.alpha),
            radius = pt.size * (p.scaleFactor / 3.4f).coerceIn(0.6f, 1.4f),
            center = p.screen,
        )
    }
}

private fun DrawScope.drawSolarOrbits(objects: List<CosmicObject>, state: CosmicUiState, w: Float, h: Float) {
    val segs = 48
    objects.forEach { obj ->
        val r = obj.orbitRadiusMap ?: return@forEach
        val path = Path()
        for (i in 0..segs) {
            val a = (i.toFloat() / segs) * 2f * PI.toFloat()
            val y = if (obj.id == "ss_pluto") sin(a) * 5.2f else 0f
            val p = CosmicMath.project3D(Vec3(cos(a) * r, y, sin(a) * r), state.camera, state.orbitAngleOffsetDeg, w, h)
            if (i == 0) path.moveTo(p.screen.x, p.screen.y) else path.lineTo(p.screen.x, p.screen.y)
        }
        drawPath(
            path = path,
            color = if (obj.isEarthRef) EarthPinRedBright.copy(alpha = 0.42f) else CelestialCyan.copy(alpha = 0.24f),
            style = Stroke(width = if (obj.isEarthRef) 1.6f else 1.0f),
        )
    }
}

private fun DrawScope.drawCosmicWeb(nodes: List<Vec3>, state: CosmicUiState, w: Float, h: Float) {
    val projected = nodes.map { CosmicMath.project3D(it, state.camera, state.orbitAngleOffsetDeg, w, h) }
    for (i in nodes.indices) {
        for (j in i + 1 until nodes.size) {
            val dx = nodes[i].x - nodes[j].x
            val dy = nodes[i].y - nodes[j].y
            val dz = nodes[i].z - nodes[j].z
            if (dx * dx + dy * dy + dz * dz < 420f) {
                drawLine(
                    color = CelestialCyan.copy(alpha = 0.14f),
                    start = projected[i].screen,
                    end = projected[j].screen,
                    strokeWidth = 0.9f,
                )
            }
        }
        drawCircle(
            color = CelestialCyanBright.copy(alpha = 0.32f),
            radius = 1.6f,
            center = projected[i].screen,
        )
    }
}

private fun DrawScope.drawSuperclusterArcs(objects: List<CosmicObject>, state: CosmicUiState, w: Float, h: Float) {
    val attractor = objects.firstOrNull { it.id == "sc_attractor" } ?: return
    val attractorProj = CosmicMath.project3D(attractor.position, state.camera, state.orbitAngleOffsetDeg, w, h)
    objects.forEach { obj ->
        if (obj.id == attractor.id) return@forEach
        val p = CosmicMath.project3D(obj.position, state.camera, state.orbitAngleOffsetDeg, w, h)
        drawLine(
            color = CodexAmber.copy(alpha = 0.18f),
            start = p.screen,
            end = attractorProj.screen,
            strokeWidth = 1.0f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f, 5f), 0f),
        )
    }
}

private fun DrawScope.drawEquatorialGrid(state: CosmicUiState, w: Float, h: Float) {
    val maxR = CosmicCatalog.VOLUME_RADIUS * 0.92f
    for (coord in listOf(-30f, -15f, 0f, 15f, 30f)) {
        val len = kotlin.math.sqrt((maxR * maxR - coord * coord).coerceAtLeast(0f))
        val p1 = CosmicMath.project3D(Vec3(coord, 0f, -len), state.camera, state.orbitAngleOffsetDeg, w, h)
        val p2 = CosmicMath.project3D(Vec3(coord, 0f, len), state.camera, state.orbitAngleOffsetDeg, w, h)
        drawLine(CelestialCyan.copy(alpha = 0.08f), p1.screen, p2.screen, 0.8f)

        val q1 = CosmicMath.project3D(Vec3(-len, 0f, coord), state.camera, state.orbitAngleOffsetDeg, w, h)
        val q2 = CosmicMath.project3D(Vec3(len, 0f, coord), state.camera, state.orbitAngleOffsetDeg, w, h)
        drawLine(CelestialCyan.copy(alpha = 0.08f), q1.screen, q2.screen, 0.8f)
    }
}

private fun DrawScope.drawLocalGroupBridge(objects: List<CosmicObject>, state: CosmicUiState, w: Float, h: Float) {
    val mw = objects.firstOrNull { it.id == "lg_earth" } ?: return
    val m31 = objects.firstOrNull { it.id == "lg_andromeda" } ?: return
    val p1 = CosmicMath.project3D(mw.position, state.camera, state.orbitAngleOffsetDeg, w, h)
    val p2 = CosmicMath.project3D(m31.position, state.camera, state.orbitAngleOffsetDeg, w, h)
    drawLine(
        color = CodexAmber.copy(alpha = 0.30f),
        start = p1.screen,
        end = p2.screen,
        strokeWidth = 1.4f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f),
    )
}
