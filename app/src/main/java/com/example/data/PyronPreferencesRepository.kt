package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pyronDataStore: DataStore<Preferences> by preferencesDataStore(name = "pyron_boost_prefs")

class PyronPreferencesRepository(private val context: Context) {

    private object Keys {
        val GRID_SIZE = stringPreferencesKey("launcher_grid_size")
        val ICON_SHAPE = stringPreferencesKey("launcher_icon_shape")
        val WALLPAPER_STYLE = stringPreferencesKey("launcher_wallpaper_style")
        val ACCENT_PRESET = stringPreferencesKey("launcher_accent_preset")
        val SHOW_TELEMETRY = booleanPreferencesKey("launcher_show_telemetry")
        val SHOW_DOCK = booleanPreferencesKey("launcher_show_dock")
        val SHOW_LABELS = booleanPreferencesKey("launcher_show_labels")
        val BOOST_PROFILE = stringPreferencesKey("boost_profile")
        val PINNED_PACKAGES = stringSetPreferencesKey("pinned_packages")
        val BOOST_COUNT = intPreferencesKey("boost_count")
        val LAST_BOOST_TIME = longPreferencesKey("last_boost_time")
        val LAST_FREED_BYTES = longPreferencesKey("last_freed_bytes")
        val ROOT_FIXED_PERF = booleanPreferencesKey("root_fixed_perf")
        val ROOT_GAME_MODE = booleanPreferencesKey("root_game_mode")
        val ROOT_CACHE_TRIM = booleanPreferencesKey("root_cache_trim")
        val ROOT_BG_STOP = booleanPreferencesKey("root_bg_stop")
    }

    val customizationFlow: Flow<LauncherCustomizationConfig> =
        context.pyronDataStore.data.map { prefs ->
            LauncherCustomizationConfig(
                gridSize = enumValueOrDefault(prefs[Keys.GRID_SIZE], LauncherGridSize.COMPACT_4X5),
                iconShape = enumValueOrDefault(prefs[Keys.ICON_SHAPE], IconShapeStyle.SQUIRCLE),
                wallpaperStyle = enumValueOrDefault(prefs[Keys.WALLPAPER_STYLE], WallpaperStyle.PYRON_VOLCANIC),
                accentPreset = enumValueOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.EMBER),
                showTelemetryWidget = prefs[Keys.SHOW_TELEMETRY] ?: true,
                showDockBar = prefs[Keys.SHOW_DOCK] ?: true,
                showAppLabels = prefs[Keys.SHOW_LABELS] ?: true
            )
        }

    val boostProfileFlow: Flow<BoostProfile> =
        context.pyronDataStore.data.map { prefs ->
            enumValueOrDefault(prefs[Keys.BOOST_PROFILE], BoostProfile.BALANCED)
        }

    val pinnedPackagesFlow: Flow<Set<String>> =
        context.pyronDataStore.data.map { prefs ->
            prefs[Keys.PINNED_PACKAGES] ?: emptySet()
        }

    val boostStatsFlow: Flow<Pair<Int, Long>> =
        context.pyronDataStore.data.map { prefs ->
            (prefs[Keys.BOOST_COUNT] ?: 0) to (prefs[Keys.LAST_BOOST_TIME] ?: 0L)
        }

    val rootSettingsFlow: Flow<RootBoostSettings> =
        context.pyronDataStore.data.map { prefs ->
            RootBoostSettings(
                enableFixedPerformanceMode = prefs[Keys.ROOT_FIXED_PERF] ?: true,
                enableGameModePerformance = prefs[Keys.ROOT_GAME_MODE] ?: true,
                enableSystemCacheTrim = prefs[Keys.ROOT_CACHE_TRIM] ?: true,
                enableBackgroundAppStop = prefs[Keys.ROOT_BG_STOP] ?: false
            )
        }

    suspend fun updateCustomization(transform: (LauncherCustomizationConfig) -> LauncherCustomizationConfig) {
        context.pyronDataStore.edit { prefs ->
            val current = LauncherCustomizationConfig(
                gridSize = enumValueOrDefault(prefs[Keys.GRID_SIZE], LauncherGridSize.COMPACT_4X5),
                iconShape = enumValueOrDefault(prefs[Keys.ICON_SHAPE], IconShapeStyle.SQUIRCLE),
                wallpaperStyle = enumValueOrDefault(prefs[Keys.WALLPAPER_STYLE], WallpaperStyle.PYRON_VOLCANIC),
                accentPreset = enumValueOrDefault(prefs[Keys.ACCENT_PRESET], AccentPreset.EMBER),
                showTelemetryWidget = prefs[Keys.SHOW_TELEMETRY] ?: true,
                showDockBar = prefs[Keys.SHOW_DOCK] ?: true,
                showAppLabels = prefs[Keys.SHOW_LABELS] ?: true
            )
            val updated = transform(current)
            prefs[Keys.GRID_SIZE] = updated.gridSize.name
            prefs[Keys.ICON_SHAPE] = updated.iconShape.name
            prefs[Keys.WALLPAPER_STYLE] = updated.wallpaperStyle.name
            prefs[Keys.ACCENT_PRESET] = updated.accentPreset.name
            prefs[Keys.SHOW_TELEMETRY] = updated.showTelemetryWidget
            prefs[Keys.SHOW_DOCK] = updated.showDockBar
            prefs[Keys.SHOW_LABELS] = updated.showAppLabels
        }
    }

    suspend fun setBoostProfile(profile: BoostProfile) {
        context.pyronDataStore.edit { prefs ->
            prefs[Keys.BOOST_PROFILE] = profile.name
        }
    }

    suspend fun togglePinnedPackage(packageName: String) {
        context.pyronDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_PACKAGES] ?: emptySet()
            prefs[Keys.PINNED_PACKAGES] = if (packageName in current) {
                current - packageName
            } else {
                current + packageName
            }
        }
    }

    suspend fun recordBoost(freedBytes: Long, timestampMillis: Long) {
        context.pyronDataStore.edit { prefs ->
            prefs[Keys.BOOST_COUNT] = (prefs[Keys.BOOST_COUNT] ?: 0) + 1
            prefs[Keys.LAST_BOOST_TIME] = timestampMillis
            prefs[Keys.LAST_FREED_BYTES] = freedBytes
        }
    }

    suspend fun updateRootSettings(transform: (RootBoostSettings) -> RootBoostSettings) {
        context.pyronDataStore.edit { prefs ->
            val current = RootBoostSettings(
                enableFixedPerformanceMode = prefs[Keys.ROOT_FIXED_PERF] ?: true,
                enableGameModePerformance = prefs[Keys.ROOT_GAME_MODE] ?: true,
                enableSystemCacheTrim = prefs[Keys.ROOT_CACHE_TRIM] ?: true,
                enableBackgroundAppStop = prefs[Keys.ROOT_BG_STOP] ?: false
            )
            val updated = transform(current)
            prefs[Keys.ROOT_FIXED_PERF] = updated.enableFixedPerformanceMode
            prefs[Keys.ROOT_GAME_MODE] = updated.enableGameModePerformance
            prefs[Keys.ROOT_CACHE_TRIM] = updated.enableSystemCacheTrim
            prefs[Keys.ROOT_BG_STOP] = updated.enableBackgroundAppStop
        }
    }

    private inline fun <reified T : Enum<T>> enumValueOrDefault(raw: String?, default: T): T {
        if (raw == null) return default
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(default)
    }
}
