package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ColorMath
import com.example.model.CmykProfile
import com.example.model.MatchInputMode
import com.example.model.PantoneMatch
import com.example.model.PantoneSeries
import com.example.model.PantoneSwatch
import com.example.model.RgbColor
import com.example.ui.MatcherState
import com.example.ui.components.DeltaEBadge
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ProcessBlack
import com.example.ui.theme.ProcessCyan
import com.example.ui.theme.ProcessMagenta
import com.example.ui.theme.ProcessYellow
import kotlin.math.roundToInt

private val QuickPresetColors = listOf(
    "#E2492F",
    "#C8102E",
    "#FF6F61",
    "#FFD100",
    "#009A44",
    "#009CA6",
    "#0033A0",
    "#6667AB",
    "#BB2649",
    "#18181D",
)

@Composable
fun MatcherScreen(
    matcherState: MatcherState,
    matches: List<PantoneMatch>,
    printProfile: CmykProfile,
    onSelectInputMode: (MatchInputMode) -> Unit,
    onSelectSeriesFilter: (PantoneSeries) -> Unit,
    onRgbChange: (Int, Int, Int) -> Unit,
    onCmykChange: (Int, Int, Int, Int) -> Unit,
    onHexInputChange: (String) -> Unit,
    onInspectSwatch: (PantoneSwatch) -> Unit,
    onCopyText: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val topMatch = matches.firstOrNull()
    val targetColor = matcherState.rgb.toComposeColor()
    val targetIsLight = ColorMath.isLightColor(matcherState.rgb)
    val targetTextColor = if (targetIsLight) Color(0xFF151518) else Color.White

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Mode Switcher
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("matcher_mode_segmented"),
            ) {
                MatchInputMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = matcherState.inputMode == mode,
                        onClick = { onSelectInputMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = MatchInputMode.entries.size,
                        ),
                        modifier = Modifier.testTag("matcher_mode_${mode.name}"),
                    ) {
                        Text(
                            text = mode.labelRu,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }

        // Split Comparison Specimen: Target Color vs Top Pantone Match
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                    ) {
                        // Left: User Input Color
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(132.dp)
                                .background(targetColor)
                                .padding(14.dp),
                        ) {
                            Text(
                                text = "ВАШ ЦВЕТ",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = targetTextColor.copy(alpha = 0.78f),
                                modifier = Modifier.align(Alignment.TopStart),
                            )
                            Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                Text(
                                    text = ColorMath.rgbToHex(matcherState.rgb),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = targetTextColor,
                                )
                                Text(
                                    text = "RGB ${matcherState.rgb.formatted()}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = targetTextColor.copy(alpha = 0.85f),
                                )
                            }
                        }

                        // Right: Closest Pantone Match
                        if (topMatch != null) {
                            val matchRgb = topMatch.swatch.rgb
                            val matchTextColor = if (ColorMath.isLightColor(matchRgb)) {
                                Color(0xFF151518)
                            } else {
                                Color.White
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(132.dp)
                                    .background(matchRgb.toComposeColor())
                                    .clickable { onInspectSwatch(topMatch.swatch) }
                                    .padding(14.dp)
                                    .testTag("top_match_preview"),
                            ) {
                                Text(
                                    text = "БЛИЖАЙШИЙ PANTONE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = matchTextColor.copy(alpha = 0.78f),
                                    modifier = Modifier.align(Alignment.TopStart),
                                )
                                Column(modifier = Modifier.align(Alignment.BottomStart)) {
                                    Text(
                                        text = topMatch.swatch.shortCode,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = matchTextColor,
                                    )
                                    Text(
                                        text = topMatch.swatch.nameRu,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = matchTextColor.copy(alpha = 0.88f),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    // Converted Summary Footer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CMYK (${printProfile.shortCode}): ${matcherState.cmyk.formatted()}%",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = JetBrainsMonoFamily,
                                    fontWeight = FontWeight.SemiBold,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (topMatch != null) {
                                val (_, verdictDesc) = ColorMath.deltaEVerdictRu(topMatch.deltaE)
                                Text(
                                    text = verdictDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (topMatch != null) {
                            DeltaEBadge(deltaE = topMatch.deltaE)
                        }
                    }
                }
            }
        }

        // Interactive Color Controls based on mode
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    when (matcherState.inputMode) {
                        MatchInputMode.RGB -> {
                            ChannelSlider(
                                label = "R · Красный",
                                value = matcherState.rgb.r,
                                range = 0..255,
                                unit = "",
                                trackColor = Color(0xFFE03535),
                                onValueChange = { onRgbChange(it, matcherState.rgb.g, matcherState.rgb.b) },
                                testTag = "slider_rgb_r",
                            )
                            ChannelSlider(
                                label = "G · Зелёный",
                                value = matcherState.rgb.g,
                                range = 0..255,
                                unit = "",
                                trackColor = Color(0xFF189B5B),
                                onValueChange = { onRgbChange(matcherState.rgb.r, it, matcherState.rgb.b) },
                                testTag = "slider_rgb_g",
                            )
                            ChannelSlider(
                                label = "B · Синий",
                                value = matcherState.rgb.b,
                                range = 0..255,
                                unit = "",
                                trackColor = Color(0xFF2458D3),
                                onValueChange = { onRgbChange(matcherState.rgb.r, matcherState.rgb.g, it) },
                                testTag = "slider_rgb_b",
                            )
                        }

                        MatchInputMode.CMYK -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Процент красок (${printProfile.shortCode})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = "Сумма: ${matcherState.cmyk.totalInkCoverage}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            ChannelSlider(
                                label = "C · Cyan",
                                value = matcherState.cmyk.c,
                                range = 0..100,
                                unit = "%",
                                trackColor = ProcessCyan,
                                onValueChange = {
                                    onCmykChange(it, matcherState.cmyk.m, matcherState.cmyk.y, matcherState.cmyk.k)
                                },
                                testTag = "slider_cmyk_c",
                            )
                            ChannelSlider(
                                label = "M · Magenta",
                                value = matcherState.cmyk.m,
                                range = 0..100,
                                unit = "%",
                                trackColor = ProcessMagenta,
                                onValueChange = {
                                    onCmykChange(matcherState.cmyk.c, it, matcherState.cmyk.y, matcherState.cmyk.k)
                                },
                                testTag = "slider_cmyk_m",
                            )
                            ChannelSlider(
                                label = "Y · Yellow",
                                value = matcherState.cmyk.y,
                                range = 0..100,
                                unit = "%",
                                trackColor = ProcessYellow,
                                onValueChange = {
                                    onCmykChange(matcherState.cmyk.c, matcherState.cmyk.m, it, matcherState.cmyk.k)
                                },
                                testTag = "slider_cmyk_y",
                            )
                            ChannelSlider(
                                label = "K · Black",
                                value = matcherState.cmyk.k,
                                range = 0..100,
                                unit = "%",
                                trackColor = ProcessBlack,
                                onValueChange = {
                                    onCmykChange(matcherState.cmyk.c, matcherState.cmyk.m, matcherState.cmyk.y, it)
                                },
                                testTag = "slider_cmyk_k",
                            )
                        }

                        MatchInputMode.HEX -> {
                            HexAndSpectrumPicker(
                                hexText = matcherState.hexText,
                                hexError = matcherState.hexError,
                                currentRgb = matcherState.rgb,
                                onHexChange = onHexInputChange,
                                onRgbPicked = { onRgbChange(it.r, it.g, it.b) },
                            )
                        }
                    }

                    // Quick Preset Swatches
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Быстрые образцы",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(QuickPresetColors) { presetHex ->
                                val presetRgb = ColorMath.parseHex(presetHex) ?: RgbColor(0, 0, 0)
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(presetRgb.toComposeColor())
                                        .border(
                                            width = if (ColorMath.rgbToHex(matcherState.rgb) == presetHex) 2.5.dp else 1.dp,
                                            color = if (ColorMath.rgbToHex(matcherState.rgb) == presetHex) {
                                                MaterialTheme.colorScheme.onSurface
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            },
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            onRgbChange(presetRgb.r, presetRgb.g, presetRgb.b)
                                        },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Series Filter for Matched Pantones
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Похожие цвета Pantone (по ΔE2000)",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PantoneSeries.entries) { series ->
                        FilterChip(
                            selected = matcherState.seriesFilter == series,
                            onClick = { onSelectSeriesFilter(series) },
                            label = { Text(series.labelRu) },
                        )
                    }
                }
            }
        }

        // Ranked Matches List
        items(matches, key = { it.swatch.id }) { match ->
            MatchedPantoneRow(
                match = match,
                printProfile = printProfile,
                onClick = { onInspectSwatch(match.swatch) },
                onCopy = {
                    val cmyk = ColorMath.swatchCmykForProfile(match.swatch, printProfile)
                    val spec = "${match.swatch.code} | ${match.swatch.hex} | ${match.swatch.rgb.cssRgb()} | ${cmyk.cssCmyk()}"
                    onCopyText(match.swatch.shortCode, spec)
                },
            )
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ChannelSlider(
    label: String,
    value: Int,
    range: IntRange,
    unit: String,
    trackColor: Color,
    onValueChange: (Int) -> Unit,
    testTag: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { onValueChange((value - 1).coerceIn(range)) },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Remove,
                        contentDescription = "Уменьшить $label",
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = "$value$unit",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                IconButton(
                    onClick = { onValueChange((value + 1).coerceIn(range)) },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "Увеличить $label",
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt().coerceIn(range)) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor = trackColor,
                activeTrackColor = trackColor,
                inactiveTrackColor = trackColor.copy(alpha = 0.22f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag),
        )
    }
}

@Composable
private fun HexAndSpectrumPicker(
    hexText: String,
    hexError: Boolean,
    currentRgb: RgbColor,
    onHexChange: (String) -> Unit,
    onRgbPicked: (RgbColor) -> Unit,
) {
    val currentHsl = remember(currentRgb) { ColorMath.rgbToHsl(currentRgb) }
    var lightness by remember(currentRgb) { mutableFloatStateOf(currentHsl.l.toFloat()) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = hexText,
            onValueChange = onHexChange,
            label = { Text("HEX код цвета") },
            placeholder = { Text("#E2492F") },
            isError = hexError,
            supportingText = if (hexError) {
                { Text("Введите 3 или 6 HEX-символов, например #FF5733") }
            } else {
                null
            },
            singleLine = true,
            textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hex_input_field"),
        )

        Text(
            text = "Цветовое поле (оттенок и насыщенность)",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        // Interactive Hue-Saturation Touch Pad
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(lightness) {
                        detectTapGestures { offset ->
                            val hue = ((offset.x / size.width).coerceIn(0f, 1f) * 360f).toDouble()
                            val sat = ((1f - (offset.y / size.height).coerceIn(0f, 1f)) * 100f).toDouble()
                            onRgbPicked(ColorMath.hslToRgb(hue, sat, lightness.toDouble().coerceIn(15.0, 88.0)))
                        }
                    }
                    .pointerInput(lightness) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            val hue = ((change.position.x / size.width).coerceIn(0f, 1f) * 360f).toDouble()
                            val sat = ((1f - (change.position.y / size.height).coerceIn(0f, 1f)) * 100f).toDouble()
                            onRgbPicked(ColorMath.hslToRgb(hue, sat, lightness.toDouble().coerceIn(15.0, 88.0)))
                        }
                    },
            ) {
                val hueColors = listOf(
                    Color.Red,
                    Color.Yellow,
                    Color.Green,
                    Color.Cyan,
                    Color.Blue,
                    Color.Magenta,
                    Color.Red,
                )
                drawRect(brush = Brush.horizontalGradient(hueColors))
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF808080).copy(alpha = 0.92f),
                        ),
                    ),
                )

                val markerX = (currentHsl.h / 360f) * size.width
                val markerY = (1f - (currentHsl.s / 100f)) * size.height
                drawCircle(
                    color = Color.White,
                    radius = 10.dp.toPx(),
                    center = Offset(markerX, markerY),
                    style = Stroke(width = 2.5.dp.toPx()),
                )
                drawCircle(
                    color = Color.Black.copy(alpha = 0.4f),
                    radius = 12.dp.toPx(),
                    center = Offset(markerX, markerY),
                    style = Stroke(width = 1.dp.toPx()),
                )
            }
        }

        // Lightness Slider
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Светлота",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = lightness,
                onValueChange = { newL ->
                    lightness = newL
                    onRgbPicked(
                        ColorMath.hslToRgb(
                            currentHsl.h.toDouble(),
                            currentHsl.s.toDouble(),
                            newL.toDouble(),
                        ),
                    )
                },
                valueRange = 8f..94f,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "${lightness.roundToInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun MatchedPantoneRow(
    match: PantoneMatch,
    printProfile: CmykProfile,
    onClick: () -> Unit,
    onCopy: () -> Unit,
) {
    val cmyk = ColorMath.swatchCmykForProfile(match.swatch, printProfile)

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .testTag("matched_pantone_${match.swatch.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(match.swatch.rgb.toComposeColor())
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = match.swatch.shortCode,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    DeltaEBadge(deltaE = match.deltaE)
                }

                Text(
                    text = match.swatch.nameRu,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                Text(
                    text = "RGB ${match.swatch.rgb.formatted()}  ·  CMYK ${cmyk.formatted()}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            IconButton(
                onClick = onCopy,
                modifier = Modifier.minimumInteractiveComponentSize(),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = "Скопировать",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
