package com.example

import com.example.codex.CodexCommand
import com.example.codex.CodexInterpreter
import com.example.data.CosmicCatalog
import com.example.math.CosmicMath
import com.example.model.CosmicUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CosmicAtlasUnitTest {
    @Test
    fun catalogHasSevenScalesEachWithEarthReference() {
        assertEquals(7, CosmicCatalog.scales.size)
        for (scale in CosmicCatalog.scales) {
            val refs = CosmicCatalog.objectsForScale(scale.index).filter { it.isEarthRef }
            assertTrue("Scale ${scale.index} must have an Earth/Sol reference", refs.isNotEmpty())
        }
    }

    @Test
    fun tesseractTopologyIsValid() {
        assertEquals(16, CosmicMath.tesseractVertices.size)
        assertEquals(32, CosmicMath.tesseractEdges.size)
    }

    @Test
    fun codexDemoScriptParsesAllCommands() {
        val results = CodexInterpreter.parseScript(CosmicUiState.DEFAULT_CODEX_SCRIPT)
        assertEquals(5, results.size)
        assertTrue(results.all { it.error == null && it.command != null })
        assertTrue(results[0].command is CodexCommand.Pinpoint)
        assertEquals(-0.42f, (results[1].command as CodexCommand.SliceW).w, 0.001f)
        assertEquals("5", (results[2].command as CodexCommand.Scale).scaleArg)
        assertEquals(35f, (results[3].command as CodexCommand.RotateXw).degrees, 0.001f)
        val latLon = results[4].command as CodexCommand.EarthLatLon
        assertEquals(40.71, latLon.lat, 0.001)
        assertEquals(-74.00, latLon.lon, 0.001)
    }

    @Test
    fun earthSurfaceConversionMapsToSolarSystem() {
        val pin = CosmicMath.earthSurfaceToCodex(51.48, 0.0)
        assertEquals(6, pin.scaleIndex)
        assertTrue(pin.isEarthRef)
        assertNotNull(pin.actualAuOverride)
        val readout = CosmicMath.buildReadout(pin, 0.0f)
        assertTrue(readout.distanceFromSol.contains("AU"))
        assertTrue(readout.cosmicAddressPath.contains("51.48°N"))
    }
}
