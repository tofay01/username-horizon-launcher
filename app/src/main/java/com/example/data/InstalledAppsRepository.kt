package com.example.data

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.model.AppItem
import com.example.model.LauncherLanguage
import com.example.model.NetworkStatus
import com.example.model.NetworkType
import com.example.ui.components.invalidateAppIconVisual
import com.example.ui.components.prewarmAppIconVisual
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

class InstalledAppsRepository(private val context: Context) {

    private val snapshotPrefs by lazy(LazyThreadSafetyMode.NONE) {
        context.getSharedPreferences("horizon_apps_snapshot", Context.MODE_PRIVATE)
    }

    private val iconCacheDir: File by lazy(LazyThreadSafetyMode.NONE) {
        File(context.cacheDir, "horizon_app_icons").apply {
            if (!exists()) mkdirs()
        }
    }

    fun loadCachedAppsSync(
        priorityPackages: Set<String> = emptySet(),
        maxSyncIcons: Int = 24,
    ): List<AppItem> {
        val cachePath = iconCacheDir.absolutePath
        val inMemory = memoryAppsCache
        if (inMemory.isNotEmpty() && memoryCacheDirPath == cachePath) return inMemory

        return runCatching {
            val raw = snapshotPrefs.getString(KEY_SNAPSHOT_JSON, null) ?: return emptyList()
            val arr = JSONArray(raw)
            if (arr.length() == 0) return emptyList()

            val metas = ArrayList<CachedAppMeta>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val pkg = obj.optString("p").takeIf { it.isNotBlank() } ?: continue
                metas.add(
                    CachedAppMeta(
                        packageName = pkg,
                        label = obj.optString("l").ifBlank { pkg },
                        activityName = obj.optString("a"),
                        isSystemApp = obj.optBoolean("s", false),
                        hasBanner = obj.optBoolean("b", false),
                    )
                )
            }
            if (metas.isEmpty()) return emptyList()

            var decodedCount = 0
            val items = metas.map { meta ->
                val isPriority = priorityPackages.contains(meta.packageName) ||
                    (priorityPackages.isEmpty() && decodedCount < 14)
                val shouldDecodeNow = isPriority && decodedCount < maxSyncIcons
                val cachedDrawable = if (shouldDecodeNow) {
                    decodedCount++
                    readCachedDrawable(meta.packageName, meta.hasBanner)
                } else {
                    null
                }
                AppItem(
                    packageName = meta.packageName,
                    label = meta.label,
                    activityName = meta.activityName,
                    icon = if (meta.hasBanner) null else cachedDrawable,
                    banner = if (meta.hasBanner) cachedDrawable else null,
                    isSystemApp = meta.isSystemApp,
                ).also { app ->
                    if (cachedDrawable != null) prewarmAppIconVisual(app)
                }
            }
            items
        }.getOrDefault(emptyList())
    }

    suspend fun hydrateRemainingCachedIcons(currentApps: List<AppItem>): List<AppItem> = withContext(Dispatchers.IO) {
        if (currentApps.isEmpty()) return@withContext currentApps
        val bannerHints = readSnapshotBannerMap()
        var anyUpdated = false
        val updated = currentApps.map { app ->
            if (app.icon != null || app.banner != null) {
                app
            } else {
                val hasBanner = bannerHints[app.packageName] ?: false
                var loadedBanner = false
                val cached = if (hasBanner) {
                    readCachedDrawable(app.packageName, true)?.also { loadedBanner = true }
                        ?: readCachedDrawable(app.packageName, false)
                } else {
                    readCachedDrawable(app.packageName, false)
                        ?: readCachedDrawable(app.packageName, true)?.also { loadedBanner = true }
                }
                if (cached != null) {
                    anyUpdated = true
                    app.copy(
                        icon = if (loadedBanner) app.icon else cached,
                        banner = if (loadedBanner) cached else app.banner,
                    ).also { prewarmAppIconVisual(it) }
                } else {
                    app
                }
            }
        }
        if (anyUpdated) updated else currentApps
    }

    suspend fun loadInstalledApps(): List<AppItem> =
        loadInstalledAppsFast(existingApps = emptyList(), priorityPackages = emptySet(), forceFullIconLoad = true)

    suspend fun loadInstalledAppsFast(
        existingApps: List<AppItem>,
        priorityPackages: Set<String>,
        forceFullIconLoad: Boolean,
        onPriorityReady: suspend (List<AppItem>) -> Unit = {},
    ): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val selfPackage = context.packageName

        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val leanbackIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }

        val resolved = LinkedHashMap<String, ResolveInfo>()
        querySafe(pm, leanbackIntent).forEach { info ->
            val pkg = info.activityInfo?.packageName ?: return@forEach
            if (pkg != selfPackage) resolved[pkg] = info
        }
        querySafe(pm, launcherIntent).forEach { info ->
            val pkg = info.activityInfo?.packageName ?: return@forEach
            if (pkg != selfPackage && !resolved.containsKey(pkg)) {
                resolved[pkg] = info
            }
        }

        val existingByPkg = existingApps.associateBy { it.packageName }

        // Fast ON_RESUME diff when live icons are already in memory: zero redundant Binder icon IPC!
        if (!forceFullIconLoad && existingByPkg.isNotEmpty()) {
            val missingInfos = mutableListOf<ResolveInfo>()
            val reusedItems = ArrayList<AppItem>(resolved.size)
            var structureChanged = resolved.size != existingByPkg.size

            resolved.forEach { (pkg, info) ->
                val activityName = info.activityInfo?.name.orEmpty()
                val prev = existingByPkg[pkg]
                if (prev != null && prev.activityName == activityName && (prev.icon != null || prev.banner != null)) {
                    reusedItems.add(prev)
                } else {
                    structureChanged = true
                    missingInfos.add(info)
                }
            }

            if (!structureChanged && missingInfos.isEmpty()) {
                return@withContext existingApps
            }

            val loadedMissing = loadResolveBatchParallel(pm, missingInfos)
            loadedMissing.forEach { prewarmAppIconVisual(it) }
            val merged = (reusedItems + loadedMissing).sortedBy { it.label.lowercase() }
            memoryCacheDirPath = iconCacheDir.absolutePath
            memoryAppsCache = merged
            persistSnapshotAndIcons(merged, saveIcons = loadedMissing.isNotEmpty())
            return@withContext merged
        }

        val priorityInfos = ArrayList<ResolveInfo>()
        val remainingInfos = ArrayList<ResolveInfo>()
        resolved.values.forEachIndexed { idx, info ->
            val pkg = info.activityInfo?.packageName
            if ((pkg != null && priorityPackages.contains(pkg)) || (priorityPackages.isEmpty() && idx < 14)) {
                priorityInfos.add(info)
            } else {
                remainingInfos.add(info)
            }
        }

        val priorityLoaded = loadResolveBatchParallel(pm, priorityInfos)
        priorityLoaded.forEach { prewarmAppIconVisual(it) }

        if (remainingInfos.isNotEmpty() && priorityLoaded.isNotEmpty()) {
            val priorityMap = priorityLoaded.associateBy { it.packageName }
            val partialMerged = resolved.keys.mapNotNull { pkg ->
                priorityMap[pkg] ?: existingByPkg[pkg]
            }.sortedBy { it.label.lowercase() }
            if (partialMerged.isNotEmpty()) {
                onPriorityReady(partialMerged)
            }
        }

        val remainingLoaded = loadResolveBatchParallel(pm, remainingInfos)
        remainingLoaded.forEach { prewarmAppIconVisual(it) }

        val fullList = (priorityLoaded + remainingLoaded).sortedBy { it.label.lowercase() }
        // Invalidate stale visual cache entries for packages removed since last load
        existingByPkg.keys
            .filterNot { resolved.containsKey(it) }
            .forEach { removedPkg ->
                invalidateAppIconVisual(removedPkg)
                deleteCachedIconsForPackage(removedPkg)
            }

        memoryCacheDirPath = iconCacheDir.absolutePath
        memoryAppsCache = fullList
        persistSnapshotAndIcons(fullList, saveIcons = true)
        fullList
    }

    private suspend fun loadResolveBatchParallel(
        pm: PackageManager,
        infos: List<ResolveInfo>,
    ): List<AppItem> = coroutineScope {
        if (infos.isEmpty()) return@coroutineScope emptyList()
        infos.chunked(4).flatMap { chunk ->
            chunk.map { info ->
                async(Dispatchers.IO) { resolveSingleApp(pm, info) }
            }.awaitAll().filterNotNull()
        }
    }

    private fun resolveSingleApp(pm: PackageManager, info: ResolveInfo): AppItem? = runCatching {
        val activityInfo = info.activityInfo ?: return@runCatching null
        val pkg = activityInfo.packageName ?: return@runCatching null
        val label = runCatching { info.loadLabel(pm)?.toString()?.trim() }.getOrNull().orEmpty().ifBlank { pkg }
        val icon = runCatching { info.loadIcon(pm) }.getOrNull()
        val banner = runCatching { info.activityInfo.loadBanner(pm) }.getOrNull()
        val isSys = ((activityInfo.applicationInfo?.flags ?: 0) and ApplicationInfo.FLAG_SYSTEM) != 0
        AppItem(
            packageName = pkg,
            label = label,
            activityName = activityInfo.name.orEmpty(),
            icon = icon,
            banner = banner,
            isSystemApp = isSys,
        )
    }.getOrNull()

    private fun persistSnapshotAndIcons(apps: List<AppItem>, saveIcons: Boolean) {
        runCatching {
            val arr = JSONArray()
            apps.forEach { app ->
                val hasBanner = app.banner != null
                arr.put(
                    JSONObject().apply {
                        put("p", app.packageName)
                        put("l", app.label)
                        put("a", app.activityName)
                        put("s", app.isSystemApp)
                        put("b", hasBanner)
                    }
                )
                if (saveIcons) {
                    val primaryDrawable = app.banner ?: app.icon
                    if (primaryDrawable != null) {
                        writeCachedDrawableIfNeeded(app.packageName, hasBanner, primaryDrawable)
                    }
                }
            }
            snapshotPrefs.edit().putString(KEY_SNAPSHOT_JSON, arr.toString()).apply()
        }
    }

    private fun readSnapshotBannerMap(): Map<String, Boolean> = runCatching {
        val raw = snapshotPrefs.getString(KEY_SNAPSHOT_JSON, null) ?: return emptyMap()
        val arr = JSONArray(raw)
        HashMap<String, Boolean>(arr.length()).apply {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val pkg = obj.optString("p").takeIf { it.isNotBlank() } ?: continue
                put(pkg, obj.optBoolean("b", false))
            }
        }
    }.getOrDefault(emptyMap())

    private fun cacheFileName(packageName: String, hasBanner: Boolean): String {
        val safePkg = packageName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
        return if (hasBanner) "${safePkg}_b.webp" else "${safePkg}_i.webp"
    }

    private fun readCachedDrawable(packageName: String, hasBanner: Boolean): Drawable? = runCatching {
        val file = File(iconCacheDir, cacheFileName(packageName, hasBanner))
        if (!file.exists() || file.length() <= 0L) return null
        val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return null
        BitmapDrawable(context.resources, bmp)
    }.getOrNull()

    private fun writeCachedDrawableIfNeeded(packageName: String, hasBanner: Boolean, drawable: Drawable) {
        runCatching {
            val outFile = File(iconCacheDir, cacheFileName(packageName, hasBanner))
            if (outFile.exists() && outFile.length() > 0L) return
            val maxW = if (hasBanner) 256 else 128
            val maxH = if (hasBanner) 144 else 128
            val rawW = drawable.intrinsicWidth
            val rawH = drawable.intrinsicHeight
            val w = (if (rawW > 0) rawW else maxW).coerceIn(64, maxW)
            val h = (if (rawH > 0) rawH else maxH).coerceIn(64, maxH)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            val format = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            FileOutputStream(outFile).use { fos ->
                bmp.compress(format, 85, fos)
            }
            bmp.recycle()
        }
    }

    private fun deleteCachedIconsForPackage(packageName: String) {
        runCatching {
            File(iconCacheDir, cacheFileName(packageName, true)).delete()
            File(iconCacheDir, cacheFileName(packageName, false)).delete()
        }
    }

    private data class CachedAppMeta(
        val packageName: String,
        val label: String,
        val activityName: String,
        val isSystemApp: Boolean,
        val hasBanner: Boolean,
    )

    @Suppress("DEPRECATION")
    private fun querySafe(pm: PackageManager, intent: Intent): List<ResolveInfo> {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong()))
            } else {
                pm.queryIntentActivities(intent, 0)
            }
        }.getOrDefault(emptyList())
    }

    fun launchApp(packageName: String): Boolean {
        return runCatching {
            val pm = context.packageManager
            val intent = pm.getLeanbackLaunchIntentForPackage(packageName)
                ?: pm.getLaunchIntentForPackage(packageName)
                ?: return false
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    @Suppress("DEPRECATION")
    fun uninstallApp(packageName: String, launcherContext: Context? = null): Boolean {
        val targetContext = launcherContext ?: context
        val isActivity = targetContext is android.app.Activity
        val packageUri = Uri.fromParts("package", packageName, null)
        val candidates = listOf(
            Intent(Intent.ACTION_DELETE, packageUri).apply {
                if (!isActivity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
            Intent(Intent.ACTION_UNINSTALL_PACKAGE, packageUri).apply {
                if (!isActivity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            },
        )
        for (intent in candidates) {
            val started = runCatching {
                targetContext.startActivity(intent)
                true
            }.getOrDefault(false)
            if (started) return true
        }
        return openAppInfo(packageName)
    }

    fun openSystemSettings(): Boolean {
        val candidates = mutableListOf(
            Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) },
        )
        context.packageManager.getLeanbackLaunchIntentForPackage("com.android.tv.settings")?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            candidates.add(it)
        }
        context.packageManager.getLaunchIntentForPackage("com.android.tv.settings")?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            candidates.add(it)
        }
        context.packageManager.getLaunchIntentForPackage("com.android.settings")?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            candidates.add(it)
        }
        for (intent in candidates) {
            val ok = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (ok) return true
        }
        return false
    }

    fun openNetworkSettings() {
        val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val started = runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
        if (!started) openSystemSettings()
    }

    fun isDefaultHomeLauncher(): Boolean = isDefaultHomeLauncher(context)

    fun getDefaultHomeRoleIntent(): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return null
    }

    fun openDefaultHomeSettings(): Intent? {
        val roleIntent = getDefaultHomeRoleIntent()
        if (roleIntent != null) return roleIntent
        openDefaultHomeFallbackSettings()
        return null
    }

    fun openDefaultHomeFallbackSettings(): Boolean {
        val candidates = buildList {
            add(Intent(Settings.ACTION_HOME_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                add(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                })
            }
            add(
                Intent.createChooser(
                    Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_HOME)
                    },
                    null,
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
        }
        for (intent in candidates) {
            val launched = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (launched) return true
        }
        return openSystemSettings()
    }

    companion object {
        private const val KEY_SNAPSHOT_JSON = "snapshot_json"
        const val VIRTUAL_CALENDAR_PACKAGE = "com.horizon.launcher.calendar"

        @Volatile
        private var memoryAppsCache: List<AppItem> = emptyList()

        @Volatile
        private var memoryCacheDirPath: String? = null

        fun createCalendarShortcutItem(language: LauncherLanguage): AppItem {
            val label = when (language) {
                LauncherLanguage.FR -> "Calendrier"
                LauncherLanguage.AR -> "الرزنامة"
                LauncherLanguage.EN -> "Calendar"
            }
            return AppItem(
                packageName = VIRTUAL_CALENDAR_PACKAGE,
                label = label,
                activityName = "HorizonCalendar",
                icon = null,
                banner = null,
                isSystemApp = true,
            )
        }

        fun resolveDefaultFavoritePackages(installedApps: List<AppItem>): List<String> {
            fun findFirstMatching(
                preferredPackages: List<String>,
                fallbackPredicate: (AppItem) -> Boolean,
            ): String? {
                for (pkg in preferredPackages) {
                    val exact = installedApps.firstOrNull { it.packageName.equals(pkg, ignoreCase = true) }
                    if (exact != null) return exact.packageName
                }
                return installedApps.firstOrNull(fallbackPredicate)?.packageName
            }

            val youtubePkg = findFirstMatching(
                preferredPackages = listOf(
                    "com.google.android.youtube.tv",
                    "com.google.android.youtube",
                    "com.google.android.youtube.tvkids",
                    "com.liskovsoft.smarttubetv.stable",
                    "com.liskovsoft.smarttubetv",
                    "app.revanced.android.youtube",
                ),
                fallbackPredicate = { app ->
                    app.label.contains("youtube", ignoreCase = true) ||
                        app.packageName.contains("youtube", ignoreCase = true)
                },
            )

            val netflixPkg = findFirstMatching(
                preferredPackages = listOf(
                    "com.netflix.ninja",
                    "com.netflix.mediaclient",
                ),
                fallbackPredicate = { app ->
                    app.label.contains("netflix", ignoreCase = true) ||
                        app.packageName.contains("netflix", ignoreCase = true)
                },
            )

            val playStorePkg = findFirstMatching(
                preferredPackages = listOf(
                    "com.android.vending",
                    "com.google.android.finsky",
                ),
                fallbackPredicate = { app ->
                    val lowerLabel = app.label.lowercase()
                    lowerLabel.contains("play store") ||
                        (lowerLabel.contains("google play") &&
                            !lowerLabel.contains("service") &&
                            !lowerLabel.contains("game"))
                },
            )

            return buildList {
                youtubePkg?.let { add(it) }
                netflixPkg?.let { if (!contains(it)) add(it) }
                playStorePkg?.let { if (!contains(it)) add(it) }
                if (!contains(VIRTUAL_CALENDAR_PACKAGE)) add(VIRTUAL_CALENDAR_PACKAGE)
            }
        }

        fun isDefaultHomeLauncher(context: Context): Boolean {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val roleManager = runCatching { context.getSystemService(RoleManager::class.java) }.getOrNull()
                if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                    if (roleManager.isRoleHeld(RoleManager.ROLE_HOME)) return true
                }
            }
            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
            }
            val resolved = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    context.packageManager.resolveActivity(
                        homeIntent,
                        PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong()),
                    )
                } else {
                    @Suppress("DEPRECATION")
                    context.packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
                }
            }.getOrNull()
            return resolved?.activityInfo?.packageName == context.packageName
        }
    }

    fun getCurrentNetworkStatus(): NetworkStatus {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return NetworkStatus(NetworkType.OFFLINE, "Hors ligne")
            val network = cm.activeNetwork ?: return NetworkStatus(NetworkType.OFFLINE, "Hors ligne")
            val caps = cm.getNetworkCapabilities(network) ?: return NetworkStatus(NetworkType.OFFLINE, "Hors ligne")
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) ->
                    NetworkStatus(NetworkType.ETHERNET, "Ethernet")
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ->
                    NetworkStatus(NetworkType.WIFI, "Wi-Fi")
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
                    NetworkStatus(NetworkType.CELLULAR, "4G / 5G")
                else -> NetworkStatus(NetworkType.OFFLINE, "Hors ligne")
            }
        }.getOrDefault(NetworkStatus(NetworkType.OFFLINE, "Hors ligne"))
    }
}
