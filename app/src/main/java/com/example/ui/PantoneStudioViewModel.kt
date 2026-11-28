package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ColorMath
import com.example.data.PantoneCatalog
import com.example.data.StudioPreferencesRepository
import com.example.data.ThemeMode
import com.example.model.CmykColor
import com.example.model.CmykProfile
import com.example.model.ColorFamily
import com.example.model.HarmonyResult
import com.example.model.MatchInputMode
import com.example.model.PantoneMatch
import com.example.model.PantoneSeries
import com.example.model.PantoneSwatch
import com.example.model.RgbColor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class StudioTab(val titleRu: String) {
    CATALOG("Каталог"),
    MATCHER("Подбор"),
    SAVED("Палитра"),
}

data class MatcherState(
    val inputMode: MatchInputMode = MatchInputMode.RGB,
    val rgb: RgbColor = RgbColor(226, 73, 47),
    val cmyk: CmykColor = CmykColor(0, 77, 84, 0),
    val hexText: String = "#E2492F",
    val hexError: Boolean = false,
    val seriesFilter: PantoneSeries = PantoneSeries.ALL,
)

data class PantoneStudioUiState(
    val activeTab: StudioTab = StudioTab.CATALOG,
    val searchQuery: String = "",
    val selectedSeries: PantoneSeries = PantoneSeries.ALL,
    val selectedFamily: ColorFamily = ColorFamily.ALL,
    val filteredSwatches: List<PantoneSwatch> = PantoneCatalog.allSwatches,
    val inspectedSwatch: PantoneSwatch? = null,
    val simulateUncoated: Boolean = false,
    val harmonies: HarmonyResult? = null,
    val matcher: MatcherState = MatcherState(),
    val matches: List<PantoneMatch> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val favoriteSwatches: List<PantoneSwatch> = emptyList(),
    val recentSwatches: List<PantoneSwatch> = emptyList(),
    val printProfile: CmykProfile = CmykProfile.FOGRA39,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showProfileSheet: Boolean = false,
)

private data class LocalStudioState(
    val activeTab: StudioTab = StudioTab.CATALOG,
    val searchQuery: String = "",
    val selectedSeries: PantoneSeries = PantoneSeries.ALL,
    val selectedFamily: ColorFamily = ColorFamily.ALL,
    val inspectedSwatch: PantoneSwatch? = null,
    val simulateUncoated: Boolean = false,
    val matcher: MatcherState = MatcherState(),
    val showProfileSheet: Boolean = false,
)

class PantoneStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = StudioPreferencesRepository(application.applicationContext)
    private val localState = MutableStateFlow(LocalStudioState())

    val uiState: StateFlow<PantoneStudioUiState> = combine(
        localState,
        repository.preferencesFlow,
    ) { local, prefs ->
        val query = local.searchQuery.trim().lowercase()
        val filtered = PantoneCatalog.allSwatches.filter { swatch ->
            val matchesSeries = local.selectedSeries == PantoneSeries.ALL || swatch.series == local.selectedSeries
            val matchesFamily = local.selectedFamily == ColorFamily.ALL || swatch.family == local.selectedFamily
            val matchesQuery = query.isEmpty() ||
                swatch.code.lowercase().contains(query) ||
                swatch.shortCode.lowercase().contains(query) ||
                swatch.nameEn.lowercase().contains(query) ||
                swatch.nameRu.lowercase().contains(query) ||
                swatch.hex.lowercase().contains(query) ||
                swatch.descriptionRu.lowercase().contains(query)
            matchesSeries && matchesFamily && matchesQuery
        }

        val matches = ColorMath.findClosestPantones(
            targetRgb = local.matcher.rgb,
            catalog = PantoneCatalog.allSwatches,
            seriesFilter = local.matcher.seriesFilter,
            limit = 6,
        )

        val harmonies = local.inspectedSwatch?.let {
            ColorMath.computeHarmonies(it, PantoneCatalog.allSwatches)
        }

        val favSwatches = PantoneCatalog.allSwatches.filter { prefs.favoriteIds.contains(it.id) }
        val recentSwatches = prefs.recentIds.mapNotNull { PantoneCatalog.findById(it) }

        PantoneStudioUiState(
            activeTab = local.activeTab,
            searchQuery = local.searchQuery,
            selectedSeries = local.selectedSeries,
            selectedFamily = local.selectedFamily,
            filteredSwatches = filtered,
            inspectedSwatch = local.inspectedSwatch,
            simulateUncoated = local.simulateUncoated,
            harmonies = harmonies,
            matcher = local.matcher,
            matches = matches,
            favoriteIds = prefs.favoriteIds,
            favoriteSwatches = favSwatches,
            recentSwatches = recentSwatches,
            printProfile = prefs.printProfile,
            themeMode = prefs.themeMode,
            showProfileSheet = local.showProfileSheet,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PantoneStudioUiState(
            matches = ColorMath.findClosestPantones(
                targetRgb = RgbColor(226, 73, 47),
                catalog = PantoneCatalog.allSwatches,
                limit = 6,
            ),
        ),
    )

    fun selectTab(tab: StudioTab) {
        localState.update { it.copy(activeTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun selectSeries(series: PantoneSeries) {
        localState.update { it.copy(selectedSeries = series) }
    }

    fun selectFamily(family: ColorFamily) {
        localState.update { it.copy(selectedFamily = family) }
    }

    fun inspectSwatch(swatch: PantoneSwatch) {
        localState.update {
            it.copy(
                inspectedSwatch = swatch,
                simulateUncoated = swatch.series == PantoneSeries.UNCOATED,
            )
        }
        viewModelScope.launch {
            repository.recordRecent(swatch.id)
        }
    }

    fun closeInspection() {
        localState.update { it.copy(inspectedSwatch = null) }
    }

    fun togglePaperSimulation(uncoated: Boolean) {
        localState.update { it.copy(simulateUncoated = uncoated) }
    }

    fun toggleFavorite(swatchId: String) {
        viewModelScope.launch {
            repository.toggleFavorite(swatchId)
        }
    }

    fun clearFavorites() {
        viewModelScope.launch {
            repository.clearFavorites()
        }
    }

    fun setPrintProfile(profile: CmykProfile) {
        viewModelScope.launch {
            repository.setPrintProfile(profile)
        }
        // Re-sync matcher CMYK representation from RGB using the new profile
        localState.update { state ->
            val updatedCmyk = ColorMath.rgbToCmyk(state.matcher.rgb, profile)
            state.copy(matcher = state.matcher.copy(cmyk = updatedCmyk))
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.setThemeMode(mode)
        }
    }

    fun setProfileSheetVisible(visible: Boolean) {
        localState.update { it.copy(showProfileSheet = visible) }
    }

    fun setMatcherInputMode(mode: MatchInputMode) {
        localState.update { it.copy(matcher = it.matcher.copy(inputMode = mode, hexError = false)) }
    }

    fun setMatcherSeriesFilter(series: PantoneSeries) {
        localState.update { it.copy(matcher = it.matcher.copy(seriesFilter = series)) }
    }

    fun updateMatcherRgb(r: Int, g: Int, b: Int) {
        val rgb = RgbColor(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
        val profile = uiState.value.printProfile
        val cmyk = ColorMath.rgbToCmyk(rgb, profile)
        val hex = ColorMath.rgbToHex(rgb)
        localState.update {
            it.copy(
                matcher = it.matcher.copy(
                    rgb = rgb,
                    cmyk = cmyk,
                    hexText = hex,
                    hexError = false,
                ),
            )
        }
    }

    fun updateMatcherCmyk(c: Int, m: Int, y: Int, k: Int) {
        val cmyk = CmykColor(
            c = c.coerceIn(0, 100),
            m = m.coerceIn(0, 100),
            y = y.coerceIn(0, 100),
            k = k.coerceIn(0, 100),
        )
        val profile = uiState.value.printProfile
        val rgb = ColorMath.cmykToRgb(cmyk, profile)
        val hex = ColorMath.rgbToHex(rgb)
        localState.update {
            it.copy(
                matcher = it.matcher.copy(
                    cmyk = cmyk,
                    rgb = rgb,
                    hexText = hex,
                    hexError = false,
                ),
            )
        }
    }

    fun updateMatcherHexInput(raw: String) {
        val cleaned = raw.take(7)
        val parsed = ColorMath.parseHex(cleaned)
        if (parsed != null) {
            val profile = uiState.value.printProfile
            val cmyk = ColorMath.rgbToCmyk(parsed, profile)
            localState.update {
                it.copy(
                    matcher = it.matcher.copy(
                        hexText = cleaned.uppercase(),
                        rgb = parsed,
                        cmyk = cmyk,
                        hexError = false,
                    ),
                )
            }
        } else {
            localState.update {
                it.copy(
                    matcher = it.matcher.copy(
                        hexText = cleaned.uppercase(),
                        hexError = cleaned.isNotBlank(),
                    ),
                )
            }
        }
    }

    fun loadSwatchIntoMatcher(swatch: PantoneSwatch) {
        val profile = uiState.value.printProfile
        val cmyk = ColorMath.swatchCmykForProfile(swatch, profile)
        localState.update {
            it.copy(
                activeTab = StudioTab.MATCHER,
                inspectedSwatch = null,
                matcher = it.matcher.copy(
                    rgb = swatch.rgb,
                    cmyk = cmyk,
                    hexText = swatch.hex,
                    hexError = false,
                ),
            )
        }
    }
}
