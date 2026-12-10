package com.otgflashtool.app.tools

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

enum class DeviceProfileSource {
    HOST,
    USB_TARGET,
    MANUAL
}

data class DeviceSpecProfile(
    val source: DeviceProfileSource,
    val brand: String,
    val model: String,
    val codename: String,
    val socOrBoard: String,
    val is64Bit: Boolean,
    val ramGb: Float,
    val androidSdk: Int,
    val isAb: Boolean,
    val trebleSupported: Boolean,
    val partitionLayoutHint: String
)

data class KnownDevicePreset(
    val brand: String,
    val model: String,
    val codename: String,
    val soc: String,
    val is64Bit: Boolean = true,
    val ramGb: Float = 6f,
    val isAb: Boolean = false,
    val trebleSupported: Boolean = true,
    val popularRecoveries: List<String> = listOf("TWRP", "OrangeFox", "Lineage Recovery"),
    val popularRoms: List<String> = listOf("LineageOS", "crDroid", "PixelOS")
)

data class RecoveryRecommendation(
    val id: String,
    val name: String,
    val badgeFa: String,
    val badgeEn: String,
    val summaryFa: String,
    val summaryEn: String,
    val officialDeviceUrl: String,
    val searchUrl: String,
    val flashPartitionHint: String,
    val recommendedScore: Int
)

data class CustomRomRecommendation(
    val id: String,
    val name: String,
    val matchTierFa: String,
    val matchTierEn: String,
    val reasonFa: String,
    val reasonEn: String,
    val flashMethodFa: String,
    val flashMethodEn: String,
    val officialUrl: String,
    val xdaSearchUrl: String,
    val score: Int
)

data class OnlineAvailabilityResult(
    val codename: String,
    val twrpOfficial: String,
    val orangeFoxOfficial: String,
    val lineageOfficial: String,
    val crDroidOfficial: String
)

object CustomRomRecoveryEngine {

    val KNOWN_DEVICES: List<KnownDevicePreset> = listOf(
        // Samsung
        KnownDevicePreset("Samsung", "Galaxy A13 (MT6768)", "a13ve", "MediaTek Helio G80 (SM-A137F)", is64Bit = false, ramGb = 4f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP (Unofficial)", "SHRP / PBRP"), popularRoms = listOf("LineageOS GSI (arm32_binder64)", "crDroid GSI")),
        KnownDevicePreset("Samsung", "Galaxy Note 2", "t03g", "Exynos 4412 (GT-N7100)", is64Bit = false, ramGb = 2f, isAb = false, trebleSupported = false, popularRecoveries = listOf("TWRP 3.7", "CWM / PhilZ Touch"), popularRoms = listOf("LineageOS 16/18.1 (Unofficial)", "crDroid Legacy", "/e/OS")),
        KnownDevicePreset("Samsung", "Galaxy A52s 5G", "a52sxq", "Snapdragon 778G (SM-A528B)", is64Bit = true, ramGb = 8f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP", "OrangeFox (Unofficial)"), popularRoms = listOf("LineageOS", "crDroid", "PixelOS")),
        KnownDevicePreset("Samsung", "Galaxy A52 4G", "a52q", "Snapdragon 720G (SM-A525F)", is64Bit = true, ramGb = 6f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP", "OrangeFox"), popularRoms = listOf("LineageOS", "crDroid", "Evolution X")),
        KnownDevicePreset("Samsung", "Galaxy A51", "a51", "Exynos 9611 (SM-A515F)", is64Bit = true, ramGb = 6f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP", "OrangeFox"), popularRoms = listOf("LineageOS", "PixelOS", "Treble GSI")),
        KnownDevicePreset("Samsung", "Galaxy S21 5G", "o1s", "Exynos 2100 (SM-G991B)", is64Bit = true, ramGb = 8f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP"), popularRoms = listOf("LineageOS", "BeyondROM", "Treble GSI")),
        KnownDevicePreset("Samsung", "Galaxy S22 Ultra", "b0q", "Snapdragon 8 Gen 1 (SM-S908B/E)", is64Bit = true, ramGb = 12f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP"), popularRoms = listOf("OneUI Custom / GSI")),
        KnownDevicePreset("Samsung", "Galaxy S9", "starlte", "Exynos 9810 (SM-G960F)", is64Bit = true, ramGb = 4f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP", "SHRP"), popularRoms = listOf("LineageOS", "Noble ROM", "crDroid")),
        KnownDevicePreset("Samsung", "Galaxy J7 Prime", "on7xelte", "Exynos 7870 (SM-G610F)", is64Bit = true, ramGb = 3f, isAb = false, trebleSupported = false, popularRecoveries = listOf("TWRP", "OrangeFox (Legacy)"), popularRoms = listOf("LineageOS (Unofficial)", "crDroid")),

        // Xiaomi / Redmi / POCO
        KnownDevicePreset("Xiaomi / POCO", "POCO X3 Pro", "vayu", "Snapdragon 860", is64Bit = true, ramGb = 8f, isAb = false, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP", "PBRP"), popularRoms = listOf("crDroid", "Evolution X", "LineageOS", "PixelOS")),
        KnownDevicePreset("Xiaomi / POCO", "POCO F3 / Redmi K40", "alioth", "Snapdragon 870", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP"), popularRoms = listOf("LineageOS", "crDroid", "PixelOS", "Xiaomi.eu")),
        KnownDevicePreset("Xiaomi / POCO", "POCO F5 / Redmi Note 12 Turbo", "marble", "Snapdragon 7+ Gen 2", is64Bit = true, ramGb = 12f, isAb = true, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP"), popularRoms = listOf("crDroid", "Evolution X", "HyperOS / Xiaomi.eu")),
        KnownDevicePreset("Xiaomi / POCO", "POCO F1", "beryllium", "Snapdragon 845", is64Bit = true, ramGb = 6f, isAb = false, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP", "PBRP"), popularRoms = listOf("LineageOS", "crDroid", "PixelOS", "AOSPA")),
        KnownDevicePreset("Xiaomi / Redmi", "Redmi Note 10 Pro", "sweet", "Snapdragon 732G", is64Bit = true, ramGb = 6f, isAb = false, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP", "SHRP"), popularRoms = listOf("PixelOS", "crDroid", "Evolution X", "LineageOS")),
        KnownDevicePreset("Xiaomi / Redmi", "Redmi Note 8", "ginkgo", "Snapdragon 665", is64Bit = true, ramGb = 4f, isAb = false, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP", "PBRP"), popularRoms = listOf("crDroid", "LineageOS", "PixelOS")),
        KnownDevicePreset("Xiaomi / Redmi", "Redmi Note 9 Pro", "joyeuse", "Snapdragon 720G", is64Bit = true, ramGb = 6f, isAb = false, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP"), popularRoms = listOf("crDroid", "LineageOS", "Evolution X")),
        KnownDevicePreset("Xiaomi / Redmi", "Redmi Note 11", "spes", "Snapdragon 680", is64Bit = true, ramGb = 4f, isAb = true, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP"), popularRoms = listOf("crDroid", "Evolution X", "PixelOS")),
        KnownDevicePreset("Xiaomi / Redmi", "Redmi Note 12 4G", "tapas", "Snapdragon 685", is64Bit = true, ramGb = 6f, isAb = true, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP"), popularRoms = listOf("LineageOS", "crDroid", "PixelOS")),

        // Huawei / Honor
        KnownDevicePreset("Huawei", "P30 Pro", "VOG", "Kirin 980", is64Bit = true, ramGb = 8f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP (Bootloader Unlock Req)"), popularRoms = listOf("Treble GSI (arm64-ab)", "EMUI Stock (UPDATE.APP)")),
        KnownDevicePreset("Huawei", "P20 Pro", "charlotte", "Kirin 970", is64Bit = true, ramGb = 6f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP (EMUI recovery_ramdisk)"), popularRoms = listOf("LineageOS / Treble GSI", "EMUI Stock")),
        KnownDevicePreset("Huawei", "Mate 20 Pro", "LYA", "Kirin 980", is64Bit = true, ramGb = 6f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP (recovery_ramdisk)"), popularRoms = listOf("Treble GSI", "EMUI Stock")),
        KnownDevicePreset("Huawei", "P Smart 2019", "potter", "Kirin 710", is64Bit = true, ramGb = 3f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP"), popularRoms = listOf("Treble GSI (arm64-a)", "EMUI Stock")),
        KnownDevicePreset("Honor", "Honor 8X", "JSN", "Kirin 710", is64Bit = true, ramGb = 4f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP (recovery_ramdisk)"), popularRoms = listOf("Treble GSI", "EMUI Stock")),
        KnownDevicePreset("Honor", "Honor Play", "COR", "Kirin 970", is64Bit = true, ramGb = 4f, isAb = false, trebleSupported = true, popularRecoveries = listOf("TWRP"), popularRoms = listOf("LineageOS / Treble GSI")),

        // Google Pixel
        KnownDevicePreset("Google", "Pixel 8", "shiba", "Tensor G3", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("Lineage Recovery", "TWRP (Alpha)"), popularRoms = listOf("GrapheneOS", "LineageOS", "CalyxOS", "Evolution X")),
        KnownDevicePreset("Google", "Pixel 7", "panther", "Tensor G2", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("Lineage Recovery", "TWRP"), popularRoms = listOf("GrapheneOS", "LineageOS", "PixelOS", "crDroid")),
        KnownDevicePreset("Google", "Pixel 6", "oriole", "Tensor GS101", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("Lineage Recovery", "TWRP"), popularRoms = listOf("GrapheneOS", "LineageOS", "Evolution X")),
        KnownDevicePreset("Google", "Pixel 5", "redfin", "Snapdragon 765G", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("TWRP", "Lineage Recovery"), popularRoms = listOf("LineageOS", "GrapheneOS", "crDroid", "/e/OS")),
        KnownDevicePreset("Google", "Pixel 4a", "sunfish", "Snapdragon 730G", is64Bit = true, ramGb = 6f, isAb = true, trebleSupported = true, popularRecoveries = listOf("TWRP", "Lineage Recovery"), popularRoms = listOf("LineageOS", "crDroid", "/e/OS")),

        // OnePlus / Nothing / Motorola / Sony / ASUS
        KnownDevicePreset("OnePlus", "OnePlus 7 Pro", "guacamole", "Snapdragon 855", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("TWRP", "OrangeFox"), popularRoms = listOf("LineageOS", "crDroid", "Evolution X", "AOSPA")),
        KnownDevicePreset("OnePlus", "OnePlus 8 Pro", "instantnoodlep", "Snapdragon 865", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("TWRP", "OrangeFox"), popularRoms = listOf("LineageOS", "crDroid", "PixelOS")),
        KnownDevicePreset("OnePlus", "OnePlus Nord", "avicii", "Snapdragon 765G", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("TWRP", "OrangeFox"), popularRoms = listOf("LineageOS", "crDroid", "PixelOS")),
        KnownDevicePreset("Nothing", "Nothing Phone (1)", "Spacewar", "Snapdragon 778G+", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("OrangeFox", "TWRP"), popularRoms = listOf("LineageOS", "AOSPA", "crDroid")),
        KnownDevicePreset("Motorola", "Moto Edge 30", "dubai", "Snapdragon 778G+", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("Lineage Recovery", "TWRP"), popularRoms = listOf("LineageOS", "crDroid", "/e/OS")),
        KnownDevicePreset("ASUS", "Zenfone 8", "sake", "Snapdragon 888", is64Bit = true, ramGb = 8f, isAb = true, trebleSupported = true, popularRecoveries = listOf("TWRP", "Lineage Recovery"), popularRoms = listOf("LineageOS", "OmniROM", "crDroid"))
    )

    fun detectHostProfile(context: Context): DeviceSpecProfile {
        val brand = Build.MANUFACTURER.orEmpty().trim().ifBlank { Build.BRAND.orEmpty() }
        val model = Build.MODEL.orEmpty().trim()
        val codename = Build.DEVICE.orEmpty().trim()
        val board = listOf(Build.HARDWARE, Build.BOARD).filter { it.isNotBlank() }.distinct().joinToString(" / ")
        val abis = runCatching { Build.SUPPORTED_ABIS.toList() }.getOrDefault(emptyList())
        val is64 = abis.any { it.contains("64") }

        var ramGb = 4f
        runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
            if (am != null) {
                val mi = ActivityManager.MemoryInfo()
                am.getMemoryInfo(mi)
                ramGb = (mi.totalMem / (1024f * 1024f * 1024f))
            }
        }

        val isAb = runCatching {
            val slot = readSystemProp("ro.boot.slot_suffix")
            val ab = readSystemProp("ro.build.ab_update")
            slot.isNotBlank() || ab.equals("true", ignoreCase = true)
        }.getOrDefault(false)
        val treble = runCatching {
            readSystemProp("ro.treble.enabled").equals("true", ignoreCase = true)
        }.getOrDefault(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)

        val layoutHint = when {
            Build.VERSION.SDK_INT >= 33 && isAb -> "A/B Android 13+ (init_boot / vendor_boot)"
            isAb -> "A/B Seamless (boot / vendor_boot)"
            else -> "A-only Classic (/recovery + /boot)"
        }

        return DeviceSpecProfile(
            source = DeviceProfileSource.HOST,
            brand = brand,
            model = model,
            codename = codename,
            socOrBoard = board,
            is64Bit = is64,
            ramGb = ramGb,
            androidSdk = Build.VERSION.SDK_INT,
            isAb = isAb,
            trebleSupported = treble,
            partitionLayoutHint = layoutHint
        )
    }

    fun buildTargetProfile(
        adbBanner: String,
        fastbootProduct: String,
        fastbootSlot: String,
        samModel: String
    ): DeviceSpecProfile? {
        val bannerMap = mutableMapOf<String, String>()
        adbBanner.substringAfter("::", "").split(';').forEach { kv ->
            val idx = kv.indexOf('=')
            if (idx > 0) {
                bannerMap[kv.substring(0, idx).trim()] = kv.substring(idx + 1).trim()
            }
        }
        val model = bannerMap["ro.product.model"].orEmpty()
            .ifBlank { samModel }
            .ifBlank { fastbootProduct }
        val codename = bannerMap["ro.product.device"].orEmpty()
            .ifBlank { fastbootProduct }
            .ifBlank { samModel }
        if (model.isBlank() && codename.isBlank()) return null

        val matched = searchDevices("$model $codename").firstOrNull()
        val isAb = fastbootSlot.isNotBlank() || (matched?.isAb == true)
        return DeviceSpecProfile(
            source = DeviceProfileSource.USB_TARGET,
            brand = matched?.brand ?: if (samModel.isNotBlank()) "Samsung" else "USB Target",
            model = matched?.model ?: model,
            codename = matched?.codename ?: codename,
            socOrBoard = matched?.soc ?: "USB Connected Target",
            is64Bit = matched?.is64Bit ?: true,
            ramGb = matched?.ramGb ?: 4f,
            androidSdk = 33,
            isAb = isAb,
            trebleSupported = matched?.trebleSupported ?: true,
            partitionLayoutHint = if (isAb) "A/B Target (slot=$fastbootSlot)" else "A-only Recovery/Download Target"
        )
    }

    fun fromPreset(preset: KnownDevicePreset): DeviceSpecProfile {
        return DeviceSpecProfile(
            source = DeviceProfileSource.MANUAL,
            brand = preset.brand,
            model = preset.model,
            codename = preset.codename,
            socOrBoard = preset.soc,
            is64Bit = preset.is64Bit,
            ramGb = preset.ramGb,
            androidSdk = 34,
            isAb = preset.isAb,
            trebleSupported = preset.trebleSupported,
            partitionLayoutHint = if (preset.isAb) "A/B (boot / vendor_boot / init_boot)" else "A-only (/recovery + /boot)"
        )
    }

    fun buildCustomManualProfile(query: String): DeviceSpecProfile {
        val clean = query.trim().ifBlank { "a13ve" }
        val matched = searchDevices(clean).firstOrNull()
        if (matched != null) return fromPreset(matched)

        val lower = clean.lowercase(Locale.US)
        val guessedBrand = when {
            lower.startsWith("sm-") || lower.startsWith("gt-") || lower.contains("galaxy") -> "Samsung"
            lower.contains("poco") || lower.contains("redmi") || lower.contains("xiaomi") -> "Xiaomi / Redmi / POCO"
            lower.contains("huawei") || lower.contains("honor") || lower.contains("mate") || lower.contains("nova") -> "Huawei / Honor"
            lower.contains("pixel") -> "Google"
            lower.contains("oneplus") -> "OnePlus"
            else -> "Android Device"
        }
        return DeviceSpecProfile(
            source = DeviceProfileSource.MANUAL,
            brand = guessedBrand,
            model = clean,
            codename = clean.replace(" ", "_"),
            socOrBoard = "Manual Query",
            is64Bit = true,
            ramGb = 6f,
            androidSdk = 33,
            isAb = false,
            trebleSupported = true,
            partitionLayoutHint = "Auto-detect on device"
        )
    }

    fun searchDevices(query: String): List<KnownDevicePreset> {
        val q = query.trim().lowercase(Locale.US)
        if (q.isBlank()) return KNOWN_DEVICES.take(12)
        val tokens = q.split(Regex("\\s+")).filter { it.isNotBlank() }
        return KNOWN_DEVICES.filter { dev ->
            val haystack = "${dev.brand} ${dev.model} ${dev.codename} ${dev.soc}".lowercase(Locale.US)
            tokens.all { tok -> haystack.contains(tok) }
        }
    }

    /**
     * Generates tailored Custom Recovery picks (TWRP, OrangeFox, PBRP, SHRP, Lineage Recovery, CWM)
     * tied directly to the user's selected/detected mobile phone.
     */
    fun recommendRecoveries(profile: DeviceSpecProfile): List<RecoveryRecommendation> {
        val code = profile.codename.ifBlank { profile.model }.trim()
        val encCode = URLEncoder.encode(code, "UTF-8")
        val encModel = URLEncoder.encode("${profile.brand} ${profile.model} $code", "UTF-8")
        val lowerBrand = profile.brand.lowercase(Locale.US)
        val isXiaomi = lowerBrand.contains("xiaomi") || lowerBrand.contains("redmi") || lowerBrand.contains("poco")
        val isSamsung = lowerBrand.contains("samsung")
        val isHuawei = lowerBrand.contains("huawei") || lowerBrand.contains("honor")
        val isLegacy = profile.ramGb <= 2.5f && !profile.is64Bit

        val partHint = when {
            isHuawei -> "recovery_ramdisk / erecovery_ramdisk (Fastboot)"
            isSamsung -> "AP slot (recovery.img.tar در Download Mode)"
            profile.isAb -> "vendor_boot / boot (Fastboot یا فلش ZIP در ریکاوری)"
            else -> "recovery (Fastboot یا Download Mode)"
        }

        val list = mutableListOf(
            RecoveryRecommendation(
                id = "twrp",
                name = "TWRP (Team Win Recovery Project)",
                badgeFa = if (isSamsung || !isXiaomi) "استاندارد طلایی / پیشنهادی" else "پشتیبانی گسترده",
                badgeEn = if (isSamsung || !isXiaomi) "Gold Standard / Top Pick" else "Wide Support",
                summaryFa = "پرکاربردترین ریکاوری لمسی دنیا با پشتیبانی از فایل‌منیجر، Nandroid Backup، رمزگشایی Data و دستورات OpenRecoveryScript (کاملاً هماهنگ با صف چندفایله همین برنامه برای $code).",
                summaryEn = "Industry-standard touch recovery supporting Nandroid backups, decryption, ADB Sideload & OpenRecoveryScript for $code.",
                officialDeviceUrl = "https://dl.twrp.me/${encCode}/",
                searchUrl = "https://xdaforums.com/search/?q=$encModel+TWRP",
                flashPartitionHint = partHint,
                recommendedScore = if (isXiaomi) 92 else 98
            ),
            RecoveryRecommendation(
                id = "orangefox",
                name = "OrangeFox Recovery",
                badgeFa = if (isXiaomi) "بهترین برای شیائومی/پوکو ⭐" else "مدرن و پیشرفته",
                badgeEn = if (isXiaomi) "Best for Xiaomi / POCO ⭐" else "Modern Feature-Rich",
                summaryFa = "بهترین گزینه برای گوشی‌های شیائومی/ردمی/پوکو و رام‌های MIUI/HyperOS/AOSP؛ دارای ابزار Magisk داخلی، پشتیبانی از OTA و رمزگشایی سریع.",
                summaryEn = "Best choice for Xiaomi/Redmi/POCO & modern AOSP ROMs with built-in Magisk tools, OTA support, and modern UI.",
                officialDeviceUrl = "https://orangefox.download/device/${encCode}",
                searchUrl = "https://xdaforums.com/search/?q=$encModel+OrangeFox",
                flashPartitionHint = partHint,
                recommendedScore = if (isXiaomi) 99 else if (isSamsung) 78 else 86
            ),
            RecoveryRecommendation(
                id = "pbrp",
                name = "PitchBlack Recovery (PBRP)",
                badgeFa = "عالی برای مدیاتک و کوالکام",
                badgeEn = "Great for MediaTek & Snapdragon",
                summaryFa = "بر پایه TWRP با تم تیره و ابزارهای آماده آنروت/پچ vbmeta؛ برای بسیاری از مدل‌های میان‌رده و مدیاتک بیلدهای غیررسمی خوبی دارد.",
                summaryEn = "TWRP-based recovery with built-in Unroot/DM-Verity tools and wide MediaTek/Snapdragon builds.",
                officialDeviceUrl = "https://pitchblackrecovery.com/",
                searchUrl = "https://xdaforums.com/search/?q=$encModel+PitchBlack+PBRP",
                flashPartitionHint = partHint,
                recommendedScore = if (profile.socOrBoard.contains("MT", ignoreCase = true) || profile.socOrBoard.contains("Helio", ignoreCase = true)) 90 else 80
            ),
            RecoveryRecommendation(
                id = "shrp",
                name = "SHRP (SkyHawk Recovery Project)",
                badgeFa = "مدیریت پیشرفته Magisk و ماژول‌ها",
                badgeEn = "Built-in Magisk & UI Tweaks",
                summaryFa = "دارای رابط گرافیکی مدرن، مدیریت ماژول‌های Magisk قبل از بوت و ابزار پاک‌سازی قفل صفحه (برای گوشی‌های دارای کدنام $code).",
                summaryEn = "Modern material UI with Magisk module manager & zip queue tools.",
                officialDeviceUrl = "https://skyhawkrecovery.github.io/",
                searchUrl = "https://xdaforums.com/search/?q=$encModel+SHRP+recovery",
                flashPartitionHint = partHint,
                recommendedScore = 76
            ),
            RecoveryRecommendation(
                id = "lineage_rec",
                name = "LineageOS Recovery",
                badgeFa = if (profile.isAb) "ایده‌آل برای گوشی‌های A/B جدید" else "سبک و رسمی",
                badgeEn = if (profile.isAb) "Ideal for A/B Devices" else "Minimal & Official",
                summaryFa = "ریکاورى رسمی و مینیمال همگام با رام LineageOS؛ مناسب برای فلش با ADB Sideload در دستگاه‌های جدید که TWRP رسمی ندارند.",
                summaryEn = "Clean official AOSP recovery shipped alongside LineageOS; great for A/B Android 13+ ADB Sideload.",
                officialDeviceUrl = "https://download.lineageos.org/devices/${encCode}/builds",
                searchUrl = "https://wiki.lineageos.org/devices/",
                flashPartitionHint = if (profile.isAb) "boot / init_boot / vendor_boot" else partHint,
                recommendedScore = if (profile.isAb) 93 else 75
            ),
            RecoveryRecommendation(
                id = "cwm",
                name = "CWM / PhilZ Touch (Legacy)",
                badgeFa = if (isLegacy) "مناسب مدل‌های قدیمی اندروید ۴ تا ۶" else "فقط دستگاه‌های قدیمی",
                badgeEn = if (isLegacy) "Legacy Android 4–6 Fit" else "Legacy Devices Only",
                summaryFa = "فقط برای گوشی‌های کلاسیک قبل از ۲۰۱۶ (مثل Note 2 / S3 / S4)؛ روی گوشی‌های جدید اندروید ۸+ استفاده نشود. در OTG FlashTool از فایل .zip و اسکریپت extendedcommand پشتیبانی می‌کند.",
                summaryEn = "Strictly for classic pre-2016 devices; uses extendedcommand & Flashable .zip.",
                officialDeviceUrl = "https://xdaforums.com/search/?q=$encModel+CWM+PhilZ",
                searchUrl = "https://xdaforums.com/search/?q=$encModel+CWM+PhilZ",
                flashPartitionHint = "recovery (TAR / .img)",
                recommendedScore = if (isLegacy) 88 else 30
            )
        )
        return list.sortedByDescending { it.recommendedScore }
    }

    /**
     * Recommends the best Custom ROMs ranked by actual device hardware specs
     * (32-bit vs 64-bit, RAM, Project Treble GSI fallback, OEM constraints).
     */
    fun recommendCustomRoms(profile: DeviceSpecProfile): List<CustomRomRecommendation> {
        val code = profile.codename.ifBlank { profile.model }.trim()
        val encCode = URLEncoder.encode(code, "UTF-8")
        val encModel = URLEncoder.encode("${profile.brand} ${profile.model} $code", "UTF-8")
        val lowerBrand = profile.brand.lowercase(Locale.US)
        val isXiaomi = lowerBrand.contains("xiaomi") || lowerBrand.contains("redmi") || lowerBrand.contains("poco")
        val isPixel = lowerBrand.contains("google") || lowerBrand.contains("pixel")
        val isHuawei = lowerBrand.contains("huawei") || lowerBrand.contains("honor")
        val isSamsung32Mtk = lowerBrand.contains("samsung") && !profile.is64Bit && profile.trebleSupported

        val results = mutableListOf<CustomRomRecommendation>()

        results.add(
            CustomRomRecommendation(
                id = "lineageos",
                name = "LineageOS",
                matchTierFa = if (isSamsung32Mtk) "نسخه GSI / غیررسمی" else "پیشنهاد اول — پایدارترین ⭐",
                matchTierEn = if (isSamsung32Mtk) "GSI / Unofficial" else "Top Pick — Most Stable ⭐",
                reasonFa = if (isSamsung32Mtk) {
                    "معماری این مدل 32-bit ART (armeabi-v7a) با پردازنده ${profile.socOrBoard} است؛ رام رسمی درخت اختصاصی کمتر منتشر می‌شود اما نسخه LineageOS Treble GSI بسیار روان و پایدار است."
                } else {
                    "بهترین تعادل بین مصرف باتری، امنیت، به‌روزرسانی ماهانه و سازگاری بالا برای ${profile.model} (RAM ${String.format(Locale.US, "%.0f", profile.ramGb)}GB)."
                },
                reasonEn = "Best battery, stability, and broad device support for ${profile.model} ($code).",
                flashMethodFa = "TWRP / OrangeFox / ADB Sideload",
                flashMethodEn = "TWRP / OrangeFox / ADB Sideload",
                officialUrl = "https://download.lineageos.org/devices/$encCode/builds",
                xdaSearchUrl = "https://xdaforums.com/search/?q=$encModel+LineageOS",
                score = if (isHuawei) 72 else 97
            )
        )

        results.add(
            CustomRomRecommendation(
                id = "crdroid",
                name = "crDroid Android",
                matchTierFa = if (!profile.is64Bit) "عالی برای سخت‌افزار سبک" else "بهترین امکانات و سرعت ⭐",
                matchTierEn = if (!profile.is64Bit) "Great for Older Hardware" else "Top Performance & Features ⭐",
                reasonFa = "بر پایه LineageOS با شخصی‌سازی فراوان، مدیریت بهینه رم (مناسب رم ${String.format(Locale.US, "%.0f", profile.ramGb)}GB) و نرخ فریم روان در بازی‌ها.",
                reasonEn = "LineageOS-based ROM packed with smooth customization & memory tuning.",
                flashMethodFa = "TWRP / OrangeFox (+ GApps)",
                flashMethodEn = "TWRP / OrangeFox (+ GApps)",
                officialUrl = "https://crdroid.net/dl.php",
                xdaSearchUrl = "https://xdaforums.com/search/?q=$encModel+crDroid",
                score = if (isHuawei) 68 else 95
            )
        )

        if (profile.is64Bit && profile.ramGb >= 3.5f) {
            results.add(
                CustomRomRecommendation(
                    id = "pixelos",
                    name = "PixelOS / Pixel Experience",
                    matchTierFa = "رابط کاربری کامل گوگل پیکسل",
                    matchTierEn = "Full Google Pixel UI",
                    reasonFa = "دارای سرویس‌های داخلی گوگل (بدون نیاز به فلش GApps جداگانه)؛ مناسب پردازنده‌های ۶۴ بیتی با رم ۴ گیگابایت به بالا.",
                    reasonEn = "Clean Pixel UI with built-in GApps; ideal for 64-bit devices with >= 4GB RAM.",
                    flashMethodFa = "OrangeFox / TWRP / ADB Sideload",
                    flashMethodEn = "OrangeFox / TWRP / ADB Sideload",
                    officialUrl = "https://pixelos.net/",
                    xdaSearchUrl = "https://xdaforums.com/search/?q=$encModel+PixelOS",
                    score = if (isXiaomi) 94 else 88
                )
            )
            results.add(
                CustomRomRecommendation(
                    id = "evox",
                    name = "Evolution X",
                    matchTierFa = "پیکسل + شخصی‌سازی حداکثری",
                    matchTierEn = "Pixel UI + Deep Tweaks",
                    reasonFa = "محبوب‌ترین رام برای گوشی‌های اسنپدراگون و پوکو/شیائومی با پشتیبانی از پچ‌های دوربین، گیمینگ و تم‌های پیشرفته.",
                    reasonEn = "Feature-rich Pixel-style ROM loved on Snapdragon & Xiaomi/POCO hardware.",
                    flashMethodFa = "OrangeFox / TWRP",
                    flashMethodEn = "OrangeFox / TWRP",
                    officialUrl = "https://evolution-x.org/",
                    xdaSearchUrl = "https://xdaforums.com/search/?q=$encModel+Evolution+X",
                    score = if (isXiaomi) 93 else 84
                )
            )
        }

        if (isPixel) {
            results.add(
                CustomRomRecommendation(
                    id = "grapheneos",
                    name = "GrapheneOS",
                    matchTierFa = "رتبه ۱ امنیت و حریم خصوصی (پیکسل) ⭐",
                    matchTierEn = "#1 Privacy & Security (Pixel Only) ⭐",
                    reasonFa = "مخصوص گوشی‌های Google Pixel با هاردنینگ کرنل، Sandboxed Google Play و امکان قفل مجدد بوت‌لودر پس از نصب.",
                    reasonEn = "Hardened privacy OS exclusive to Google Pixels with Verified Boot re-locking.",
                    flashMethodFa = "Fastboot (OTG Fastboot Tab)",
                    flashMethodEn = "Fastboot (OTG Fastboot Tab)",
                    officialUrl = "https://grapheneos.org/releases",
                    xdaSearchUrl = "https://xdaforums.com/search/?q=$encModel+GrapheneOS",
                    score = 99
                )
            )
        }

        if (isXiaomi) {
            results.add(
                CustomRomRecommendation(
                    id = "xiaomieu",
                    name = "Xiaomi.eu (MIUI / HyperOS Mod)",
                    matchTierFa = "بهترین رام بر پایه رام رسمی شیائومی ⭐",
                    matchTierEn = "Best Stock-Based Xiaomi ROM ⭐",
                    reasonFa = "رام رسمی چین شیائومی، بدون تبلیغات و برنامه‌های اضافی، همراه با امکانات کامل دوربین لایکا و سرویس گوگل.",
                    reasonEn = "Debloated China-base MIUI/HyperOS ROM with full Xiaomi camera & Google Services.",
                    flashMethodFa = "OrangeFox / TWRP / Fastboot Script",
                    flashMethodEn = "OrangeFox / TWRP / Fastboot Script",
                    officialUrl = "https://xiaomi.eu/community/",
                    xdaSearchUrl = "https://xdaforums.com/search/?q=$encModel+xiaomi.eu",
                    score = 96
                )
            )
        }

        if (profile.trebleSupported) {
            val gsiArch = when {
                !profile.is64Bit && profile.isAb -> "arm32_binder64-ab (bvN / bgN)"
                !profile.is64Bit -> "arm32_binder64-ab-vndklite (A137F / MT6768)"
                profile.isAb -> "arm64-ab (bvN / bgN)"
                else -> "arm64-ab / vndklite"
            }
            results.add(
                CustomRomRecommendation(
                    id = "treble_gsi",
                    name = "Project Treble GSI ($gsiArch)",
                    matchTierFa = if (isSamsung32Mtk || isHuawei) "بهترین راه‌حل واقعی برای این مدل ⭐" else "جایگزین همگانی Treble",
                    matchTierEn = if (isSamsung32Mtk || isHuawei) "Best Universal Option for This Phone ⭐" else "Universal Treble Fallback",
                    reasonFa = "چون این گوشی از Project Treble پشتیبانی می‌کند، حتی اگر کاستوم رام اختصاصی نداشته باشد می‌توان ایمیج سیستم عمومی (LineageOS GSI / EvolutionX GSI با معماری $gsiArch) را از طریق TWRP یا Fastbootd روی پارتیشن system فلش کرد.",
                    reasonEn = "Treble-enabled device: flash generic $gsiArch GSI (AndyYan LineageOS / phhusson) directly to system partition via TWRP or Fastbootd.",
                    flashMethodFa = "TWRP (Flash Image → System) یا Fastbootd",
                    flashMethodEn = "TWRP (Install Image → System) or Fastbootd",
                    officialUrl = "https://sourceforge.net/projects/andyyan-gsi/files/",
                    xdaSearchUrl = "https://xdaforums.com/search/?q=$encModel+GSI+Treble",
                    score = if (isSamsung32Mtk || isHuawei) 98 else 82
                )
            )
        }

        results.add(
            CustomRomRecommendation(
                id = "eos",
                name = "/e/OS (Murena De-Googled)",
                matchTierFa = "حذف کامل گوگل و سبک",
                matchTierEn = "De-Googled Privacy ROM",
                reasonFa = "رام بدون سرویس‌های سنگین گوگل با microG داخلی؛ عمر باتری عالی روی گوشی‌های میان‌رده و قدیمی.",
                reasonEn = "Google-free Android with microG, great battery life on mid-range & legacy models.",
                flashMethodFa = "TWRP / ADB Sideload",
                flashMethodEn = "TWRP / ADB Sideload",
                officialUrl = "https://doc.e.foundation/devices",
                xdaSearchUrl = "https://xdaforums.com/search/?q=$encModel+e%2FOS",
                score = if (profile.ramGb <= 3.5f) 89 else 79
            )
        )

        return results.sortedByDescending { it.score }
    }

    /**
     * Checks live official TWRP / OrangeFox / LineageOS / crDroid servers via public HTTP endpoints
     * (Zero API keys required; fails gracefully offline).
     */
    fun probeOnlineAvailability(codenameRaw: String): OnlineAvailabilityResult {
        val code = codenameRaw.trim().lowercase(Locale.US)
        if (code.isBlank()) {
            return OnlineAvailabilityResult(
                codename = "?",
                twrpOfficial = "کدنام خالی است",
                orangeFoxOfficial = "کدنام خالی است",
                lineageOfficial = "کدنام خالی است",
                crDroidOfficial = "کدنام خالی است"
            )
        }
        val enc = URLEncoder.encode(code, "UTF-8")

        val twrpStatus = runCatching {
            val conn = (URL("https://dl.twrp.me/$enc/").openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = 5000
                readTimeout = 5000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "OTGFlashTool/3.3")
            }
            val codeHttp = conn.responseCode
            conn.disconnect()
            if (codeHttp in 200..299) "رسمی موجود است ✅ (dl.twrp.me/$code)"
            else "نسخه رسمی یافت نشد (HTTP $codeHttp — جستجوی غیررسمی XDA)"
        }.getOrElse { "خطای اتصال (${it.message})" }

        val ofoxStatus = runCatching {
            val body = httpGetText("https://api.orangefox.download/v3/releases/?codename=$enc&limit=1")
            if (body != null) {
                val root = JSONObject(body)
                val data = root.optJSONArray("data")
                if (data != null && data.length() > 0) {
                    val item = data.getJSONObject(0)
                    val ver = item.optString("version", "")
                    val type = item.optString("type", "")
                    "رسمی موجود است ✅ ($ver · $type)"
                } else {
                    "نسخه رسمی برای $code ثبت نشده"
                }
            } else {
                "نسخه رسمی برای $code یافت نشد"
            }
        }.getOrElse { "عدم دسترسی (${it.message})" }

        val losStatus = runCatching {
            val body = httpGetText("https://download.lineageos.org/api/v2/devices/$enc/builds")
            if (body != null) {
                val arr = JSONArray(body)
                if (arr.length() > 0) {
                    val b = arr.getJSONObject(0)
                    val ver = b.optString("version", "")
                    val dt = b.optString("date", "")
                    "رسمی موجود است ✅ (LineageOS $ver · $dt)"
                } else {
                    "بیلد فعال رسمی در سرور نیست (Legacy یا Unofficial)"
                }
            } else {
                "نسخه رسمی برای $code یافت نشد"
            }
        }.getOrElse { "عدم دسترسی (${it.message})" }

        val crStatus = runCatching {
            val body15 = httpGetText("https://raw.githubusercontent.com/crdroidandroid/android_vendor_crDroidOTA/15.0/$enc.json")
            val body14 = body15 ?: httpGetText("https://raw.githubusercontent.com/crdroidandroid/android_vendor_crDroidOTA/14.0/$enc.json")
            if (body14 != null) {
                val obj = JSONObject(body14).optJSONArray("response")?.optJSONObject(0)
                val ver = obj?.optString("version", "").orEmpty()
                val maintainer = obj?.optString("maintainer", "").orEmpty()
                "رسمی موجود است ✅ (crDroid $ver · $maintainer)"
            } else {
                "نسخه رسمی برای $code یافت نشد (XDA Unofficial)"
            }
        }.getOrElse { "عدم دسترسی (${it.message})" }

        return OnlineAvailabilityResult(
            codename = code,
            twrpOfficial = twrpStatus,
            orangeFoxOfficial = ofoxStatus,
            lineageOfficial = losStatus,
            crDroidOfficial = crStatus
        )
    }

    private fun httpGetText(urlStr: String): String? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 5000
            readTimeout = 5000
            setRequestProperty("User-Agent", "OTGFlashTool/3.3")
            setRequestProperty("Accept", "application/json")
        }
        return try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun readSystemProp(propName: String): String {
        return runCatching {
            val cls = Class.forName("android.os.SystemProperties")
            val method = cls.getMethod("get", String::class.java, String::class.java)
            method.invoke(null, propName, "") as? String ?: ""
        }.getOrDefault("")
    }
}
