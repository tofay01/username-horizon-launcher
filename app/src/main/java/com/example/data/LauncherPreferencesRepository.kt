package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AdhanAlertMode
import com.example.model.AppIconShape
import com.example.model.AppIconSize
import com.example.model.ClockTheme
import com.example.model.DockStyle
import com.example.model.GestureAction
import com.example.model.GestureType
import com.example.model.LauncherLanguage
import com.example.model.LauncherSettings
import com.example.model.NewsCategory
import com.example.model.NewsTickerFontType
import com.example.model.PrayerKey
import com.example.model.ThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "horizon_launcher_prefs",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class LauncherPreferencesRepository(private val context: Context) {

    private val fastPrefs by lazy(LazyThreadSafetyMode.NONE) {
        context.getSharedPreferences("horizon_fast_launch_prefs", Context.MODE_PRIVATE)
    }

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val APPS_PER_ROW = intPreferencesKey("apps_per_row")
        val ENHANCED_CONTRAST = booleanPreferencesKey("enhanced_contrast")
        val IS_24_HOUR = booleanPreferencesKey("is_24_hour")
        val SHOW_DATE = booleanPreferencesKey("show_date")
        val SHOW_GREETING = booleanPreferencesKey("show_greeting")
        val CLOCK_THEME = stringPreferencesKey("clock_theme")
        val CUSTOM_SECTION_TITLE = stringPreferencesKey("custom_section_title")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val ACCENT_COLOR_HEX = longPreferencesKey("accent_color_hex")
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val CUSTOM_WALLPAPER_IS_VIDEO = booleanPreferencesKey("custom_wallpaper_is_video")
        val WALLPAPER_DIM = floatPreferencesKey("wallpaper_dim")
        val GLASS_OPACITY = floatPreferencesKey("glass_opacity")
        val CARD_CORNER_RADIUS = intPreferencesKey("card_corner_radius")
        val DOCK_STYLE = stringPreferencesKey("dock_style")
        val DOCK_SCALE_PERCENT = intPreferencesKey("dock_scale_percent")
        val ICON_SIZE = stringPreferencesKey("icon_size")
        val ICON_SHAPE = stringPreferencesKey("icon_shape")
        val NAVIGATION_SOUND_ENABLED = booleanPreferencesKey("navigation_sound_enabled")
        val SHOW_WEATHER_WIDGET = booleanPreferencesKey("show_weather_widget")
        val SHOW_PRAYER_WIDGET = booleanPreferencesKey("show_prayer_widget")
        val SHOW_CALENDAR_WIDGET = booleanPreferencesKey("show_calendar_widget")
        val USE_CELSIUS = booleanPreferencesKey("use_celsius")
        val USE_GPS_LOCATION = booleanPreferencesKey("use_gps_location")
        val CITY_NAME = stringPreferencesKey("city_name")
        val SHORT_CITY_NAME = stringPreferencesKey("short_city_name")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val TIMEZONE_ID = stringPreferencesKey("timezone_id")
        val PRAYER_METHOD_ID = intPreferencesKey("prayer_method_id")
        val ADHAN_ENABLED = booleanPreferencesKey("adhan_enabled")
        val ADHAN_MODE = stringPreferencesKey("adhan_mode")
        val CUSTOM_ADHAN_URI = stringPreferencesKey("custom_adhan_uri")
        val CUSTOM_ADHAN_NAME = stringPreferencesKey("custom_adhan_name")
        val ENABLED_PRAYERS = stringPreferencesKey("enabled_prayers")
        val ANIMATIONS_ENABLED = booleanPreferencesKey("animations_enabled")
        val ADVANCED_EFFECTS_ENABLED = booleanPreferencesKey("advanced_effects_enabled")
        val SHOW_HDMI_BAR = booleanPreferencesKey("show_hdmi_bar")
        val DEVELOPER_NAME = stringPreferencesKey("developer_name")
        val DEVELOPER_EMAIL = stringPreferencesKey("developer_email")
        val DEVELOPER_WHATSAPP = stringPreferencesKey("developer_whatsapp")
        val GITHUB_UPDATE_REPO = stringPreferencesKey("github_update_repo")
        val AUTO_CHECK_UPDATES = booleanPreferencesKey("auto_check_updates")
        val IGNORED_UPDATE_TAG = stringPreferencesKey("ignored_update_tag")
        val FAVORITE_PACKAGES = stringPreferencesKey("favorite_packages")
        val DEFAULT_FAVORITES_SEEDED = booleanPreferencesKey("default_favorites_seeded")
        val AI_TOOL_SHORTCUTS = stringPreferencesKey("ai_tool_shortcuts")
        val CUSTOM_APP_ORDER = stringPreferencesKey("custom_app_order")
        val HIDDEN_PACKAGES = stringPreferencesKey("hidden_packages")
        val GESTURE_MAP = stringPreferencesKey("gesture_map")
        val MIGRATED_SEVEN_PER_ROW = booleanPreferencesKey("migrated_7_per_row")
        val SELECTED_RADIO_ID = stringPreferencesKey("selected_radio_id")
        val SELECTED_RADIO_NAME = stringPreferencesKey("selected_radio_name")
        val SELECTED_RADIO_URL = stringPreferencesKey("selected_radio_url")
        val SELECTED_RADIO_COUNTRY = stringPreferencesKey("selected_radio_country")
        val FAVORITE_RADIO_IDS = stringPreferencesKey("favorite_radio_ids")
        val SHOW_NEWS_TICKER = booleanPreferencesKey("show_news_ticker")
        val ENABLED_NEWS_CATEGORIES = stringPreferencesKey("enabled_news_categories")
        val NEWS_TICKER_FONT_TYPE = stringPreferencesKey("news_ticker_font_type")
        val NEWS_TICKER_FONT_SIZE_SP = intPreferencesKey("news_ticker_font_size_sp")
        val NEWS_TICKER_TEXT_COLOR_HEX = longPreferencesKey("news_ticker_text_color_hex")
        val NEWS_TICKER_BG_COLOR_HEX = longPreferencesKey("news_ticker_bg_color_hex")
        val NEWS_TICKER_BG_ALPHA = floatPreferencesKey("news_ticker_bg_alpha")
        val WALLPAPER_BG_COLOR_HEX = longPreferencesKey("wallpaper_bg_color_hex")
        val SURFACE_BG_COLOR_HEX = longPreferencesKey("surface_bg_color_hex")
        val DOCK_BG_COLOR_HEX = longPreferencesKey("dock_bg_color_hex")
        val DOCK_BG_ALPHA = floatPreferencesKey("dock_bg_alpha")
        val TOP_BAR_BG_COLOR_HEX = longPreferencesKey("top_bar_bg_color_hex")
        val TOP_BAR_BG_ALPHA = floatPreferencesKey("top_bar_bg_alpha")
        val WEATHER_CARD_COLOR_HEX = longPreferencesKey("weather_card_color_hex")
        val WEATHER_CARD_ALPHA = floatPreferencesKey("weather_card_alpha")
        val PRAYER_CARD_COLOR_HEX = longPreferencesKey("prayer_card_color_hex")
        val PRAYER_CARD_ALPHA = floatPreferencesKey("prayer_card_alpha")
        val CALENDAR_CARD_COLOR_HEX = longPreferencesKey("calendar_card_color_hex")
        val CALENDAR_CARD_ALPHA = floatPreferencesKey("calendar_card_alpha")
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            mapFromPrefs(prefs).also { saveFastSettingsMirror(it) }
        }

    fun readFastInitialSettings(): LauncherSettings {
        val def = LauncherSettings()
        return runCatching {
            if (!fastPrefs.contains("initialized")) return def
            val language = fastPrefs.getString("language", null)?.let { code ->
                LauncherLanguage.entries.firstOrNull { it.code == code }
            } ?: def.language
            val themePreset = fastPrefs.getString("theme_preset", null)?.let { id ->
                ThemePreset.entries.firstOrNull { it.id == id }
            } ?: def.themePreset
            val dockStyle = fastPrefs.getString("dock_style", null)?.let { id ->
                DockStyle.entries.firstOrNull { it.id == id }
            } ?: def.dockStyle
            val iconSize = fastPrefs.getString("icon_size", null)?.let { id ->
                AppIconSize.entries.firstOrNull { it.id == id }
            } ?: def.iconSize
            val iconShape = fastPrefs.getString("icon_shape", null)?.let { id ->
                AppIconShape.entries.firstOrNull { it.id == id }
            } ?: def.iconShape
            val clockTheme = fastPrefs.getString("clock_theme", null)?.let { id ->
                ClockTheme.entries.firstOrNull { it.id == id }
            } ?: def.clockTheme
            val favsRaw = fastPrefs.getString("favorite_packages", null)
            val favorites = favsRaw?.split("|")?.filter { it.isNotBlank() } ?: emptyList()
            val defaultFavsSeeded = if (fastPrefs.contains("default_favorites_seeded")) {
                fastPrefs.getBoolean("default_favorites_seeded", false)
            } else {
                favorites.isNotEmpty()
            }
            val orderRaw = fastPrefs.getString("custom_app_order", null)
            val appOrder = orderRaw?.split("|")?.filter { it.isNotBlank() } ?: emptyList()
            val hiddenRaw = fastPrefs.getString("hidden_packages", null)
            val hidden = hiddenRaw?.split("|")?.filter { it.isNotBlank() }?.toSet() ?: emptySet()
            val aiRaw = fastPrefs.getString("ai_tool_shortcuts", null)
            val aiTools = aiRaw?.split("|")?.filter { it.isNotBlank() }?.take(LauncherSettings.MAX_TOOL_SHORTCUTS) ?: emptyList()

            def.copy(
                language = language,
                appsPerRow = fastPrefs.getInt("apps_per_row", def.appsPerRow).coerceIn(4, 7),
                enhancedContrast = fastPrefs.getBoolean("enhanced_contrast", def.enhancedContrast),
                is24HourFormat = fastPrefs.getBoolean("is_24_hour", def.is24HourFormat),
                showDate = fastPrefs.getBoolean("show_date", def.showDate),
                showGreeting = fastPrefs.getBoolean("show_greeting", def.showGreeting),
                clockTheme = clockTheme,
                customSectionTitle = fastPrefs.getString("custom_section_title", null) ?: def.customSectionTitle,
                themePreset = themePreset,
                accentColorHex = fastPrefs.getLong("accent_color_hex", def.accentColorHex),
                wallpaperId = fastPrefs.getString("wallpaper_id", null) ?: def.wallpaperId,
                customWallpaperUri = fastPrefs.getString("custom_wallpaper_uri", null)?.takeIf { it.isNotBlank() },
                customWallpaperIsVideo = fastPrefs.getBoolean("custom_wallpaper_is_video", def.customWallpaperIsVideo),
                wallpaperDimAlpha = fastPrefs.getFloat("wallpaper_dim", def.wallpaperDimAlpha),
                glassOpacity = fastPrefs.getFloat("glass_opacity", def.glassOpacity),
                cardCornerRadiusDp = fastPrefs.getInt("card_corner_radius", def.cardCornerRadiusDp),
                dockStyle = dockStyle,
                dockScalePercent = fastPrefs.getInt("dock_scale_percent", def.dockScalePercent).coerceIn(60, 130),
                iconSize = iconSize,
                iconShape = iconShape,
                showWeatherWidget = fastPrefs.getBoolean("show_weather_widget", def.showWeatherWidget),
                showPrayerWidget = fastPrefs.getBoolean("show_prayer_widget", def.showPrayerWidget),
                showCalendarWidget = fastPrefs.getBoolean("show_calendar_widget", def.showCalendarWidget),
                shortCityName = fastPrefs.getString("short_city_name", null) ?: def.shortCityName,
                cityName = fastPrefs.getString("city_name", null) ?: def.cityName,
                timezoneId = fastPrefs.getString("timezone_id", null) ?: def.timezoneId,
                showHdmiSourcesBar = fastPrefs.getBoolean("show_hdmi_bar", def.showHdmiSourcesBar),
                showNewsTicker = fastPrefs.getBoolean("show_news_ticker", def.showNewsTicker),
                favoritePackages = favorites,
                defaultFavoritesSeeded = defaultFavsSeeded,
                aiToolShortcuts = aiTools,
                customAppOrder = appOrder,
                hiddenPackages = hidden,
                wallpaperBgColorHex = fastPrefs.getLong("wallpaper_bg_color_hex", def.wallpaperBgColorHex),
                surfaceBgColorHex = fastPrefs.getLong("surface_bg_color_hex", def.surfaceBgColorHex),
                dockBgColorHex = fastPrefs.getLong("dock_bg_color_hex", def.dockBgColorHex),
                dockBgAlpha = fastPrefs.getFloat("dock_bg_alpha", def.dockBgAlpha),
                topBarBgColorHex = fastPrefs.getLong("top_bar_bg_color_hex", def.topBarBgColorHex),
                topBarBgAlpha = fastPrefs.getFloat("top_bar_bg_alpha", def.topBarBgAlpha),
                weatherCardColorHex = fastPrefs.getLong("weather_card_color_hex", def.weatherCardColorHex),
                weatherCardAlpha = fastPrefs.getFloat("weather_card_alpha", def.weatherCardAlpha),
                prayerCardColorHex = fastPrefs.getLong("prayer_card_color_hex", def.prayerCardColorHex),
                prayerCardAlpha = fastPrefs.getFloat("prayer_card_alpha", def.prayerCardAlpha),
                calendarCardColorHex = fastPrefs.getLong("calendar_card_color_hex", def.calendarCardColorHex),
                calendarCardAlpha = fastPrefs.getFloat("calendar_card_alpha", def.calendarCardAlpha),
            )
        }.getOrDefault(def)
    }

    private fun saveFastSettingsMirror(updated: LauncherSettings) {
        runCatching {
            fastPrefs.edit()
                .putBoolean("initialized", true)
                .putString("language", updated.language.code)
                .putInt("apps_per_row", updated.appsPerRow)
                .putBoolean("enhanced_contrast", updated.enhancedContrast)
                .putBoolean("is_24_hour", updated.is24HourFormat)
                .putBoolean("show_date", updated.showDate)
                .putBoolean("show_greeting", updated.showGreeting)
                .putString("clock_theme", updated.clockTheme.id)
                .putString("custom_section_title", updated.customSectionTitle)
                .putString("theme_preset", updated.themePreset.id)
                .putLong("accent_color_hex", updated.accentColorHex)
                .putString("wallpaper_id", updated.wallpaperId)
                .putString("custom_wallpaper_uri", updated.customWallpaperUri ?: "")
                .putBoolean("custom_wallpaper_is_video", updated.customWallpaperIsVideo)
                .putFloat("wallpaper_dim", updated.wallpaperDimAlpha)
                .putFloat("glass_opacity", updated.glassOpacity)
                .putInt("card_corner_radius", updated.cardCornerRadiusDp)
                .putString("dock_style", updated.dockStyle.id)
                .putInt("dock_scale_percent", updated.dockScalePercent.coerceIn(60, 130))
                .putString("icon_size", updated.iconSize.id)
                .putString("icon_shape", updated.iconShape.id)
                .putBoolean("show_weather_widget", updated.showWeatherWidget)
                .putBoolean("show_prayer_widget", updated.showPrayerWidget)
                .putBoolean("show_calendar_widget", updated.showCalendarWidget)
                .putString("short_city_name", updated.shortCityName)
                .putString("city_name", updated.cityName)
                .putString("timezone_id", updated.timezoneId)
                .putBoolean("show_hdmi_bar", updated.showHdmiSourcesBar)
                .putBoolean("show_news_ticker", updated.showNewsTicker)
                .putString("favorite_packages", updated.favoritePackages.joinToString("|"))
                .putBoolean("default_favorites_seeded", updated.defaultFavoritesSeeded)
                .putString("ai_tool_shortcuts", updated.aiToolShortcuts.joinToString("|"))
                .putString("custom_app_order", updated.customAppOrder.joinToString("|"))
                .putString("hidden_packages", updated.hiddenPackages.joinToString("|"))
                .putLong("wallpaper_bg_color_hex", updated.wallpaperBgColorHex)
                .putLong("surface_bg_color_hex", updated.surfaceBgColorHex)
                .putLong("dock_bg_color_hex", updated.dockBgColorHex)
                .putFloat("dock_bg_alpha", updated.dockBgAlpha)
                .putLong("top_bar_bg_color_hex", updated.topBarBgColorHex)
                .putFloat("top_bar_bg_alpha", updated.topBarBgAlpha)
                .putLong("weather_card_color_hex", updated.weatherCardColorHex)
                .putFloat("weather_card_alpha", updated.weatherCardAlpha)
                .putLong("prayer_card_color_hex", updated.prayerCardColorHex)
                .putFloat("prayer_card_alpha", updated.prayerCardAlpha)
                .putLong("calendar_card_color_hex", updated.calendarCardColorHex)
                .putFloat("calendar_card_alpha", updated.calendarCardAlpha)
                .apply()
        }
    }

    suspend fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        var latestUpdated: LauncherSettings? = null
        context.launcherDataStore.edit { prefs ->
            val current = mapFromPrefs(prefs)
            val updated = transform(current)
            latestUpdated = updated
            prefs[Keys.LANGUAGE] = updated.language.code
            prefs[Keys.APPS_PER_ROW] = updated.appsPerRow
            prefs[Keys.MIGRATED_SEVEN_PER_ROW] = true
            prefs[Keys.ENHANCED_CONTRAST] = updated.enhancedContrast
            prefs[Keys.IS_24_HOUR] = updated.is24HourFormat
            prefs[Keys.SHOW_DATE] = updated.showDate
            prefs[Keys.SHOW_GREETING] = updated.showGreeting
            prefs[Keys.CLOCK_THEME] = updated.clockTheme.id
            prefs[Keys.CUSTOM_SECTION_TITLE] = updated.customSectionTitle
            prefs[Keys.THEME_PRESET] = updated.themePreset.id
            prefs[Keys.ACCENT_COLOR_HEX] = updated.accentColorHex
            prefs[Keys.WALLPAPER_ID] = updated.wallpaperId
            prefs[Keys.CUSTOM_WALLPAPER_URI] = updated.customWallpaperUri ?: ""
            prefs[Keys.CUSTOM_WALLPAPER_IS_VIDEO] = updated.customWallpaperIsVideo
            prefs[Keys.WALLPAPER_DIM] = updated.wallpaperDimAlpha
            prefs[Keys.GLASS_OPACITY] = updated.glassOpacity
            prefs[Keys.CARD_CORNER_RADIUS] = updated.cardCornerRadiusDp
            prefs[Keys.DOCK_STYLE] = updated.dockStyle.id
            prefs[Keys.DOCK_SCALE_PERCENT] = updated.dockScalePercent.coerceIn(60, 130)
            prefs[Keys.ICON_SIZE] = updated.iconSize.id
            prefs[Keys.ICON_SHAPE] = updated.iconShape.id
            prefs[Keys.NAVIGATION_SOUND_ENABLED] = updated.navigationSoundEnabled
            prefs[Keys.SHOW_WEATHER_WIDGET] = updated.showWeatherWidget
            prefs[Keys.SHOW_PRAYER_WIDGET] = updated.showPrayerWidget
            prefs[Keys.SHOW_CALENDAR_WIDGET] = updated.showCalendarWidget
            prefs[Keys.USE_CELSIUS] = updated.useCelsius
            prefs[Keys.USE_GPS_LOCATION] = updated.useGpsLocation
            prefs[Keys.CITY_NAME] = updated.cityName
            prefs[Keys.SHORT_CITY_NAME] = updated.shortCityName
            prefs[Keys.LATITUDE] = updated.latitude
            prefs[Keys.LONGITUDE] = updated.longitude
            prefs[Keys.TIMEZONE_ID] = updated.timezoneId
            prefs[Keys.PRAYER_METHOD_ID] = updated.prayerMethodId
            prefs[Keys.ADHAN_ENABLED] = updated.adhanEnabled
            prefs[Keys.ADHAN_MODE] = updated.adhanMode.id
            prefs[Keys.CUSTOM_ADHAN_URI] = updated.customAdhanAudioUri ?: ""
            prefs[Keys.CUSTOM_ADHAN_NAME] = updated.customAdhanAudioName ?: ""
            prefs[Keys.ENABLED_PRAYERS] = updated.enabledPrayers.joinToString(",") { it.id }
            prefs[Keys.ANIMATIONS_ENABLED] = updated.animationsEnabled
            prefs[Keys.ADVANCED_EFFECTS_ENABLED] = updated.advancedEffectsEnabled
            prefs[Keys.SHOW_HDMI_BAR] = updated.showHdmiSourcesBar
            prefs[Keys.DEVELOPER_NAME] = updated.developerName
            prefs[Keys.DEVELOPER_EMAIL] = updated.developerEmail
            prefs[Keys.DEVELOPER_WHATSAPP] = updated.developerWhatsApp
            prefs[Keys.GITHUB_UPDATE_REPO] = updated.githubUpdateRepo
            prefs[Keys.AUTO_CHECK_UPDATES] = updated.autoCheckUpdatesOnStartup
            prefs[Keys.IGNORED_UPDATE_TAG] = updated.ignoredUpdateTag
            prefs[Keys.FAVORITE_PACKAGES] = updated.favoritePackages.joinToString("|")
            prefs[Keys.DEFAULT_FAVORITES_SEEDED] = updated.defaultFavoritesSeeded
            prefs[Keys.AI_TOOL_SHORTCUTS] = updated.aiToolShortcuts.joinToString("|")
            prefs[Keys.CUSTOM_APP_ORDER] = updated.customAppOrder.joinToString("|")
            prefs[Keys.HIDDEN_PACKAGES] = updated.hiddenPackages.joinToString("|")
            prefs[Keys.GESTURE_MAP] = updated.gestureShortcuts.entries.joinToString(";") { "${it.key.key}=${it.value.key}" }
            prefs[Keys.SELECTED_RADIO_ID] = updated.selectedRadioStationId
            prefs[Keys.SELECTED_RADIO_NAME] = updated.selectedRadioStationName
            prefs[Keys.SELECTED_RADIO_URL] = updated.selectedRadioStreamUrl
            prefs[Keys.SELECTED_RADIO_COUNTRY] = updated.selectedRadioCountryCode
            prefs[Keys.FAVORITE_RADIO_IDS] = updated.favoriteRadioStationIds.joinToString("|")
            prefs[Keys.SHOW_NEWS_TICKER] = updated.showNewsTicker
            prefs[Keys.ENABLED_NEWS_CATEGORIES] = updated.enabledNewsCategories.joinToString(",") { it.id }
            prefs[Keys.NEWS_TICKER_FONT_TYPE] = updated.newsTickerFontType.id
            prefs[Keys.NEWS_TICKER_FONT_SIZE_SP] = updated.newsTickerFontSizeSp.coerceIn(11, 20)
            prefs[Keys.NEWS_TICKER_TEXT_COLOR_HEX] = updated.newsTickerTextColorHex
            prefs[Keys.NEWS_TICKER_BG_COLOR_HEX] = updated.newsTickerBgColorHex
            prefs[Keys.NEWS_TICKER_BG_ALPHA] = updated.newsTickerBgAlpha.coerceIn(0.20f, 1.0f)
            prefs[Keys.WALLPAPER_BG_COLOR_HEX] = updated.wallpaperBgColorHex
            prefs[Keys.SURFACE_BG_COLOR_HEX] = updated.surfaceBgColorHex
            prefs[Keys.DOCK_BG_COLOR_HEX] = updated.dockBgColorHex
            prefs[Keys.DOCK_BG_ALPHA] = if (updated.dockBgAlpha < 0f) -1f else updated.dockBgAlpha.coerceIn(0f, 0.95f)
            prefs[Keys.TOP_BAR_BG_COLOR_HEX] = updated.topBarBgColorHex
            prefs[Keys.TOP_BAR_BG_ALPHA] = if (updated.topBarBgAlpha < 0f) -1f else updated.topBarBgAlpha.coerceIn(0f, 0.95f)
            prefs[Keys.WEATHER_CARD_COLOR_HEX] = updated.weatherCardColorHex
            prefs[Keys.WEATHER_CARD_ALPHA] = if (updated.weatherCardAlpha < 0f) -1f else updated.weatherCardAlpha.coerceIn(0f, 0.95f)
            prefs[Keys.PRAYER_CARD_COLOR_HEX] = updated.prayerCardColorHex
            prefs[Keys.PRAYER_CARD_ALPHA] = if (updated.prayerCardAlpha < 0f) -1f else updated.prayerCardAlpha.coerceIn(0f, 0.95f)
            prefs[Keys.CALENDAR_CARD_COLOR_HEX] = updated.calendarCardColorHex
            prefs[Keys.CALENDAR_CARD_ALPHA] = if (updated.calendarCardAlpha < 0f) -1f else updated.calendarCardAlpha.coerceIn(0f, 0.95f)
        }
        latestUpdated?.let { saveFastSettingsMirror(it) }
    }

    private fun mapFromPrefs(prefs: Preferences): LauncherSettings {
        val defaultSettings = LauncherSettings()
        val language = prefs[Keys.LANGUAGE]?.let { code ->
            LauncherLanguage.entries.firstOrNull { it.code == code }
        } ?: defaultSettings.language
        val themePreset = prefs[Keys.THEME_PRESET]?.let { id ->
            ThemePreset.entries.firstOrNull { it.id == id }
        } ?: defaultSettings.themePreset
        val dockStyle = prefs[Keys.DOCK_STYLE]?.let { id ->
            DockStyle.entries.firstOrNull { it.id == id }
        } ?: defaultSettings.dockStyle
        val iconSize = prefs[Keys.ICON_SIZE]?.let { id ->
            AppIconSize.entries.firstOrNull { it.id == id }
        } ?: defaultSettings.iconSize
        val iconShape = prefs[Keys.ICON_SHAPE]?.let { id ->
            AppIconShape.entries.firstOrNull { it.id == id }
        } ?: defaultSettings.iconShape
        val adhanMode = prefs[Keys.ADHAN_MODE]?.let { id ->
            AdhanAlertMode.entries.firstOrNull { it.id == id }
        } ?: defaultSettings.adhanMode
        val clockTheme = prefs[Keys.CLOCK_THEME]?.let { id ->
            ClockTheme.entries.firstOrNull { it.id == id }
        } ?: defaultSettings.clockTheme
        val enabledPrayers = prefs[Keys.ENABLED_PRAYERS]?.let { raw ->
            if (raw.isBlank()) emptySet()
            else raw.split(",").mapNotNull { id -> PrayerKey.entries.firstOrNull { it.id == id } }.toSet()
        } ?: defaultSettings.enabledPrayers
        val favorites = prefs[Keys.FAVORITE_PACKAGES]?.let { raw ->
            if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
        } ?: emptyList()
        val defaultFavsSeeded = prefs[Keys.DEFAULT_FAVORITES_SEEDED] ?: favorites.isNotEmpty()
        val aiTools = prefs[Keys.AI_TOOL_SHORTCUTS]?.let { raw ->
            if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }.take(LauncherSettings.MAX_TOOL_SHORTCUTS)
        } ?: emptyList()
        val appOrder = prefs[Keys.CUSTOM_APP_ORDER]?.let { raw ->
            if (raw.isBlank()) emptyList() else raw.split("|").filter { it.isNotBlank() }
        } ?: emptyList()
        val hidden = prefs[Keys.HIDDEN_PACKAGES]?.let { raw ->
            if (raw.isBlank()) emptySet() else raw.split("|").filter { it.isNotBlank() }.toSet()
        } ?: emptySet()
        val gestures = prefs[Keys.GESTURE_MAP]?.let { raw ->
            val parsed = mutableMapOf<GestureType, GestureAction>()
            parsed.putAll(defaultSettings.gestureShortcuts)
            raw.split(";").forEach { pair ->
                val parts = pair.split("=")
                if (parts.size == 2) {
                    val g = GestureType.entries.firstOrNull { it.key == parts[0] }
                    val a = when (parts[1]) {
                        "open_wallpaper_studio", "open_ui_customizer" -> GestureAction.OPEN_THEME_CUSTOMIZER
                        else -> GestureAction.entries.firstOrNull { it.key == parts[1] }
                    }
                    if (g != null && a != null) parsed[g] = a
                }
            }
            parsed
        } ?: defaultSettings.gestureShortcuts

        val rawAppsPerRow = prefs[Keys.APPS_PER_ROW]
        val resolvedAppsPerRow = when {
            rawAppsPerRow == null -> defaultSettings.appsPerRow
            rawAppsPerRow == 6 && prefs[Keys.MIGRATED_SEVEN_PER_ROW] != true -> 7
            else -> rawAppsPerRow.coerceIn(4, 7)
        }

        val favoriteRadios = prefs[Keys.FAVORITE_RADIO_IDS]?.let { raw ->
            if (raw.isBlank()) emptySet() else raw.split("|").filter { it.isNotBlank() }.toSet()
        } ?: emptySet()

        val enabledNewsCategories = prefs[Keys.ENABLED_NEWS_CATEGORIES]?.let { raw ->
            if (raw.isBlank()) emptySet()
            else raw.split(",").mapNotNull { id -> NewsCategory.entries.firstOrNull { it.id == id } }.toSet()
        } ?: defaultSettings.enabledNewsCategories

        val newsTickerFontType = prefs[Keys.NEWS_TICKER_FONT_TYPE]?.let { id ->
            NewsTickerFontType.entries.firstOrNull { it.id == id }
        } ?: defaultSettings.newsTickerFontType

        return LauncherSettings(
            language = language,
            appsPerRow = resolvedAppsPerRow,
            enhancedContrast = prefs[Keys.ENHANCED_CONTRAST] ?: defaultSettings.enhancedContrast,
            is24HourFormat = prefs[Keys.IS_24_HOUR] ?: defaultSettings.is24HourFormat,
            showDate = prefs[Keys.SHOW_DATE] ?: defaultSettings.showDate,
            showGreeting = prefs[Keys.SHOW_GREETING] ?: defaultSettings.showGreeting,
            clockTheme = clockTheme,
            customSectionTitle = prefs[Keys.CUSTOM_SECTION_TITLE] ?: defaultSettings.customSectionTitle,
            themePreset = themePreset,
            accentColorHex = prefs[Keys.ACCENT_COLOR_HEX] ?: defaultSettings.accentColorHex,
            wallpaperId = prefs[Keys.WALLPAPER_ID] ?: defaultSettings.wallpaperId,
            customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI]?.takeIf { it.isNotBlank() },
            customWallpaperIsVideo = prefs[Keys.CUSTOM_WALLPAPER_IS_VIDEO] ?: defaultSettings.customWallpaperIsVideo,
            wallpaperDimAlpha = prefs[Keys.WALLPAPER_DIM] ?: defaultSettings.wallpaperDimAlpha,
            glassOpacity = prefs[Keys.GLASS_OPACITY] ?: defaultSettings.glassOpacity,
            cardCornerRadiusDp = prefs[Keys.CARD_CORNER_RADIUS] ?: defaultSettings.cardCornerRadiusDp,
            dockStyle = dockStyle,
            dockScalePercent = (prefs[Keys.DOCK_SCALE_PERCENT] ?: defaultSettings.dockScalePercent).coerceIn(60, 130),
            iconSize = iconSize,
            iconShape = iconShape,
            navigationSoundEnabled = prefs[Keys.NAVIGATION_SOUND_ENABLED] ?: defaultSettings.navigationSoundEnabled,
            showWeatherWidget = prefs[Keys.SHOW_WEATHER_WIDGET] ?: defaultSettings.showWeatherWidget,
            showPrayerWidget = prefs[Keys.SHOW_PRAYER_WIDGET] ?: defaultSettings.showPrayerWidget,
            showCalendarWidget = prefs[Keys.SHOW_CALENDAR_WIDGET] ?: defaultSettings.showCalendarWidget,
            useCelsius = prefs[Keys.USE_CELSIUS] ?: defaultSettings.useCelsius,
            useGpsLocation = prefs[Keys.USE_GPS_LOCATION] ?: defaultSettings.useGpsLocation,
            cityName = prefs[Keys.CITY_NAME] ?: defaultSettings.cityName,
            shortCityName = prefs[Keys.SHORT_CITY_NAME] ?: defaultSettings.shortCityName,
            latitude = prefs[Keys.LATITUDE] ?: defaultSettings.latitude,
            longitude = prefs[Keys.LONGITUDE] ?: defaultSettings.longitude,
            timezoneId = prefs[Keys.TIMEZONE_ID] ?: defaultSettings.timezoneId,
            prayerMethodId = prefs[Keys.PRAYER_METHOD_ID] ?: defaultSettings.prayerMethodId,
            adhanEnabled = prefs[Keys.ADHAN_ENABLED] ?: defaultSettings.adhanEnabled,
            adhanMode = adhanMode,
            customAdhanAudioUri = prefs[Keys.CUSTOM_ADHAN_URI]?.takeIf { it.isNotBlank() },
            customAdhanAudioName = prefs[Keys.CUSTOM_ADHAN_NAME]?.takeIf { it.isNotBlank() },
            enabledPrayers = enabledPrayers,
            animationsEnabled = prefs[Keys.ANIMATIONS_ENABLED] ?: defaultSettings.animationsEnabled,
            advancedEffectsEnabled = prefs[Keys.ADVANCED_EFFECTS_ENABLED] ?: defaultSettings.advancedEffectsEnabled,
            showHdmiSourcesBar = prefs[Keys.SHOW_HDMI_BAR] ?: defaultSettings.showHdmiSourcesBar,
            developerName = prefs[Keys.DEVELOPER_NAME]?.takeIf { it.isNotBlank() } ?: defaultSettings.developerName,
            developerEmail = prefs[Keys.DEVELOPER_EMAIL]?.takeIf { it.isNotBlank() } ?: defaultSettings.developerEmail,
            developerWhatsApp = prefs[Keys.DEVELOPER_WHATSAPP] ?: defaultSettings.developerWhatsApp,
            githubUpdateRepo = prefs[Keys.GITHUB_UPDATE_REPO]?.takeIf { it.isNotBlank() } ?: defaultSettings.githubUpdateRepo,
            autoCheckUpdatesOnStartup = prefs[Keys.AUTO_CHECK_UPDATES] ?: defaultSettings.autoCheckUpdatesOnStartup,
            ignoredUpdateTag = prefs[Keys.IGNORED_UPDATE_TAG] ?: defaultSettings.ignoredUpdateTag,
            favoritePackages = favorites,
            defaultFavoritesSeeded = defaultFavsSeeded,
            aiToolShortcuts = aiTools,
            customAppOrder = appOrder,
            hiddenPackages = hidden,
            gestureShortcuts = gestures,
            selectedRadioStationId = prefs[Keys.SELECTED_RADIO_ID] ?: defaultSettings.selectedRadioStationId,
            selectedRadioStationName = prefs[Keys.SELECTED_RADIO_NAME] ?: defaultSettings.selectedRadioStationName,
            selectedRadioStreamUrl = prefs[Keys.SELECTED_RADIO_URL] ?: defaultSettings.selectedRadioStreamUrl,
            selectedRadioCountryCode = prefs[Keys.SELECTED_RADIO_COUNTRY] ?: defaultSettings.selectedRadioCountryCode,
            favoriteRadioStationIds = favoriteRadios,
            showNewsTicker = prefs[Keys.SHOW_NEWS_TICKER] ?: defaultSettings.showNewsTicker,
            enabledNewsCategories = enabledNewsCategories,
            newsTickerFontType = newsTickerFontType,
            newsTickerFontSizeSp = (prefs[Keys.NEWS_TICKER_FONT_SIZE_SP] ?: defaultSettings.newsTickerFontSizeSp).coerceIn(11, 20),
            newsTickerTextColorHex = prefs[Keys.NEWS_TICKER_TEXT_COLOR_HEX] ?: defaultSettings.newsTickerTextColorHex,
            newsTickerBgColorHex = prefs[Keys.NEWS_TICKER_BG_COLOR_HEX] ?: defaultSettings.newsTickerBgColorHex,
            newsTickerBgAlpha = (prefs[Keys.NEWS_TICKER_BG_ALPHA] ?: defaultSettings.newsTickerBgAlpha).coerceIn(0.20f, 1.0f),
            wallpaperBgColorHex = prefs[Keys.WALLPAPER_BG_COLOR_HEX] ?: defaultSettings.wallpaperBgColorHex,
            surfaceBgColorHex = prefs[Keys.SURFACE_BG_COLOR_HEX] ?: defaultSettings.surfaceBgColorHex,
            dockBgColorHex = prefs[Keys.DOCK_BG_COLOR_HEX] ?: defaultSettings.dockBgColorHex,
            dockBgAlpha = (prefs[Keys.DOCK_BG_ALPHA] ?: defaultSettings.dockBgAlpha).let { if (it < 0f) -1f else it.coerceIn(0f, 0.95f) },
            topBarBgColorHex = prefs[Keys.TOP_BAR_BG_COLOR_HEX] ?: defaultSettings.topBarBgColorHex,
            topBarBgAlpha = (prefs[Keys.TOP_BAR_BG_ALPHA] ?: defaultSettings.topBarBgAlpha).let { if (it < 0f) -1f else it.coerceIn(0f, 0.95f) },
            weatherCardColorHex = prefs[Keys.WEATHER_CARD_COLOR_HEX] ?: defaultSettings.weatherCardColorHex,
            weatherCardAlpha = (prefs[Keys.WEATHER_CARD_ALPHA] ?: defaultSettings.weatherCardAlpha).let { if (it < 0f) -1f else it.coerceIn(0f, 0.95f) },
            prayerCardColorHex = prefs[Keys.PRAYER_CARD_COLOR_HEX] ?: defaultSettings.prayerCardColorHex,
            prayerCardAlpha = (prefs[Keys.PRAYER_CARD_ALPHA] ?: defaultSettings.prayerCardAlpha).let { if (it < 0f) -1f else it.coerceIn(0f, 0.95f) },
            calendarCardColorHex = prefs[Keys.CALENDAR_CARD_COLOR_HEX] ?: defaultSettings.calendarCardColorHex,
            calendarCardAlpha = (prefs[Keys.CALENDAR_CARD_ALPHA] ?: defaultSettings.calendarCardAlpha).let { if (it < 0f) -1f else it.coerceIn(0f, 0.95f) },
        )
    }
}
