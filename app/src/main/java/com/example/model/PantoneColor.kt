package com.example.model

import androidx.compose.ui.graphics.Color

enum class PantoneSeries(val labelRu: String, val shortBadge: String) {
    ALL("Все серии", "ALL"),
    COATED("Coated (C)", "C"),
    UNCOATED("Uncoated (U)", "U"),
    PASTELS("Пастельные", "P"),
    NEONS("Неоновые", "N"),
}

enum class ColorFamily(val labelRu: String, val dotColor: Color) {
    ALL("Все цвета", Color(0xFF6B6B73)),
    RED("Красные", Color(0xFFD92638)),
    ORANGE("Оранжевые", Color(0xFFF26522)),
    YELLOW("Жёлтые", Color(0xFFF5C400)),
    GREEN("Зелёные", Color(0xFF189B5B)),
    CYAN_TEAL("Бирюзовые", Color(0xFF009FA8)),
    BLUE("Синие", Color(0xFF1958C6)),
    PURPLE("Фиолетовые", Color(0xFF6B3FA0)),
    PINK("Розовые", Color(0xFFE03E8C)),
    NEUTRAL("Нейтральные", Color(0xFF7B7974)),
}

enum class CmykProfile(
    val titleRu: String,
    val shortCode: String,
    val descriptionRu: String,
) {
    FOGRA39(
        titleRu = "Coated FOGRA39",
        shortCode = "FOGRA39",
        descriptionRu = "Европейский стандарт для мелованной бумаги (ISO 12647-2)",
    ),
    SWOP_V2(
        titleRu = "U.S. Web Coated (SWOP v2)",
        shortCode = "SWOP v2",
        descriptionRu = "Американский стандарт рулонной офсетной печати",
    ),
    UNCOATED(
        titleRu = "Uncoated FOGRA47",
        shortCode = "Uncoated",
        descriptionRu = "Немелованная офсетная бумага с повышенным растискиванием",
    ),
}

data class RgbColor(val r: Int, val g: Int, val b: Int) {
    fun toComposeColor(): Color = Color(red = r, green = g, blue = b)
    fun formatted(): String = "$r, $g, $b"
    fun cssRgb(): String = "rgb($r, $g, $b)"
}

data class CmykColor(val c: Int, val m: Int, val y: Int, val k: Int) {
    val totalInkCoverage: Int get() = c + m + y + k
    fun formatted(): String = "$c / $m / $y / $k"
    fun cssCmyk(): String = "cmyk($c%, $m%, $y%, $k%)"
}

data class HslColor(val h: Int, val s: Int, val l: Int) {
    fun formatted(): String = "$h°, $s%, $l%"
}

data class LabColor(val l: Double, val a: Double, val b: Double) {
    fun formatted(): String = "${l.toInt()} / ${a.toInt()} / ${b.toInt()}"
}

data class PantoneSwatch(
    val id: String,
    val code: String,
    val shortCode: String,
    val nameEn: String,
    val nameRu: String,
    val series: PantoneSeries,
    val family: ColorFamily,
    val hex: String,
    val rgb: RgbColor,
    val cmykCoated: CmykColor,
    val descriptionRu: String,
)

data class PantoneMatch(
    val swatch: PantoneSwatch,
    val deltaE: Double,
)

data class HarmonyResult(
    val complementary: PantoneSwatch,
    val analogous: List<PantoneSwatch>,
    val triadic: List<PantoneSwatch>,
)

enum class MatchInputMode(val labelRu: String) {
    RGB("RGB"),
    CMYK("CMYK"),
    HEX("HEX"),
}
