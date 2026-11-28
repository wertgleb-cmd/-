package com.example

import com.example.data.ColorMath
import com.example.data.PantoneCatalog
import com.example.model.CmykColor
import com.example.model.CmykProfile
import com.example.model.RgbColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorMathTest {

    @Test
    fun catalog_ids_are_unique_and_non_empty() {
        val ids = PantoneCatalog.allSwatches.map { it.id }
        assertTrue(ids.isNotEmpty())
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun deltaE2000_of_identical_colors_is_zero() {
        val lab = ColorMath.rgbToLab(RgbColor(200, 16, 46))
        val delta = ColorMath.deltaE2000(lab, lab)
        assertEquals(0.0, delta, 1e-6)
    }

    @Test
    fun closest_pantone_for_186C_hex_is_186C() {
        val rgb = ColorMath.parseHex("#C8102E")
        assertNotNull(rgb)
        val matches = ColorMath.findClosestPantones(rgb!!, PantoneCatalog.allSwatches)
        assertTrue(matches.isNotEmpty())
        assertEquals("186_C", matches.first().swatch.id)
        assertEquals(0.0, matches.first().deltaE, 0.01)
    }

    @Test
    fun cmyk_profile_tac_respects_uncoated_limit() {
        val cmyk = ColorMath.rgbToCmyk(RgbColor(12, 18, 28), CmykProfile.UNCOATED)
        assertTrue(cmyk.totalInkCoverage <= 260)
    }

    @Test
    fun cmyk_to_rgb_produces_valid_channels() {
        val rgb = ColorMath.cmykToRgb(CmykColor(100, 75, 0, 0), CmykProfile.FOGRA39)
        assertTrue(rgb.r in 0..255)
        assertTrue(rgb.g in 0..255)
        assertTrue(rgb.b in 0..255)
    }
}
