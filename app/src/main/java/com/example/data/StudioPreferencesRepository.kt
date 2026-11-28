package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CmykProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "pantone_studio_prefs",
)

enum class ThemeMode(val labelRu: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая (Бумага)"),
    DARK("Тёмная (Студия)"),
}

data class StudioPreferences(
    val favoriteIds: Set<String> = emptySet(),
    val recentIds: List<String> = emptyList(),
    val printProfile: CmykProfile = CmykProfile.FOGRA39,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
)

class StudioPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorite_swatch_ids")
        val RECENTS = stringPreferencesKey("recent_swatch_ids_csv")
        val PRINT_PROFILE = stringPreferencesKey("print_profile")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val preferencesFlow: Flow<StudioPreferences> = context.studioDataStore.data.map { prefs ->
        val favs = prefs[Keys.FAVORITES] ?: emptySet()
        val recents = prefs[Keys.RECENTS]
            ?.split("|")
            ?.filter { it.isNotBlank() }
            ?: emptyList()
        val profile = prefs[Keys.PRINT_PROFILE]
            ?.let { runCatching { CmykProfile.valueOf(it) }.getOrNull() }
            ?: CmykProfile.FOGRA39
        val theme = prefs[Keys.THEME_MODE]
            ?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
            ?: ThemeMode.SYSTEM

        StudioPreferences(
            favoriteIds = favs,
            recentIds = recents,
            printProfile = profile,
            themeMode = theme,
        )
    }

    suspend fun toggleFavorite(id: String) {
        context.studioDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(id)) {
                current.remove(id)
            } else {
                current.add(id)
            }
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun clearFavorites() {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.FAVORITES] = emptySet()
        }
    }

    suspend fun recordRecent(id: String) {
        context.studioDataStore.edit { prefs ->
            val current = prefs[Keys.RECENTS]
                ?.split("|")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: mutableListOf()
            current.remove(id)
            current.add(0, id)
            prefs[Keys.RECENTS] = current.take(10).joinToString("|")
        }
    }

    suspend fun setPrintProfile(profile: CmykProfile) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.PRINT_PROFILE] = profile.name
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.studioDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }
}
