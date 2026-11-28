package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Bookmarks
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ColorMath
import com.example.data.PantoneCatalog
import com.example.data.ThemeMode
import com.example.model.ColorFamily
import com.example.model.PantoneSeries
import com.example.ui.PantoneStudioUiState
import com.example.ui.PantoneStudioViewModel
import com.example.ui.StudioTab
import com.example.ui.components.ProfileSettingsSheet
import com.example.ui.components.SwatchDetailContent
import com.example.ui.screens.CatalogScreen
import com.example.ui.screens.MatcherScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.PantoneStudioTheme
import com.example.ui.theme.ProcessBlack
import com.example.ui.theme.ProcessCyan
import com.example.ui.theme.ProcessMagenta
import com.example.ui.theme.ProcessYellow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: PantoneStudioViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            val useDarkTheme = when (uiState.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            PantoneStudioTheme(darkTheme = useDarkTheme) {
                PantoneStudioApp(
                    uiState = uiState,
                    viewModel = viewModel,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantoneStudioApp(
    uiState: PantoneStudioUiState,
    viewModel: PantoneStudioViewModel,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current

    fun copyToClipboard(label: String, text: String) {
        clipboardManager.setText(AnnotatedString(text))
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar("Скопировано ($label): $text")
        }
    }

    // Handle hardware/gesture back button cleanly
    BackHandler(enabled = uiState.inspectedSwatch != null || uiState.activeTab != StudioTab.CATALOG) {
        if (uiState.inspectedSwatch != null) {
            viewModel.closeInspection()
        } else {
            viewModel.selectTab(StudioTab.CATALOG)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isExpanded = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                StudioTopHeader(
                    uiState = uiState,
                    onOpenSettings = { viewModel.setProfileSheetVisible(true) },
                )
            },
            bottomBar = {
                if (!isExpanded) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 2.dp,
                    ) {
                        StudioTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        savedCount = uiState.favoriteIds.size,
                                    )
                                },
                                label = { Text(tab.titleRu) },
                                modifier = Modifier.testTag("nav_tab_${tab.name}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isExpanded) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        Spacer(modifier = Modifier.size(12.dp))
                        StudioTab.entries.forEach { tab ->
                            val selected = uiState.activeTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = {
                                    TabIcon(
                                        tab = tab,
                                        selected = selected,
                                        savedCount = uiState.favoriteIds.size,
                                    )
                                },
                                label = { Text(tab.titleRu) },
                                modifier = Modifier.testTag("rail_tab_${tab.name}"),
                            )
                        }
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                // Main Content Pane
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                ) {
                    when (uiState.activeTab) {
                        StudioTab.CATALOG -> CatalogScreen(
                            searchQuery = uiState.searchQuery,
                            selectedSeries = uiState.selectedSeries,
                            selectedFamily = uiState.selectedFamily,
                            swatches = uiState.filteredSwatches,
                            favoriteIds = uiState.favoriteIds,
                            printProfile = uiState.printProfile,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onSelectSeries = viewModel::selectSeries,
                            onSelectFamily = viewModel::selectFamily,
                            onInspectSwatch = viewModel::inspectSwatch,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onCopyQuickSpec = { swatch, spec ->
                                copyToClipboard(swatch.shortCode, spec)
                            },
                            onResetFilters = {
                                viewModel.updateSearchQuery("")
                                viewModel.selectSeries(PantoneSeries.ALL)
                                viewModel.selectFamily(ColorFamily.ALL)
                            },
                        )

                        StudioTab.MATCHER -> MatcherScreen(
                            matcherState = uiState.matcher,
                            matches = uiState.matches,
                            printProfile = uiState.printProfile,
                            onSelectInputMode = viewModel::setMatcherInputMode,
                            onSelectSeriesFilter = viewModel::setMatcherSeriesFilter,
                            onRgbChange = viewModel::updateMatcherRgb,
                            onCmykChange = viewModel::updateMatcherCmyk,
                            onHexInputChange = viewModel::updateMatcherHexInput,
                            onInspectSwatch = viewModel::inspectSwatch,
                            onCopyText = ::copyToClipboard,
                        )

                        StudioTab.SAVED -> SavedScreen(
                            favoriteSwatches = uiState.favoriteSwatches,
                            recentSwatches = uiState.recentSwatches,
                            printProfile = uiState.printProfile,
                            onInspectSwatch = viewModel::inspectSwatch,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onClearFavorites = viewModel::clearFavorites,
                            onCopyAllSpec = { spec -> copyToClipboard("Палитра", spec) },
                            onCopyQuickSpec = { swatch, spec ->
                                copyToClipboard(swatch.shortCode, spec)
                            },
                            onGoToCatalog = { viewModel.selectTab(StudioTab.CATALOG) },
                            onGoToMatcher = { viewModel.selectTab(StudioTab.MATCHER) },
                        )
                    }
                }

                // Expanded Tablet/Foldable Side-by-Side Detail Pane
                if (isExpanded) {
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val activeSwatch = uiState.inspectedSwatch ?: PantoneCatalog.allSwatches.first()
                    val activeHarmonies = uiState.harmonies ?: ColorMath.computeHarmonies(
                        activeSwatch,
                        PantoneCatalog.allSwatches,
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .width(400.dp)
                            .fillMaxHeight(),
                    ) {
                        SwatchDetailContent(
                            swatch = activeSwatch,
                            printProfile = uiState.printProfile,
                            simulateUncoated = uiState.simulateUncoated,
                            isFavorite = uiState.favoriteIds.contains(activeSwatch.id),
                            harmonies = activeHarmonies,
                            onTogglePaper = viewModel::togglePaperSimulation,
                            onToggleFavorite = { viewModel.toggleFavorite(activeSwatch.id) },
                            onCopyValue = ::copyToClipboard,
                            onLoadIntoMatcher = { viewModel.loadSwatchIntoMatcher(activeSwatch) },
                            onSelectHarmonySwatch = viewModel::inspectSwatch,
                        )
                    }
                }
            }
        }

        // Compact/Medium Modal Inspector Sheet
        if (!isExpanded && uiState.inspectedSwatch != null) {
            val swatch = uiState.inspectedSwatch
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = viewModel::closeInspection,
                sheetState = sheetState,
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                SwatchDetailContent(
                    swatch = swatch,
                    printProfile = uiState.printProfile,
                    simulateUncoated = uiState.simulateUncoated,
                    isFavorite = uiState.favoriteIds.contains(swatch.id),
                    harmonies = uiState.harmonies,
                    onTogglePaper = viewModel::togglePaperSimulation,
                    onToggleFavorite = { viewModel.toggleFavorite(swatch.id) },
                    onCopyValue = ::copyToClipboard,
                    onLoadIntoMatcher = { viewModel.loadSwatchIntoMatcher(swatch) },
                    onSelectHarmonySwatch = viewModel::inspectSwatch,
                    onClose = viewModel::closeInspection,
                )
            }
        }

        if (uiState.showProfileSheet) {
            ProfileSettingsSheet(
                currentProfile = uiState.printProfile,
                currentThemeMode = uiState.themeMode,
                onSelectProfile = viewModel::setPrintProfile,
                onSelectThemeMode = viewModel::setThemeMode,
                onDismiss = { viewModel.setProfileSheetVisible(false) },
            )
        }
    }
}

@Composable
private fun StudioTopHeader(
    uiState: PantoneStudioUiState,
    onOpenSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    // CMYK 4-dot Swiss studio mark
                    Column(verticalArrangement = Arrangement.spacedBy(2.5.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ProcessCyan),
                            )
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ProcessMagenta),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(2.5.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ProcessYellow),
                            )
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(ProcessBlack),
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "Пантон Студия",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Pantone · RGB · CMYK",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant,
                                RoundedCornerShape(10.dp),
                            )
                            .clickable(onClick = onOpenSettings)
                            .testTag("profile_pill_button"),
                    ) {
                        Text(
                            text = uiState.printProfile.shortCode,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "Настройки профиля печати и темы",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }
    }
}

@Composable
private fun TabIcon(
    tab: StudioTab,
    selected: Boolean,
    savedCount: Int,
) {
    when (tab) {
        StudioTab.CATALOG -> Icon(
            imageVector = if (selected) Icons.Filled.GridView else Icons.Outlined.GridView,
            contentDescription = tab.titleRu,
        )

        StudioTab.MATCHER -> Icon(
            imageVector = if (selected) Icons.Filled.Tune else Icons.Outlined.Tune,
            contentDescription = tab.titleRu,
        )

        StudioTab.SAVED -> {
            if (savedCount > 0) {
                BadgedBox(
                    badge = {
                        Badge { Text("$savedCount") }
                    },
                ) {
                    Icon(
                        imageVector = if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks,
                        contentDescription = tab.titleRu,
                    )
                }
            } else {
                Icon(
                    imageVector = if (selected) Icons.Filled.Bookmarks else Icons.Outlined.Bookmarks,
                    contentDescription = tab.titleRu,
                )
            }
        }
    }
}
