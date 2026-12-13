package com.example.model

import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.Color

enum class LauncherLanguage(val code: String, val displayName: String, val circleCode: String) {
    EN("en", "English", "EN"),
    FR("fr", "Français", "FR"),
    AR("ar", "العربية", "ع");

    fun next(): LauncherLanguage = when (this) {
        EN -> FR
        FR -> AR
        AR -> EN
    }
}

enum class ThemeCategory {
    CLASSIC,
}

enum class WallpaperCategory(val id: String) {
    NATURE("nature"),
    CINEMA_ART("cinema_art"),
    CITIES_LANDMARKS("cities_landmarks"),
    MANGA_ANIME("manga_anime"),
}

enum class ThemePreset(
    val id: String,
    val labelFr: String,
    val labelAr: String,
    val labelEn: String,
    val accentHex: Long,
    val surfaceHex: Long,
    val defaultWallpaperId: String,
    val category: ThemeCategory = ThemeCategory.CLASSIC,
) {
    COSMOS_BLUE(
        id = "cosmos_blue",
        labelFr = "Cosmos Bleu",
        labelAr = "الفضاء الأزرق",
        labelEn = "Cosmos Blue",
        accentHex = 0xFF38BDF8,
        surfaceHex = 0xFF0E2960,
        defaultWallpaperId = "earth",
    ),
    AURORA_EMERALD(
        id = "aurora_emerald",
        labelFr = "Aurore Émeraude",
        labelAr = "الشفق الزمردي",
        labelEn = "Aurora Emerald",
        accentHex = 0xFF34D399,
        surfaceHex = 0xFF0A2E2B,
        defaultWallpaperId = "aurora",
    ),
    AMBER_TWILIGHT(
        id = "amber_twilight",
        labelFr = "Crépuscule Ambre",
        labelAr = "غسق العنبر",
        labelEn = "Amber Twilight",
        accentHex = 0xFFFBBF24,
        surfaceHex = 0xFF281B18,
        defaultWallpaperId = "amber_night",
    ),
    COBALT_CRYSTAL(
        id = "cobalt_crystal",
        labelFr = "Cristal Cobalt",
        labelAr = "كريستال الكوبالت",
        labelEn = "Cobalt Crystal",
        accentHex = 0xFF22D3EE,
        surfaceHex = 0xFF0A1D42,
        defaultWallpaperId = "cobalt_waves",
    ),
    OLED_MINIMAL(
        id = "oled_minimal",
        labelFr = "OLED Minimaliste",
        labelAr = "أسود نقي",
        labelEn = "OLED Minimal",
        accentHex = 0xFFE2E8F0,
        surfaceHex = 0xFF0F172A,
        defaultWallpaperId = "gradient_dark",
    ),
    ;

    companion object {
        fun byWallpaperId(id: String): ThemePreset? =
            entries.firstOrNull { it.defaultWallpaperId == id }
    }
}

enum class DockStyle(val id: String) {
    FLOATING_GLASS("floating_glass"),
    FULL_WIDTH("full_width"),
    MINIMAL_CARDS("minimal_cards"),
}

enum class AppIconSize(val id: String) {
    SMALL("small"),
    MEDIUM("medium"),
    LARGE("large"),
}

enum class AppIconShape(val id: String) {
    CIRCLE("circle"),
    RECTANGLE("rectangle"),
    SQUARE("square"),
}

enum class GestureType(val key: String) {
    SWIPE_UP("swipe_up"),
    SWIPE_DOWN("swipe_down"),
    SWIPE_LEFT("swipe_left"),
    SWIPE_RIGHT("swipe_right"),
    DOUBLE_TAP("double_tap"),
    LONG_PRESS("long_press"),
}

enum class GestureAction(val key: String) {
    OPEN_APP_LIBRARY("open_app_library"),
    OPEN_SEARCH("open_search"),
    OPEN_SETTINGS("open_settings"),
    OPEN_WEATHER("open_weather"),
    OPEN_PRAYER("open_prayer"),
    OPEN_CALENDAR("open_calendar"),
    OPEN_THEME_CUSTOMIZER("open_ui_customizer"),
    TOGGLE_ADHAN_AUDIO("toggle_adhan_audio"),
    REFRESH_GPS_DATA("refresh_gps_data"),
    NONE("none"),
}

enum class PrayerKey(val id: String, val labelFr: String, val labelAr: String, val labelEn: String) {
    FAJR("fajr", "Fajr", "الفجر", "Fajr"),
    DHUHR("dhuhr", "Dhuhr", "الظهر", "Dhuhr"),
    ASR("asr", "Asr", "العصر", "Asr"),
    MAGHRIB("maghrib", "Maghrib", "المغرب", "Maghrib"),
    ISHA("isha", "Isha", "العشاء", "Isha"),
}

enum class AdhanAlertMode(val id: String) {
    SILENT("silent"),
    NOTIFICATION_ONLY("notification"),
    AUDIO_AND_NOTIFICATION("audio"),
}

enum class ClockTheme(
    val id: String,
    val labelFr: String,
    val labelAr: String,
    val labelEn: String,
    val isAnalog: Boolean = false,
) {
    CLASSIC_HORIZON("classic_horizon", "Horizon Classique", "كلاسيكي هوريزون", "Horizon Classic"),
    BLACK_ORANGE("black_orange", "Black Orange", "أسود وبرتقالي", "Black Orange"),
    BIG_SIMPLE_FLIP("big_simple_flip", "Big Simple Flip", "ساعة قلاب كبيرة", "Big Simple Flip"),
    PURE_GOLD_LCD("pure_gold_lcd", "Pure Gold", "الذهبي الفاخر", "Pure Gold"),
    EXQUISITE_NEON("exquisite_neon", "Exquisite", "متوهج عصري", "Exquisite"),
    STARRY_SKY("starry_sky", "Starry Sky", "سماء النجوم", "Starry Sky"),
    THREE_D_DIGITS("three_d_digits", "3D Digits", "أرقام ثلاثية الأبعاد", "3D Digits"),
    INK_ECHOES("ink_echoes", "Ink Echoes", "صدى الحبر الميكانيكي", "Ink Echoes"),
    LCD_OFFROAD("lcd_offroad", "LCD Off-Road", "رقمي رياضي", "LCD Off-Road"),
    FUNCTION_BLUE("function_blue", "Function Desk", "أزرق وظيفي", "Function Desk"),
    SIMPLE_RED("simple_red", "Simple Red", "الأحمر الملكي (عقارب)", "Simple Red", isAnalog = true),
    RETRO_VINTAGE("retro_vintage", "Retro Vintage", "تراثي عتيق (عقارب)", "Retro Vintage", isAnalog = true),
    PLAIN_WHITE("plain_white", "Plain White", "أبيض كلاسيكي (عقارب)", "Plain White", isAnalog = true),
    MECHANICAL_BLUE("mechanical_blue", "Mechanical Blue", "ميكانيكي أزرق (عقارب)", "Mechanical Blue", isAnalog = true),
    LACK_CLASSIC("lack_classic", "Lack Roman", "روماني هادئ (عقارب)", "Lack Roman", isAnalog = true);

    fun displayLabel(language: LauncherLanguage): String = when (language) {
        LauncherLanguage.FR -> labelFr
        LauncherLanguage.AR -> labelAr
        LauncherLanguage.EN -> labelEn
    }
}

data class PrayerCalculationMethod(
    val id: Int,
    val name: String,
) {
    companion object {
        val ALL_METHODS = listOf(
            PrayerCalculationMethod(12, "12 · UOIF, France"),
            PrayerCalculationMethod(2, "2 · ISNA (North America)"),
            PrayerCalculationMethod(3, "3 · Muslim World League"),
            PrayerCalculationMethod(4, "4 · Umm Al-Qura, Makkah"),
            PrayerCalculationMethod(5, "5 · Egyptian General Authority"),
            PrayerCalculationMethod(19, "19 · Algeria (Ministère des Affaires Religieuses)"),
            PrayerCalculationMethod(21, "21 · Morocco (Habous)"),
            PrayerCalculationMethod(13, "13 · Diyanet, Turkey"),
            PrayerCalculationMethod(1, "1 · University of Islamic Sciences, Karachi"),
        )

        fun byId(id: Int): PrayerCalculationMethod =
            ALL_METHODS.firstOrNull { it.id == id } ?: ALL_METHODS.first()
    }
}

data class AppItem(
    val packageName: String,
    val label: String,
    val activityName: String,
    val icon: Drawable?,
    val banner: Drawable? = null,
    val isSystemApp: Boolean = false,
)

data class AiToolPreset(
    val id: String,
    val label: String,
    val packageName: String,
    val webUrl: String,
    val shortBadge: String,
    val accentHex: Long,
) {
    val storageKey: String get() = "preset:$id"

    companion object {
        val ALL_PRESETS = listOf(
            AiToolPreset("chatgpt", "ChatGPT", "com.openai.chatgpt", "https://chatgpt.com", "GPT", 0xFF10A37F),
            AiToolPreset("gemini", "Gemini", "com.google.android.apps.bard", "https://gemini.google.com", "GEM", 0xFF38BDF8),
            AiToolPreset("claude", "Claude", "com.anthropic.claude", "https://claude.ai", "CLD", 0xFFD97706),
            AiToolPreset("perplexity", "Perplexity", "ai.perplexity.app.android", "https://www.perplexity.ai", "PPX", 0xFF22D3EE),
            AiToolPreset("copilot", "Copilot", "com.microsoft.copilot", "https://copilot.microsoft.com", "CPL", 0xFF6366F1),
            AiToolPreset("deepseek", "DeepSeek", "com.deepseek.chat", "https://chat.deepseek.com", "DSK", 0xFF3B82F6),
        )

        fun byId(id: String): AiToolPreset? = ALL_PRESETS.firstOrNull { it.id == id }
    }
}

data class NetworkStatus(
    val type: NetworkType = NetworkType.WIFI,
    val label: String = "Wi-Fi",
)

enum class NetworkType {
    ETHERNET,
    WIFI,
    CELLULAR,
    OFFLINE,
}

enum class RadioPlaybackStatus {
    IDLE,
    LOADING,
    PLAYING,
    ERROR,
}

data class RadioStation(
    val stationUuid: String,
    val name: String,
    val streamUrl: String,
    val country: String = "",
    val countryCode: String = "",
    val state: String = "",
    val language: String = "",
    val tags: String = "",
    val codec: String = "",
    val bitrate: Int = 0,
    val favicon: String = "",
    val votes: Int = 0,
)

enum class NewsCategory(val id: String) {
    POLITICS("politics"),
    SPORTS("sports"),
    WORLD("world"),
}

enum class NewsTickerFontType(val id: String) {
    DEFAULT("default"),
    MODERN("modern"),
    ARABIC("arabic"),
    SERIF("serif"),
    MONO("mono"),
}

data class NewsArticle(
    val id: String,
    val title: String,
    val summary: String = "",
    val link: String = "",
    val sourceName: String = "",
    val category: NewsCategory = NewsCategory.WORLD,
    val publishedAt: String = "",
)

object NewsTickerDefaults {
    val TEXT_COLOR_SWATCHES: List<Long> = listOf(
        0xFFF8FAFC, // Pure White
        0xFF38BDF8, // Sky Cyan
        0xFFFACC15, // Broadcast Gold
        0xFF34D399, // Sports Emerald
        0xFFFB7185, // Coral Rose
        0xFF0F172A, // Deep Charcoal (for bright backgrounds)
    )

    val BG_COLOR_SWATCHES: List<Long> = listOf(
        0xFF0A1B3D, // Broadcast Navy
        0xFF090D16, // Deep Studio Black
        0xFF7F1D1D, // Breaking Crimson
        0xFF064E3B, // Stadium Emerald
        0xFF1E293B, // Glass Slate
        0xFFF1F5F9, // Crisp Broadcast White
    )
}

data class PrayerTimeEntry(
    val key: PrayerKey,
    val time24: String,
    val minutesFromMidnight: Int,
)

data class PrayerTimesData(
    val cityDisplay: String,
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val methodId: Int,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriDate: String = "",
    val hijriDateAr: String = "",
    val sourceLabel: String = "Aladhan",
) {
    val entries: List<PrayerTimeEntry>
        get() = listOf(
            PrayerTimeEntry(PrayerKey.FAJR, fajr, parseMinutes(fajr)),
            PrayerTimeEntry(PrayerKey.DHUHR, dhuhr, parseMinutes(dhuhr)),
            PrayerTimeEntry(PrayerKey.ASR, asr, parseMinutes(asr)),
            PrayerTimeEntry(PrayerKey.MAGHRIB, maghrib, parseMinutes(maghrib)),
            PrayerTimeEntry(PrayerKey.ISHA, isha, parseMinutes(isha)),
        )

    private fun parseMinutes(hhmm: String): Int {
        val clean = hhmm.take(5)
        val parts = clean.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }
}

data class NextPrayerInfo(
    val key: PrayerKey,
    val timeFormatted: String,
    val remainingHours: Int,
    val remainingMinutes: Int,
)

data class HourlyWeatherItem(
    val hourLabel: String,
    val temperatureC: Double,
    val weatherCode: Int,
)

data class DailyWeatherItem(
    val dayLabel: String,
    val weatherCode: Int,
    val tempMaxC: Double,
    val tempMinC: Double,
)

data class WeatherData(
    val cityDisplay: String,
    val temperatureC: Double,
    val apparentTemperatureC: Double,
    val weatherCode: Int,
    val windSpeedKmh: Double,
    val humidityPercent: Int,
    val tempMaxC: Double,
    val tempMinC: Double,
    val isDay: Boolean,
    val isGpsSynced: Boolean,
    val hourly: List<HourlyWeatherItem> = emptyList(),
    val daily: List<DailyWeatherItem> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

data class CitySearchResult(
    val name: String,
    val admin1: String?,
    val country: String?,
    val latitude: Double,
    val longitude: Double,
    val timezone: String?,
) {
    val fullDisplayName: String
        get() = listOfNotNull(name, admin1?.takeIf { it.isNotBlank() }, country?.takeIf { it.isNotBlank() })
            .distinct()
            .joinToString(", ")
}

object InfoCardDefaults {
    val CARD_COLOR_SWATCHES: List<Long> = listOf(
        0xFF0A1B3D,
        0xFF0F2942,
        0xFF064E3B,
        0xFF1E3A8A,
        0xFF4C1D95,
        0xFF7F1D1D,
        0xFF78350F,
        0xFF0F172A,
        0xFF134E4A,
        0xFF000000,
    )
}

data class LauncherSettings(
    val language: LauncherLanguage = LauncherLanguage.FR,
    val appsPerRow: Int = 7,
    val enhancedContrast: Boolean = true,
    val is24HourFormat: Boolean = true,
    val showDate: Boolean = true,
    val showGreeting: Boolean = true,
    val clockTheme: ClockTheme = ClockTheme.CLASSIC_HORIZON,
    val customSectionTitle: String = "HORIZON PRO",
    val themePreset: ThemePreset = ThemePreset.COSMOS_BLUE,
    val accentColorHex: Long = 0xFF38BDF8,
    val wallpaperId: String = "earth",
    val customWallpaperUri: String? = null,
    val customWallpaperIsVideo: Boolean = false,
    val wallpaperDimAlpha: Float = 0.25f,
    val glassOpacity: Float = 0.56f,
    val cardCornerRadiusDp: Int = 18,
    val dockStyle: DockStyle = DockStyle.FLOATING_GLASS,
    val dockScalePercent: Int = 100,
    val iconSize: AppIconSize = AppIconSize.MEDIUM,
    val iconShape: AppIconShape = AppIconShape.RECTANGLE,
    val navigationSoundEnabled: Boolean = true,
    val showWeatherWidget: Boolean = true,
    val showPrayerWidget: Boolean = true,
    val showCalendarWidget: Boolean = true,
    val useCelsius: Boolean = true,
    val useGpsLocation: Boolean = true,
    val cityName: String = "Mions Centre, Auvergne-Rhône-Alpes, France",
    val shortCityName: String = "Mions Centre",
    val latitude: Double = 45.6626,
    val longitude: Double = 4.9536,
    val timezoneId: String = "Europe/Paris",
    val prayerMethodId: Int = 12,
    val adhanEnabled: Boolean = true,
    val adhanMode: AdhanAlertMode = AdhanAlertMode.AUDIO_AND_NOTIFICATION,
    val customAdhanAudioUri: String? = null,
    val customAdhanAudioName: String? = null,
    val enabledPrayers: Set<PrayerKey> = PrayerKey.entries.toSet(),
    val animationsEnabled: Boolean = true,
    val advancedEffectsEnabled: Boolean = true,
    val showHdmiSourcesBar: Boolean = false,
    val developerName: String = "Horizon TV Developer",
    val developerEmail: String = "support@horizontv.app",
    val developerWhatsApp: String = "",
    val githubUpdateRepo: String = "tofay01/username-horizon-launcher",
    val autoCheckUpdatesOnStartup: Boolean = true,
    val ignoredUpdateTag: String = "",
    val favoritePackages: List<String> = emptyList(),
    val defaultFavoritesSeeded: Boolean = false,
    val aiToolShortcuts: List<String> = emptyList(),
    val customAppOrder: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val gestureShortcuts: Map<GestureType, GestureAction> = mapOf(
        GestureType.SWIPE_UP to GestureAction.OPEN_APP_LIBRARY,
        GestureType.SWIPE_DOWN to GestureAction.OPEN_SEARCH,
        GestureType.SWIPE_LEFT to GestureAction.OPEN_PRAYER,
        GestureType.SWIPE_RIGHT to GestureAction.OPEN_WEATHER,
        GestureType.DOUBLE_TAP to GestureAction.OPEN_SETTINGS,
        GestureType.LONG_PRESS to GestureAction.OPEN_THEME_CUSTOMIZER,
    ),
    val selectedRadioStationId: String = "",
    val selectedRadioStationName: String = "",
    val selectedRadioStreamUrl: String = "",
    val selectedRadioCountryCode: String = "",
    val favoriteRadioStationIds: Set<String> = emptySet(),
    val showNewsTicker: Boolean = true,
    val enabledNewsCategories: Set<NewsCategory> = NewsCategory.entries.toSet(),
    val newsTickerFontType: NewsTickerFontType = NewsTickerFontType.DEFAULT,
    val newsTickerFontSizeSp: Int = 13,
    val newsTickerTextColorHex: Long = 0xFFF8FAFC,
    val newsTickerBgColorHex: Long = 0xFF0A1B3D,
    val newsTickerBgAlpha: Float = 0.86f,
    val wallpaperBgColorHex: Long = 0L,
    val surfaceBgColorHex: Long = 0L,
    val dockBgColorHex: Long = 0L,
    val dockBgAlpha: Float = -1f,
    val topBarBgColorHex: Long = 0L,
    val topBarBgAlpha: Float = -1f,
    val weatherCardColorHex: Long = 0L,
    val weatherCardAlpha: Float = -1f,
    val prayerCardColorHex: Long = 0L,
    val prayerCardAlpha: Float = -1f,
    val calendarCardColorHex: Long = 0L,
    val calendarCardAlpha: Float = -1f,
) {
    val accentColor: Color get() = Color(accentColorHex)

    fun effectiveWallpaperBgColor(): Color =
        if (wallpaperBgColorHex != 0L) Color(wallpaperBgColorHex) else Color(0xFF050A14)

    fun effectiveSurfaceBgColor(): Color =
        Color(if (surfaceBgColorHex != 0L) surfaceBgColorHex else themePreset.surfaceHex)

    fun effectiveDockBgColor(): Color = Color(
        when {
            dockBgColorHex != 0L -> dockBgColorHex
            surfaceBgColorHex != 0L -> surfaceBgColorHex
            else -> themePreset.surfaceHex
        }
    )

    fun effectiveDockBgAlpha(): Float =
        (if (dockBgAlpha >= 0f) dockBgAlpha else glassOpacity).coerceIn(0f, 0.95f)

    fun effectiveTopBarBgColor(): Color = Color(
        when {
            topBarBgColorHex != 0L -> topBarBgColorHex
            surfaceBgColorHex != 0L -> surfaceBgColorHex
            else -> themePreset.surfaceHex
        }
    )

    fun effectiveTopBarBgAlpha(): Float =
        (if (topBarBgAlpha >= 0f) topBarBgAlpha else glassOpacity).coerceIn(0f, 0.95f)

    fun effectiveWeatherCardColor(): Color =
        Color(if (weatherCardColorHex != 0L) weatherCardColorHex else themePreset.surfaceHex)

    fun effectiveWeatherCardAlpha(): Float =
        (if (weatherCardAlpha >= 0f) weatherCardAlpha else glassOpacity).coerceIn(0f, 0.95f)

    fun effectivePrayerCardColor(): Color =
        Color(if (prayerCardColorHex != 0L) prayerCardColorHex else themePreset.surfaceHex)

    fun effectivePrayerCardAlpha(): Float =
        (if (prayerCardAlpha >= 0f) prayerCardAlpha else glassOpacity).coerceIn(0f, 0.95f)

    fun effectiveCalendarCardColor(): Color =
        Color(if (calendarCardColorHex != 0L) calendarCardColorHex else themePreset.surfaceHex)

    fun effectiveCalendarCardAlpha(): Float =
        (if (calendarCardAlpha >= 0f) calendarCardAlpha else glassOpacity).coerceIn(0f, 0.95f)

    companion object {
        const val MAX_TOOL_SHORTCUTS = 6
    }
}

enum class LauncherDestination {
    HOME,
    SETTINGS_MENU,
    LAUNCHER_SETTINGS,
    APP_LIBRARY,
    EDIT_FAVORITES,
    REORDER_APPS,
    SEARCH_APPS,
    HIDDEN_APPS,
    ABOUT_SUPPORT,
    THEME_AND_WALLPAPER,
    GESTURE_SHORTCUTS,
    PRAYER_AND_ADHAN,
    CALENDAR_DETAIL,
    WEATHER_DETAIL,
}
