package com.example.data

import com.example.model.CmykColor
import com.example.model.CmykProfile
import com.example.model.HarmonyResult
import com.example.model.HslColor
import com.example.model.LabColor
import com.example.model.PantoneMatch
import com.example.model.PantoneSeries
import com.example.model.PantoneSwatch
import com.example.model.RgbColor
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

object ColorMath {

    fun rgbToHex(rgb: RgbColor): String {
        val r = rgb.r.coerceIn(0, 255)
        val g = rgb.g.coerceIn(0, 255)
        val b = rgb.b.coerceIn(0, 255)
        return "#%02X%02X%02X".format(r, g, b)
    }

    fun parseHex(input: String): RgbColor? {
        val clean = input.trim().removePrefix("#").uppercase()
        if (clean.length == 3 && clean.all { it in '0'..'9' || it in 'A'..'F' }) {
            val r = clean[0].toString().repeat(2).toInt(16)
            val g = clean[1].toString().repeat(2).toInt(16)
            val b = clean[2].toString().repeat(2).toInt(16)
            return RgbColor(r, g, b)
        }
        if (clean.length == 6 && clean.all { it in '0'..'9' || it in 'A'..'F' }) {
            val r = clean.substring(0, 2).toInt(16)
            val g = clean.substring(2, 4).toInt(16)
            val b = clean.substring(4, 6).toInt(16)
            return RgbColor(r, g, b)
        }
        return null
    }

    fun rgbToHsl(rgb: RgbColor): HslColor {
        val r = rgb.r.coerceIn(0, 255) / 255.0
        val g = rgb.g.coerceIn(0, 255) / 255.0
        val b = rgb.b.coerceIn(0, 255) / 255.0

        val maxC = max(r, max(g, b))
        val minC = min(r, min(g, b))
        val delta = maxC - minC

        val l = (maxC + minC) / 2.0
        val s = if (delta == 0.0) 0.0 else delta / (1.0 - abs(2.0 * l - 1.0))

        val h = when {
            delta == 0.0 -> 0.0
            maxC == r -> 60.0 * (((g - b) / delta) % 6.0)
            maxC == g -> 60.0 * (((b - r) / delta) + 2.0)
            else -> 60.0 * (((r - g) / delta) + 4.0)
        }.let { if (it < 0) it + 360.0 else it }

        return HslColor(
            h = h.roundToInt() % 360,
            s = (s * 100.0).roundToInt().coerceIn(0, 100),
            l = (l * 100.0).roundToInt().coerceIn(0, 100),
        )
    }

    fun hslToRgb(h: Double, s: Double, l: Double): RgbColor {
        val sat = (s / 100.0).coerceIn(0.0, 1.0)
        val lig = (l / 100.0).coerceIn(0.0, 1.0)
        val hue = ((h % 360.0) + 360.0) % 360.0

        val c = (1.0 - abs(2.0 * lig - 1.0)) * sat
        val x = c * (1.0 - abs((hue / 60.0) % 2.0 - 1.0))
        val m = lig - c / 2.0

        val (rp, gp, bp) = when {
            hue < 60.0 -> Triple(c, x, 0.0)
            hue < 120.0 -> Triple(x, c, 0.0)
            hue < 180.0 -> Triple(0.0, c, x)
            hue < 240.0 -> Triple(0.0, x, c)
            hue < 300.0 -> Triple(x, 0.0, c)
            else -> Triple(c, 0.0, x)
        }

        return RgbColor(
            r = ((rp + m) * 255.0).roundToInt().coerceIn(0, 255),
            g = ((gp + m) * 255.0).roundToInt().coerceIn(0, 255),
            b = ((bp + m) * 255.0).roundToInt().coerceIn(0, 255),
        )
    }

    /**
     * Returns calibrated CMYK for a Pantone swatch under a chosen print profile.
     * For FOGRA39 Coated, preserves the official Pantone CMYK recipe; for SWOP v2 and Uncoated,
     * applies realistic total-ink-limit / dot-gain / GCR compensation.
     */
    fun swatchCmykForProfile(swatch: PantoneSwatch, profile: CmykProfile): CmykColor {
        val base = swatch.cmykCoated
        return when (profile) {
            CmykProfile.FOGRA39 -> base
            CmykProfile.SWOP_V2 -> {
                // Slightly warmer cyan reduction and heavier GCR typical of SWOP v2
                val c = (base.c * 0.96).roundToInt().coerceIn(0, 100)
                val m = (base.m * 1.02).roundToInt().coerceIn(0, 100)
                val y = (base.y * 1.03).roundToInt().coerceIn(0, 100)
                val k = if (base.k > 0) (base.k * 1.05).roundToInt().coerceIn(0, 100) else 0
                clampTac(CmykColor(c, m, y, k), maxTac = 300)
            }
            CmykProfile.UNCOATED -> {
                // Uncoated paper absorbs ink (higher dot gain, lower max TAC ~260%, slightly less saturation)
                val c = (base.c * 0.90).roundToInt().coerceIn(0, 100)
                val m = (base.m * 0.91).roundToInt().coerceIn(0, 100)
                val y = (base.y * 0.92).roundToInt().coerceIn(0, 100)
                val k = (base.k * 0.94).roundToInt().coerceIn(0, 100)
                clampTac(CmykColor(c, m, y, k), maxTac = 260)
            }
        }
    }

    private fun clampTac(cmyk: CmykColor, maxTac: Int): CmykColor {
        val total = cmyk.totalInkCoverage
        if (total <= maxTac || total == 0) return cmyk
        val scale = maxTac.toDouble() / total.toDouble()
        return CmykColor(
            c = (cmyk.c * scale).roundToInt().coerceIn(0, 100),
            m = (cmyk.m * scale).roundToInt().coerceIn(0, 100),
            y = (cmyk.y * scale).roundToInt().coerceIn(0, 100),
            k = (cmyk.k * scale).roundToInt().coerceIn(0, 100),
        )
    }

    /**
     * Converts arbitrary sRGB to profile-compensated CMYK using GCR (Gray Component Replacement).
     */
    fun rgbToCmyk(rgb: RgbColor, profile: CmykProfile): CmykColor {
        val r = rgb.r.coerceIn(0, 255) / 255.0
        val g = rgb.g.coerceIn(0, 255) / 255.0
        val b = rgb.b.coerceIn(0, 255) / 255.0

        val kRaw = 1.0 - max(r, max(g, b))
        if (kRaw >= 0.999) return CmykColor(0, 0, 0, 100)

        var c = (1.0 - r - kRaw) / (1.0 - kRaw)
        var m = (1.0 - g - kRaw) / (1.0 - kRaw)
        var y = (1.0 - b - kRaw) / (1.0 - kRaw)
        var k = kRaw

        when (profile) {
            CmykProfile.FOGRA39 -> {
                // Balanced print UCR/GCR
                k = (k * 0.92).coerceIn(0.0, 1.0)
            }
            CmykProfile.SWOP_V2 -> {
                c *= 0.96
                m = (m * 1.02).coerceIn(0.0, 1.0)
                y = (y * 1.03).coerceIn(0.0, 1.0)
            }
            CmykProfile.UNCOATED -> {
                c *= 0.90
                m *= 0.91
                y *= 0.92
                k *= 0.94
            }
        }

        val maxTac = when (profile) {
            CmykProfile.FOGRA39 -> 320
            CmykProfile.SWOP_V2 -> 300
            CmykProfile.UNCOATED -> 260
        }

        return clampTac(
            CmykColor(
                c = (c * 100.0).roundToInt().coerceIn(0, 100),
                m = (m * 100.0).roundToInt().coerceIn(0, 100),
                y = (y * 100.0).roundToInt().coerceIn(0, 100),
                k = (k * 100.0).roundToInt().coerceIn(0, 100),
            ),
            maxTac = maxTac,
        )
    }

    /**
     * Converts CMYK ink percentages to simulated sRGB under the active print profile.
     */
    fun cmykToRgb(cmyk: CmykColor, profile: CmykProfile): RgbColor {
        val c = cmyk.c.coerceIn(0, 100) / 100.0
        val m = cmyk.m.coerceIn(0, 100) / 100.0
        val y = cmyk.y.coerceIn(0, 100) / 100.0
        val k = cmyk.k.coerceIn(0, 100) / 100.0

        // Simulate realistic press paper & ink primaries
        val paperFactor = when (profile) {
            CmykProfile.FOGRA39 -> 1.0
            CmykProfile.SWOP_V2 -> 0.985
            CmykProfile.UNCOATED -> 0.955
        }
        val dotGain = when (profile) {
            CmykProfile.FOGRA39 -> 1.0
            CmykProfile.SWOP_V2 -> 1.03
            CmykProfile.UNCOATED -> 1.08
        }

        val ce = (c * dotGain).coerceIn(0.0, 1.0)
        val me = (m * dotGain).coerceIn(0.0, 1.0)
        val ye = (y * dotGain).coerceIn(0.0, 1.0)

        val r = 255.0 * paperFactor * (1.0 - ce) * (1.0 - k)
        val g = 255.0 * paperFactor * (1.0 - me) * (1.0 - k)
        val b = 255.0 * paperFactor * (1.0 - ye) * (1.0 - k)

        return RgbColor(
            r = r.roundToInt().coerceIn(0, 255),
            g = g.roundToInt().coerceIn(0, 255),
            b = b.roundToInt().coerceIn(0, 255),
        )
    }

    /**
     * Simulates how a Coated swatch appears on Uncoated offset stock (slightly lower contrast & warmth).
     */
    fun simulateUncoatedPreview(rgb: RgbColor): RgbColor {
        val hsl = rgbToHsl(rgb)
        val mutedSat = (hsl.s * 0.84).coerceIn(0.0, 100.0)
        val liftedLight = min(96.0, hsl.l + (100 - hsl.l) * 0.08)
        return hslToRgb(hsl.h.toDouble(), mutedSat, liftedLight)
    }

    /**
     * Converts sRGB to CIELAB (D65/2°).
     */
    fun rgbToLab(rgb: RgbColor): LabColor {
        fun pivotRgb(v: Double): Double {
            val n = v / 255.0
            return if (n > 0.04045) ((n + 0.055) / 1.055).pow(2.4) else n / 12.92
        }

        val r = pivotRgb(rgb.r.toDouble()) * 100.0
        val g = pivotRgb(rgb.g.toDouble()) * 100.0
        val b = pivotRgb(rgb.b.toDouble()) * 100.0

        val x = r * 0.4124564 + g * 0.3575761 + b * 0.1804375
        val y = r * 0.2126729 + g * 0.7151522 + b * 0.0721750
        val z = r * 0.0193339 + g * 0.1191920 + b * 0.9503041

        fun pivotXyz(t: Double): Double {
            return if (t > 0.008856) t.pow(1.0 / 3.0) else (7.787 * t) + (16.0 / 116.0)
        }

        // D65 reference white
        val fx = pivotXyz(x / 95.047)
        val fy = pivotXyz(y / 100.000)
        val fz = pivotXyz(z / 108.883)

        return LabColor(
            l = 116.0 * fy - 16.0,
            a = 500.0 * (fx - fy),
            b = 200.0 * (fy - fz),
        )
    }

    /**
     * Perceptual CIEDE2000 color difference (ΔE00).
     */
    fun deltaE2000(lab1: LabColor, lab2: LabColor): Double {
        val c1 = sqrt(lab1.a * lab1.a + lab1.b * lab1.b)
        val c2 = sqrt(lab2.a * lab2.a + lab2.b * lab2.b)
        val cBar = (c1 + c2) / 2.0

        val cBar7 = cBar.pow(7.0)
        val g = 0.5 * (1.0 - sqrt(cBar7 / (cBar7 + 25.0.pow(7.0))))

        val a1Prime = (1.0 + g) * lab1.a
        val a2Prime = (1.0 + g) * lab2.a

        val c1Prime = sqrt(a1Prime * a1Prime + lab1.b * lab1.b)
        val c2Prime = sqrt(a2Prime * a2Prime + lab2.b * lab2.b)

        fun hueAngle(b: Double, aPrime: Double): Double {
            if (b == 0.0 && aPrime == 0.0) return 0.0
            val deg = atan2(b, aPrime) * 180.0 / PI
            return if (deg >= 0.0) deg else deg + 360.0
        }

        val h1Prime = hueAngle(lab1.b, a1Prime)
        val h2Prime = hueAngle(lab2.b, a2Prime)

        val dLPrime = lab2.l - lab1.l
        val dCPrime = c2Prime - c1Prime

        val dhPrime = when {
            c1Prime * c2Prime == 0.0 -> 0.0
            abs(h2Prime - h1Prime) <= 180.0 -> h2Prime - h1Prime
            h2Prime - h1Prime > 180.0 -> (h2Prime - h1Prime) - 360.0
            else -> (h2Prime - h1Prime) + 360.0
        }

        val dHPrime = 2.0 * sqrt(c1Prime * c2Prime) * sin((dhPrime * PI / 180.0) / 2.0)

        val lBarPrime = (lab1.l + lab2.l) / 2.0
        val cBarPrime = (c1Prime + c2Prime) / 2.0

        val hBarPrime = when {
            c1Prime * c2Prime == 0.0 -> h1Prime + h2Prime
            abs(h1Prime - h2Prime) <= 180.0 -> (h1Prime + h2Prime) / 2.0
            h1Prime + h2Prime < 360.0 -> (h1Prime + h2Prime + 360.0) / 2.0
            else -> (h1Prime + h2Prime - 360.0) / 2.0
        }

        val t = 1.0 -
            0.17 * cos((hBarPrime - 30.0) * PI / 180.0) +
            0.24 * cos((2.0 * hBarPrime) * PI / 180.0) +
            0.32 * cos((3.0 * hBarPrime + 6.0) * PI / 180.0) -
            0.20 * cos((4.0 * hBarPrime - 63.0) * PI / 180.0)

        val dTheta = 30.0 * exp(-((hBarPrime - 275.0) / 25.0).pow(2.0))
        val cBarPrime7 = cBarPrime.pow(7.0)
        val rC = 2.0 * sqrt(cBarPrime7 / (cBarPrime7 + 25.0.pow(7.0)))

        val lTerm = (lBarPrime - 50.0).pow(2.0)
        val sL = 1.0 + (0.015 * lTerm) / sqrt(20.0 + lTerm)
        val sC = 1.0 + 0.045 * cBarPrime
        val sH = 1.0 + 0.015 * cBarPrime * t
        val rT = -sin((2.0 * dTheta) * PI / 180.0) * rC

        val lRatio = dLPrime / sL
        val cRatio = dCPrime / sC
        val hRatio = dHPrime / sH

        return sqrt(
            lRatio * lRatio +
                cRatio * cRatio +
                hRatio * hRatio +
                rT * cRatio * hRatio,
        )
    }

    fun findClosestPantones(
        targetRgb: RgbColor,
        catalog: List<PantoneSwatch>,
        seriesFilter: PantoneSeries = PantoneSeries.ALL,
        limit: Int = 5,
    ): List<PantoneMatch> {
        val targetLab = rgbToLab(targetRgb)
        val pool = if (seriesFilter == PantoneSeries.ALL) {
            catalog
        } else {
            catalog.filter { it.series == seriesFilter }
        }
        return pool
            .map { swatch ->
                PantoneMatch(
                    swatch = swatch,
                    deltaE = deltaE2000(targetLab, rgbToLab(swatch.rgb)),
                )
            }
            .sortedBy { it.deltaE }
            .take(limit)
    }

    fun computeHarmonies(
        swatch: PantoneSwatch,
        catalog: List<PantoneSwatch>,
    ): HarmonyResult {
        val hsl = rgbToHsl(swatch.rgb)
        val candidates = catalog.filter { it.id != swatch.id && it.series == PantoneSeries.COATED }
            .ifEmpty { catalog.filter { it.id != swatch.id } }

        fun closestToHsl(hOffset: Double): PantoneSwatch {
            val targetRgb = hslToRgb(
                h = hsl.h + hOffset,
                s = max(25.0, hsl.s.toDouble()),
                l = hsl.l.toDouble().coerceIn(22.0, 78.0),
            )
            val targetLab = rgbToLab(targetRgb)
            return candidates.minBy { deltaE2000(targetLab, rgbToLab(it.rgb)) }
        }

        val comp = closestToHsl(180.0)
        val ana1 = closestToHsl(-30.0)
        val ana2 = closestToHsl(30.0)
        val tri1 = closestToHsl(120.0)
        val tri2 = closestToHsl(240.0)

        return HarmonyResult(
            complementary = comp,
            analogous = listOf(ana1, ana2).distinctBy { it.id },
            triadic = listOf(tri1, tri2).distinctBy { it.id },
        )
    }

    fun relativeLuminance(rgb: RgbColor): Double {
        fun channel(v: Int): Double {
            val s = v / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(rgb.r) + 0.7152 * channel(rgb.g) + 0.0722 * channel(rgb.b)
    }

    fun contrastRatio(a: RgbColor, b: RgbColor): Double {
        val l1 = relativeLuminance(a)
        val l2 = relativeLuminance(b)
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    fun isLightColor(rgb: RgbColor): Boolean = relativeLuminance(rgb) > 0.34

    fun deltaEVerdictRu(deltaE: Double): Pair<String, String> = when {
        deltaE < 1.0 -> "Точное совпадение" to "Разница практически неразличима глазом"
        deltaE < 2.3 -> "Очень близко" to "Едва заметный сдвиг, подходит для брендбука"
        deltaE < 5.0 -> "Близкий оттенок" to "Допустимо с учётом профиля печати"
        deltaE < 10.0 -> "Похожий тон" to "Заметна разница в насыщенности или тепле"
        else -> "Приблизительный" to "В палитре нет точного аналога"
    }
}
