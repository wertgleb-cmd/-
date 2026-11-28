package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ColorMath
import com.example.model.CmykProfile
import com.example.model.HarmonyResult
import com.example.model.PantoneSwatch
import com.example.model.RgbColor
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun SwatchDetailContent(
    swatch: PantoneSwatch,
    printProfile: CmykProfile,
    simulateUncoated: Boolean,
    isFavorite: Boolean,
    harmonies: HarmonyResult?,
    onTogglePaper: (Boolean) -> Unit,
    onToggleFavorite: () -> Unit,
    onCopyValue: (label: String, text: String) -> Unit,
    onLoadIntoMatcher: () -> Unit,
    onSelectHarmonySwatch: (PantoneSwatch) -> Unit,
    onClose: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val displayedRgb = if (simulateUncoated) {
        ColorMath.simulateUncoatedPreview(swatch.rgb)
    } else {
        swatch.rgb
    }
    val displayedColor = displayedRgb.toComposeColor()
    val isLight = ColorMath.isLightColor(displayedRgb)
    val heroTextColor = if (isLight) Color(0xFF151518) else Color.White
    val heroSubtleBg = if (isLight) Color.Black.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.16f)

    val cmyk = ColorMath.swatchCmykForProfile(swatch, printProfile)
    val hsl = ColorMath.rgbToHsl(swatch.rgb)
    val lab = ColorMath.rgbToLab(swatch.rgb)
    val maxTac = when (printProfile) {
        CmykProfile.FOGRA39 -> 320
        CmykProfile.SWOP_V2 -> 300
        CmykProfile.UNCOATED -> 260
    }

    val whiteContrast = ColorMath.contrastRatio(displayedRgb, RgbColor(255, 255, 255))
    val blackContrast = ColorMath.contrastRatio(displayedRgb, RgbColor(18, 18, 22))

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Hero Specimen Card
        Surface(
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .background(displayedColor)
                        .padding(16.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = heroSubtleBg,
                        ) {
                            Text(
                                text = if (simulateUncoated) "Имитация: Немелованная (U)" else swatch.series.labelRu,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = heroTextColor,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = onToggleFavorite,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("detail_favorite_button"),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(heroSubtleBg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = "Сохранить в палитру",
                                        tint = heroTextColor,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            if (onClose != null) {
                                IconButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("detail_close_button"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(heroSubtleBg),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Закрыть карточку",
                                            tint = heroTextColor,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.align(Alignment.BottomStart)) {
                        Text(
                            text = swatch.code,
                            style = MaterialTheme.typography.headlineMedium,
                            color = heroTextColor,
                        )
                        Text(
                            text = "${swatch.nameRu} · ${swatch.nameEn}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = heroTextColor.copy(alpha = 0.88f),
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = swatch.descriptionRu,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        FilterChip(
                            selected = !simulateUncoated,
                            onClick = { onTogglePaper(false) },
                            label = { Text("Мелованная (C)") },
                            modifier = Modifier.testTag("paper_coated_chip"),
                        )
                        FilterChip(
                            selected = simulateUncoated,
                            onClick = { onTogglePaper(true) },
                            label = { Text("Офсетная (U)") },
                            modifier = Modifier.testTag("paper_uncoated_chip"),
                        )
                    }
                }
            }
        }

        // Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Button(
                onClick = {
                    val fullSpec = buildString {
                        appendLine(swatch.code)
                        appendLine("${swatch.nameRu} (${swatch.nameEn})")
                        appendLine("HEX: ${swatch.hex}")
                        appendLine("RGB: ${swatch.rgb.cssRgb()}")
                        appendLine("CMYK (${printProfile.shortCode}): ${cmyk.cssCmyk()}")
                        append("HSL: ${hsl.formatted()}")
                    }
                    onCopyValue("Полная спецификация", fullSpec)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("copy_all_spec_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Копировать всё")
            }

            FilledTonalButton(
                onClick = onLoadIntoMatcher,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("open_in_matcher_button"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("В подборщик")
            }
        }

        // Exact Values Section
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Цветовые значения · ${printProfile.shortCode}",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )

            ColorValueCopyRow(
                label = "RGB (Экран / Web / UI)",
                value = swatch.rgb.cssRgb(),
                subtitle = "Каналы: R ${swatch.rgb.r} · G ${swatch.rgb.g} · B ${swatch.rgb.b}",
                accentColor = MaterialTheme.colorScheme.secondary,
                onCopy = { onCopyValue("RGB", swatch.rgb.cssRgb()) },
                testTag = "copy_rgb_row",
            )

            ColorValueCopyRow(
                label = "CMYK (${printProfile.titleRu})",
                value = cmyk.cssCmyk(),
                subtitle = "C ${cmyk.c}% · M ${cmyk.m}% · Y ${cmyk.y}% · K ${cmyk.k}%",
                accentColor = MaterialTheme.colorScheme.primary,
                onCopy = { onCopyValue("CMYK", cmyk.cssCmyk()) },
                testTag = "copy_cmyk_row",
            )

            ColorValueCopyRow(
                label = "HEX",
                value = swatch.hex,
                accentColor = displayedColor,
                onCopy = { onCopyValue("HEX", swatch.hex) },
                testTag = "copy_hex_row",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    ColorValueCopyRow(
                        label = "HSL",
                        value = hsl.formatted(),
                        accentColor = MaterialTheme.colorScheme.tertiary,
                        onCopy = { onCopyValue("HSL", "hsl(${hsl.h}, ${hsl.s}%, ${hsl.l}%)") },
                        testTag = "copy_hsl_row",
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    ColorValueCopyRow(
                        label = "CIELAB",
                        value = lab.formatted(),
                        accentColor = MaterialTheme.colorScheme.outline,
                        onCopy = { onCopyValue("CIELAB", "lab(${lab.formatted()})") },
                        testTag = "copy_lab_row",
                    )
                }
            }
        }

        // CMYK Ink Breakdown
        Surface(
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            CmykInkBars(
                cmyk = cmyk,
                maxRecommendedTac = maxTac,
                modifier = Modifier.padding(14.dp),
            )
        }

        // WCAG Typography Contrast Preview
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Читаемость текста на цвете (WCAG 2.1)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ContrastSampleCard(
                    background = displayedColor,
                    textColor = Color.White,
                    label = "Белый текст",
                    ratio = whiteContrast,
                    modifier = Modifier.weight(1f),
                )
                ContrastSampleCard(
                    background = displayedColor,
                    textColor = Color(0xFF121216),
                    label = "Тёмный текст",
                    ratio = blackContrast,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Color Harmonies matched to Pantone
        if (harmonies != null) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Гармоничные сочетания Pantone",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                HarmonyRow(
                    title = "Комплементарный",
                    swatches = listOf(harmonies.complementary),
                    onSelect = onSelectHarmonySwatch,
                )
                HarmonyRow(
                    title = "Аналоговые",
                    swatches = harmonies.analogous,
                    onSelect = onSelectHarmonySwatch,
                )
                HarmonyRow(
                    title = "Триада",
                    swatches = harmonies.triadic,
                    onSelect = onSelectHarmonySwatch,
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
private fun ContrastSampleCard(
    background: Color,
    textColor: Color,
    label: String,
    ratio: Double,
    modifier: Modifier = Modifier,
) {
    val grade = when {
        ratio >= 7.0 -> "AAA"
        ratio >= 4.5 -> "AA"
        ratio >= 3.0 -> "AA Large"
        else -> "Низкий"
    }

    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Аа",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = textColor,
                )
                Text(
                    text = String.format(Locale.US, "%.1f:1 · %s", ratio, grade),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = textColor,
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = textColor.copy(alpha = 0.86f),
            )
        }
    }
}

@Composable
private fun HarmonyRow(
    title: String,
    swatches: List<PantoneSwatch>,
    onSelect: (PantoneSwatch) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            swatches.forEach { harmonySwatch ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onSelect(harmonySwatch) }
                        .testTag("harmony_swatch_${harmonySwatch.id}"),
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(harmonySwatch.rgb.toComposeColor()),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = harmonySwatch.shortCode,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = harmonySwatch.hex,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
    }
}
