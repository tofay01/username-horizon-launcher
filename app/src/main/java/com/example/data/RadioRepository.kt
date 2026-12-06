package com.example.data

import android.content.Context
import android.location.Geocoder
import android.os.Build
import com.example.BuildConfig
import com.example.model.LauncherLanguage
import com.example.model.LauncherSettings
import com.example.model.RadioStation
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume

@JsonClass(generateAdapter = true)
data class RadioBrowserStationDto(
    @Json(name = "stationuuid") val stationUuid: String? = null,
    val name: String? = null,
    val url: String? = null,
    @Json(name = "url_resolved") val urlResolved: String? = null,
    val country: String? = null,
    @Json(name = "countrycode") val countryCode: String? = null,
    val state: String? = null,
    val language: String? = null,
    val tags: String? = null,
    val codec: String? = null,
    val bitrate: Int? = null,
    val favicon: String? = null,
    val votes: Int? = null,
    @Json(name = "lastcheckok") val lastCheckOk: Int? = null,
)

interface RadioBrowserApi {
    @GET("json/stations/search")
    suspend fun searchStations(
        @Query("countrycode") countryCode: String? = null,
        @Query("name") name: String? = null,
        @Query("hidebroken") hideBroken: Boolean = true,
        @Query("order") order: String = "votes",
        @Query("reverse") reverse: Boolean = true,
        @Query("limit") limit: Int = 80,
    ): List<RadioBrowserStationDto>
}

data class RadioCountryOption(
    val code: String,
    val labelFr: String,
    val labelAr: String,
    val labelEn: String,
) {
    fun displayName(language: LauncherLanguage): String = when (language) {
        LauncherLanguage.FR -> labelFr
        LauncherLanguage.AR -> labelAr
        LauncherLanguage.EN -> labelEn
    }
}

sealed interface RadioFetchResult {
    data class Success(val stations: List<RadioStation>, val countryCode: String?) : RadioFetchResult
    data class Failure(val errorMessage: String) : RadioFetchResult
}

class RadioRepository(private val context: Context) {

    private val moshi by lazy {
        Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val req = chain.request().newBuilder()
                    .header("User-Agent", "HorizonTVLauncher/${BuildConfig.VERSION_NAME}")
                    .header("Accept", "application/json")
                    .build()
                chain.proceed(req)
            }
            .build()
    }

    private val apis: List<RadioBrowserApi> by lazy {
        MIRROR_BASE_URLS.map { baseUrl ->
            Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(RadioBrowserApi::class.java)
        }
    }

    suspend fun resolveCountryCode(settings: LauncherSettings): String = withContext(Dispatchers.IO) {
        inferCountryFromCityName(settings.cityName)?.let { return@withContext it }
        inferCountryFromTimezone(settings.timezoneId)?.let { return@withContext it }

        val geocoded = reverseGeocodeCountryCode(settings.latitude, settings.longitude)
        if (!geocoded.isNullOrBlank() && geocoded.length == 2) {
            return@withContext geocoded.uppercase(Locale.US)
        }

        val localeCountry = Locale.getDefault().country.trim().uppercase(Locale.US)
        if (localeCountry.length == 2 && localeCountry.all { it in 'A'..'Z' }) {
            return@withContext localeCountry
        }

        "FR"
    }

    suspend fun fetchStations(
        countryCode: String? = null,
        query: String? = null,
        limit: Int = 80,
    ): RadioFetchResult = withContext(Dispatchers.IO) {
        val cleanCountry = countryCode?.trim()?.uppercase(Locale.US)?.takeIf { it.length == 2 }
        val cleanQuery = query?.trim()?.takeIf { it.isNotEmpty() }

        var lastError: Throwable? = null
        for (api in apis) {
            val attempt = runCatching {
                val raw = api.searchStations(
                    countryCode = cleanCountry,
                    name = cleanQuery,
                    limit = limit,
                )
                val mapped = filterAndMapStations(raw)
                mergeCountryFallbacks(mapped, cleanCountry, cleanQuery)
            }
            if (attempt.isSuccess) {
                return@withContext RadioFetchResult.Success(
                    stations = attempt.getOrDefault(emptyList()),
                    countryCode = cleanCountry,
                )
            }
            lastError = attempt.exceptionOrNull()
        }
        if (cleanCountry == "DZ") {
            val fallback = mergeCountryFallbacks(emptyList(), cleanCountry, cleanQuery)
            if (fallback.isNotEmpty()) {
                return@withContext RadioFetchResult.Success(
                    stations = fallback,
                    countryCode = cleanCountry,
                )
            }
        }
        RadioFetchResult.Failure(lastError?.localizedMessage ?: "Network error")
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeCountryCode(lat: Double, lon: Double): String? {
        if (!Geocoder.isPresent()) return null
        return runCatching {
            val geocoder = Geocoder(context, Locale.ENGLISH)
            val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1) { list -> cont.resume(list) }
                }
            } else {
                geocoder.getFromLocation(lat, lon, 1).orEmpty()
            }
            addresses.firstOrNull()?.countryCode
                ?.trim()
                ?.uppercase(Locale.US)
                ?.takeIf { it.length == 2 }
        }.getOrNull()
    }

    companion object {
        private val MIRROR_BASE_URLS = listOf(
            "https://de1.api.radio-browser.info/",
            "https://de2.api.radio-browser.info/",
            "https://all.api.radio-browser.info/",
        )

        private val TDA_WEB_RADIO_REGEX = Regex(
            """^https?://webradio([123])\.tda\.dz(?::800[01])?(/.*)$""",
            RegexOption.IGNORE_CASE,
        )

        private val UNSUPPORTED_PLAYLIST_EXTENSIONS = listOf(".pls", ".asx", ".ram", ".xspf")

        val QUICK_COUNTRIES = listOf(
            RadioCountryOption("FR", "France", "فرنسا", "France"),
            RadioCountryOption("DZ", "Algérie", "الجزائر", "Algeria"),
            RadioCountryOption("MA", "Maroc", "المغرب", "Morocco"),
            RadioCountryOption("TN", "Tunisie", "تونس", "Tunisia"),
            RadioCountryOption("EG", "Égypte", "مصر", "Egypt"),
            RadioCountryOption("SA", "Arabie Saoudite", "السعودية", "Saudi Arabia"),
            RadioCountryOption("AE", "Émirats Arabes", "الإمارات", "UAE"),
            RadioCountryOption("GB", "Royaume-Uni", "بريطانيا", "UK"),
            RadioCountryOption("US", "États-Unis", "أمريكا", "USA"),
            RadioCountryOption("DE", "Allemagne", "ألمانيا", "Germany"),
            RadioCountryOption("ES", "Espagne", "إسبانيا", "Spain"),
            RadioCountryOption("TR", "Turquie", "تركيا", "Turkey"),
            RadioCountryOption("CA", "Canada", "كندا", "Canada"),
        )

        private val CURATED_DZ_STATIONS = listOf(
            RadioStation("dz-curated-ch1", "Chaine 1 القناة الأولى", "http://webradio1.tda.dz:8001/Chaine1_64K.mp3", "Algeria", "DZ", "Alger", "arabic", "news,talk,national", "MP3", 64, votes = 1000),
            RadioStation("dz-curated-ch2", "Chaine 2 القناة الثانية", "http://webradio2.tda.dz:8001/Chaine2_64K.mp3", "Algeria", "DZ", "Alger", "kabyle,amazigh", "culture,national", "MP3", 64, votes = 950),
            RadioStation("dz-curated-ch3", "Chaine 3 القناة الثالثة", "http://webradio1.tda.dz:8001/Chaine3_64K.mp3", "Algeria", "DZ", "Alger", "french", "news,music,national", "MP3", 64, votes = 940),
            RadioStation("dz-curated-jil", "Jil FM", "http://webradio1.tda.dz:8001/Jeunesse_64K.mp3", "Algeria", "DZ", "Alger", "arabic", "youth,music,hits", "MP3", 64, votes = 930),
            RadioStation("dz-curated-coran", "Coran القرآن الكريم", "http://webradio1.tda.dz:8001/Coran_64K.mp3", "Algeria", "DZ", "Alger", "arabic", "quran,islamic", "MP3", 64, votes = 920),
            RadioStation("dz-curated-bahdja", "El Bahdja - الجزائر العاصمة", "http://webradio1.tda.dz:8001/ElBahdja_64K.mp3", "Algeria", "DZ", "Alger", "arabic", "chaabi,local", "MP3", 64, votes = 910),
            RadioStation("dz-curated-intl", "Algérie Internationale الجزائر الدولية", "http://webradio1.tda.dz:8001/Internationale_64K.mp3", "Algeria", "DZ", "Alger", "arabic,french", "international,news", "MP3", 64, votes = 900),
            RadioStation("dz-curated-culture", "Radio Culture الثقافية", "http://webradio1.tda.dz:8001/Culture_64K.mp3", "Algeria", "DZ", "Alger", "arabic", "culture,arts", "MP3", 64, votes = 890),
            RadioStation("dz-curated-zaman", "Zaman FM زمان", "http://webradio2.tda.dz:8001/Zamen_64K.mp3", "Algeria", "DZ", "Alger", "arabic", "classic,music", "MP3", 64, votes = 880),
            RadioStation("dz-curated-oran", "Oran وهران", "http://webradio2.tda.dz:8001/Oran_64K.mp3", "Algeria", "DZ", "Oran", "arabic", "regional,local", "MP3", 64, votes = 870),
            RadioStation("dz-curated-constantine", "Constantine قسنطينة", "http://webradio2.tda.dz:8001/Constantine_64K.mp3", "Algeria", "DZ", "Constantine", "arabic", "regional,local", "MP3", 64, votes = 860),
            RadioStation("dz-curated-tizi", "Tizi Ouzou تيزي وزو", "http://webradio2.tda.dz:8001/TiziOuzou_64K.mp3", "Algeria", "DZ", "Tizi Ouzou", "kabyle,arabic", "regional,local", "MP3", 64, votes = 850),
            RadioStation("dz-curated-setif", "Setif سطيف", "http://webradio1.tda.dz:8001/Setif_64K.mp3", "Algeria", "DZ", "Sétif", "arabic", "regional,local", "MP3", 64, votes = 840),
            RadioStation("dz-curated-annaba", "Annaba عنابة", "http://webradio1.tda.dz:8001/Annaba_64K.mp3", "Algeria", "DZ", "Annaba", "arabic", "regional,local", "MP3", 64, votes = 830),
            RadioStation("dz-curated-blida", "Blida البليدة", "http://webradio1.tda.dz:8001/Blida_64K.mp3", "Algeria", "DZ", "Blida", "arabic", "regional,local", "MP3", 64, votes = 820),
            RadioStation("dz-curated-beurfm", "Beur FM", "https://beurfm.ice.infomaniak.ch/beurfm-high.mp3", "Algeria", "DZ", "", "french,arabic", "maghreb,music", "MP3", 128, votes = 810),
            RadioStation("dz-curated-fm2", "France Maghreb 2", "https://francemaghreb2.ice.infomaniak.ch/francemaghreb2-high.mp3", "Algeria", "DZ", "", "french,arabic", "maghreb,talk", "MP3", 128, votes = 800),
        )

        fun countryOptionForCode(code: String): RadioCountryOption? =
            QUICK_COUNTRIES.firstOrNull { it.code.equals(code, ignoreCase = true) }

        fun normalizeStreamUrl(rawUrl: String): String {
            val cleaned = rawUrl.trim().replace("&amp;", "&")
            val tdaMatch = TDA_WEB_RADIO_REGEX.matchEntire(cleaned)
            if (tdaMatch != null) {
                val node = tdaMatch.groupValues[1]
                val path = tdaMatch.groupValues[2]
                return "http://webradio$node.tda.dz:8001$path"
            }
            return cleaned
        }

        private fun mergeCountryFallbacks(
            fetched: List<RadioStation>,
            countryCode: String?,
            query: String?,
        ): List<RadioStation> {
            if (!countryCode.equals("DZ", ignoreCase = true)) return fetched
            val existingKeys = HashSet<String>(fetched.size)
            for (station in fetched) {
                existingKeys.add(stationIdentityKey(station.streamUrl))
            }
            val merged = ArrayList<RadioStation>(fetched.size + CURATED_DZ_STATIONS.size)
            merged.addAll(fetched)
            val q = query?.trim()?.lowercase(Locale.US).orEmpty()
            for (fallback in CURATED_DZ_STATIONS) {
                val matchesQuery = q.isEmpty() ||
                    fallback.name.lowercase(Locale.US).contains(q) ||
                    fallback.state.lowercase(Locale.US).contains(q) ||
                    fallback.tags.lowercase(Locale.US).contains(q)
                if (!matchesQuery) continue
                val key = stationIdentityKey(fallback.streamUrl)
                if (existingKeys.add(key)) {
                    merged.add(fallback)
                }
            }
            return merged
        }

        private fun stationIdentityKey(streamUrl: String): String {
            val normalized = normalizeStreamUrl(streamUrl).lowercase(Locale.US)
            val tdaMatch = TDA_WEB_RADIO_REGEX.matchEntire(normalized)
            return if (tdaMatch != null) {
                "tda:${tdaMatch.groupValues[2].lowercase(Locale.US)}"
            } else {
                normalized
            }
        }

        fun filterAndMapStations(raw: List<RadioBrowserStationDto>): List<RadioStation> {
            val seenUuids = HashSet<String>()
            val seenUrls = HashSet<String>()
            val result = ArrayList<RadioStation>(raw.size)
            for (dto in raw) {
                val uuid = dto.stationUuid?.trim().orEmpty()
                val name = dto.name?.trim().orEmpty()
                if (uuid.isEmpty() || name.isEmpty()) continue
                if (dto.lastCheckOk == 0) continue

                val rawCandidate = dto.urlResolved?.trim().orEmpty().ifEmpty { dto.url?.trim().orEmpty() }
                val resolved = normalizeStreamUrl(rawCandidate)
                val isHttp = resolved.startsWith("https://", ignoreCase = true) ||
                    resolved.startsWith("http://", ignoreCase = true)
                if (!isHttp) continue

                val pathLower = resolved.substringBefore('?').lowercase(Locale.US)
                if (UNSUPPORTED_PLAYLIST_EXTENSIONS.any { pathLower.endsWith(it) }) continue
                if (pathLower.endsWith(".m3u")) continue

                val normalizedUrl = resolved.lowercase(Locale.US)
                if (!seenUuids.add(uuid) || !seenUrls.add(normalizedUrl)) continue

                result.add(
                    RadioStation(
                        stationUuid = uuid,
                        name = name,
                        streamUrl = resolved,
                        country = dto.country?.trim().orEmpty(),
                        countryCode = dto.countryCode?.trim()?.uppercase(Locale.US).orEmpty(),
                        state = dto.state?.trim().orEmpty(),
                        language = dto.language?.trim().orEmpty(),
                        tags = dto.tags?.trim().orEmpty(),
                        codec = dto.codec?.trim()?.uppercase(Locale.US).orEmpty(),
                        bitrate = (dto.bitrate ?: 0).coerceAtLeast(0),
                        favicon = dto.favicon?.trim().orEmpty(),
                        votes = (dto.votes ?: 0).coerceAtLeast(0),
                    )
                )
            }
            return result
        }

        fun inferCountryFromCityName(cityName: String): String? {
            if (cityName.isBlank()) return null
            val lower = cityName.lowercase(Locale.US)
            return CITY_COUNTRY_KEYWORDS.firstOrNull { (keywords, _) ->
                keywords.any { lower.contains(it) }
            }?.second
        }

        fun inferCountryFromTimezone(timezoneId: String): String? {
            if (timezoneId.isBlank()) return null
            TIMEZONE_TO_COUNTRY[timezoneId]?.let { return it }
            val trimmed = timezoneId.trim()
            return when {
                trimmed.startsWith("America/Argentina/") -> "AR"
                trimmed.startsWith("America/Indiana/") || trimmed.startsWith("America/Kentucky/") -> "US"
                trimmed.startsWith("Australia/") -> "AU"
                else -> null
            }
        }

        private val CITY_COUNTRY_KEYWORDS: List<Pair<List<String>, String>> = listOf(
            listOf("france", "فرنسا") to "FR",
            listOf("algeria", "algérie", "algerie", "الجزائر") to "DZ",
            listOf("morocco", "maroc", "المغرب") to "MA",
            listOf("tunisia", "tunisie", "تونس") to "TN",
            listOf("egypt", "égypte", "egypte", "مصر") to "EG",
            listOf("saudi arabia", "arabie saoudite", "السعودية") to "SA",
            listOf("united arab emirates", "émirats", "emirates", "dubai", "الإمارات") to "AE",
            listOf("qatar", "قطر") to "QA",
            listOf("kuwait", "koweït", "الكويت") to "KW",
            listOf("jordan", "jordanie", "الأردن") to "JO",
            listOf("lebanon", "liban", "لبنان") to "LB",
            listOf("iraq", "irak", "العراق") to "IQ",
            listOf("united kingdom", "royaume-uni", "england", "london", "بريطانيا") to "GB",
            listOf("united states", "états-unis", "etats-unis", "usa", "أمريكا") to "US",
            listOf("germany", "allemagne", "deutschland", "ألمانيا") to "DE",
            listOf("spain", "espagne", "españa", "إسبانيا") to "ES",
            listOf("italy", "italie", "italia", "إيطاليا") to "IT",
            listOf("belgium", "belgique", "بلجيكا") to "BE",
            listOf("switzerland", "suisse", "سويسرا") to "CH",
            listOf("netherlands", "pays-bas", "هولندا") to "NL",
            listOf("turkey", "turquie", "türkiye", "تركيا") to "TR",
            listOf("canada", "كندا") to "CA",
            listOf("portugal", "البرتغال") to "PT",
            listOf("brazil", "brésil", "البرازيل") to "BR",
        )

        private val TIMEZONE_TO_COUNTRY = mapOf(
            "Europe/Paris" to "FR",
            "Africa/Algiers" to "DZ",
            "Africa/Casablanca" to "MA",
            "Africa/Tunis" to "TN",
            "Africa/Cairo" to "EG",
            "Asia/Riyadh" to "SA",
            "Asia/Dubai" to "AE",
            "Asia/Qatar" to "QA",
            "Asia/Kuwait" to "KW",
            "Asia/Amman" to "JO",
            "Asia/Beirut" to "LB",
            "Asia/Baghdad" to "IQ",
            "Europe/London" to "GB",
            "Europe/Berlin" to "DE",
            "Europe/Madrid" to "ES",
            "Europe/Rome" to "IT",
            "Europe/Brussels" to "BE",
            "Europe/Zurich" to "CH",
            "Europe/Amsterdam" to "NL",
            "Europe/Lisbon" to "PT",
            "Europe/Istanbul" to "TR",
            "America/New_York" to "US",
            "America/Chicago" to "US",
            "America/Denver" to "US",
            "America/Los_Angeles" to "US",
            "America/Phoenix" to "US",
            "America/Toronto" to "CA",
            "America/Montreal" to "CA",
            "America/Vancouver" to "CA",
            "America/Sao_Paulo" to "BR",
        )
    }
}
