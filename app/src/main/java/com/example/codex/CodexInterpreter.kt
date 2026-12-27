package com.example.codex

import com.example.data.CosmicCatalog
import com.example.model.CodexLogType
import com.example.model.CosmicScale

sealed class CodexCommand {
    data class Pinpoint(val target: String) : CodexCommand()
    data class Scale(val scaleArg: String) : CodexCommand()
    data class SliceW(val w: Float) : CodexCommand()
    data class RotateXw(val degrees: Float) : CodexCommand()
    data class RotateYw(val degrees: Float) : CodexCommand()
    data class Hypercube(val enabled: Boolean) : CodexCommand()
    data object ZoomIn : CodexCommand()
    data object ZoomOut : CodexCommand()
    data class EarthLatLon(val lat: Double, val lon: Double) : CodexCommand()
    data object TopView : CodexCommand()
    data object SideView : CodexCommand()
}

data class CodexParseResult(
    val lineNumber: Int,
    val rawLine: String,
    val command: CodexCommand? = null,
    val error: String? = null,
)

data class CodexPreset(
    val label: String,
    val code: String,
)

object CodexInterpreter {
    val quickPresets: List<CodexPreset> = listOf(
        CodexPreset("Pinpoint Andromeda", "PINPOINT(\"Andromeda\")"),
        CodexPreset("Observable Universe", "SCALE(0)"),
        CodexPreset("Solar System", "SCALE(6)"),
        CodexPreset("Slice W +0.65", "SLICE_W(0.65)"),
        CodexPreset("Hypercube OFF", "HYPERCUBE(OFF)"),
        CodexPreset("Top View", "TOP_VIEW()"),
    )

    private val callRegex = Regex("""^([A-Za-z_][A-Za-z0-9_]*)\s*\((.*)\)\s*;?$""")

    fun parseScript(script: String): List<CodexParseResult> {
        return script.lines().mapIndexedNotNull { idx, raw ->
            val stripped = raw.substringBefore("//").trim()
            if (stripped.isEmpty()) return@mapIndexedNotNull null
            parseLine(idx + 1, stripped)
        }
    }

    private fun parseLine(lineNo: Int, line: String): CodexParseResult {
        val match = callRegex.matchEntire(line)
            ?: return CodexParseResult(
                lineNumber = lineNo,
                rawLine = line,
                error = "Line $lineNo: unrecognized seal syntax '$line'",
            )
        val fn = match.groupValues[1].uppercase()
        val rawArg = match.groupValues[2].trim()

        return when (fn) {
            "PINPOINT" -> {
                val target = unquote(rawArg)
                if (target.isEmpty()) {
                    CodexParseResult(lineNo, line, error = "Line $lineNo: PINPOINT requires an object name")
                } else {
                    CodexParseResult(lineNo, line, command = CodexCommand.Pinpoint(target))
                }
            }

            "SCALE" -> {
                val arg = unquote(rawArg)
                if (arg.isEmpty()) {
                    CodexParseResult(lineNo, line, error = "Line $lineNo: SCALE requires 0–6 or a scale name")
                } else {
                    val found: CosmicScale? = CosmicCatalog.findScaleByArg(arg)
                    if (found == null) {
                        CodexParseResult(lineNo, line, error = "Line $lineNo: unknown scale '$arg'")
                    } else {
                        CodexParseResult(lineNo, line, command = CodexCommand.Scale(found.index.toString()))
                    }
                }
            }

            "SLICE_W" -> {
                val value = rawArg.toFloatOrNull()
                if (value == null) {
                    CodexParseResult(lineNo, line, error = "Line $lineNo: SLICE_W expects number in [-1, 1]")
                } else {
                    CodexParseResult(lineNo, line, command = CodexCommand.SliceW(value.coerceIn(-1f, 1f)))
                }
            }

            "ROTATE_XW" -> {
                val value = rawArg.toFloatOrNull()
                if (value == null) {
                    CodexParseResult(lineNo, line, error = "Line $lineNo: ROTATE_XW expects degrees")
                } else {
                    val norm = ((value % 360f) + 360f) % 360f
                    CodexParseResult(lineNo, line, command = CodexCommand.RotateXw(norm))
                }
            }

            "ROTATE_YW" -> {
                val value = rawArg.toFloatOrNull()
                if (value == null) {
                    CodexParseResult(lineNo, line, error = "Line $lineNo: ROTATE_YW expects degrees")
                } else {
                    val norm = ((value % 360f) + 360f) % 360f
                    CodexParseResult(lineNo, line, command = CodexCommand.RotateYw(norm))
                }
            }

            "HYPERCUBE" -> {
                val flag = unquote(rawArg).uppercase()
                when (flag) {
                    "ON", "TRUE", "1" -> CodexParseResult(lineNo, line, command = CodexCommand.Hypercube(true))
                    "OFF", "FALSE", "0" -> CodexParseResult(lineNo, line, command = CodexCommand.Hypercube(false))
                    else -> CodexParseResult(lineNo, line, error = "Line $lineNo: HYPERCUBE expects ON or OFF")
                }
            }

            "ZOOM_IN" -> CodexParseResult(lineNo, line, command = CodexCommand.ZoomIn)
            "ZOOM_OUT" -> CodexParseResult(lineNo, line, command = CodexCommand.ZoomOut)
            "TOP_VIEW" -> CodexParseResult(lineNo, line, command = CodexCommand.TopView)
            "SIDE_VIEW" -> CodexParseResult(lineNo, line, command = CodexCommand.SideView)

            "EARTH_LAT_LON" -> {
                val parts = rawArg.split(",").map { it.trim() }
                val lat = parts.getOrNull(0)?.toDoubleOrNull()
                val lon = parts.getOrNull(1)?.toDoubleOrNull()
                if (parts.size != 2 || lat == null || lon == null) {
                    CodexParseResult(lineNo, line, error = "Line $lineNo: EARTH_LAT_LON expects (lat, lon)")
                } else {
                    CodexParseResult(
                        lineNo,
                        line,
                        command = CodexCommand.EarthLatLon(
                            lat = lat.coerceIn(-90.0, 90.0),
                            lon = lon.coerceIn(-180.0, 180.0),
                        ),
                    )
                }
            }

            else -> CodexParseResult(
                lineNo,
                line,
                error = "Line $lineNo: unknown seal '$fn'",
            )
        }
    }

    private fun unquote(text: String): String =
        text.trim().removeSurrounding("\"").removeSurrounding("'").trim()

    fun formatOutcome(type: CodexLogType, text: String): String = when (type) {
        CodexLogType.OK -> "✓ $text"
        CodexLogType.ERR -> "✗ $text"
        CodexLogType.GEN -> "→ $text"
    }
}
