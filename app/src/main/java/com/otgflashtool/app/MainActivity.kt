package com.otgflashtool.app

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material.icons.filled.UsbOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.otgflashtool.app.i18n.AppLanguage
import com.otgflashtool.app.i18n.AppStrings
import com.otgflashtool.app.i18n.UiStrings
import com.otgflashtool.app.protocol.AdbProtocol
import com.otgflashtool.app.protocol.DownloadModeAbSlot
import com.otgflashtool.app.protocol.DownloadModeFlashOptions
import com.otgflashtool.app.protocol.DownloadModeProtocol
import com.otgflashtool.app.protocol.DownloadModeRebootMode
import com.otgflashtool.app.protocol.DownloadModeSlotInput
import com.otgflashtool.app.protocol.FastbootDeviceInfo
import com.otgflashtool.app.protocol.FastbootProtocol
import com.otgflashtool.app.protocol.HuaweiFastbootDeviceInfo
import com.otgflashtool.app.protocol.HuaweiHonorProtocol
import com.otgflashtool.app.protocol.HuaweiUpdatePartitionEntry
import com.otgflashtool.app.protocol.PitEntry
import com.otgflashtool.app.protocol.SamsungAtDeviceInfo
import com.otgflashtool.app.protocol.SamsungAtModemProtocol
import com.otgflashtool.app.protocol.ScannedPartitionItem
import com.otgflashtool.app.root.MultiFlashQueueItem
import com.otgflashtool.app.root.MultiFlashTargetMode
import com.otgflashtool.app.root.PostQueueRebootAction
import com.otgflashtool.app.root.QueueItemType
import com.otgflashtool.app.root.RootEngine
import com.otgflashtool.app.root.RootStatusInfo
import com.otgflashtool.app.service.FlashForegroundService
import com.otgflashtool.app.tools.CustomRomRecoveryEngine
import com.otgflashtool.app.tools.InAppBridgeAction
import com.otgflashtool.app.tools.OnlineAvailabilityResult
import com.otgflashtool.app.ui.RootAndToolkitTab
import com.otgflashtool.app.usb.DetectedProtocol
import com.otgflashtool.app.usb.NativeUsbCore
import com.otgflashtool.app.usb.UsbBinding
import com.otgflashtool.app.util.BugReportBuilder
import com.otgflashtool.app.util.DeviceSpecsCollector
import com.otgflashtool.app.util.SafTreeBrowser
import com.otgflashtool.app.util.SafTreeFileEntry
import com.otgflashtool.app.util.UpdateCheckResult
import com.otgflashtool.app.util.UpdateChecker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicInteger

private const val ACTION_USB_PERMISSION = "com.otgflashtool.app.USB_PERMISSION"
private const val PREFS_NAME = "otg_flashtool_prefs"
private const val KEY_DISCLAIMER_ACCEPTED = "disclaimer_accepted_v1"
private const val KEY_LANGUAGE = "app_language_code"
private const val KEY_LANGUAGE_CHOSEN = "app_language_chosen"
private const val KEY_AUTO_CHECK_UPDATES = "auto_check_updates"
private const val KEY_ROOT_OPT_IN = "root_opt_in_enabled_v1"
private const val KEY_NOTIF_PROMPTED = "notif_prompted_v1"
private const val KEY_LAST_CRASH_TRACE = "last_crash_trace_v1"
private const val GITHUB_REPO_URL = "https://github.com/MasterTeniment/otg-flasher"
private const val GITHUB_RELEASES_URL = "https://github.com/MasterTeniment/otg-flasher/releases"
private const val GITHUB_ISSUES_URL = "https://github.com/MasterTeniment/otg-flasher/issues/new"
private const val YOUTUBE_URL = "https://youtube.com/@teniment?si=7e8G_RFO-C4ffA--"
private const val INSTAGRAM_URL = "https://www.instagram.com/tenimenttech?fqnt=MXV6MzltMmZ6eWlyYw=="
private const val FACEBOOK_URL = "https://www.facebook.com/share/1A6BybCG6b/"
private const val TELEGRAM_URL = "https://t.me/TenimentApps"
private const val MAGISK_RELEASES_URL = "https://github.com/topjohnwu/Magisk/releases/latest"
private const val DEVELOPER_EMAIL = "masterteniment@gmail.com"
private const val APP_VERSION_LABEL = "v3.3.0"

data class PickedFile(
    val uri: Uri,
    val name: String,
    val size: Long,
    val enabled: Boolean = true
)

private data class FirmwareSlotMeta(
    val key: String,
    val accent: Color
)

private val FIRMWARE_SLOTS = listOf(
    FirmwareSlotMeta("BL", Color(0xFF60A5FA)),
    FirmwareSlotMeta("AP", Color(0xFF34D399)),
    FirmwareSlotMeta("CP", Color(0xFFFBBF24)),
    FirmwareSlotMeta("CSC", Color(0xFFC084FC)),
    FirmwareSlotMeta("UMS", Color(0xFFF472B6))
)

class MainActivity : ComponentActivity() {
    private var usbManager: UsbManager? = null
    private val logs = mutableStateListOf<String>()
    private val attachedDevices = mutableStateListOf<UsbDevice>()
    private var activeBinding by mutableStateOf<UsbBinding?>(null)
    private var activeAdb by mutableStateOf<AdbProtocol?>(null)
    private var activeDownloadMode by mutableStateOf<DownloadModeProtocol?>(null)
    private var activeFastboot by mutableStateOf<FastbootProtocol?>(null)
    private var activeAtModem by mutableStateOf<SamsungAtModemProtocol?>(null)
    private var samAtInfo by mutableStateOf<SamsungAtDeviceInfo?>(null)
    private var fastbootInfo by mutableStateOf<FastbootDeviceInfo?>(null)
    private var pitEntries by mutableStateOf<List<PitEntry>>(emptyList())
    private var statusMessage by mutableStateOf("")
    private var isStatusError by mutableStateOf(false)
    private var isBusy by mutableStateOf(false)
    @Volatile
    private var isConnectingUsb: Boolean = false
    @Volatile
    private var connectingDeviceId: Int = -1
    private val usbConnectEpoch = AtomicInteger(0)
    @Volatile
    private var operationCancelled: Boolean = false
    private var cancelRequestedUi by mutableStateOf(false)
    private var progressFraction by mutableFloatStateOf(0f)
    private var progressLabel by mutableStateOf("")
    private var hasUsbHostFeature by mutableStateOf(true)

    private var currentLanguage by mutableStateOf(AppLanguage.FA)
    private var showLanguagePickerDialog by mutableStateOf(false)
    private var showDisclaimerDialog by mutableStateOf(false)
    private var disclaimerAlreadyAccepted by mutableStateOf(false)
    private var wirelessHost by mutableStateOf(DownloadModeProtocol.DEFAULT_WIRELESS_HOST)
    private var wirelessPort by mutableStateOf(DownloadModeProtocol.DEFAULT_WIRELESS_PORT.toString())
    private val multiTargetStatuses = mutableStateMapOf<String, String>()
    private var adbModeState by mutableStateOf("")
    private var autoCheckUpdates by mutableStateOf(true)
    private var updateCheckResult by mutableStateOf<UpdateCheckResult?>(null)
    private var updateCheckError by mutableStateOf<String?>(null)
    private var isCheckingUpdate by mutableStateOf(false)
    private var showBugReportDialog by mutableStateOf(false)
    private var bugReportNote by mutableStateOf("")
    private var lastCrashTraceState by mutableStateOf<String?>(null)
    private var showCrashDialog by mutableStateOf(false)
    private var rootStatusState by mutableStateOf(RootStatusInfo())

    private val timeFormatLock = Any()
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private fun formatTimestamp(): String = synchronized(timeFormatLock) {
        timeFormat.format(Date())
    }

    private fun installCrashReporter() {
        val currentDefault = Thread.getDefaultUncaughtExceptionHandler()
        if (currentDefault is CrashSavingExceptionHandler) return
        Thread.setDefaultUncaughtExceptionHandler(
            CrashSavingExceptionHandler(applicationContext, currentDefault)
        )
    }

    private class CrashSavingExceptionHandler(
        private val appContext: Context,
        private val previousHandler: Thread.UncaughtExceptionHandler?
    ) : Thread.UncaughtExceptionHandler {
        override fun uncaughtException(thread: Thread, throwable: Throwable) {
            runCatching {
                val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val hostSpecs = DeviceSpecsCollector.collectHostSpecs(appContext)
                val report = buildString {
                    appendLine("Version: $APP_VERSION_LABEL")
                    appendLine("Time: $ts · Thread: ${thread.name}")
                    hostSpecs.forEach { appendLine(it) }
                    appendLine()
                    appendLine(throwable.stackTraceToString().take(8000))
                }
                appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_LAST_CRASH_TRACE, report)
                    .commit()
            }
            previousHandler?.uncaughtException(thread, throwable)
        }
    }

    private fun strings(): UiStrings = AppStrings.of(currentLanguage)

    private fun resetOperationCancellation() {
        operationCancelled = false
        cancelRequestedUi = false
    }

    private fun requestOperationCancellation() {
        operationCancelled = true
        cancelRequestedUi = true
        progressLabel = strings().cancellingLabel
        addLog("درخواست لغو ایمن عملیات توسط کاربر ثبت شد...")
    }

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                ACTION_USB_PERMISSION -> {
                    val device = extractUsbDevice(intent)
                    val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                    if (granted && device != null) {
                        addLog("USB Host permission granted: ${NativeUsbCore.describeDevice(device)}")
                        connectToDevice(device)
                    } else {
                        addLog("USB permission denied by user.")
                        isStatusError = true
                        statusMessage = strings().usbPermDenied
                    }
                }

                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    val device = extractUsbDevice(intent)
                    refreshUsbDevices()
                    if (device != null) {
                        val alreadyBound = activeBinding?.device?.deviceId == device.deviceId
                        val alreadyConnecting = isConnectingUsb && connectingDeviceId == device.deviceId
                        if (alreadyBound || alreadyConnecting) {
                            addLog("External USB device attached (session already active): ${NativeUsbCore.describeDevice(device)}")
                        } else {
                            val desc = NativeUsbCore.describeDevice(device)
                            val proto = NativeUsbCore.detectProtocol(device)
                            addLog("External USB device attached: $desc [$proto]")
                            if (proto == DetectedProtocol.USB_MASS_STORAGE) {
                                addLog("فلش مموری USB شناسایی شد ($desc) — کابل OTG سالم است ✅ (درایور سیستمی usb-storage برای دسترسی SAF فعال نگه داشته شد)")
                                if (activeBinding == null && activeDownloadMode == null) {
                                    isStatusError = false
                                    statusMessage = strings().usbMassStorageStatus(desc)
                                }
                            } else {
                                requestPermissionAndConnect(device)
                            }
                        }
                    }
                }

                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    val device = extractUsbDevice(intent)
                    val matchedActive = device != null && activeBinding?.device?.deviceId == device.deviceId
                    val matchedPending = device != null && isConnectingUsb && connectingDeviceId == device.deviceId
                    if (matchedActive || matchedPending) {
                        operationCancelled = true
                        disconnectActive(asyncClose = true)
                        addLog("USB cable disconnected.")
                    }
                    refreshUsbDevices()
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        installCrashReporter()
        super.onCreate(savedInstanceState)
        runCatching { window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
        usbManager = runCatching { getSystemService(Context.USB_SERVICE) as? UsbManager }.getOrNull()
        hasUsbHostFeature = runCatching {
            packageManager.hasSystemFeature(PackageManager.FEATURE_USB_HOST)
        }.getOrDefault(false)

        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        currentLanguage = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, "fa"))
        val langChosen = prefs.getBoolean(KEY_LANGUAGE_CHOSEN, false)
        disclaimerAlreadyAccepted = prefs.getBoolean(KEY_DISCLAIMER_ACCEPTED, false)
        autoCheckUpdates = prefs.getBoolean(KEY_AUTO_CHECK_UPDATES, true)
        val savedRootOptIn = prefs.getBoolean(KEY_ROOT_OPT_IN, false)
        // Strictly opt-in: NEVER run `su` on launch; only mirror stored preference toggle state.
        rootStatusState = RootStatusInfo(optInEnabled = savedRootOptIn, checked = false, isGranted = false)
        val savedCrashTrace = prefs.getString(KEY_LAST_CRASH_TRACE, null)?.takeIf { it.isNotBlank() }
        if (savedCrashTrace != null) {
            lastCrashTraceState = savedCrashTrace
            showCrashDialog = true
        }

        // First launch order: 1) Ask Language (FA / EN) -> 2) Show Safety Disclaimer in chosen language
        if (!langChosen) {
            showLanguagePickerDialog = true
            showDisclaimerDialog = false
        } else {
            showLanguagePickerDialog = false
            showDisclaimerDialog = !disclaimerAlreadyAccepted
        }

        statusMessage = strings().usbReadyDefault

        val filter = IntentFilter().apply {
            addAction(ACTION_USB_PERMISSION)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        val registered = runCatching {
            ContextCompat.registerReceiver(this, usbReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        }.isSuccess
        if (!registered) {
            runCatching {
                ContextCompat.registerReceiver(this, usbReceiver, filter, ContextCompat.RECEIVER_EXPORTED)
            }.onFailure { err ->
                addLog("Warning: USB receiver registration fallback failed (${err.message}).")
            }
        }

        if (savedCrashTrace != null) {
            addLog("⚠️ گزارش خطای اجرای قبلی بازیابی شد (در پنجره بازیابی قابل کپی و ارسال است).")
        }
        addLog("OTG FlashTool $APP_VERSION_LABEL ready (USB Host API · SAF · ForegroundService · Loke v2/v3 · ADB/Fastboot).")
        DeviceSpecsCollector.collectHostSpecs(this, hasUsbHostFeature).forEach { specLine ->
            addLog("Spec | $specLine")
        }
        refreshUsbDevices()

        extractUsbDevice(intent)?.let { attached ->
            requestPermissionAndConnect(attached)
        }

        val scheme = darkColorScheme(
            primary = Color(0xFF3B82F6),
            onPrimary = Color.White,
            secondary = Color(0xFF10B981),
            background = Color(0xFF090D16),
            surface = Color(0xFF111827),
            surfaceVariant = Color(0xFF1E293B),
            onBackground = Color(0xFFF1F5F9),
            onSurface = Color(0xFFF1F5F9),
            error = Color(0xFFEF4444)
        )

        setContent {
            val dir = if (currentLanguage == AppLanguage.FA) LayoutDirection.Rtl else LayoutDirection.Ltr
            MaterialTheme(colorScheme = scheme) {
                CompositionLocalProvider(LocalLayoutDirection provides dir) {
                    OtgFlashToolApp(s = AppStrings.of(currentLanguage))
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        refreshUsbDevices()
        val device = extractUsbDevice(intent)
        if (device != null) {
            val alreadyBound = activeBinding?.device?.deviceId == device.deviceId
            val alreadyConnecting = isConnectingUsb && connectingDeviceId == device.deviceId
            if (!alreadyBound && !alreadyConnecting) {
                requestPermissionAndConnect(device)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshUsbDevices()
    }

    override fun onDestroy() {
        super.onDestroy()
        FlashForegroundService.stop(this)
        try {
            unregisterReceiver(usbReceiver)
        } catch (_: Exception) {
        }
        disconnectActive(asyncClose = false)
    }

    private fun setAppLanguage(lang: AppLanguage, markInitialChosen: Boolean = true) {
        currentLanguage = lang
        val editor = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        editor.putString(KEY_LANGUAGE, lang.code)
        if (markInitialChosen) {
            editor.putBoolean(KEY_LANGUAGE_CHOSEN, true)
        }
        editor.apply()
        if (activeBinding == null && activeDownloadMode == null) {
            refreshUsbDevices()
        }
    }

    private fun openExternalUrl(url: String) {
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    private fun openEmailSupport() {
        runCatching {
            startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$DEVELOPER_EMAIL")))
        }
    }

    private fun persistAutoCheckUpdates(enabled: Boolean) {
        autoCheckUpdates = enabled
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_CHECK_UPDATES, enabled)
            .apply()
    }

    private fun toggleRootOptIn(enabled: Boolean) {
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ROOT_OPT_IN, enabled)
            .apply()
        if (!enabled) {
            rootStatusState = RootStatusInfo(optInEnabled = false, checked = false, isGranted = false)
            addLog("دسترسی اختیاری روت غیرفعال شد.")
        } else {
            rootStatusState = rootStatusState.copy(optInEnabled = true, checked = false, errorDetail = "")
            addLog("دسترسی اختیاری روت فعال شد؛ بررسی مجوز su...")
            probeRootAccessAsync()
        }
    }

    private fun probeRootAccessAsync() {
        if (!rootStatusState.optInEnabled) return
        Thread {
            val probed = RootEngine.probeRootStatus(true) { msg -> addLog(msg) }
            runOnUiThread {
                rootStatusState = probed
                if (probed.isGranted) {
                    isStatusError = false
                    statusMessage = "Root ${probed.suManager} (${probed.suVersion}) فعال شد ✅"
                } else {
                    isStatusError = true
                    statusMessage = probed.errorDetail.ifBlank { "مجوز Root تایید نشد" }
                }
            }
        }.start()
    }

    private fun runUpdateCheck(quiet: Boolean = false) {
        if (isCheckingUpdate) return
        isCheckingUpdate = true
        if (!quiet) {
            updateCheckError = null
        }
        Thread {
            try {
                val res = UpdateChecker.checkLatestRelease(APP_VERSION_LABEL)
                runOnUiThread {
                    updateCheckResult = res
                    updateCheckError = null
                    if (!quiet) {
                        addLog("Update check: current=${res.currentVersion}, latest=${res.latestTag}, updateAvailable=${res.isUpdateAvailable}")
                    }
                }
            } catch (t: Throwable) {
                val msg = t.message ?: t::class.java.simpleName
                runOnUiThread {
                    if (!quiet) {
                        updateCheckError = msg
                        addLog("Update check failed: $msg")
                    }
                }
            } finally {
                runOnUiThread { isCheckingUpdate = false }
            }
        }.start()
    }

    private fun collectTargetSpecs(): List<String> {
        val lines = mutableListOf<String>()
        activeBinding?.let { b ->
            lines.add("Active USB Session: ${b.protocol} · Driver=${b.driverProfile.driverLabel} (${b.driverProfile.vendorName} · ${NativeUsbCore.describeDevice(b.device)})")
        }
        activeDownloadMode?.let { dl ->
            val transport = if (dl.isWireless) "Wi-Fi TCP Wireless" else "USB OTG"
            lines.add("Download Mode: $transport · PIT entries=${pitEntries.size}")
        }
        activeAdb?.let { adb ->
            lines.add("ADB Mode: ${adbModeState.ifBlank { adb.adbMode }} · Banner=${adb.banner.ifBlank { "none" }}")
        }
        fastbootInfo?.let { fb ->
            lines.add(
                "Fastboot Target: product=${fb.product.ifBlank { "?" }}, slot=${fb.currentSlot.ifBlank { "?" }}, " +
                    "fastbootd=${fb.isUserspace.ifBlank { "?" }}, unlocked=${fb.unlocked.ifBlank { "?" }}, " +
                    "bootloader=${fb.bootloaderVersion.ifBlank { "?" }}"
            )
        }
        samAtInfo?.let { sam ->
            lines.add(
                "Samsung AT Target: model=${sam.model.ifBlank { "?" }}, pda=${sam.pdaVersion.ifBlank { "?" }}, " +
                    "csc=${sam.cscCode.ifBlank { "?" }}, preconfg=${sam.currentPreconfg.ifBlank { "?" }}"
            )
        }
        if (attachedDevices.isNotEmpty()) {
            attachedDevices.forEachIndexed { idx, dev ->
                val proto = NativeUsbCore.detectProtocol(dev)
                val driver = NativeUsbCore.describeDriver(dev)
                val mfg = runCatching { dev.manufacturerName.orEmpty() }.getOrDefault("")
                val prod = runCatching { dev.productName.orEmpty() }.getOrDefault("")
                val cfgCount = runCatching { dev.configurationCount }.getOrDefault(1)
                lines.add(
                    "USB[$idx]: ${NativeUsbCore.describeDevice(dev)} (mfg=$mfg, prod=$prod, " +
                        "ifaces=${dev.interfaceCount}, cfgs=$cfgCount, proto=$proto, driver=${driver.driverLabel})"
                )
            }
        }
        return lines
    }

    private fun buildAutoSpecsPreview(): String = buildString {
        appendLine("[Host Phone]")
        DeviceSpecsCollector.collectHostSpecs(this@MainActivity, hasUsbHostFeature).forEach { appendLine(it) }
        val targetLines = collectTargetSpecs()
        appendLine()
        appendLine("[Target / USB OTG]")
        if (targetLines.isEmpty()) {
            appendLine("No target USB device attached right now")
        } else {
            targetLines.forEach { appendLine(it) }
        }
    }.trimEnd()

    private fun buildDiagnosticReport(userNote: String): String {
        val attachedSummary = attachedDevices.map { dev ->
            val proto = NativeUsbCore.detectProtocol(dev)
            val driver = NativeUsbCore.describeDriver(dev)
            "${NativeUsbCore.describeDevice(dev)} [$proto · ${driver.driverLabel}]"
        }
        return BugReportBuilder.buildReport(
            appVersion = APP_VERSION_LABEL,
            hostSpecs = DeviceSpecsCollector.collectHostSpecs(this, hasUsbHostFeature),
            targetSpecs = collectTargetSpecs(),
            attachedSummary = attachedSummary,
            userNote = userNote,
            logs = logs.toList(),
            lastCrashTrace = lastCrashTraceState.orEmpty()
        )
    }

    private fun copyTextToClipboard(label: String, text: String, toastMessage: String) {
        runCatching {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            cm?.setPrimaryClip(ClipData.newPlainText(label, text))
        }
        statusMessage = toastMessage
        addLog(toastMessage)
    }

    private fun sendBugReportEmail(reportText: String) {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$DEVELOPER_EMAIL")
            putExtra(Intent.EXTRA_SUBJECT, "OTG FlashTool $APP_VERSION_LABEL Bug Report")
            putExtra(Intent.EXTRA_TEXT, reportText)
        }
        val launched = runCatching { startActivity(intent) }.isSuccess
        if (!launched) {
            copyTextToClipboard("OTG FlashTool Bug Report", reportText, strings().bugReportCopiedMsg)
        }
    }

    private fun extractUsbDevice(intent: Intent?): UsbDevice? {
        if (intent == null) return null
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
            }
        }.getOrNull()
    }

    private fun addLog(message: String) {
        val ts = formatTimestamp()
        runOnUiThread {
            if (isDestroyed) return@runOnUiThread
            logs.add(0, "[$ts] $message")
            if (logs.size > 350) {
                logs.removeAt(logs.lastIndex)
            }
        }
    }

    private fun refreshUsbDevices() {
        val list = NativeUsbCore.listAttachedDevices(usbManager)
        val ui = strings()
        runOnUiThread {
            if (isDestroyed) return@runOnUiThread
            attachedDevices.clear()
            attachedDevices.addAll(list)
            val hasActive = activeBinding != null || activeDownloadMode != null
            if (list.isEmpty() && !hasActive) {
                statusMessage = if (hasUsbHostFeature && usbManager != null) ui.usbNoDevice else ui.usbNoHostWarning
            } else if (!hasActive) {
                val allStorage = list.all { NativeUsbCore.detectProtocol(it) == DetectedProtocol.USB_MASS_STORAGE }
                if (allStorage) {
                    isStatusError = false
                    statusMessage = ui.usbMassStorageStatus(NativeUsbCore.describeDevice(list.first()))
                } else {
                    statusMessage = ui.usbDevicesFound(list.size)
                }
            }
        }
    }

    private fun usbConnectPriority(device: UsbDevice): Int = when (NativeUsbCore.detectProtocol(device)) {
        DetectedProtocol.DOWNLOAD_MODE -> 0
        DetectedProtocol.FASTBOOT -> 1
        DetectedProtocol.ADB -> 2
        DetectedProtocol.SAMSUNG_AT_MODEM -> 3
        DetectedProtocol.EDL_9008 -> 4
        DetectedProtocol.MTK_BROM -> 5
        DetectedProtocol.MTP_ONLY -> 6
        DetectedProtocol.USB_MASS_STORAGE -> 7
        DetectedProtocol.UNKNOWN -> 8
    }

    private fun requestPermissionAndConnect(device: UsbDevice) {
        val mgr = usbManager ?: run {
            isStatusError = true
            statusMessage = strings().usbNoHostWarning
            addLog("USB Host service is unavailable on this device.")
            return
        }
        if (NativeUsbCore.detectProtocol(device) == DetectedProtocol.USB_MASS_STORAGE) {
            val desc = NativeUsbCore.describeDevice(device)
            addLog("فلش مموری USB شناسایی شد ($desc) — برای خواندن فایل‌های فلش بدون قطع شدن درایور usb-storage از مرورگر SAF استفاده کنید.")
            isStatusError = false
            statusMessage = strings().usbMassStorageStatus(desc)
            return
        }
        val alreadyPermitted = runCatching { mgr.hasPermission(device) }.getOrDefault(false)
        if (alreadyPermitted) {
            connectToDevice(device)
        } else {
            addLog("Requesting USB Host permission for ${NativeUsbCore.describeDevice(device)}...")
            runCatching {
                val explicitIntent = Intent(ACTION_USB_PERMISSION).setPackage(packageName)
                val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                } else {
                    PendingIntent.FLAG_UPDATE_CURRENT
                }
                val pendingIntent = PendingIntent.getBroadcast(this, device.deviceId, explicitIntent, flags)
                mgr.requestPermission(device, pendingIntent)
            }.onFailure { err ->
                val msg = err.message ?: err::class.java.simpleName
                addLog("USB permission request failed: $msg")
                isStatusError = true
                statusMessage = msg
            }
        }
    }

    private fun disconnectActive(asyncClose: Boolean = false) {
        usbConnectEpoch.incrementAndGet()
        isConnectingUsb = false
        connectingDeviceId = -1
        val prevDl = activeDownloadMode
        val prevBinding = activeBinding
        if (asyncClose || prevDl?.isWireless == true) {
            Thread {
                runCatching { prevDl?.closeTransport() }
                runCatching { prevBinding?.close() }
            }.start()
        } else {
            runCatching { prevDl?.closeTransport() }
            runCatching { prevBinding?.close() }
        }
        activeBinding = null
        activeDownloadMode = null
        activeFastboot = null
        activeAdb = null
        activeAtModem = null
        samAtInfo = null
        fastbootInfo = null
        adbModeState = ""
        pitEntries = emptyList()
        progressFraction = 0f
        progressLabel = ""
        isStatusError = false
        statusMessage = strings().usbDisconnectedMsg
    }

    private fun connectWirelessDownloadMode(host: String, portStr: String, enhancedSpeed: Boolean) {
        if (isBusy) return
        val epoch = usbConnectEpoch.incrementAndGet()
        val cleanHost = host.trim().ifBlank { DownloadModeProtocol.DEFAULT_WIRELESS_HOST }
        val port = portStr.trim().toIntOrNull()?.takeIf { it in 1..65535 }
            ?: DownloadModeProtocol.DEFAULT_WIRELESS_PORT
        isBusy = true
        isStatusError = false
        progressFraction = 0.25f
        progressLabel = strings().wirelessConnectingMsg
        statusMessage = strings().wirelessConnectingMsg

        val prevDl = activeDownloadMode
        val prevBinding = activeBinding
        activeBinding = null
        activeDownloadMode = null
        activeFastboot = null
        activeAdb = null
        activeAtModem = null
        samAtInfo = null
        fastbootInfo = null
        adbModeState = ""
        pitEntries = emptyList()

        Thread {
            var dl: DownloadModeProtocol? = null
            var promoted = false
            try {
                runCatching { prevDl?.closeTransport() }
                runCatching { prevBinding?.close() }
                addLog("اتصال بی‌سیم (NetOdin TCP) به $cleanHost:$port...")
                dl = DownloadModeProtocol.connectWireless(cleanHost, port)
                dl.ensureHandshake({ addLog(it) }, enhancedSpeed = enhancedSpeed)
                val dumpedPit = runCatching { dl.dumpPit { addLog(it) } }.getOrElse { emptyList() }
                runCatching { dl.endSessionOnly { addLog(it) } }
                if (usbConnectEpoch.get() != epoch) {
                    dl.closeTransport()
                    return@Thread
                }
                promoted = true
                val endpoint = "$cleanHost:$port"
                runOnUiThread {
                    if (usbConnectEpoch.get() == epoch) {
                        activeDownloadMode = dl
                        pitEntries = dumpedPit
                        isStatusError = false
                        statusMessage = strings().wirelessConnectedMsg(endpoint)
                    } else {
                        Thread { runCatching { dl.closeTransport() } }.start()
                    }
                }
            } catch (t: Throwable) {
                if (!promoted) dl?.closeTransport()
                if (usbConnectEpoch.get() == epoch) {
                    val msg = t.message ?: t::class.java.simpleName
                    addLog("Wireless connection error: $msg")
                    runOnUiThread {
                        if (usbConnectEpoch.get() == epoch) {
                            isStatusError = true
                            statusMessage = msg
                        }
                    }
                }
            } finally {
                runOnUiThread {
                    if (usbConnectEpoch.get() == epoch) {
                        isBusy = false
                        progressFraction = 0f
                        progressLabel = ""
                    }
                }
            }
        }.start()
    }

    private fun connectToDevice(device: UsbDevice) {
        if (isConnectingUsb && connectingDeviceId == device.deviceId) return
        if (isBusy && !isConnectingUsb && !operationCancelled && activeBinding != null) return

        val epoch = usbConnectEpoch.incrementAndGet()
        isConnectingUsb = true
        connectingDeviceId = device.deviceId
        operationCancelled = false
        cancelRequestedUi = false
        isBusy = true
        isStatusError = false
        progressFraction = 0.15f
        progressLabel = "1/3 · ${strings().usbConnecting}"
        statusMessage = strings().usbConnecting

        val prevDl = activeDownloadMode
        val prevBinding = activeBinding
        activeBinding = null
        activeDownloadMode = null
        activeFastboot = null
        activeAdb = null
        activeAtModem = null
        samAtInfo = null
        fastbootInfo = null
        adbModeState = ""
        pitEntries = emptyList()

        Thread {
            var pendingBinding: UsbBinding? = null
            var promoted = false
            try {
                // Close any previous binding silently on worker thread without overwriting statusMessage
                runCatching { prevDl?.closeTransport() }
                runCatching { prevBinding?.close() }
                if (usbConnectEpoch.get() != epoch) return@Thread

                val mgr = usbManager ?: throw IllegalStateException("Android USB Host service unavailable.")
                val targetDevice = mgr.deviceList?.values?.firstOrNull { it.deviceId == device.deviceId } ?: device
                val binding = NativeUsbCore.bindDevice(mgr, targetDevice) { addLog(it) }
                pendingBinding = binding
                if (usbConnectEpoch.get() != epoch) {
                    binding.close()
                    return@Thread
                }

                when (binding.protocol) {
                    DetectedProtocol.DOWNLOAD_MODE -> {
                        val downloader = DownloadModeProtocol(binding)
                        addLog("پورت Download Mode آماده شد (همانند Odin کامپیوتر: Handshake هنگام «شروع فلش» یا «خواندن PIT» انجام می‌شود تا قطع‌ووصل کابل نشست را قفل نکند).")
                        promoted = true
                        runOnUiThread {
                            if (usbConnectEpoch.get() == epoch) {
                                activeBinding = binding
                                activeDownloadMode = downloader
                                pitEntries = emptyList()
                                statusMessage = "Download Mode آماده (Added!) — ${NativeUsbCore.describeDevice(device)}"
                            } else {
                                Thread { runCatching { binding.close() } }.start()
                            }
                        }
                    }

                    DetectedProtocol.SAMSUNG_AT_MODEM -> {
                        runOnUiThread {
                            if (usbConnectEpoch.get() == epoch) {
                                progressFraction = 0.60f
                                progressLabel = "2/2 · Samsung AT Modem..."
                            }
                        }
                        val modem = SamsungAtModemProtocol(binding)
                        val info = runCatching { modem.probeDeviceInfo { addLog(it) } }.getOrNull()
                        if (usbConnectEpoch.get() != epoch) {
                            binding.close()
                            return@Thread
                        }
                        promoted = true
                        val summary = listOfNotNull(
                            info?.model?.takeIf { it.isNotBlank() },
                            info?.cscCode?.takeIf { it.isNotBlank() }?.let { "CSC=$it" }
                        ).joinToString(" · ")
                        runOnUiThread {
                            if (usbConnectEpoch.get() == epoch) {
                                activeBinding = binding
                                activeAtModem = modem
                                samAtInfo = info
                                statusMessage = "Samsung AT Modem — ${summary.ifBlank { NativeUsbCore.describeDevice(device) }}"
                            } else {
                                Thread { runCatching { binding.close() } }.start()
                            }
                        }
                    }

                    DetectedProtocol.ADB -> {
                        runOnUiThread {
                            if (usbConnectEpoch.get() == epoch) {
                                progressFraction = 0.60f
                                progressLabel = "2/2 · ADB Auth..."
                            }
                        }
                        val adb = AdbProtocol(binding, filesDir)
                        val banner = adb.connectAndAuth { addLog(it) }
                        if (usbConnectEpoch.get() != epoch) {
                            binding.close()
                            return@Thread
                        }
                        val companionModem = if (binding.supportsSamsungAtModem && !adb.adbMode.equals("sideload", ignoreCase = true)) {
                            SamsungAtModemProtocol(binding)
                        } else {
                            null
                        }
                        promoted = true
                        runOnUiThread {
                            if (usbConnectEpoch.get() == epoch) {
                                activeBinding = binding
                                activeAdb = adb
                                activeAtModem = companionModem
                                adbModeState = adb.adbMode
                                statusMessage = "ADB (${adb.adbMode}) — ${banner.ifBlank { NativeUsbCore.describeDevice(device) }}"
                            } else {
                                Thread { runCatching { binding.close() } }.start()
                            }
                        }
                    }

                    DetectedProtocol.FASTBOOT -> {
                        runOnUiThread {
                            if (usbConnectEpoch.get() == epoch) {
                                progressFraction = 0.60f
                                progressLabel = "2/2 · Fastboot..."
                            }
                        }
                        val fb = FastbootProtocol(binding)
                        val info = runCatching { fb.inspectVariables { addLog(it) } }.getOrNull()
                        if (usbConnectEpoch.get() != epoch) {
                            binding.close()
                            return@Thread
                        }
                        val prod = info?.product?.ifBlank { "" } ?: ""
                        addLog("Fastboot ready (product=${prod.ifBlank { "unknown" }}).")
                        promoted = true
                        runOnUiThread {
                            if (usbConnectEpoch.get() == epoch) {
                                activeBinding = binding
                                activeFastboot = fb
                                fastbootInfo = info
                                statusMessage = "Fastboot — ${prod.ifBlank { NativeUsbCore.describeDevice(device) }}"
                            } else {
                                Thread { runCatching { binding.close() } }.start()
                            }
                        }
                    }

                    else -> {
                        binding.close()
                        throw IllegalStateException("No flashable protocol (Download Mode / ADB / Fastboot / Samsung AT) found on device.")
                    }
                }
            } catch (t: Throwable) {
                if (!promoted) {
                    runCatching { pendingBinding?.close() }
                }
                if (usbConnectEpoch.get() == epoch) {
                    val msg = t.message ?: t::class.java.simpleName
                    addLog("Connection error: $msg")
                    runOnUiThread {
                        if (usbConnectEpoch.get() == epoch) {
                            isStatusError = true
                            statusMessage = msg
                        }
                    }
                }
            } finally {
                if (usbConnectEpoch.get() == epoch) {
                    isConnectingUsb = false
                    connectingDeviceId = -1
                }
                runOnUiThread {
                    if (usbConnectEpoch.get() == epoch) {
                        isBusy = false
                        progressFraction = 0f
                        progressLabel = ""
                    }
                }
            }
        }.start()
    }

    private fun resolvePickedFile(uri: Uri): PickedFile {
        runCatching {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        var name = "firmware.bin"
        var size = -1L
        contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) name = cursor.getString(nameIdx) ?: name
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
            }
        }
        if (size <= 0L) {
            size = runCatching {
                contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
            }.getOrDefault(0L)
        }
        if (size <= 0L) {
            size = runCatching {
                contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: 0L
            }.getOrDefault(0L)
        }
        return PickedFile(uri = uri, name = name, size = maxOf(0L, size), enabled = true)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun OtgFlashToolApp(s: UiStrings) {
        val scope = rememberCoroutineScope()
        var selectedTab by remember { mutableIntStateOf(0) }

        val slotFiles = remember { mutableStateMapOf<String, PickedFile>() }
        var pickingSlotKey by remember { mutableStateOf("AP") }
        var postFlashRebootMode by remember { mutableStateOf(DownloadModeRebootMode.REBOOT) }
        var verifyMd5 by remember { mutableStateOf(true) }
        var enhancedSpeed by remember { mutableStateOf(true) }
        var autoRepartitionCsc by remember { mutableStateOf(false) }
        var eraseUserdata by remember { mutableStateOf(false) }
        var tflashMode by remember { mutableStateOf(false) }
        var repartitionMode by remember { mutableStateOf(false) }
        var selectedAbSlot by remember { mutableStateOf(DownloadModeAbSlot.AUTO) }
        var customPitFile by remember { mutableStateOf<PickedFile?>(null) }
        var scannedPartitions by remember { mutableStateOf<List<ScannedPartitionItem>>(emptyList()) }
        val excludedPartitionKeys = remember { mutableStateMapOf<String, Boolean>() }
        var showDangerousFlashConfirm by remember { mutableStateOf(false) }
        var pendingMultiTargetFlash by remember { mutableStateOf(false) }

        var fastbootFile by remember { mutableStateOf<PickedFile?>(null) }
        var fastbootPartition by remember { mutableStateOf("boot") }
        var adbCommand by remember { mutableStateOf("getprop ro.product.model") }
        var adbOutput by remember { mutableStateOf("") }
        var sideloadZipFile by remember { mutableStateOf<PickedFile?>(null) }
        var recoveryZipFile by remember { mutableStateOf<PickedFile?>(null) }
        var recoveryRestoreFile by remember { mutableStateOf<PickedFile?>(null) }
        var adbPushFile by remember { mutableStateOf<PickedFile?>(null) }
        var adbPushRemotePath by remember { mutableStateOf("/sdcard/Download/") }
        var pendingApkToZipSource by remember { mutableStateOf<PickedFile?>(null) }
        var samCscInput by remember { mutableStateOf("XSG") }
        var showSafBrowserDialog by remember { mutableStateOf(false) }
        var safBrowserEntries by remember { mutableStateOf<List<SafTreeFileEntry>>(emptyList()) }

        // Root + Flashify Multi-File Queue + Custom Recovery/ROM Finder + Huawei/Honor states
        val queueItems = remember { mutableStateListOf<MultiFlashQueueItem>() }
        var queueTargetMode by remember { mutableStateOf(MultiFlashTargetMode.HOST_ROOTED) }
        var queueBackupBeforeFlash by remember { mutableStateOf(true) }
        var queueWipeCacheAfterZips by remember { mutableStateOf(true) }
        var queuePostReboot by remember { mutableStateOf(PostQueueRebootAction.NONE) }

        val hostSpecProfile = remember { CustomRomRecoveryEngine.detectHostProfile(this@MainActivity) }
        var onlineCheckResult by remember { mutableStateOf<OnlineAvailabilityResult?>(null) }
        var isCheckingOnlineAvail by remember { mutableStateOf(false) }

        var huaweiFbInfo by remember { mutableStateOf<HuaweiFastbootDeviceInfo?>(null) }
        var huaweiUpdateUri by remember { mutableStateOf<Uri?>(null) }
        var huaweiUpdateFileName by remember { mutableStateOf("") }
        var huaweiUpdateEntries by remember { mutableStateOf<List<HuaweiUpdatePartitionEntry>>(emptyList()) }
        var pendingHuaweiExtractEntry by remember { mutableStateOf<HuaweiUpdatePartitionEntry?>(null) }

        val notifPermissionLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) addLog("Foreground notification permission granted.")
        }

        LaunchedEffect(disclaimerAlreadyAccepted) {
            if (disclaimerAlreadyAccepted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                val alreadyPrompted = prefs.getBoolean(KEY_NOTIF_PROMPTED, false)
                val perm = ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS)
                if (!alreadyPrompted && perm != PackageManager.PERMISSION_GRANTED) {
                    prefs.edit().putBoolean(KEY_NOTIF_PROMPTED, true).apply()
                    kotlinx.coroutines.delay(350)
                    runCatching { notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                }
            }
        }

        LaunchedEffect(autoCheckUpdates) {
            if (autoCheckUpdates && updateCheckResult == null && !isCheckingUpdate) {
                runUpdateCheck(quiet = true)
            }
        }

        val slotPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val picked = resolvePickedFile(uri)
                slotFiles[pickingSlotKey] = picked
                scannedPartitions = emptyList()
                excludedPartitionKeys.clear()
                addLog("Slot $pickingSlotKey selected via SAF: ${picked.name} (${formatBytes(picked.size)})")
            }
        }

        val pitPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val picked = resolvePickedFile(uri)
                customPitFile = picked
                repartitionMode = true
                addLog("Custom PIT file selected: ${picked.name} (${formatBytes(picked.size)})")
            }
        }

        val fastbootPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                fastbootFile = resolvePickedFile(uri)
                addLog("Fastboot image selected: ${fastbootFile?.name} (${formatBytes(fastbootFile?.size ?: 0L)})")
            }
        }

        val sideloadZipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val picked = resolvePickedFile(uri)
                sideloadZipFile = picked
                addLog("ADB Sideload ZIP selected: ${picked.name} (${formatBytes(picked.size)})")
            }
        }

        val recoveryDirectZipPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val picked = resolvePickedFile(uri)
                recoveryZipFile = picked
                addLog("Custom Recovery Direct ZIP selected: ${picked.name} (${formatBytes(picked.size)})")
            }
        }

        val adbPushPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val picked = resolvePickedFile(uri)
                adbPushFile = picked
                adbPushRemotePath = "/sdcard/Download/${picked.name}"
                addLog("ADB Push file selected: ${picked.name} (${formatBytes(picked.size)})")
            }
        }

        val recoveryRestorePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                val picked = resolvePickedFile(uri)
                recoveryRestoreFile = picked
                addLog("Recovery restore image selected: ${picked.name} (${formatBytes(picked.size)})")
            }
        }

        val recoveryBackupCreateLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/octet-stream")
        ) { destUri ->
            val adb = activeAdb
            if (destUri != null && adb != null) {
                scope.launch {
                    resetOperationCancellation()
                    isBusy = true
                    progressFraction = 0f
                    progressLabel = s.recoveryBackupStartBtn
                    FlashForegroundService.update(
                        this@MainActivity,
                        s.recoveryBackupStartBtn,
                        s.notifFlashKeepConnected,
                        1
                    )
                    var lastPct = -1
                    try {
                        val destName = withContext(Dispatchers.IO) { resolvePickedFile(destUri).name }
                        val savedBytes = withContext(Dispatchers.IO) {
                            adb.backupRecoveryToUri(
                                resolver = contentResolver,
                                destUri = destUri,
                                destName = destName,
                                onLog = { addLog(it) },
                                onProgress = { done, total ->
                                    val frac = if (total > 0L) done.toFloat() / total.toFloat() else 0.2f
                                    val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                    if (pct != lastPct) {
                                        lastPct = pct
                                        FlashForegroundService.update(
                                            this@MainActivity,
                                            "Recovery Backup ($pct%)",
                                            s.notifFlashKeepConnected,
                                            pct
                                        )
                                    }
                                    runOnUiThread {
                                        if (!operationCancelled) {
                                            progressFraction = frac.coerceIn(0.01f, 1f)
                                            progressLabel = "$destName (${formatBytes(done)} / ${formatBytes(total)})"
                                        }
                                    }
                                },
                                isCancelled = { operationCancelled }
                            )
                        }
                        progressFraction = 1f
                        isStatusError = false
                        statusMessage = s.recoveryBackupDoneMsg("$destName (${formatBytes(savedBytes)})")
                    } catch (_: CancellationException) {
                        runCatching { contentResolver.delete(destUri, null, null) }
                        addLog(s.operationCancelledMsg)
                        progressFraction = 0f
                        progressLabel = ""
                        isStatusError = false
                        statusMessage = s.operationCancelledMsg
                    } catch (e: Exception) {
                        runCatching { contentResolver.delete(destUri, null, null) }
                        addLog("Recovery backup error: ${e.message}")
                        progressFraction = 0f
                        progressLabel = ""
                        isStatusError = true
                        statusMessage = e.message ?: "Recovery Backup Error"
                    } finally {
                        FlashForegroundService.stop(this@MainActivity)
                        resetOperationCancellation()
                        isBusy = false
                    }
                }
            }
        }

        val apkInstallPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val adb = activeAdb
            if (uri != null && adb != null) {
                val picked = resolvePickedFile(uri)
                scope.launch {
                    resetOperationCancellation()
                    isBusy = true
                    progressFraction = 0f
                    progressLabel = "APK Install (${picked.name})"
                    FlashForegroundService.update(
                        this@MainActivity,
                        "APK Install (${picked.name})",
                        s.notifFlashKeepConnected,
                        1
                    )
                    var lastPct = -1
                    try {
                        val out = withContext(Dispatchers.IO) {
                            adb.installApk(
                                resolver = contentResolver,
                                uri = picked.uri,
                                fileName = picked.name,
                                fileSize = picked.size,
                                onLog = { addLog(it) },
                                onProgress = { sent, total ->
                                    val frac = if (total > 0L) sent.toFloat() / total.toFloat() else 0f
                                    val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                    if (pct != lastPct) {
                                        lastPct = pct
                                        FlashForegroundService.update(
                                            this@MainActivity,
                                            "APK Install ($pct%)",
                                            s.notifFlashKeepConnected,
                                            pct
                                        )
                                    }
                                    runOnUiThread {
                                        if (!operationCancelled) {
                                            progressFraction = frac.coerceIn(0f, 1f)
                                            progressLabel = "${picked.name} (${formatBytes(sent)} / ${formatBytes(total)})"
                                        }
                                    }
                                },
                                isCancelled = { operationCancelled }
                            )
                        }
                        progressFraction = 1f
                        isStatusError = false
                        adbOutput = out.ifBlank { s.adbInstallApkDone(picked.name) }
                        statusMessage = s.adbInstallApkDone(picked.name)
                    } catch (_: CancellationException) {
                        addLog(s.operationCancelledMsg)
                        progressFraction = 0f
                        progressLabel = ""
                        isStatusError = false
                        statusMessage = s.operationCancelledMsg
                    } catch (e: Exception) {
                        addLog("APK install error: ${e.message}")
                        progressFraction = 0f
                        progressLabel = ""
                        isStatusError = true
                        statusMessage = e.message ?: "APK Install Error"
                    } finally {
                        FlashForegroundService.stop(this@MainActivity)
                        resetOperationCancellation()
                        isBusy = false
                    }
                }
            }
        }

        val createConvertedZipLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/zip")
        ) { destUri ->
            val src = pendingApkToZipSource
            pendingApkToZipSource = null
            if (destUri != null && src != null) {
                scope.launch {
                    resetOperationCancellation()
                    isBusy = true
                    progressFraction = 0.01f
                    progressLabel = s.magiskConvertBtn
                    try {
                        val targetName = resolvePickedFile(destUri).name
                        withContext(Dispatchers.IO) {
                            contentResolver.openInputStream(src.uri)?.use { input ->
                                contentResolver.openOutputStream(destUri)?.use { output ->
                                    val buffer = ByteArray(65536)
                                    var copied = 0L
                                    val total = maxOf(src.size, 1L)
                                    while (true) {
                                        if (operationCancelled) {
                                            throw CancellationException(s.operationCancelledMsg)
                                        }
                                        val n = input.read(buffer)
                                        if (n <= 0) break
                                        output.write(buffer, 0, n)
                                        copied += n
                                        val frac = (copied.toFloat() / total.toFloat()).coerceIn(0.01f, 1f)
                                        runOnUiThread {
                                            if (!operationCancelled) {
                                                progressFraction = frac
                                                progressLabel = "${src.name} -> $targetName (${formatBytes(copied)})"
                                            }
                                        }
                                    }
                                    output.flush()
                                } ?: throw IllegalStateException("Unable to open destination ZIP file.")
                            } ?: throw IllegalStateException("Unable to read source APK file.")
                        }
                        val savedZip = resolvePickedFile(destUri)
                        sideloadZipFile = savedZip
                        progressFraction = 1f
                        isStatusError = false
                        statusMessage = s.magiskConvertDone(savedZip.name)
                        addLog("Converted Magisk APK -> Flashable ZIP: ${savedZip.name} (${formatBytes(savedZip.size)})")
                    } catch (_: CancellationException) {
                        runCatching { contentResolver.delete(destUri, null, null) }
                        addLog(s.operationCancelledMsg)
                        progressFraction = 0f
                        progressLabel = ""
                        isStatusError = false
                        statusMessage = s.operationCancelledMsg
                    } catch (e: Exception) {
                        addLog("APK -> ZIP error: ${e.message}")
                        progressFraction = 0f
                        progressLabel = ""
                        isStatusError = true
                        statusMessage = e.message ?: "APK Conversion Error"
                    } finally {
                        resetOperationCancellation()
                        isBusy = false
                    }
                }
            }
        }

        val apkToZipSourcePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                scope.launch {
                    val picked = withContext(Dispatchers.IO) { resolvePickedFile(uri) }
                    val validPkHeader = withContext(Dispatchers.IO) {
                        runCatching {
                            contentResolver.openInputStream(uri)?.use { input ->
                                val header = ByteArray(2)
                                val read = input.read(header)
                                read == 2 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
                            } ?: false
                        }.getOrDefault(false)
                    }
                    if (!validPkHeader) {
                        addLog("Invalid APK/ZIP header for ${picked.name}")
                        isStatusError = true
                        statusMessage = s.magiskInvalidApkError
                    } else {
                        pendingApkToZipSource = picked
                        val baseName = picked.name.substringBeforeLast('.', picked.name)
                        val suggestedZipName = if (picked.name.endsWith(".zip", ignoreCase = true)) {
                            picked.name
                        } else {
                            "$baseName.zip"
                        }
                        addLog("Valid Magisk APK (${picked.name}) selected — choose save location for $suggestedZipName")
                        createConvertedZipLauncher.launch(suggestedZipName)
                    }
                }
            }
        }

        val safFolderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { treeUri ->
            if (treeUri != null) {
                runCatching {
                    contentResolver.takePersistableUriPermission(treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                scope.launch {
                    isBusy = true
                    progressFraction = 0.25f
                    progressLabel = s.usbBrowseFlashBtn
                    try {
                        val entries = withContext(Dispatchers.IO) {
                            SafTreeBrowser.listFirmwareFiles(contentResolver, treeUri)
                        }
                        safBrowserEntries = entries
                        showSafBrowserDialog = true
                        addLog("SAF Browser: ${entries.size} فایل قابل فلش در مسیر/فلش USB پیدا شد.")
                    } catch (e: Exception) {
                        addLog("SAF folder read error: ${e.message}")
                        isStatusError = true
                        statusMessage = e.message ?: "SAF Folder Error"
                    } finally {
                        progressFraction = 0f
                        progressLabel = ""
                        isBusy = false
                    }
                }
            }
        }

        val queueMultiPickerReplace = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.isNotEmpty()) {
                queueItems.clear()
                uris.forEachIndexed { idx, uri ->
                    val picked = resolvePickedFile(uri)
                    queueItems.add(
                        MultiFlashQueueItem(
                            id = "${System.currentTimeMillis()}_${idx}_${picked.name}",
                            uri = picked.uri,
                            name = picked.name,
                            size = picked.size,
                            type = RootEngine.classifyQueueFile(picked.name),
                            enabled = true
                        )
                    )
                }
                addLog("صف چندگانه Flashify: ${uris.size} فایل هم‌زمان انتخاب شد ✅")
            }
        }

        val queueMultiPickerAppend = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.isNotEmpty()) {
                uris.forEachIndexed { idx, uri ->
                    val picked = resolvePickedFile(uri)
                    queueItems.add(
                        MultiFlashQueueItem(
                            id = "${System.currentTimeMillis()}_add_${idx}_${picked.name}",
                            uri = picked.uri,
                            name = picked.name,
                            size = picked.size,
                            type = RootEngine.classifyQueueFile(picked.name),
                            enabled = true
                        )
                    )
                }
                addLog("${uris.size} فایل به انتهای صف اضافه شد ✅")
            }
        }

        val huaweiUpdatePicker = rememberLauncherForActivityResult(
            ActivityResultContracts.OpenDocument()
        ) { uri ->
            if (uri != null) {
                val picked = resolvePickedFile(uri)
                huaweiUpdateUri = picked.uri
                huaweiUpdateFileName = picked.name
                scope.launch {
                    isBusy = true
                    progressFraction = 0.25f
                    progressLabel = "اسکن ${picked.name}..."
                    try {
                        val entries = withContext(Dispatchers.IO) {
                            HuaweiHonorProtocol.inspectUpdateApp(contentResolver, picked.uri) { addLog(it) }
                        }
                        huaweiUpdateEntries = entries
                        isStatusError = false
                        statusMessage = "${picked.name}: ${entries.size} پارتیشن یافت شد ✅"
                    } catch (e: Exception) {
                        addLog("Huawei UPDATE.APP error: ${e.message}")
                        huaweiUpdateEntries = emptyList()
                        isStatusError = true
                        statusMessage = e.message ?: "UPDATE.APP Parse Error"
                    } finally {
                        progressFraction = 0f
                        progressLabel = ""
                        isBusy = false
                    }
                }
            }
        }

        val huaweiExtractCreateLauncher = rememberLauncherForActivityResult(
            ActivityResultContracts.CreateDocument("application/octet-stream")
        ) { destUri ->
            val srcUri = huaweiUpdateUri
            val entry = pendingHuaweiExtractEntry
            pendingHuaweiExtractEntry = null
            if (destUri != null && srcUri != null && entry != null) {
                scope.launch {
                    isBusy = true
                    progressFraction = 0.05f
                    progressLabel = "استخراج ${entry.name}..."
                    try {
                        val written = withContext(Dispatchers.IO) {
                            HuaweiHonorProtocol.extractEntryToUri(
                                resolver = contentResolver,
                                sourceUri = srcUri,
                                entry = entry,
                                destUri = destUri,
                                onProgress = { done, total ->
                                    val frac = if (total > 0L) done.toFloat() / total.toFloat() else 0.5f
                                    runOnUiThread { progressFraction = frac.coerceIn(0.02f, 1f) }
                                }
                            )
                        }
                        progressFraction = 1f
                        isStatusError = false
                        statusMessage = "پارتیشن ${entry.name} (${formatBytes(written)}) استخراج شد ✅"
                        addLog(statusMessage)
                    } catch (e: Exception) {
                        runCatching { contentResolver.delete(destUri, null, null) }
                        addLog("استخراج پارتیشن هواوی ناموفق بود: ${e.message}")
                        isStatusError = true
                        statusMessage = e.message ?: "Extract Error"
                    } finally {
                        progressFraction = 0f
                        isBusy = false
                    }
                }
            }
        }

        if (showSafBrowserDialog) {
            SafFlashBrowserDialog(
                s = s,
                entries = safBrowserEntries,
                onPickAnotherFolder = {
                    showSafBrowserDialog = false
                    safFolderPicker.launch(null)
                },
                onAutoLoadSamsungSlots = {
                    val order = listOf("BL", "AP", "CP", "CSC", "UMS", "PIT")
                    var count = 0
                    for (slotKey in order) {
                        val matches = safBrowserEntries.filter { it.detectedSlot == slotKey }
                        val chosen = if (slotKey == "CSC") {
                            matches.firstOrNull { it.isHomeCsc } ?: matches.firstOrNull()
                        } else {
                            matches.firstOrNull()
                        }
                        if (chosen != null) {
                            val picked = PickedFile(chosen.uri, chosen.name, chosen.size, enabled = true)
                            if (slotKey == "PIT") {
                                customPitFile = picked
                                repartitionMode = true
                            } else {
                                slotFiles[slotKey] = picked
                            }
                            count++
                        }
                    }
                    scannedPartitions = emptyList()
                    excludedPartitionKeys.clear()
                    showSafBrowserDialog = false
                    isStatusError = false
                    statusMessage = s.safBrowserAutoFillDone(count)
                    addLog("SAF Auto-Fill: $count فایل رام سامسونگ از فلش/پوشه بارگذاری شد ✅")
                },
                onAssignEntry = { entry, targetSlot ->
                    val picked = PickedFile(entry.uri, entry.name, entry.size, enabled = true)
                    when (targetSlot) {
                        "BL", "AP", "CP", "CSC", "UMS" -> {
                            slotFiles[targetSlot] = picked
                            scannedPartitions = emptyList()
                            excludedPartitionKeys.clear()
                        }
                        "PIT" -> {
                            customPitFile = picked
                            repartitionMode = true
                        }
                        "TWRP" -> recoveryZipFile = picked
                        "SIDELOAD" -> sideloadZipFile = picked
                        "FASTBOOT" -> {
                            fastbootFile = picked
                            if (entry.name.contains("recovery", ignoreCase = true) || entry.name.contains("twrp", ignoreCase = true)) {
                                recoveryRestoreFile = picked
                                fastbootPartition = "recovery"
                            } else if (entry.name.contains("init_boot", ignoreCase = true)) {
                                fastbootPartition = "init_boot"
                            } else if (entry.name.contains("boot", ignoreCase = true)) {
                                fastbootPartition = "boot"
                            }
                        }
                    }
                    isStatusError = false
                    statusMessage = s.safBrowserLoadSlotDone(entry.name, targetSlot)
                    addLog("SAF Load [$targetSlot]: ${entry.name} (${formatBytes(entry.size)})")
                },
                onDismiss = { showSafBrowserDialog = false }
            )
        }

        // Step 1 on first launch: Language Selection Dialog (Persian / English)
        if (showLanguagePickerDialog) {
            LanguagePickerDialog(
                s = s,
                onSelectLanguage = { chosen ->
                    setAppLanguage(chosen, markInitialChosen = true)
                    showLanguagePickerDialog = false
                    if (!disclaimerAlreadyAccepted) {
                        showDisclaimerDialog = true
                    }
                }
            )
        }

        // Step 2 on first launch (or from Settings): Safety Disclaimer Dialog
        if (!showLanguagePickerDialog && showDisclaimerDialog) {
            SafetyDisclaimerDialog(
                s = s,
                mandatory = !disclaimerAlreadyAccepted,
                onAccept = {
                    getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putBoolean(KEY_DISCLAIMER_ACCEPTED, true)
                        .apply()
                    disclaimerAlreadyAccepted = true
                    showDisclaimerDialog = false
                },
                onCloseOnly = {
                    if (disclaimerAlreadyAccepted) showDisclaimerDialog = false
                }
            )
        }

        if (showCrashDialog && !lastCrashTraceState.isNullOrBlank()) {
            CrashRecoveryDialog(
                s = s,
                crashTrace = lastCrashTraceState.orEmpty(),
                onCopyTrace = {
                    copyTextToClipboard("OTG FlashTool Crash Trace", lastCrashTraceState.orEmpty(), s.crashCopiedMsg)
                },
                onOpenBugReport = {
                    showCrashDialog = false
                    showBugReportDialog = true
                },
                onDismiss = {
                    showCrashDialog = false
                    getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .remove(KEY_LAST_CRASH_TRACE)
                        .apply()
                }
            )
        }

        if (showBugReportDialog) {
            BugReportDialog(
                s = s,
                autoSpecsPreview = buildAutoSpecsPreview(),
                userNote = bugReportNote,
                onUserNoteChange = { bugReportNote = it },
                onSendEmail = {
                    val report = buildDiagnosticReport(bugReportNote)
                    showBugReportDialog = false
                    sendBugReportEmail(report)
                },
                onCopyReport = {
                    val report = buildDiagnosticReport(bugReportNote)
                    copyTextToClipboard("OTG FlashTool Bug Report", report, s.bugReportCopiedMsg)
                    showBugReportDialog = false
                },
                onOpenGithubIssue = {
                    val report = buildDiagnosticReport(bugReportNote)
                    copyTextToClipboard("OTG FlashTool Bug Report", report, s.bugReportCopiedMsg)
                    showBugReportDialog = false
                    openExternalUrl(GITHUB_ISSUES_URL)
                },
                onDismiss = { showBugReportDialog = false }
            )
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = s.appTitle,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = "($APP_VERSION_LABEL)",
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF93C5FD),
                                        maxLines = 1
                                    )
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = s.appSubtitle,
                                    fontSize = 10.sp,
                                    color = Color(0xFF94A3B8),
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        if (rootStatusState.isGranted) {
                            OutlinedButton(
                                onClick = { selectedTab = 2 },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                modifier = Modifier.padding(end = 4.dp)
                            ) {
                                Text("Root ⚡", fontSize = 10.sp, color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                val next = if (currentLanguage == AppLanguage.FA) AppLanguage.EN else AppLanguage.FA
                                setAppLanguage(next, markInitialChosen = true)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (currentLanguage == AppLanguage.FA) "EN" else "FA",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF0F172A),
                        titleContentColor = Color.White
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = Color(0xFF0F172A)) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Usb, contentDescription = null) },
                        label = { Text(s.navFlash, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Build, contentDescription = null) },
                        label = { Text(s.navAdb, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.Security, contentDescription = null) },
                        label = { Text(s.navRoot, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.HelpOutline, contentDescription = null) },
                        label = { Text(s.navGuide, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Default.Terminal, contentDescription = null) },
                        label = { Text(s.navLogs, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                    )
                    NavigationBarItem(
                        selected = selectedTab == 5,
                        onClick = { selectedTab = 5 },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text(s.navAbout, fontSize = 10.sp, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                if (progressFraction > 0f || isBusy) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = progressLabel.ifBlank { s.processing },
                                fontSize = 12.sp,
                                color = if (cancelRequestedUi) Color(0xFFFCA5A5) else Color(0xFFCBD5E1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${(progressFraction * 100).toInt()}%",
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF60A5FA)
                            )
                            if (isBusy) {
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = { requestOperationCancellation() },
                                    enabled = !cancelRequestedUi,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = s.cancelBtn,
                                        tint = Color(0xFFFCA5A5),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = s.cancelBtn,
                                        fontSize = 11.sp,
                                        color = Color(0xFFFCA5A5),
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (progressFraction > 0f) {
                            LinearProgressIndicator(
                                progress = { progressFraction.coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            )
                        } else {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            )
                        }
                    }
                }

                fun collectSelectedSlotInputs(): List<DownloadModeSlotInput> =
                    FIRMWARE_SLOTS.mapNotNull { meta ->
                        val f = slotFiles[meta.key]
                        if (f != null && f.enabled) {
                            DownloadModeSlotInput(meta.key, f.uri, f.name, f.size)
                        } else {
                            null
                        }
                    }

                fun buildCurrentFlashOptions(): DownloadModeFlashOptions =
                    DownloadModeFlashOptions(
                        rebootMode = postFlashRebootMode,
                        verifyMd5 = verifyMd5,
                        enhancedSpeed = enhancedSpeed,
                        eraseUserdata = eraseUserdata,
                        tflash = tflashMode,
                        repartition = repartitionMode,
                        autoRepartitionCsc = autoRepartitionCsc,
                        abSlot = selectedAbSlot,
                        pitOverrideUri = customPitFile?.uri,
                        excludedPartitionKeys = excludedPartitionKeys.filterValues { it }.keys.toSet()
                    )

                fun startDownloadModeFlashConfirmed() {
                    val dl = activeDownloadMode ?: return
                    val selectedInputs = collectSelectedSlotInputs()
                    if (selectedInputs.isEmpty()) return
                    val options = buildCurrentFlashOptions()

                    scope.launch {
                        resetOperationCancellation()
                        isBusy = true
                        progressFraction = 0f
                        progressLabel = s.processing
                        FlashForegroundService.update(
                            this@MainActivity,
                            s.notifFlashTitle,
                            s.notifFlashKeepConnected,
                            1
                        )
                        var lastNotifPct = -1
                        try {
                            withContext(Dispatchers.IO) {
                                dl.ensureHandshake({ addLog(it) }, enhancedSpeed = options.enhancedSpeed)
                                val pit = pitEntries.ifEmpty {
                                    dl.dumpPit { addLog(it) }.also { loaded ->
                                        runOnUiThread { pitEntries = loaded }
                                    }
                                }
                                dl.flashSlots(
                                    resolver = contentResolver,
                                    slots = selectedInputs,
                                    pit = pit,
                                    options = options,
                                    onLog = { addLog(it) },
                                    onProgress = { sent, total, label ->
                                        val frac = if (total > 0L) sent.toFloat() / total.toFloat() else 0f
                                        val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                        if (pct != lastNotifPct) {
                                            lastNotifPct = pct
                                            FlashForegroundService.update(
                                                this@MainActivity,
                                                "${s.notifFlashTitle} ($pct%)",
                                                "$label — ${s.notifFlashKeepConnected}",
                                                pct
                                            )
                                        }
                                        runOnUiThread {
                                            if (!operationCancelled) {
                                                progressFraction = frac.coerceIn(0f, 1f)
                                                progressLabel = "$label (${formatBytes(sent)} / ${formatBytes(total)})"
                                            }
                                        }
                                    },
                                    isCancelled = { operationCancelled }
                                )
                            }
                            progressFraction = 1f
                            isStatusError = false
                            statusMessage = s.flashPassMsg
                        } catch (_: CancellationException) {
                            addLog(s.operationCancelledMsg)
                            progressFraction = 0f
                            progressLabel = ""
                            isStatusError = false
                            statusMessage = s.operationCancelledMsg
                        } catch (e: Exception) {
                            addLog("Flash error: ${e.message}")
                            progressFraction = 0f
                            progressLabel = ""
                            isStatusError = true
                            statusMessage = e.message ?: "Flash Error"
                        } finally {
                            FlashForegroundService.stop(this@MainActivity)
                            resetOperationCancellation()
                            isBusy = false
                        }
                    }
                }

                fun startMultiTargetHubFlashConfirmed() {
                    val mgr = usbManager ?: return
                    val selectedInputs = collectSelectedSlotInputs()
                    if (selectedInputs.isEmpty()) return
                    val usbTargets = attachedDevices.filter {
                        NativeUsbCore.detectProtocol(it) == DetectedProtocol.DOWNLOAD_MODE
                    }
                    if (usbTargets.size < 2) return
                    val unpermitted = usbTargets.firstOrNull { dev ->
                        !runCatching { mgr.hasPermission(dev) }.getOrDefault(false)
                    }
                    if (unpermitted != null) {
                        addLog("نیاز به تایید مجوز USB برای ${NativeUsbCore.describeDevice(unpermitted)} جهت فلش چنددستگاهی.")
                        requestPermissionAndConnect(unpermitted)
                        return
                    }
                    val options = buildCurrentFlashOptions()

                    scope.launch {
                        resetOperationCancellation()
                        isBusy = true
                        progressFraction = 0f
                        progressLabel = s.flashAllUsbBtn(usbTargets.size)
                        multiTargetStatuses.clear()
                        usbTargets.forEach { dev ->
                            multiTargetStatuses[NativeUsbCore.describeDevice(dev)] = "Queued..."
                        }
                        FlashForegroundService.update(
                            this@MainActivity,
                            s.flashAllUsbBtn(usbTargets.size),
                            s.notifFlashKeepConnected,
                            1
                        )
                        val progressMap = mutableMapOf<String, Float>()
                        try {
                            val errors = withContext(Dispatchers.IO) {
                                val failureList = mutableListOf<String>()
                                coroutineScope {
                                    usbTargets.map { dev ->
                                        val tag = NativeUsbCore.describeDevice(dev)
                                        async(Dispatchers.IO) {
                                            var extraBinding: UsbBinding? = null
                                            try {
                                                val currentDl = activeDownloadMode
                                                val activeMatches =
                                                    activeBinding?.device?.deviceId == dev.deviceId && currentDl != null
                                                val dl = if (activeMatches && currentDl != null) {
                                                    currentDl
                                                } else {
                                                    val b = NativeUsbCore.bindDevice(mgr, dev) { addLog("[$tag] $it") }
                                                    extraBinding = b
                                                    DownloadModeProtocol(b)
                                                }
                                                dl.ensureHandshake({ addLog("[$tag] $it") }, enhancedSpeed = options.enhancedSpeed)
                                                val targetPit = dl.dumpPit { addLog("[$tag] $it") }
                                                dl.flashSlots(
                                                    resolver = contentResolver,
                                                    slots = selectedInputs,
                                                    pit = targetPit,
                                                    options = options,
                                                    onLog = { addLog("[$tag] $it") },
                                                    onProgress = { sent, total, label ->
                                                        val frac = if (total > 0L) (sent.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
                                                        val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                                        runOnUiThread {
                                                            multiTargetStatuses[tag] = "$pct% · $label"
                                                            progressMap[tag] = frac
                                                            if (!operationCancelled) {
                                                                val avg = if (progressMap.isNotEmpty()) progressMap.values.average().toFloat() else frac
                                                                progressFraction = avg.coerceIn(0f, 1f)
                                                                progressLabel = "${usbTargets.size} Targets · ${(avg * 100).toInt()}%"
                                                            }
                                                        }
                                                    },
                                                    isCancelled = { operationCancelled }
                                                )
                                                runOnUiThread { multiTargetStatuses[tag] = "PASS!" }
                                            } catch (_: CancellationException) {
                                                addLog("[$tag] ${s.operationCancelledMsg}")
                                                runOnUiThread { multiTargetStatuses[tag] = "Cancelled" }
                                            } catch (e: Exception) {
                                                val msg = e.message ?: "Error"
                                                addLog("[$tag] Multi-flash error: $msg")
                                                synchronized(failureList) { failureList.add("$tag: $msg") }
                                                runOnUiThread { multiTargetStatuses[tag] = "Error: $msg" }
                                            } finally {
                                                extraBinding?.close()
                                            }
                                        }
                                    }.awaitAll()
                                }
                                failureList
                            }
                            if (operationCancelled) {
                                progressFraction = 0f
                                progressLabel = ""
                                isStatusError = false
                                statusMessage = s.operationCancelledMsg
                            } else if (errors.isEmpty()) {
                                progressFraction = 1f
                                isStatusError = false
                                statusMessage = s.flashPassMsg
                            } else {
                                progressFraction = 0f
                                progressLabel = ""
                                isStatusError = true
                                statusMessage = errors.first()
                            }
                        } finally {
                            FlashForegroundService.stop(this@MainActivity)
                            resetOperationCancellation()
                            isBusy = false
                        }
                    }
                }

                if (showDangerousFlashConfirm) {
                    val activeFlags = buildList {
                        if (eraseUserdata) add("• ${s.eraseUserdataLabel}")
                        if (tflashMode) add("• ${s.tflashLabel}")
                        if (repartitionMode || customPitFile != null) add("• ${s.repartitionLabel}")
                        if (autoRepartitionCsc) add("• ${s.autoRepartitionCscLabel}")
                    }.joinToString("\n")
                    AlertDialog(
                        onDismissRequest = { showDangerousFlashConfirm = false },
                        containerColor = Color(0xFF111827),
                        titleContentColor = Color.White,
                        textContentColor = Color(0xFFCBD5E1),
                        icon = {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(30.dp)
                            )
                        },
                        title = { Text(s.flashDangerConfirmTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                        text = { Text(activeFlags, fontSize = 13.sp, lineHeight = 20.sp) },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showDangerousFlashConfirm = false
                                    if (pendingMultiTargetFlash) {
                                        startMultiTargetHubFlashConfirmed()
                                    } else {
                                        startDownloadModeFlashConfirmed()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                            ) {
                                Text(s.flashDangerConfirmBtn)
                            }
                        },
                        dismissButton = {
                            OutlinedButton(onClick = { showDangerousFlashConfirm = false }) {
                                Text(s.closeBtn)
                            }
                        }
                    )
                }

                when (selectedTab) {
                    0 -> DownloadModeFourFileTab(
                        usbStatusHeader = {
                            UsbConnectionCard(
                                s = s,
                                enhancedSpeed = enhancedSpeed,
                                onBrowseUsbFlash = { safFolderPicker.launch(null) }
                            )
                        },
                        s = s,
                        slotFiles = slotFiles,
                        onBrowseUsbFlash = { safFolderPicker.launch(null) },
                        postFlashRebootMode = postFlashRebootMode,
                        onPostFlashRebootModeChange = { postFlashRebootMode = it },
                        verifyMd5 = verifyMd5,
                        onVerifyMd5Change = { verifyMd5 = it },
                        enhancedSpeed = enhancedSpeed,
                        onEnhancedSpeedChange = { enhancedSpeed = it },
                        autoRepartitionCsc = autoRepartitionCsc,
                        onAutoRepartitionCscChange = { autoRepartitionCsc = it },
                        eraseUserdata = eraseUserdata,
                        onEraseUserdataChange = { eraseUserdata = it },
                        tflashMode = tflashMode,
                        onTflashModeChange = { tflashMode = it },
                        repartitionMode = repartitionMode,
                        onRepartitionModeChange = { repartitionMode = it },
                        abSlot = selectedAbSlot,
                        onAbSlotChange = {
                            selectedAbSlot = it
                            scannedPartitions = emptyList()
                            excludedPartitionKeys.clear()
                        },
                        customPitFile = customPitFile,
                        onPickPitFile = { pitPicker.launch(arrayOf("*/*")) },
                        onClearPitFile = { customPitFile = null },
                        scannedPartitions = scannedPartitions,
                        excludedPartitionKeys = excludedPartitionKeys,
                        onTogglePartition = { key, included ->
                            if (included) {
                                excludedPartitionKeys.remove(key)
                            } else {
                                excludedPartitionKeys[key] = true
                            }
                        },
                        onPickSlot = { key ->
                            pickingSlotKey = key
                            slotPicker.launch(arrayOf("*/*"))
                        },
                        onToggleSlot = { key, enabled ->
                            slotFiles[key]?.let { slotFiles[key] = it.copy(enabled = enabled) }
                            scannedPartitions = emptyList()
                            excludedPartitionKeys.clear()
                        },
                        onClearSlot = { key ->
                            slotFiles.remove(key)
                            scannedPartitions = emptyList()
                            excludedPartitionKeys.clear()
                        },
                        onClearAllSlots = {
                            slotFiles.clear()
                            customPitFile = null
                            scannedPartitions = emptyList()
                            excludedPartitionKeys.clear()
                            addLog("تمام اسلات‌ها و فایل‌های انتخاب‌شده پاک شدند.")
                        },
                        onReadPit = {
                            val dl = activeDownloadMode ?: return@DownloadModeFourFileTab
                            scope.launch {
                                isBusy = true
                                progressLabel = s.readPitBtn
                                try {
                                    val entries = withContext(Dispatchers.IO) {
                                        dl.ensureHandshake({ addLog(it) }, enhancedSpeed = enhancedSpeed)
                                        val list = dl.dumpPit { addLog(it) }
                                        runCatching { dl.endSessionOnly { addLog(it) } }
                                        list
                                    }
                                    pitEntries = entries
                                    statusMessage = s.pitTableTitle(entries.size)
                                } catch (e: Exception) {
                                    addLog("PIT error: ${e.message}")
                                    statusMessage = e.message ?: "PIT Error"
                                } finally {
                                    isBusy = false
                                    progressLabel = ""
                                }
                            }
                        },
                        onInspectPartitions = {
                            val dl = activeDownloadMode ?: return@DownloadModeFourFileTab
                            val selectedInputs = collectSelectedSlotInputs()
                            if (selectedInputs.isEmpty()) return@DownloadModeFourFileTab
                            scope.launch {
                                isBusy = true
                                progressLabel = s.inspectPartitionsBtn
                                try {
                                    val list = withContext(Dispatchers.IO) {
                                        val pit = pitEntries.ifEmpty {
                                            dl.ensureHandshake({ addLog(it) }, enhancedSpeed = enhancedSpeed)
                                            val dumped = dl.dumpPit { addLog(it) }
                                            runCatching { dl.endSessionOnly { addLog(it) } }
                                            runOnUiThread { pitEntries = dumped }
                                            dumped
                                        }
                                        dl.previewPartitions(contentResolver, selectedInputs, pit, selectedAbSlot) {
                                            addLog(it)
                                        }
                                    }
                                    scannedPartitions = list
                                    excludedPartitionKeys.clear()
                                    statusMessage = s.partitionsSelectedTitle(list.size, list.size)
                                } catch (e: Exception) {
                                    addLog("Scan partitions error: ${e.message}")
                                    statusMessage = e.message ?: "Scan Error"
                                } finally {
                                    isBusy = false
                                    progressLabel = ""
                                }
                            }
                        },
                        onRebootDevice = {
                            val dl = activeDownloadMode ?: return@DownloadModeFourFileTab
                            scope.launch {
                                isBusy = true
                                try {
                                    withContext(Dispatchers.IO) { dl.rebootDevice { addLog(it) } }
                                    statusMessage = s.rebootDeviceSentMsg
                                } catch (e: Exception) {
                                    addLog("Reboot error: ${e.message}")
                                    statusMessage = e.message ?: "Reboot Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onRedownloadDevice = {
                            val dl = activeDownloadMode ?: return@DownloadModeFourFileTab
                            scope.launch {
                                isBusy = true
                                try {
                                    withContext(Dispatchers.IO) { dl.rebootToDownloadMode { addLog(it) } }
                                    statusMessage = s.rebootDeviceSentMsg
                                } catch (e: Exception) {
                                    addLog("Redownload error: ${e.message}")
                                    statusMessage = e.message ?: "Redownload Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onShutdownDevice = {
                            val dl = activeDownloadMode ?: return@DownloadModeFourFileTab
                            scope.launch {
                                isBusy = true
                                try {
                                    withContext(Dispatchers.IO) { dl.shutdownDevice { addLog(it) } }
                                    statusMessage = s.rebootDeviceSentMsg
                                } catch (e: Exception) {
                                    addLog("Shutdown error: ${e.message}")
                                    statusMessage = e.message ?: "Shutdown Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onStartFlash = {
                            pendingMultiTargetFlash = false
                            if (eraseUserdata || tflashMode || repartitionMode || customPitFile != null) {
                                showDangerousFlashConfirm = true
                            } else {
                                startDownloadModeFlashConfirmed()
                            }
                        },
                        onFlashAllUsb = {
                            pendingMultiTargetFlash = true
                            if (eraseUserdata || tflashMode || repartitionMode || customPitFile != null) {
                                showDangerousFlashConfirm = true
                            } else {
                                startMultiTargetHubFlashConfirmed()
                            }
                        }
                    )

                    1 -> AdbFastbootTab(
                        usbStatusHeader = {
                            UsbConnectionCard(
                                s = s,
                                enhancedSpeed = enhancedSpeed,
                                onBrowseUsbFlash = { safFolderPicker.launch(null) }
                            )
                        },
                        s = s,
                        adbMode = adbModeState,
                        adbCommand = adbCommand,
                        onAdbCommandChange = { adbCommand = it },
                        adbOutput = adbOutput,
                        onRunAdbShell = {
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    addLog("adb shell > $adbCommand")
                                    val res = withContext(Dispatchers.IO) { adb.shell(adbCommand) }
                                    adbOutput = res.ifBlank { s.adbEmptyOutput }
                                    addLog(adbOutput.take(240))
                                } catch (e: Exception) {
                                    addLog("ADB Shell error: ${e.message}")
                                    adbOutput = e.message ?: "ADB Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onAdbReboot = { target ->
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            val targetLabel = target.ifBlank { s.adbRestartBtn }
                            isBusy = true
                            scope.launch {
                                try {
                                    addLog("ADB reboot -> ${target.ifBlank { "system" }}")
                                    withContext(Dispatchers.IO) { adb.reboot(target) }
                                    isStatusError = false
                                    statusMessage = s.adbRebootSent(targetLabel)
                                } catch (e: Exception) {
                                    addLog("ADB Reboot error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "ADB Reboot Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onAdbRebootSafeMode = {
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    val outcome = withContext(Dispatchers.IO) {
                                        adb.rebootToSafeMode { addLog(it) }
                                    }
                                    isStatusError = false
                                    statusMessage = if (outcome == "safemode_rebooted") {
                                        s.adbSafeModeSentMsg
                                    } else {
                                        s.adbSafeModeNonRootMsg
                                    }
                                } catch (e: Exception) {
                                    addLog("ADB Safe Mode error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Safe Mode Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        recoveryZipFile = recoveryZipFile,
                        onPickRecoveryZip = {
                            recoveryDirectZipPicker.launch(
                                arrayOf(
                                    "application/zip",
                                    "application/vnd.android.package-archive",
                                    "application/octet-stream",
                                    "*/*"
                                )
                            )
                        },
                        onClearRecoveryZip = {
                            recoveryZipFile = null
                            addLog("فایل ریکاوری کاستوم از انتخاب حذف شد.")
                        },
                        onDirectFlashRecoveryZip = {
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            val zipFile = recoveryZipFile ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                resetOperationCancellation()
                                progressFraction = 0f
                                progressLabel = "Custom Recovery Flash (${zipFile.name})"
                                FlashForegroundService.update(
                                    this@MainActivity,
                                    "Recovery Flash (${zipFile.name})",
                                    s.notifFlashKeepConnected,
                                    1
                                )
                                var lastPct = -1
                                try {
                                    val result = withContext(Dispatchers.IO) {
                                        adb.flashZipInCustomRecovery(
                                            resolver = contentResolver,
                                            uri = zipFile.uri,
                                            fileName = zipFile.name,
                                            fileSize = zipFile.size,
                                            onLog = { addLog(it) },
                                            onProgress = { sent, total ->
                                                val frac = if (total > 0L) sent.toFloat() / total.toFloat() else 0f
                                                val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                                if (pct != lastPct) {
                                                    lastPct = pct
                                                    FlashForegroundService.update(
                                                        this@MainActivity,
                                                        "Recovery Flash ($pct%)",
                                                        s.notifFlashKeepConnected,
                                                        pct
                                                    )
                                                }
                                                runOnUiThread {
                                                    if (!operationCancelled) {
                                                        progressFraction = frac.coerceIn(0f, 1f)
                                                        progressLabel = "${zipFile.name} (${formatBytes(sent)} / ${formatBytes(total)})"
                                                    }
                                                }
                                            },
                                            isCancelled = { operationCancelled }
                                        )
                                    }
                                    progressFraction = 1f
                                    isStatusError = false
                                    adbOutput = result.ifBlank { s.twrpFlashDone(zipFile.name) }
                                    statusMessage = s.twrpFlashDone(zipFile.name)
                                } catch (_: CancellationException) {
                                    addLog(s.operationCancelledMsg)
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = false
                                    statusMessage = s.operationCancelledMsg
                                } catch (e: Exception) {
                                    addLog("Recovery direct flash error: ${e.message}")
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = true
                                    statusMessage = e.message ?: "Recovery Flash Error"
                                } finally {
                                    FlashForegroundService.stop(this@MainActivity)
                                    resetOperationCancellation()
                                    isBusy = false
                                }
                            }
                        },
                        onStartTwrpSideload = {
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    val out = withContext(Dispatchers.IO) {
                                        adb.enterTwrpSideload { addLog(it) }
                                    }
                                    adbOutput = out
                                    isStatusError = false
                                } catch (e: Exception) {
                                    addLog("Recovery Sideload trigger error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Recovery Sideload Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onCancelTwrpSideload = {
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    val out = withContext(Dispatchers.IO) {
                                        adb.cancelSideloadWait { addLog(it) }
                                    }
                                    adbOutput = out
                                    isStatusError = false
                                    statusMessage = s.twrpCancelSideloadDone
                                } catch (e: Exception) {
                                    addLog("Cancel Sideload error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Cancel Sideload Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onWipeRecoveryCache = {
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    val out = withContext(Dispatchers.IO) {
                                        adb.wipeCacheInRecovery { addLog(it) }
                                    }
                                    adbOutput = out.ifBlank { s.twrpWipeCacheDone }
                                    isStatusError = false
                                    statusMessage = s.twrpWipeCacheDone
                                } catch (e: Exception) {
                                    addLog("Wipe Cache error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Wipe Cache Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        adbPushFile = adbPushFile,
                        adbPushRemotePath = adbPushRemotePath,
                        onAdbPushRemotePathChange = { adbPushRemotePath = it },
                        onPickAdbPushFile = { adbPushPicker.launch(arrayOf("*/*")) },
                        onClearAdbPushFile = {
                            adbPushFile = null
                            adbPushRemotePath = "/sdcard/Download/"
                            addLog("فایل ADB Push از انتخاب حذف شد.")
                        },
                        onSendAdbPush = {
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            val srcFile = adbPushFile ?: return@AdbFastbootTab
                            val remotePath = adbPushRemotePath.trim().ifBlank { "/sdcard/Download/${srcFile.name}" }
                            isBusy = true
                            scope.launch {
                                resetOperationCancellation()
                                progressFraction = 0f
                                progressLabel = "ADB Push (${srcFile.name})"
                                FlashForegroundService.update(
                                    this@MainActivity,
                                    "ADB Push (${srcFile.name})",
                                    s.notifFlashKeepConnected,
                                    1
                                )
                                var lastPct = -1
                                try {
                                    withContext(Dispatchers.IO) {
                                        adb.pushUri(
                                            resolver = contentResolver,
                                            uri = srcFile.uri,
                                            remotePath = remotePath,
                                            fileSize = srcFile.size,
                                            onLog = { addLog(it) },
                                            onProgress = { sent, total ->
                                                val frac = if (total > 0L) sent.toFloat() / total.toFloat() else 0f
                                                val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                                if (pct != lastPct) {
                                                    lastPct = pct
                                                    FlashForegroundService.update(
                                                        this@MainActivity,
                                                        "ADB Push ($pct%)",
                                                        s.notifFlashKeepConnected,
                                                        pct
                                                    )
                                                }
                                                runOnUiThread {
                                                    if (!operationCancelled) {
                                                        progressFraction = frac.coerceIn(0f, 1f)
                                                        progressLabel = "${srcFile.name} (${formatBytes(sent)} / ${formatBytes(total)})"
                                                    }
                                                }
                                            },
                                            isCancelled = { operationCancelled }
                                        )
                                    }
                                    progressFraction = 1f
                                    isStatusError = false
                                    statusMessage = s.adbPushDone(remotePath)
                                } catch (_: CancellationException) {
                                    addLog(s.operationCancelledMsg)
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = false
                                    statusMessage = s.operationCancelledMsg
                                } catch (e: Exception) {
                                    addLog("ADB Push error: ${e.message}")
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = true
                                    statusMessage = e.message ?: "ADB Push Error"
                                } finally {
                                    FlashForegroundService.stop(this@MainActivity)
                                    resetOperationCancellation()
                                    isBusy = false
                                }
                            }
                        },
                        onPickAndInstallApk = {
                            apkInstallPicker.launch(
                                arrayOf(
                                    "application/vnd.android.package-archive",
                                    "application/octet-stream",
                                    "*/*"
                                )
                            )
                        },
                        recoveryRestoreFile = recoveryRestoreFile,
                        onBackupRecovery = {
                            val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                            recoveryBackupCreateLauncher.launch("recovery-backup-$stamp.img")
                        },
                        onPickRecoveryRestoreFile = {
                            recoveryRestorePicker.launch(arrayOf("application/octet-stream", "*/*"))
                        },
                        onClearRecoveryRestoreFile = {
                            recoveryRestoreFile = null
                            addLog("فایل بازگردانی ریکاوری از انتخاب حذف شد.")
                        },
                        onRestoreRecovery = {
                            if (isBusy) return@AdbFastbootTab
                            val srcFile = recoveryRestoreFile ?: return@AdbFastbootTab
                            val adb = activeAdb
                            val fb = activeFastboot
                            if (adb == null && fb == null) return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                resetOperationCancellation()
                                progressFraction = 0f
                                progressLabel = "${s.recoveryRestoreStartBtn} (${srcFile.name})"
                                FlashForegroundService.update(
                                    this@MainActivity,
                                    "Recovery Restore (${srcFile.name})",
                                    s.notifFlashKeepConnected,
                                    1
                                )
                                var lastPct = -1
                                try {
                                    withContext(Dispatchers.IO) {
                                        if (adb != null && !adbModeState.equals("sideload", ignoreCase = true)) {
                                            adb.restoreRecoveryFromUri(
                                                resolver = contentResolver,
                                                uri = srcFile.uri,
                                                fileName = srcFile.name,
                                                fileSize = srcFile.size,
                                                onLog = { addLog(it) },
                                                onProgress = { sent, total ->
                                                    val frac = if (total > 0L) sent.toFloat() / total.toFloat() else 0f
                                                    val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                                    if (pct != lastPct) {
                                                        lastPct = pct
                                                        FlashForegroundService.update(
                                                            this@MainActivity,
                                                            "Recovery Restore ($pct%)",
                                                            s.notifFlashKeepConnected,
                                                            pct
                                                        )
                                                    }
                                                    runOnUiThread {
                                                        if (!operationCancelled) {
                                                            progressFraction = frac.coerceIn(0f, 1f)
                                                            progressLabel = "${srcFile.name} (${formatBytes(sent)} / ${formatBytes(total)})"
                                                        }
                                                    }
                                                },
                                                isCancelled = { operationCancelled }
                                            )
                                        } else if (fb != null) {
                                            fb.flashUri(
                                                resolver = contentResolver,
                                                partition = "recovery",
                                                uri = srcFile.uri,
                                                fileName = srcFile.name,
                                                fileSize = srcFile.size,
                                                onLog = { addLog(it) },
                                                onProgress = { sent, total ->
                                                    val frac = if (total > 0L) sent.toFloat() / total.toFloat() else 0f
                                                    val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                                    if (pct != lastPct) {
                                                        lastPct = pct
                                                        FlashForegroundService.update(
                                                            this@MainActivity,
                                                            "Fastboot Recovery ($pct%)",
                                                            s.notifFlashKeepConnected,
                                                            pct
                                                        )
                                                    }
                                                    runOnUiThread {
                                                        if (!operationCancelled) {
                                                            progressFraction = frac.coerceIn(0f, 1f)
                                                            progressLabel = "recovery (${formatBytes(sent)} / ${formatBytes(total)})"
                                                        }
                                                    }
                                                },
                                                isCancelled = { operationCancelled }
                                            )
                                        }
                                    }
                                    progressFraction = 1f
                                    isStatusError = false
                                    statusMessage = s.recoveryRestoreDoneMsg(srcFile.name)
                                } catch (_: CancellationException) {
                                    addLog(s.operationCancelledMsg)
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = false
                                    statusMessage = s.operationCancelledMsg
                                } catch (e: Exception) {
                                    addLog("Recovery restore error: ${e.message}")
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = true
                                    statusMessage = e.message ?: "Recovery Restore Error"
                                } finally {
                                    FlashForegroundService.stop(this@MainActivity)
                                    resetOperationCancellation()
                                    isBusy = false
                                }
                            }
                        },
                        fastbootFile = fastbootFile,
                        fastbootPartition = fastbootPartition,
                        fastbootInfo = fastbootInfo,
                        onFastbootPartitionChange = { fastbootPartition = it },
                        onPickFastbootFile = { fastbootPicker.launch(arrayOf("*/*")) },
                        onClearFastbootFile = {
                            fastbootFile = null
                            addLog("فایل ایمیج Fastboot از انتخاب حذف شد.")
                        },
                        onInspectFastbootVars = {
                            if (isBusy) return@AdbFastbootTab
                            val fb = activeFastboot ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    val info = withContext(Dispatchers.IO) { fb.inspectVariables { addLog(it) } }
                                    fastbootInfo = info
                                    isStatusError = false
                                    statusMessage = "Fastboot — ${info.product.ifBlank { "OK" }} (${info.currentSlot.ifBlank { "no-slot" }})"
                                } catch (e: Exception) {
                                    addLog("Fastboot inspect error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Fastboot Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onFastbootFlash = {
                            if (isBusy) return@AdbFastbootTab
                            val fb = activeFastboot ?: return@AdbFastbootTab
                            val file = fastbootFile ?: return@AdbFastbootTab
                            val part = fastbootPartition.trim().ifBlank { "boot" }
                            isBusy = true
                            scope.launch {
                                resetOperationCancellation()
                                progressFraction = 0f
                                progressLabel = s.notifFastbootTitle(part)
                                FlashForegroundService.update(
                                    this@MainActivity,
                                    s.notifFastbootTitle(part),
                                    s.notifFlashKeepConnected,
                                    1
                                )
                                var lastPct = -1
                                try {
                                    withContext(Dispatchers.IO) {
                                        fb.flashUri(
                                            resolver = contentResolver,
                                            partition = part,
                                            uri = file.uri,
                                            fileName = file.name,
                                            fileSize = file.size,
                                            onLog = { addLog(it) },
                                            onProgress = { sent, total ->
                                                val frac = if (total > 0L) sent.toFloat() / total.toFloat() else 0f
                                                val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                                if (pct != lastPct) {
                                                    lastPct = pct
                                                    FlashForegroundService.update(
                                                        this@MainActivity,
                                                        "${s.notifFastbootTitle(part)} ($pct%)",
                                                        s.notifFlashKeepConnected,
                                                        pct
                                                    )
                                                }
                                                runOnUiThread {
                                                    if (!operationCancelled) {
                                                        progressFraction = frac.coerceIn(0f, 1f)
                                                        progressLabel = "$part (${formatBytes(sent)} / ${formatBytes(total)})"
                                                    }
                                                }
                                            },
                                            isCancelled = { operationCancelled }
                                        )
                                    }
                                    progressFraction = 1f
                                    isStatusError = false
                                    statusMessage = s.fastbootFlashDone(part)
                                } catch (_: CancellationException) {
                                    addLog(s.operationCancelledMsg)
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = false
                                    statusMessage = s.operationCancelledMsg
                                } catch (e: Exception) {
                                    addLog("Fastboot error: ${e.message}")
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = true
                                    statusMessage = e.message ?: "Fastboot Error"
                                } finally {
                                    FlashForegroundService.stop(this@MainActivity)
                                    resetOperationCancellation()
                                    isBusy = false
                                }
                            }
                        },
                        onFastbootCommand = { cmd ->
                            if (isBusy) return@AdbFastbootTab
                            val fb = activeFastboot ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    addLog("fastboot > $cmd")
                                    val r = withContext(Dispatchers.IO) { fb.sendCommand(cmd) }
                                    r.infoLines.forEach { addLog("INFO: $it") }
                                    addLog("${r.status}: ${r.message}")
                                    isStatusError = r.status == "FAIL"
                                    statusMessage = "${r.status}: ${r.message.ifBlank { cmd }}"
                                } catch (e: Exception) {
                                    addLog("Fastboot command error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Fastboot Command Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onFastbootEnterEdl = {
                            if (isBusy) return@AdbFastbootTab
                            val fb = activeFastboot ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) { fb.enterEdl { addLog(it) } }
                                    isStatusError = false
                                    statusMessage = s.adbRebootSent("EDL (9008)")
                                } catch (e: Exception) {
                                    addLog("Fastboot EDL error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Fastboot EDL Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        samCscCode = samCscInput,
                        onSamCscCodeChange = { samCscInput = it.uppercase().take(3) },
                        samAtInfo = samAtInfo,
                        onReadSamAtInfo = {
                            if (isBusy) return@AdbFastbootTab
                            val modem = activeAtModem ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    val info = withContext(Dispatchers.IO) { modem.probeDeviceInfo { addLog(it) } }
                                    samAtInfo = info
                                    isStatusError = false
                                    statusMessage = "Samsung AT — ${info.model.ifBlank { "OK" }} (CSC=${info.cscCode.ifBlank { "?" }})"
                                } catch (e: Exception) {
                                    addLog("Samsung AT error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Samsung AT Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onChangeSamCsc = { targetCsc ->
                            if (isBusy) return@AdbFastbootTab
                            val modem = activeAtModem ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    val updated = withContext(Dispatchers.IO) { modem.changeCsc(targetCsc) { addLog(it) } }
                                    val refreshed = withContext(Dispatchers.IO) {
                                        runCatching { modem.probeDeviceInfo { addLog(it) } }.getOrNull()
                                    }
                                    if (refreshed != null) samAtInfo = refreshed
                                    isStatusError = false
                                    statusMessage = s.samCscChangedMsg(updated)
                                } catch (e: Exception) {
                                    addLog("Samsung CSC error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "Samsung CSC Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        onRebootSamAt = {
                            if (isBusy) return@AdbFastbootTab
                            val modem = activeAtModem ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                try {
                                    withContext(Dispatchers.IO) { modem.rebootDevice { addLog(it) } }
                                    isStatusError = false
                                    statusMessage = s.adbRebootSent("System (AT+CFUN=1,1)")
                                } catch (e: Exception) {
                                    addLog("Samsung AT reboot error: ${e.message}")
                                    isStatusError = true
                                    statusMessage = e.message ?: "AT Reboot Error"
                                } finally {
                                    isBusy = false
                                }
                            }
                        },
                        sideloadZipFile = sideloadZipFile,
                        onSyncRecoveryZipToSideload = { synced ->
                            sideloadZipFile = synced
                            addLog(s.sideloadAutoSyncedNote(synced.name))
                        },
                        onDownloadMagisk = {
                            addLog("Opening official Magisk GitHub Releases...")
                            openExternalUrl(MAGISK_RELEASES_URL)
                        },
                        onConvertMagiskApkToZip = {
                            apkToZipSourcePicker.launch(
                                arrayOf(
                                    "application/vnd.android.package-archive",
                                    "application/octet-stream",
                                    "*/*"
                                )
                            )
                        },
                        onPickSideloadZip = {
                            sideloadZipPicker.launch(
                                arrayOf(
                                    "application/zip",
                                    "application/vnd.android.package-archive",
                                    "application/octet-stream",
                                    "*/*"
                                )
                            )
                        },
                        onClearSideloadZip = {
                            sideloadZipFile = null
                            addLog("فایل Sideload از انتخاب حذف شد.")
                        },
                        onStartSideload = {
                            if (isBusy) return@AdbFastbootTab
                            val adb = activeAdb ?: return@AdbFastbootTab
                            val zipFile = sideloadZipFile ?: return@AdbFastbootTab
                            isBusy = true
                            scope.launch {
                                resetOperationCancellation()
                                progressFraction = 0f
                                progressLabel = "ADB Sideload (${zipFile.name})"
                                FlashForegroundService.update(
                                    this@MainActivity,
                                    "ADB Sideload (${zipFile.name})",
                                    s.notifFlashKeepConnected,
                                    1
                                )
                                var lastPct = -1
                                try {
                                    withContext(Dispatchers.IO) {
                                        adb.sideloadUri(
                                            resolver = contentResolver,
                                            uri = zipFile.uri,
                                            fileName = zipFile.name,
                                            fileSize = zipFile.size,
                                            onLog = { addLog(it) },
                                            onProgress = { sent, total ->
                                                val frac = if (total > 0L) sent.toFloat() / total.toFloat() else 0f
                                                val pct = (frac * 100f).toInt().coerceIn(0, 100)
                                                if (pct != lastPct) {
                                                    lastPct = pct
                                                    FlashForegroundService.update(
                                                        this@MainActivity,
                                                        "ADB Sideload ($pct%)",
                                                        s.notifFlashKeepConnected,
                                                        pct
                                                    )
                                                }
                                                runOnUiThread {
                                                    if (!operationCancelled) {
                                                        progressFraction = frac.coerceIn(0f, 1f)
                                                        progressLabel = "${zipFile.name} (${formatBytes(sent)} / ${formatBytes(total)})"
                                                    }
                                                }
                                            },
                                            isCancelled = { operationCancelled }
                                        )
                                    }
                                    progressFraction = 1f
                                    isStatusError = false
                                    statusMessage = s.sideloadDoneMsg
                                } catch (_: CancellationException) {
                                    addLog(s.operationCancelledMsg)
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = false
                                    statusMessage = s.operationCancelledMsg
                                } catch (e: Exception) {
                                    addLog("ADB Sideload error: ${e.message}")
                                    progressFraction = 0f
                                    progressLabel = ""
                                    isStatusError = true
                                    statusMessage = e.message ?: "ADB Sideload Error"
                                } finally {
                                    FlashForegroundService.stop(this@MainActivity)
                                    resetOperationCancellation()
                                    isBusy = false
                                }
                            }
                        }
                    )

                    2 -> {
                        val targetProfile = remember(activeAdb?.banner, fastbootInfo, samAtInfo) {
                            CustomRomRecoveryEngine.buildTargetProfile(
                                adbBanner = activeAdb?.banner.orEmpty(),
                                fastbootProduct = fastbootInfo?.product.orEmpty(),
                                fastbootSlot = fastbootInfo?.currentSlot.orEmpty(),
                                samModel = samAtInfo?.model.orEmpty()
                            )
                        }
                        val targetLabel = when {
                            activeAdb != null -> "ADB (${adbModeState.ifBlank { activeAdb?.adbMode.orEmpty() }})"
                            activeFastboot != null -> "Fastboot (${fastbootInfo?.product?.ifBlank { "ready" } ?: "ready"})"
                            activeDownloadMode != null -> "Download Mode (Loke)"
                            else -> if (currentLanguage == AppLanguage.FA) "متصل نیست" else "Not Connected"
                        }
                        RootAndToolkitTab(
                            isFa = currentLanguage == AppLanguage.FA,
                            isBusy = isBusy,
                            rootStatus = rootStatusState,
                            onToggleRootOptIn = { toggleRootOptIn(it) },
                            onProbeRootNow = { probeRootAccessAsync() },
                            onResetHostUsbWithRoot = {
                                scope.launch {
                                    isBusy = true
                                    try {
                                        withContext(Dispatchers.IO) {
                                            RootEngine.resetHostUsbOtgWithRoot { addLog(it) }
                                        }
                                        refreshUsbDevices()
                                        isStatusError = false
                                        statusMessage = "دسترسی پورت USB OTG با روت بازنشانی شد ✅"
                                    } catch (e: Exception) {
                                        isStatusError = true
                                        statusMessage = e.message ?: "Root USB Reset Error"
                                    } finally {
                                        isBusy = false
                                    }
                                }
                            },
                            onBackupHostPartitions = {
                                scope.launch {
                                    isBusy = true
                                    progressFraction = 0.25f
                                    progressLabel = "بکاپ روت Boot / Recovery..."
                                    try {
                                        val resMsg = withContext(Dispatchers.IO) {
                                            RootEngine.backupHostPartitions(
                                                partitions = listOf("boot", "init_boot", "recovery", "vendor_boot"),
                                                activeSlot = rootStatusState.activeSlot,
                                                onLog = { addLog(it) }
                                            )
                                        }
                                        progressFraction = 1f
                                        isStatusError = false
                                        statusMessage = "بکاپ ذخیره شد: $resMsg"
                                    } catch (e: Exception) {
                                        isStatusError = true
                                        statusMessage = e.message ?: "Root Backup Error"
                                    } finally {
                                        progressFraction = 0f
                                        isBusy = false
                                    }
                                }
                            },
                            queueTargetMode = queueTargetMode,
                            onQueueTargetModeChange = { queueTargetMode = it },
                            queueItems = queueItems,
                            onPickQueueFilesReplace = { queueMultiPickerReplace.launch(arrayOf("*/*")) },
                            onPickQueueFilesAppend = { queueMultiPickerAppend.launch(arrayOf("*/*")) },
                            onClearQueue = { queueItems.clear() },
                            onToggleQueueItem = { id, checked ->
                                val idx = queueItems.indexOfFirst { it.id == id }
                                if (idx >= 0) queueItems[idx] = queueItems[idx].copy(enabled = checked)
                            },
                            onCycleQueueItemType = { id ->
                                val idx = queueItems.indexOfFirst { it.id == id }
                                if (idx >= 0) {
                                    val allTypes = QueueItemType.values()
                                    val next = allTypes[(queueItems[idx].type.ordinal + 1) % allTypes.size]
                                    queueItems[idx] = queueItems[idx].copy(type = next)
                                }
                            },
                            onMoveQueueItem = { id, delta ->
                                val idx = queueItems.indexOfFirst { it.id == id }
                                val targetIdx = idx + delta
                                if (idx >= 0 && targetIdx in queueItems.indices) {
                                    val item = queueItems.removeAt(idx)
                                    queueItems.add(targetIdx, item)
                                }
                            },
                            onRemoveQueueItem = { id -> queueItems.removeAll { it.id == id } },
                            queueBackupBeforeFlash = queueBackupBeforeFlash,
                            onQueueBackupBeforeFlashChange = { queueBackupBeforeFlash = it },
                            queueWipeCacheAfterZips = queueWipeCacheAfterZips,
                            onQueueWipeCacheChange = { queueWipeCacheAfterZips = it },
                            queuePostReboot = queuePostReboot,
                            onQueuePostRebootChange = { queuePostReboot = it },
                            targetAdbReady = activeAdb != null,
                            targetFastbootReady = activeFastboot != null,
                            targetModeLabel = targetLabel,
                            onExecuteQueueOnHostRoot = {
                                scope.launch {
                                    resetOperationCancellation()
                                    isBusy = true
                                    progressFraction = 0.02f
                                    progressLabel = "اجرای صف Flashify..."
                                    FlashForegroundService.update(
                                        this@MainActivity,
                                        "Root Flashify Queue",
                                        s.notifFlashKeepConnected,
                                        1
                                    )
                                    try {
                                        val msg = withContext(Dispatchers.IO) {
                                            RootEngine.executeHostMultiQueue(
                                                context = this@MainActivity,
                                                items = queueItems.toList(),
                                                activeSlot = rootStatusState.activeSlot,
                                                createAutoBackup = queueBackupBeforeFlash,
                                                wipeCacheAfterZips = queueWipeCacheAfterZips,
                                                postReboot = queuePostReboot,
                                                onLog = { addLog(it) },
                                                onProgress = { frac, lbl ->
                                                    runOnUiThread {
                                                        progressFraction = frac.coerceIn(0.01f, 1f)
                                                        progressLabel = lbl
                                                    }
                                                }
                                            )
                                        }
                                        progressFraction = 1f
                                        isStatusError = false
                                        statusMessage = msg
                                    } catch (e: Exception) {
                                        addLog("Root Multi-Queue Error: ${e.message}")
                                        progressFraction = 0f
                                        isStatusError = true
                                        statusMessage = e.message ?: "Root Queue Error"
                                    } finally {
                                        FlashForegroundService.stop(this@MainActivity)
                                        resetOperationCancellation()
                                        isBusy = false
                                    }
                                }
                            },
                            onExecuteQueueOnTargetOtg = {
                                val adb = activeAdb
                                val fb = activeFastboot
                                val enabled = queueItems.filter { it.enabled }
                                if (enabled.isEmpty()) return@RootAndToolkitTab
                                scope.launch {
                                    resetOperationCancellation()
                                    isBusy = true
                                    progressFraction = 0.02f
                                    progressLabel = "ارسال صف روی گوشی دوم (OTG)..."
                                    FlashForegroundService.update(
                                        this@MainActivity,
                                        "OTG Multi-Queue Flash",
                                        s.notifFlashKeepConnected,
                                        1
                                    )
                                    try {
                                        val msg = withContext(Dispatchers.IO) {
                                            val zipEntries = enabled.filter { it.type.isZipPackage }
                                            val imgEntries = enabled.filter { !it.type.isZipPackage }
                                            if (imgEntries.isNotEmpty() && fb != null) {
                                                for ((i, img) in imgEntries.withIndex()) {
                                                    if (operationCancelled) throw CancellationException(s.operationCancelledMsg)
                                                    fb.flashUri(
                                                        resolver = contentResolver,
                                                        partition = img.type.defaultPartition,
                                                        uri = img.uri,
                                                        fileName = img.name,
                                                        fileSize = img.size,
                                                        onLog = { addLog(it) },
                                                        onProgress = { sent, total ->
                                                            val frac = ((i.toFloat() + (sent.toFloat() / maxOf(total, 1L))) / enabled.size.toFloat())
                                                            runOnUiThread {
                                                                progressFraction = frac.coerceIn(0.01f, 1f)
                                                                progressLabel = "Fastboot ${img.type.defaultPartition}: ${img.name}"
                                                            }
                                                        },
                                                        isCancelled = { operationCancelled }
                                                    )
                                                }
                                            }
                                            when {
                                                zipEntries.isNotEmpty() && adb != null -> {
                                                    val triples = zipEntries.map { Triple(it.uri, it.name, it.size) }
                                                    adb.flashZipQueueInTarget(
                                                        resolver = contentResolver,
                                                        items = triples,
                                                        wipeCacheAfter = queueWipeCacheAfterZips,
                                                        rebootToSystemAfter = queuePostReboot == PostQueueRebootAction.SYSTEM,
                                                        onLog = { addLog(it) },
                                                        onProgress = { idx, cnt, sent, tot, fname ->
                                                            val frac = (idx.toFloat() + (sent.toFloat() / maxOf(tot, 1L))) / maxOf(cnt, 1).toFloat()
                                                            runOnUiThread {
                                                                progressFraction = frac.coerceIn(0.01f, 1f)
                                                                progressLabel = "[${idx + 1}/$cnt] $fname"
                                                            }
                                                        },
                                                        isCancelled = { operationCancelled }
                                                    )
                                                }
                                                imgEntries.isNotEmpty() && fb != null -> {
                                                    if (queuePostReboot == PostQueueRebootAction.SYSTEM) {
                                                        runCatching { fb.sendCommand("reboot") }
                                                    } else if (queuePostReboot == PostQueueRebootAction.RECOVERY) {
                                                        runCatching { fb.sendCommand("reboot-recovery") }
                                                    }
                                                    "${imgEntries.size} ایمیج در Fastboot گوشی دوم فلش شد ✅"
                                                }
                                                else -> throw IllegalStateException(
                                                    "برای صف ZIP گوشی دوم را در ADB/TWRP (یا اندروید روت‌شده) و برای ایمیج .img در Fastboot متصل کنید."
                                                )
                                            }
                                        }
                                        progressFraction = 1f
                                        isStatusError = false
                                        statusMessage = msg
                                    } catch (_: CancellationException) {
                                        addLog(s.operationCancelledMsg)
                                        progressFraction = 0f
                                        statusMessage = s.operationCancelledMsg
                                    } catch (e: Exception) {
                                        addLog("Target Multi-Queue Error: ${e.message}")
                                        progressFraction = 0f
                                        isStatusError = true
                                        statusMessage = e.message ?: "Target Queue Error"
                                    } finally {
                                        FlashForegroundService.stop(this@MainActivity)
                                        resetOperationCancellation()
                                        isBusy = false
                                    }
                                }
                            },
                            hostSpecProfile = hostSpecProfile,
                            usbTargetSpecProfile = targetProfile,
                            onlineCheckResult = onlineCheckResult,
                            isCheckingOnlineAvail = isCheckingOnlineAvail,
                            onCheckOnlineAvailability = { codename ->
                                if (!isCheckingOnlineAvail) {
                                    isCheckingOnlineAvail = true
                                    scope.launch {
                                        try {
                                            val res = withContext(Dispatchers.IO) {
                                                CustomRomRecoveryEngine.probeOnlineAvailability(codename)
                                            }
                                            onlineCheckResult = res
                                            addLog("Online check [$codename]: TWRP=${res.twrpOfficial} · OFox=${res.orangeFoxOfficial} · Lineage=${res.lineageOfficial}")
                                        } finally {
                                            isCheckingOnlineAvail = false
                                        }
                                    }
                                }
                            },
                            onOpenExternalUrl = { url -> openExternalUrl(url) },
                            huaweiFbInfo = huaweiFbInfo,
                            huaweiUpdateEntries = huaweiUpdateEntries,
                            huaweiUpdateFileName = huaweiUpdateFileName,
                            onReadHuaweiFastbootInfo = {
                                val fb = activeFastboot ?: return@RootAndToolkitTab
                                scope.launch {
                                    isBusy = true
                                    try {
                                        val info = withContext(Dispatchers.IO) {
                                            HuaweiHonorProtocol.readFastbootHuaweiInfo(fb) { addLog(it) }
                                        }
                                        huaweiFbInfo = info
                                        isStatusError = false
                                        statusMessage = "اطلاعات Huawei/Honor خوانده شد: ${info.model.ifBlank { "OK" }}"
                                    } catch (e: Exception) {
                                        isStatusError = true
                                        statusMessage = e.message ?: "Huawei Fastboot Error"
                                    } finally {
                                        isBusy = false
                                    }
                                }
                            },
                            onSendHuaweiUnlockCode = { code, relock ->
                                val fb = activeFastboot ?: return@RootAndToolkitTab
                                scope.launch {
                                    isBusy = true
                                    try {
                                        val res = withContext(Dispatchers.IO) {
                                            HuaweiHonorProtocol.sendHuaweiUnlockCode(fb, code, relock) { addLog(it) }
                                        }
                                        isStatusError = false
                                        statusMessage = res
                                    } catch (e: Exception) {
                                        isStatusError = true
                                        statusMessage = e.message ?: "Huawei Unlock Error"
                                    } finally {
                                        isBusy = false
                                    }
                                }
                            },
                            onPickHuaweiUpdateApp = { huaweiUpdatePicker.launch(arrayOf("*/*")) },
                            onExtractHuaweiEntry = { entry ->
                                pendingHuaweiExtractEntry = entry
                                huaweiExtractCreateLauncher.launch("${entry.fastbootPartitionHint}.img")
                            },
                            onSendHuaweiEntryToFastboot = { entry ->
                                val fb = activeFastboot ?: return@RootAndToolkitTab
                                val srcUri = huaweiUpdateUri ?: return@RootAndToolkitTab
                                scope.launch {
                                    resetOperationCancellation()
                                    isBusy = true
                                    progressFraction = 0.05f
                                    progressLabel = "استخراج و فلش ${entry.fastbootPartitionHint}..."
                                    FlashForegroundService.update(
                                        this@MainActivity,
                                        "Huawei Flash ${entry.fastbootPartitionHint}",
                                        s.notifFlashKeepConnected,
                                        1
                                    )
                                    try {
                                        val tempImg = java.io.File(cacheDir, "hw_part_${entry.fastbootPartitionHint}.img")
                                        withContext(Dispatchers.IO) {
                                            try {
                                                HuaweiHonorProtocol.extractEntryToUri(
                                                    resolver = contentResolver,
                                                    sourceUri = srcUri,
                                                    entry = entry,
                                                    destUri = Uri.fromFile(tempImg),
                                                    onProgress = { d, t ->
                                                        val f = if (t > 0L) (d.toFloat() / t.toFloat()) * 0.45f else 0.2f
                                                        runOnUiThread { progressFraction = f.coerceIn(0.02f, 0.45f) }
                                                    }
                                                )
                                                fb.flashUri(
                                                    resolver = contentResolver,
                                                    partition = entry.fastbootPartitionHint,
                                                    uri = Uri.fromFile(tempImg),
                                                    fileName = tempImg.name,
                                                    fileSize = tempImg.length(),
                                                    onLog = { addLog(it) },
                                                    onProgress = { sent, tot ->
                                                        val f = 0.45f + (sent.toFloat() / maxOf(tot, 1L)) * 0.55f
                                                        runOnUiThread { progressFraction = f.coerceIn(0.45f, 1f) }
                                                    },
                                                    isCancelled = { operationCancelled }
                                                )
                                            } finally {
                                                runCatching { tempImg.delete() }
                                            }
                                        }
                                        progressFraction = 1f
                                        isStatusError = false
                                        statusMessage = "پارتیشن ${entry.fastbootPartitionHint} هواوی فلش شد ✅"
                                    } catch (e: Exception) {
                                        addLog("Huawei Fastboot Flash Error: ${e.message}")
                                        isStatusError = true
                                        statusMessage = e.message ?: "Huawei Flash Error"
                                    } finally {
                                        FlashForegroundService.stop(this@MainActivity)
                                        resetOperationCancellation()
                                        isBusy = false
                                    }
                                }
                            },
                            onHuaweiAdbShortcut = { mode ->
                                val adb = activeAdb ?: return@RootAndToolkitTab
                                scope.launch {
                                    isBusy = true
                                    try {
                                        withContext(Dispatchers.IO) { adb.reboot(mode) }
                                        isStatusError = false
                                        statusMessage = "دستور انتقال هواوی به $mode ارسال شد ✅"
                                    } catch (e: Exception) {
                                        isStatusError = true
                                        statusMessage = e.message ?: "Huawei ADB Error"
                                    } finally {
                                        isBusy = false
                                    }
                                }
                            },
                            onBridgeAction = { act ->
                                when (act) {
                                    InAppBridgeAction.OPEN_DOWNLOAD_MODE -> selectedTab = 0
                                    InAppBridgeAction.OPEN_ADB_FASTBOOT,
                                    InAppBridgeAction.OPEN_SAM_CSC -> selectedTab = 1
                                    InAppBridgeAction.OPEN_HUAWEI_MODULE,
                                    InAppBridgeAction.OPEN_ROOT_QUEUE,
                                    InAppBridgeAction.OPEN_RECOVERY_ROM_FINDER -> selectedTab = 2
                                }
                            },
                            formatBytes = ::formatBytes
                        )
                    }

                    3 -> GuideTab(s = s)
                    4 -> LogsTab(
                        s = s,
                        onOpenBugReport = { showBugReportDialog = true }
                    )
                    else -> SettingsAndAboutTab(
                        s = s,
                        selectedLanguage = currentLanguage,
                        onSelectLanguage = { setAppLanguage(it, markInitialChosen = true) },
                        rootStatus = rootStatusState,
                        onToggleRootOptIn = { toggleRootOptIn(it) },
                        onProbeRootNow = { probeRootAccessAsync() },
                        autoCheckUpdates = autoCheckUpdates,
                        onAutoCheckUpdatesChange = { persistAutoCheckUpdates(it) },
                        isCheckingUpdate = isCheckingUpdate,
                        updateCheckResult = updateCheckResult,
                        updateCheckError = updateCheckError,
                        onCheckUpdatesNow = { runUpdateCheck(quiet = false) },
                        onOpenBugReport = { showBugReportDialog = true },
                        onShowDisclaimer = { showDisclaimerDialog = true },
                        onOpenRepo = { openExternalUrl(GITHUB_REPO_URL) },
                        onOpenReleases = { openExternalUrl(GITHUB_RELEASES_URL) }
                    )
                }
            }
        }
    }

    @Composable
    private fun LanguagePickerDialog(
        s: UiStrings,
        onSelectLanguage: (AppLanguage) -> Unit
    ) {
        AlertDialog(
            onDismissRequest = { /* Mandatory on first launch */ },
            containerColor = Color(0xFF111827),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCBD5E1),
            icon = {
                Icon(
                    Icons.Default.Language,
                    contentDescription = null,
                    tint = Color(0xFF60A5FA),
                    modifier = Modifier.size(34.dp)
                )
            },
            title = {
                Text(
                    text = s.langDialogTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = s.langDialogSubtitle,
                        fontSize = 12.sp,
                        lineHeight = 19.sp
                    )
                    Button(
                        onClick = { onSelectLanguage(AppLanguage.FA) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.langPersianLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    OutlinedButton(
                        onClick = { onSelectLanguage(AppLanguage.EN) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.langEnglishLabel, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            },
            confirmButton = {}
        )
    }

    @Composable
    private fun SafetyDisclaimerDialog(
        s: UiStrings,
        mandatory: Boolean,
        onAccept: () -> Unit,
        onCloseOnly: () -> Unit
    ) {
        var checked by remember { mutableStateOf(!mandatory) }

        AlertDialog(
            onDismissRequest = { if (!mandatory) onCloseOnly() },
            containerColor = Color(0xFF111827),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCBD5E1),
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = s.disclaimerTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.disclaimerLead,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(text = s.disclaimerBullet1, fontSize = 12.sp, lineHeight = 19.sp)
                    Text(text = s.disclaimerBullet2, fontSize = 12.sp, lineHeight = 19.sp)
                    Text(text = s.disclaimerBullet3, fontSize = 12.sp, lineHeight = 19.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0B1220), RoundedCornerShape(10.dp))
                            .padding(8.dp)
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { checked = it })
                        Text(
                            text = s.disclaimerCheckbox,
                            fontSize = 12.sp,
                            color = Color(0xFFE2E8F0)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onAccept,
                    enabled = checked,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Text(s.disclaimerConfirm)
                }
            },
            dismissButton = if (!mandatory) {
                {
                    OutlinedButton(onClick = onCloseOnly) {
                        Text(s.closeBtn)
                    }
                }
            } else null
        )
    }

    @Composable
    private fun UsbConnectionCard(
        s: UiStrings,
        enhancedSpeed: Boolean,
        onBrowseUsbFlash: () -> Unit
    ) {
        val connected = activeBinding != null || activeDownloadMode != null
        var showWireless by remember { mutableStateOf(false) }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (connected) s.usbConnectedTitle else s.usbStatusTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 2,
                        color = if (connected) Color(0xFF34D399) else Color.White,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    if (connected) {
                        OutlinedButton(
                            onClick = { disconnectActive() },
                            enabled = !isBusy,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.UsbOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(s.usbDisconnect, fontSize = 12.sp)
                        }
                    } else {
                        Button(
                            onClick = {
                                refreshUsbDevices()
                                val best = attachedDevices.minByOrNull { usbConnectPriority(it) }
                                if (best != null) {
                                    if (NativeUsbCore.detectProtocol(best) == DetectedProtocol.USB_MASS_STORAGE) {
                                        val desc = NativeUsbCore.describeDevice(best)
                                        isStatusError = false
                                        statusMessage = s.usbMassStorageStatus(desc)
                                        onBrowseUsbFlash()
                                    } else {
                                        requestPermissionAndConnect(best)
                                    }
                                } else {
                                    addLog("OTG scan: no device attached (plug OTG adapter into host phone, regular cable into target phone).")
                                }
                            },
                            enabled = !isBusy,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(s.usbScanConnect, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }

                Text(
                    text = statusMessage,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = if (isStatusError) Color(0xFFFCA5A5) else Color(0xFF94A3B8),
                    maxLines = if (isStatusError) 6 else 3,
                    overflow = TextOverflow.Ellipsis
                )

                if (connected && activeAdb != null && adbModeState.isNotBlank()) {
                    Text(
                        text = s.adbModeBadge(adbModeState),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (adbModeState.equals("sideload", ignoreCase = true)) {
                            Color(0xFFFCD34D)
                        } else {
                            Color(0xFF34D399)
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val boundDriver = activeBinding?.driverProfile?.driverLabel
                if (connected && !boundDriver.isNullOrBlank()) {
                    Text(
                        text = s.usbDriverLabel(boundDriver),
                        fontSize = 11.sp,
                        color = Color(0xFF60A5FA),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (!connected && attachedDevices.isNotEmpty()) {
                    HorizontalDivider(color = Color(0xFF1E293B))
                    attachedDevices.forEach { dev ->
                        val proto = NativeUsbCore.detectProtocol(dev)
                        val driver = NativeUsbCore.describeDriver(dev)
                        val isMassStorage = proto == DetectedProtocol.USB_MASS_STORAGE
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = NativeUsbCore.describeDevice(dev),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFE2E8F0)
                                )
                                Text(
                                    text = "${s.usbDetectedProto(proto.name)} · ${driver.driverLabel}",
                                    fontSize = 11.sp,
                                    color = if (isMassStorage) Color(0xFF34D399) else Color(0xFF60A5FA),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            OutlinedButton(
                                onClick = {
                                    if (isMassStorage) {
                                        onBrowseUsbFlash()
                                    } else {
                                        requestPermissionAndConnect(dev)
                                    }
                                },
                                enabled = !isBusy
                            ) {
                                Text(
                                    text = if (isMassStorage) "SAF" else s.usbConnect,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (attachedDevices.any { NativeUsbCore.detectProtocol(it) == DetectedProtocol.USB_MASS_STORAGE }) {
                        OutlinedButton(
                            onClick = onBrowseUsbFlash,
                            enabled = !isBusy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF34D399))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.usbBrowseFlashBtn, fontSize = 12.sp, color = Color(0xFF34D399), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                if (!connected) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0B1220), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .clickable { showWireless = !showWireless }
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Default.Wifi,
                                contentDescription = null,
                                tint = Color(0xFF38BDF8),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = s.usbWirelessToggleTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFCBD5E1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (showWireless) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(visible = showWireless) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = wirelessHost,
                                onValueChange = { wirelessHost = it },
                                label = { Text(s.wirelessIpLabel, fontSize = 11.sp) },
                                textStyle = TextStyle(textDirection = TextDirection.Ltr),
                                singleLine = true,
                                modifier = Modifier.weight(1.5f)
                            )
                            OutlinedTextField(
                                value = wirelessPort,
                                onValueChange = { wirelessPort = it },
                                label = { Text(s.wirelessPortLabel, fontSize = 11.sp) },
                                textStyle = TextStyle(textDirection = TextDirection.Ltr),
                                singleLine = true,
                                modifier = Modifier.weight(0.9f)
                            )
                            Button(
                                onClick = { connectWirelessDownloadMode(wirelessHost, wirelessPort, enhancedSpeed) },
                                enabled = !isBusy,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
                            ) {
                                Text(s.wirelessConnectBtn, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun SafFlashBrowserDialog(
        s: UiStrings,
        entries: List<SafTreeFileEntry>,
        onPickAnotherFolder: () -> Unit,
        onAutoLoadSamsungSlots: () -> Unit,
        onAssignEntry: (SafTreeFileEntry, String) -> Unit,
        onDismiss: () -> Unit
    ) {
        val samCount = listOf("BL", "AP", "CP", "CSC", "UMS").count { key ->
            entries.any { it.detectedSlot == key }
        }
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF111827),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCBD5E1),
            icon = {
                Icon(
                    Icons.Default.FolderOpen,
                    contentDescription = null,
                    tint = Color(0xFF34D399),
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = s.safBrowserTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.safBrowserDesc,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = Color(0xFF94A3B8)
                    )
                    if (samCount > 0) {
                        Button(
                            onClick = onAutoLoadSamsungSlots,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = s.safBrowserAutoFillSamBtn(samCount),
                                fontSize = 12.sp,
                                maxLines = 2
                            )
                        }
                    }
                    if (entries.isEmpty()) {
                        Text(
                            text = s.safBrowserEmpty,
                            fontSize = 12.sp,
                            color = Color(0xFFFCA5A5),
                            lineHeight = 18.sp
                        )
                    } else {
                        entries.take(40).forEach { entry ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0B1220), RoundedCornerShape(10.dp))
                                    .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                                    .padding(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = entry.relativePath,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFFF1F5F9),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${entry.detectedSlot ?: "FILE"} · ${formatBytes(entry.size)}",
                                        fontSize = 10.sp,
                                        color = Color(0xFF60A5FA)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        when (entry.detectedSlot) {
                                            "BL", "AP", "CP", "CSC", "UMS", "PIT" -> {
                                                val targetSlot = entry.detectedSlot
                                                OutlinedButton(
                                                    onClick = { onAssignEntry(entry, targetSlot) },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(28.dp)
                                                ) {
                                                    Text("-> $targetSlot", fontSize = 10.sp)
                                                }
                                            }
                                            "ZIP", "APK" -> {
                                                OutlinedButton(
                                                    onClick = { onAssignEntry(entry, "TWRP") },
                                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(28.dp)
                                                ) {
                                                    Text("TWRP", fontSize = 10.sp)
                                                }
                                                OutlinedButton(
                                                    onClick = { onAssignEntry(entry, "SIDELOAD") },
                                                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(28.dp)
                                                ) {
                                                    Text("Sideload", fontSize = 10.sp)
                                                }
                                            }
                                            "IMG" -> {
                                                OutlinedButton(
                                                    onClick = { onAssignEntry(entry, "FASTBOOT") },
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                    modifier = Modifier.height(28.dp)
                                                ) {
                                                    Text("Fastboot", fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(onClick = onPickAnotherFolder) {
                    Text(s.safBrowserPickAnotherBtn, fontSize = 11.sp)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismiss) {
                    Text(s.closeBtn, fontSize = 11.sp)
                }
            }
        )
    }

    @Composable
    private fun DownloadModeFourFileTab(
        usbStatusHeader: @Composable () -> Unit,
        s: UiStrings,
        slotFiles: Map<String, PickedFile>,
        onBrowseUsbFlash: () -> Unit,
        postFlashRebootMode: DownloadModeRebootMode,
        onPostFlashRebootModeChange: (DownloadModeRebootMode) -> Unit,
        verifyMd5: Boolean,
        onVerifyMd5Change: (Boolean) -> Unit,
        enhancedSpeed: Boolean,
        onEnhancedSpeedChange: (Boolean) -> Unit,
        autoRepartitionCsc: Boolean,
        onAutoRepartitionCscChange: (Boolean) -> Unit,
        eraseUserdata: Boolean,
        onEraseUserdataChange: (Boolean) -> Unit,
        tflashMode: Boolean,
        onTflashModeChange: (Boolean) -> Unit,
        repartitionMode: Boolean,
        onRepartitionModeChange: (Boolean) -> Unit,
        abSlot: DownloadModeAbSlot,
        onAbSlotChange: (DownloadModeAbSlot) -> Unit,
        customPitFile: PickedFile?,
        onPickPitFile: () -> Unit,
        onClearPitFile: () -> Unit,
        scannedPartitions: List<ScannedPartitionItem>,
        excludedPartitionKeys: Map<String, Boolean>,
        onTogglePartition: (String, Boolean) -> Unit,
        onPickSlot: (String) -> Unit,
        onToggleSlot: (String, Boolean) -> Unit,
        onClearSlot: (String) -> Unit,
        onClearAllSlots: () -> Unit,
        onReadPit: () -> Unit,
        onInspectPartitions: () -> Unit,
        onRebootDevice: () -> Unit,
        onRedownloadDevice: () -> Unit,
        onShutdownDevice: () -> Unit,
        onStartFlash: () -> Unit,
        onFlashAllUsb: () -> Unit
    ) {
        val activeSlotCount = FIRMWARE_SLOTS.count { slotFiles[it.key]?.enabled == true }
        val dlReady = activeDownloadMode != null && !isBusy
        val usbDownloadTargetsCount = attachedDevices.count {
            NativeUsbCore.detectProtocol(it) == DetectedProtocol.DOWNLOAD_MODE
        }
        var showAdvanced by remember { mutableStateOf(false) }
        val hasAbDevicePit = pitEntries.any {
            it.partitionName.endsWith("_a", ignoreCase = true) ||
                it.partitionName.endsWith("_b", ignoreCase = true)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            usbStatusHeader()
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.slotsTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (slotFiles.isNotEmpty() || customPitFile != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            OutlinedButton(
                                onClick = onClearAllSlots,
                                enabled = !isBusy,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = s.clearAllFilesBtn,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = s.clearAllFilesBtn,
                                    fontSize = 11.sp,
                                    color = Color(0xFFFCA5A5),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Text(text = s.slotsDesc, fontSize = 12.sp, color = Color(0xFF94A3B8))

                    OutlinedButton(
                        onClick = onBrowseUsbFlash,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.usbBrowseFlashBtn,
                            fontSize = 12.sp,
                            color = Color(0xFF34D399),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    FIRMWARE_SLOTS.forEach { slotMeta ->
                        val picked = slotFiles[slotMeta.key]
                        val slotTitle = when (slotMeta.key) {
                            "BL" -> s.slotBlTitle
                            "AP" -> s.slotApTitle
                            "CP" -> s.slotCpTitle
                            "CSC" -> s.slotCscTitle
                            else -> s.slotUmsTitle
                        }
                        val slotHint = when (slotMeta.key) {
                            "BL" -> s.slotBlHint
                            "AP" -> s.slotApHint
                            "CP" -> s.slotCpHint
                            "CSC" -> s.slotCscHint
                            else -> s.slotUmsHint
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0B1220), RoundedCornerShape(12.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (picked != null && picked.enabled) slotMeta.accent.copy(alpha = 0.6f) else Color(0xFF1E293B),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = picked?.enabled == true,
                                enabled = picked != null && !isBusy,
                                onCheckedChange = { checked -> onToggleSlot(slotMeta.key, checked) }
                            )

                            OutlinedButton(
                                onClick = { onPickSlot(slotMeta.key) },
                                enabled = !isBusy,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                modifier = Modifier.width(62.dp)
                            ) {
                                Text(
                                    text = slotMeta.key,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold,
                                    color = slotMeta.accent,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                if (picked != null) {
                                    Text(
                                        text = picked.name,
                                        fontSize = 12.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFF1F5F9),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$slotTitle · ${formatBytes(picked.size)}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                } else {
                                    Text(
                                        text = slotTitle,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFFCBD5E1)
                                    )
                                    Text(
                                        text = slotHint,
                                        fontSize = 11.sp,
                                        color = Color(0xFF64748B)
                                    )
                                }
                            }

                            if (picked != null && !isBusy) {
                                IconButton(onClick = { onClearSlot(slotMeta.key) }) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = s.clearBtn,
                                        tint = Color(0xFF94A3B8),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 4 Post-Flash Reboot Modes
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.postFlashActionTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFE2E8F0)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                DownloadModeRebootMode.REBOOT to s.rebootActionNormal,
                                DownloadModeRebootMode.REDOWNLOAD to s.rebootActionRedownload,
                                DownloadModeRebootMode.SHUTDOWN to s.rebootActionShutdown,
                                DownloadModeRebootMode.STAY to s.rebootActionStay
                            ).forEach { (mode, label) ->
                                val selected = postFlashRebootMode == mode
                                if (selected) {
                                    Button(
                                        onClick = { onPostFlashRebootModeChange(mode) },
                                        enabled = !isBusy,
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(label, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onPostFlashRebootModeChange(mode) },
                                        enabled = !isBusy,
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(label, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.verifyMd5Label,
                            fontSize = 13.sp,
                            color = Color(0xFFE2E8F0),
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = verifyMd5, onCheckedChange = onVerifyMd5Change)
                    }

                    // Expandable Advanced Options (A/B, Enhanced Speed, CSC Auto Re-Partition, Erase Userdata, TFlash, PIT)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0B1220), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .clickable { showAdvanced = !showAdvanced }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.advancedOptionsTitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasAbDevicePit || eraseUserdata || tflashMode || repartitionMode || autoRepartitionCsc || enhancedSpeed) Color(0xFF60A5FA) else Color(0xFFCBD5E1),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = if (showAdvanced) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    AnimatedVisibility(visible = showAdvanced) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0B1220), RoundedCornerShape(12.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = s.abSlotTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF93C5FD)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    DownloadModeAbSlot.AUTO to s.abAutoLabel,
                                    DownloadModeAbSlot.SLOT_A to s.abSlotALabel,
                                    DownloadModeAbSlot.SLOT_B to s.abSlotBLabel,
                                    DownloadModeAbSlot.BOTH to s.abBothLabel
                                ).forEach { (slotOption, label) ->
                                    val selected = abSlot == slotOption
                                    if (selected) {
                                        Button(
                                            onClick = { onAbSlotChange(slotOption) },
                                            enabled = !isBusy,
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(label, fontSize = 10.sp, maxLines = 1)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { onAbSlotChange(slotOption) },
                                            enabled = !isBusy,
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(label, fontSize = 10.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = Color(0xFF1E293B))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.enhancedSpeedLabel, fontSize = 12.sp, color = Color(0xFF34D399), fontWeight = FontWeight.SemiBold)
                                    Text(s.enhancedSpeedHint, fontSize = 10.sp, color = Color(0xFF94A3B8), lineHeight = 14.sp)
                                }
                                Switch(checked = enhancedSpeed, onCheckedChange = onEnhancedSpeedChange)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.autoRepartitionCscLabel, fontSize = 12.sp, color = Color(0xFF93C5FD), fontWeight = FontWeight.SemiBold)
                                    Text(s.autoRepartitionCscHint, fontSize = 10.sp, color = Color(0xFF94A3B8), lineHeight = 14.sp)
                                }
                                Switch(checked = autoRepartitionCsc, onCheckedChange = onAutoRepartitionCscChange)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.eraseUserdataLabel, fontSize = 12.sp, color = Color(0xFFFCA5A5), fontWeight = FontWeight.SemiBold)
                                    Text(s.eraseUserdataHint, fontSize = 10.sp, color = Color(0xFF94A3B8), lineHeight = 14.sp)
                                }
                                Switch(checked = eraseUserdata, onCheckedChange = onEraseUserdataChange)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.tflashLabel, fontSize = 12.sp, color = Color(0xFFFCD34D), fontWeight = FontWeight.SemiBold)
                                    Text(s.tflashHint, fontSize = 10.sp, color = Color(0xFF94A3B8), lineHeight = 14.sp)
                                }
                                Switch(checked = tflashMode, onCheckedChange = onTflashModeChange)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(s.repartitionLabel, fontSize = 12.sp, color = Color(0xFFC084FC), fontWeight = FontWeight.SemiBold)
                                    Text(s.repartitionHint, fontSize = 10.sp, color = Color(0xFF94A3B8), lineHeight = 14.sp)
                                }
                                Switch(checked = repartitionMode, onCheckedChange = onRepartitionModeChange)
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onPickPitFile,
                                    enabled = !isBusy,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = customPitFile?.name ?: s.pickPitBtn,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (customPitFile != null && !isBusy) {
                                    OutlinedButton(
                                        onClick = onClearPitFile,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(s.clearPitText, fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReadPit,
                            enabled = dlReady,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.readPitBtn, fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onInspectPartitions,
                            enabled = dlReady && activeSlotCount > 0,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text(s.inspectPartitionsBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    // Standalone power commands: Reboot / Redownload / Shutdown
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onRebootDevice,
                            enabled = dlReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.rebootDeviceBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onRedownloadDevice,
                            enabled = dlReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.redownloadBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onShutdownDevice,
                            enabled = dlReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.shutdownBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Button(
                        onClick = onStartFlash,
                        enabled = dlReady && activeSlotCount > 0,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (activeSlotCount > 1) s.startFlashMultiBtn(activeSlotCount) else s.startFlashBtn,
                            fontSize = 13.sp,
                            maxLines = 1
                        )
                    }

                    if (usbDownloadTargetsCount >= 2) {
                        Button(
                            onClick = onFlashAllUsb,
                            enabled = !isBusy && activeSlotCount > 0,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Usb, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = s.flashAllUsbBtn(usbDownloadTargetsCount),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (multiTargetStatuses.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = s.multiTargetStatusTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF34D399)
                        )
                        multiTargetStatuses.forEach { (deviceLabel, status) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0B1220), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = deviceLabel,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFFE2E8F0),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = status,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = when {
                                        status == "PASS!" -> Color(0xFF34D399)
                                        status.startsWith("Error") -> Color(0xFFFCA5A5)
                                        else -> Color(0xFF60A5FA)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (scannedPartitions.isNotEmpty()) {
                val selectedCount = scannedPartitions.count { excludedPartitionKeys[it.key] != true }
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = s.partitionsSelectedTitle(selectedCount, scannedPartitions.size),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF93C5FD)
                        )
                        scannedPartitions.forEach { part ->
                            val included = excludedPartitionKeys[part.key] != true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF0B1220), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = included,
                                    enabled = !isBusy,
                                    onCheckedChange = { checked -> onTogglePartition(part.key, checked) }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "[${part.slotKey}] ${part.partitionName} (#${part.partitionId})",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        color = if (included) Color(0xFFF1F5F9) else Color(0xFF64748B)
                                    )
                                    Text(
                                        text = "${part.memberName} · ${formatBytes(part.uncompressedSize)}",
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 10.sp,
                                        color = Color(0xFF94A3B8)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (pitEntries.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = s.pitTableTitle(pitEntries.size),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        pitEntries.take(25).forEach { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "#${entry.partitionId} ${entry.partitionName}",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFFE2E8F0)
                                )
                                Text(
                                    text = entry.flashFilename.ifBlank { "-" },
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Color(0xFF60A5FA)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun AdbFastbootTab(
        usbStatusHeader: @Composable () -> Unit,
        s: UiStrings,
        adbMode: String,
        adbCommand: String,
        onAdbCommandChange: (String) -> Unit,
        adbOutput: String,
        onRunAdbShell: () -> Unit,
        onAdbReboot: (String) -> Unit,
        onAdbRebootSafeMode: () -> Unit,
        recoveryZipFile: PickedFile?,
        onPickRecoveryZip: () -> Unit,
        onClearRecoveryZip: () -> Unit,
        onDirectFlashRecoveryZip: () -> Unit,
        onStartTwrpSideload: () -> Unit,
        onCancelTwrpSideload: () -> Unit,
        onWipeRecoveryCache: () -> Unit,
        adbPushFile: PickedFile?,
        adbPushRemotePath: String,
        onAdbPushRemotePathChange: (String) -> Unit,
        onPickAdbPushFile: () -> Unit,
        onClearAdbPushFile: () -> Unit,
        onSendAdbPush: () -> Unit,
        onPickAndInstallApk: () -> Unit,
        recoveryRestoreFile: PickedFile?,
        onBackupRecovery: () -> Unit,
        onPickRecoveryRestoreFile: () -> Unit,
        onClearRecoveryRestoreFile: () -> Unit,
        onRestoreRecovery: () -> Unit,
        fastbootFile: PickedFile?,
        fastbootPartition: String,
        fastbootInfo: FastbootDeviceInfo?,
        onFastbootPartitionChange: (String) -> Unit,
        onPickFastbootFile: () -> Unit,
        onClearFastbootFile: () -> Unit,
        onInspectFastbootVars: () -> Unit,
        onFastbootFlash: () -> Unit,
        onFastbootCommand: (String) -> Unit,
        onFastbootEnterEdl: () -> Unit,
        samCscCode: String,
        onSamCscCodeChange: (String) -> Unit,
        samAtInfo: SamsungAtDeviceInfo?,
        onReadSamAtInfo: () -> Unit,
        onChangeSamCsc: (String) -> Unit,
        onRebootSamAt: () -> Unit,
        sideloadZipFile: PickedFile?,
        onSyncRecoveryZipToSideload: (PickedFile) -> Unit,
        onDownloadMagisk: () -> Unit,
        onConvertMagiskApkToZip: () -> Unit,
        onPickSideloadZip: () -> Unit,
        onClearSideloadZip: () -> Unit,
        onStartSideload: () -> Unit
    ) {
        val adbReady = activeAdb != null && !isBusy
        val isSideloadMode = adbMode.equals("sideload", ignoreCase = true)
        val isRecoveryMode = adbMode.equals("recovery", ignoreCase = true)
        val fbReady = activeFastboot != null && !isBusy
        val samAtReady = activeAtModem != null && !isBusy
        var pendingEdlTarget by remember { mutableStateOf<String?>(null) }
        var showOtherToolsInSideload by remember(isSideloadMode) { mutableStateOf(false) }
        var sideloadAutoSynced by remember(isSideloadMode) { mutableStateOf(false) }
        var autoSyncHandledForSession by remember(isSideloadMode) { mutableStateOf(false) }

        LaunchedEffect(isSideloadMode, recoveryZipFile) {
            if (isSideloadMode && !autoSyncHandledForSession && sideloadZipFile == null && recoveryZipFile != null) {
                val lowerName = recoveryZipFile.name.lowercase(Locale.US)
                if (lowerName.endsWith(".zip") || lowerName.endsWith(".apk")) {
                    autoSyncHandledForSession = true
                    onSyncRecoveryZipToSideload(recoveryZipFile)
                    sideloadAutoSynced = true
                }
            }
        }

        LaunchedEffect(sideloadZipFile) {
            if (sideloadZipFile == null || sideloadZipFile != recoveryZipFile) {
                sideloadAutoSynced = false
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            usbStatusHeader()

            if (isSideloadMode) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, Color(0xFFF59E0B).copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.UploadFile,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = s.sideloadReadyTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF451A03), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = s.adbModeBadge(adbMode),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFCD34D)
                            )
                        }

                        Text(
                            text = s.adbSideloadModeHint,
                            fontSize = 11.sp,
                            color = Color(0xFFFDE68A),
                            lineHeight = 16.sp
                        )

                        if (sideloadAutoSynced && sideloadZipFile != null) {
                            Text(
                                text = s.sideloadAutoSyncedNote(sideloadZipFile.name),
                                fontSize = 11.sp,
                                color = Color(0xFF34D399),
                                lineHeight = 16.sp
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    sideloadAutoSynced = false
                                    autoSyncHandledForSession = true
                                    onPickSideloadZip()
                                },
                                enabled = !isBusy,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = sideloadZipFile?.let { "${it.name} (${formatBytes(it.size)})" } ?: s.sideloadPickZip,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (sideloadZipFile != null && !isBusy) {
                                IconButton(
                                    onClick = {
                                        sideloadAutoSynced = false
                                        autoSyncHandledForSession = true
                                        onClearSideloadZip()
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = s.clearBtn,
                                        tint = Color(0xFFFCA5A5),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onStartSideload,
                            enabled = adbReady && sideloadZipFile != null,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.sideloadFlashBtn, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }

                        OutlinedButton(
                            onClick = onCancelTwrpSideload,
                            enabled = adbReady,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = s.twrpCancelSideloadBtn,
                                tint = Color(0xFFFCD34D),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = s.twrpCancelSideloadBtn,
                                fontSize = 12.sp,
                                color = Color(0xFFFCD34D),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = { showOtherToolsInSideload = !showOtherToolsInSideload },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (showOtherToolsInSideload) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = s.adbToolsCollapsedInSideloadTitle(showOtherToolsInSideload),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (!isSideloadMode || showOtherToolsInSideload) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = s.adbCardTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    if (adbMode.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (isSideloadMode) Color(0xFF451A03) else Color(0xFF0B253A),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = s.adbModeBadge(adbMode),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSideloadMode) Color(0xFFFCD34D) else Color(0xFF38BDF8)
                            )
                        }
                    }

                    if (isSideloadMode) {
                        Text(
                            text = s.adbSideloadModeHint,
                            fontSize = 11.sp,
                            color = Color(0xFFFBBF24),
                            lineHeight = 16.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { onAdbReboot("") },
                            enabled = adbReady && !isSideloadMode,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.adbRestartBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onAdbReboot("recovery") },
                            enabled = adbReady && !isSideloadMode,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Recovery", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onAdbReboot("download") },
                            enabled = adbReady && !isSideloadMode,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Download", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onAdbReboot("bootloader") },
                            enabled = adbReady && !isSideloadMode,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Fastboot", fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { pendingEdlTarget = "adb" },
                            enabled = adbReady && !isSideloadMode,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.adbEdlBtn, fontSize = 11.sp, maxLines = 1, color = Color(0xFFFBBF24), overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onAdbRebootSafeMode,
                            enabled = adbReady && !isSideloadMode,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.adbSafeModeBtn, fontSize = 11.sp, maxLines = 1, color = Color(0xFF34D399), overflow = TextOverflow.Ellipsis)
                        }
                    }

                    OutlinedTextField(
                        value = adbCommand,
                        onValueChange = onAdbCommandChange,
                        label = { Text(s.adbCmdLabel) },
                        textStyle = TextStyle(textDirection = TextDirection.Ltr),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = onRunAdbShell,
                        enabled = adbReady && !isSideloadMode && adbCommand.isNotBlank(),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.adbRunShellBtn)
                    }

                    if (adbOutput.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF020617), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = adbOutput,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFF34D399)
                            )
                        }
                    }
                }
            }

            // Custom Recovery (TWRP / OrangeFox) Direct Flash & ADB File Push Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF3B82F6).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.UploadFile,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = s.twrpCardTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }

                    Text(
                        text = s.twrpCardDesc,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 17.sp
                    )

                    if (isSideloadMode) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF451A03).copy(alpha = 0.75f), RoundedCornerShape(10.dp))
                                .border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = s.twrpSideloadActiveNotice,
                                fontSize = 11.sp,
                                color = Color(0xFFFDE68A),
                                lineHeight = 16.sp
                            )
                            OutlinedButton(
                                onClick = onCancelTwrpSideload,
                                enabled = adbReady,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = s.twrpCancelSideloadBtn,
                                    tint = Color(0xFFFCD34D),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = s.twrpCancelSideloadBtn,
                                    fontSize = 12.sp,
                                    color = Color(0xFFFCD34D),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPickRecoveryZip,
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = recoveryZipFile?.let { "${it.name} (${formatBytes(it.size)})" } ?: s.twrpPickZipBtn,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (recoveryZipFile != null && !isBusy) {
                            IconButton(onClick = onClearRecoveryZip) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = s.clearBtn,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onDirectFlashRecoveryZip,
                        enabled = adbReady && !isSideloadMode && recoveryZipFile != null,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.twrpDirectFlashBtn, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onStartTwrpSideload,
                            enabled = adbReady && !isSideloadMode,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.twrpStartSideloadBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onWipeRecoveryCache,
                            enabled = adbReady && !isSideloadMode,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.twrpWipeCacheBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    HorizontalDivider(color = Color(0xFF1F2937))

                    Text(
                        text = s.adbPushTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Color(0xFF93C5FD)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPickAdbPushFile,
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = adbPushFile?.let { "${it.name} (${formatBytes(it.size)})" } ?: s.adbPushPickBtn,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (adbPushFile != null && !isBusy) {
                            IconButton(onClick = onClearAdbPushFile) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = s.clearBtn,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = adbPushRemotePath,
                        onValueChange = onAdbPushRemotePathChange,
                        label = { Text(s.adbPushPathLabel, fontSize = 11.sp, maxLines = 1) },
                        placeholder = {
                            Text(
                                text = "/sdcard/Download/...",
                                fontSize = 12.sp,
                                style = TextStyle(textDirection = TextDirection.Ltr)
                            )
                        },
                        textStyle = TextStyle(textDirection = TextDirection.Ltr),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = onSendAdbPush,
                        enabled = adbReady && !isSideloadMode && adbPushFile != null && adbPushRemotePath.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.adbPushSendBtn, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = onPickAndInstallApk,
                        enabled = adbReady && !isSideloadMode && !isRecoveryMode,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.adbInstallApkBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Recovery Partition Backup & Restore Card (.img)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF8B5CF6).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            ) {
                var pendingRecoveryRestoreConfirm by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = Color(0xFFA78BFA),
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = s.recoveryBackupCardTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }

                    Text(
                        text = s.recoveryBackupCardDesc,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 17.sp
                    )

                    Button(
                        onClick = onBackupRecovery,
                        enabled = adbReady && !isSideloadMode,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.recoveryBackupStartBtn, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    HorizontalDivider(color = Color(0xFF1F2937))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPickRecoveryRestoreFile,
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = recoveryRestoreFile?.let { "${it.name} (${formatBytes(it.size)})" }
                                    ?: s.recoveryRestorePickBtn,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (recoveryRestoreFile != null && !isBusy) {
                            IconButton(onClick = onClearRecoveryRestoreFile) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = s.clearBtn,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = { pendingRecoveryRestoreConfirm = true },
                        enabled = recoveryRestoreFile != null && ((adbReady && !isSideloadMode) || fbReady),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.recoveryRestoreStartBtn,
                            fontSize = 12.sp,
                            color = Color(0xFFC4B5FD),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (pendingRecoveryRestoreConfirm && recoveryRestoreFile != null) {
                        val fileName = recoveryRestoreFile.name
                        AlertDialog(
                            onDismissRequest = { pendingRecoveryRestoreConfirm = false },
                            containerColor = Color(0xFF111827),
                            titleContentColor = Color.White,
                            textContentColor = Color(0xFFCBD5E1),
                            icon = {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(30.dp)
                                )
                            },
                            title = { Text(s.recoveryRestoreConfirmTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                            text = { Text(s.recoveryRestoreConfirmBody(fileName), fontSize = 12.sp, lineHeight = 19.sp) },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        pendingRecoveryRestoreConfirm = false
                                        onRestoreRecovery()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                                ) {
                                    Text(s.recoveryRestoreConfirmBtn)
                                }
                            },
                            dismissButton = {
                                OutlinedButton(onClick = { pendingRecoveryRestoreConfirm = false }) {
                                    Text(s.closeBtn)
                                }
                            }
                        )
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = s.fastbootCardTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp)

                    OutlinedTextField(
                        value = fastbootPartition,
                        onValueChange = onFastbootPartitionChange,
                        label = { Text(s.fastbootPartLabel) },
                        textStyle = TextStyle(textDirection = TextDirection.Ltr),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPickFastbootFile,
                            enabled = !isBusy,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = fastbootFile?.let { "${it.name} (${formatBytes(it.size)})" } ?: s.fastbootPickImg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (fastbootFile != null && !isBusy) {
                            IconButton(onClick = onClearFastbootFile) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = s.clearBtn,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        var pendingProtectedConfirm by remember { mutableStateOf(false) }

                        Button(
                            onClick = {
                                if (FastbootProtocol.isProtectedPartition(fastbootPartition)) {
                                    pendingProtectedConfirm = true
                                } else {
                                    onFastbootFlash()
                                }
                            },
                            enabled = fbReady && fastbootFile != null,
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Text(s.fastbootFlashBtn)
                        }
                        OutlinedButton(
                            onClick = { onFastbootCommand("reboot") },
                            enabled = fbReady,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.fastbootRebootBtn)
                        }

                        if (pendingProtectedConfirm) {
                            val targetPart = fastbootPartition.trim().ifBlank { "boot" }
                            AlertDialog(
                                onDismissRequest = { pendingProtectedConfirm = false },
                                containerColor = Color(0xFF111827),
                                titleContentColor = Color.White,
                                textContentColor = Color(0xFFCBD5E1),
                                icon = {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFFBBF24),
                                        modifier = Modifier.size(30.dp)
                                    )
                                },
                                title = { Text(s.fastbootProtectedConfirmTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                                text = { Text(s.fastbootProtectedConfirmBody(targetPart), fontSize = 12.sp, lineHeight = 19.sp) },
                                confirmButton = {
                                    Button(
                                        onClick = {
                                            pendingProtectedConfirm = false
                                            onFastbootFlash()
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                                    ) {
                                        Text(s.fastbootProtectedConfirmBtn)
                                    }
                                },
                                dismissButton = {
                                    OutlinedButton(onClick = { pendingProtectedConfirm = false }) {
                                        Text(s.closeBtn)
                                    }
                                }
                            )
                        }
                    }

                    // Fastboot Inspector + Fastbootd + A/B Slot switcher (inspired by OPxFlasher)
                    if (fastbootInfo != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF0B1220), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            val summary = buildList {
                                if (fastbootInfo.product.isNotBlank()) add("product=${fastbootInfo.product}")
                                if (fastbootInfo.currentSlot.isNotBlank()) add("slot=${fastbootInfo.currentSlot}")
                                if (fastbootInfo.isUserspace.isNotBlank()) add("fastbootd=${fastbootInfo.isUserspace}")
                                if (fastbootInfo.unlocked.isNotBlank()) add("unlocked=${fastbootInfo.unlocked}")
                                if (fastbootInfo.maxDownloadSize.isNotBlank()) add("max-dl=${fastbootInfo.maxDownloadSize}")
                            }.joinToString(" · ")
                            Text(
                                text = summary.ifBlank { "Fastboot connected" },
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                color = Color(0xFF93C5FD),
                                lineHeight = 15.sp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onInspectFastbootVars,
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1.3f)
                        ) {
                            Text(s.fastbootInspectBtn, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onFastbootCommand("reboot-fastboot") },
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.fastbootFastbootdBtn, fontSize = 10.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onFastbootCommand("set_active:a") },
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Text(s.fastbootSlotABtn, fontSize = 10.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onFastbootCommand("set_active:b") },
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(0.8f)
                        ) {
                            Text(s.fastbootSlotBBtn, fontSize = 10.sp, maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onFastbootCommand("reboot-recovery") },
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.fastbootRecoveryBtn, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onFastbootCommand("reboot-bootloader") },
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.fastbootBootloaderBtn, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { pendingEdlTarget = "fastboot" },
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.fastbootEdlBtn, fontSize = 10.sp, maxLines = 1, color = Color(0xFFFBBF24), overflow = TextOverflow.Ellipsis)
                        }
                    }

                    pendingEdlTarget?.let { edlSource ->
                        AlertDialog(
                            onDismissRequest = { pendingEdlTarget = null },
                            containerColor = Color(0xFF111827),
                            titleContentColor = Color.White,
                            textContentColor = Color(0xFFCBD5E1),
                            icon = {
                                Icon(
                                    Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(30.dp)
                                )
                            },
                            title = { Text(s.edlConfirmTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                            text = { Text(s.edlConfirmBody, fontSize = 12.sp, lineHeight = 19.sp) },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        pendingEdlTarget = null
                                        if (edlSource == "fastboot") {
                                            onFastbootEnterEdl()
                                        } else {
                                            onAdbReboot("edl")
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                                ) {
                                    Text(s.edlConfirmBtn)
                                }
                            },
                            dismissButton = {
                                OutlinedButton(onClick = { pendingEdlTarget = null }) {
                                    Text(s.closeBtn)
                                }
                            }
                        )
                    }

                    HorizontalDivider(color = Color(0xFF1F2937))

                    var pendingOemCmd by remember { mutableStateOf<String?>(null) }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.LockOpen,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = s.fastbootOemSectionTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }

                    Text(
                        text = s.fastbootOemSectionDesc,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 17.sp
                    )

                    OutlinedButton(
                        onClick = { onFastbootCommand("flashing get_unlock_ability") },
                        enabled = fbReady,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.fastbootCheckUnlockBtn, fontSize = 12.sp)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { pendingOemCmd = "flashing unlock" },
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.fastbootUnlockBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { pendingOemCmd = "flashing lock" },
                            enabled = fbReady,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.fastbootLockBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    pendingOemCmd?.let { cmdToRun ->
                        AlertDialog(
                            onDismissRequest = { pendingOemCmd = null },
                            title = { Text(s.fastbootOemConfirmTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                            text = {
                                Text(
                                    text = if (cmdToRun == "flashing unlock") s.fastbootOemUnlockConfirmBody else s.fastbootOemLockConfirmBody,
                                    fontSize = 12.sp,
                                    lineHeight = 19.sp
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        pendingOemCmd = null
                                        onFastbootCommand(cmdToRun)
                                    }
                                ) {
                                    Text(s.fastbootOemConfirmBtn)
                                }
                            },
                            dismissButton = {
                                OutlinedButton(onClick = { pendingOemCmd = null }) {
                                    Text(s.closeBtn)
                                }
                            }
                        )
                    }
                }
            }

            // Samsung OTG AT Modem & CSC Changer Card (no root / no PC)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF06B6D4).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            ) {
                var pendingSamCscConfirm by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Language,
                            contentDescription = null,
                            tint = Color(0xFF22D3EE),
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = s.samCscCardTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }

                    Text(
                        text = s.samCscCardDesc,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 17.sp
                    )

                    if (samAtInfo != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF082F49).copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            val infoText = buildList {
                                if (samAtInfo.model.isNotBlank()) add("Model: ${samAtInfo.model}")
                                if (samAtInfo.cscCode.isNotBlank()) add("CSC: ${samAtInfo.cscCode}")
                                if (samAtInfo.pdaVersion.isNotBlank()) add("FW: ${samAtInfo.pdaVersion}")
                            }.joinToString(" · ").ifBlank { samAtInfo.rawLines.take(2).joinToString(" | ") }
                            Text(
                                text = infoText.ifBlank { "Samsung AT Modem Ready" },
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                color = Color(0xFF67E8F9)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = samCscCode,
                        onValueChange = onSamCscCodeChange,
                        label = { Text(s.samCscCodeLabel, fontSize = 11.sp, maxLines = 1) },
                        textStyle = TextStyle(textDirection = TextDirection.Ltr),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onReadSamAtInfo,
                            enabled = samAtReady,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.samCscReadInfoBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Button(
                            onClick = { pendingSamCscConfirm = true },
                            enabled = samAtReady && samCscCode.trim().length == 3,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2)),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.samCscChangeBtn, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    OutlinedButton(
                        onClick = onRebootSamAt,
                        enabled = samAtReady,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(s.samCscRebootBtn, fontSize = 11.sp)
                    }

                    if (pendingSamCscConfirm) {
                        val cscClean = samCscCode.trim().uppercase()
                        AlertDialog(
                            onDismissRequest = { pendingSamCscConfirm = false },
                            containerColor = Color(0xFF111827),
                            titleContentColor = Color.White,
                            textContentColor = Color(0xFFCBD5E1),
                            title = { Text(s.samCscConfirmTitle, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                            text = { Text(s.samCscConfirmBody(cscClean), fontSize = 12.sp, lineHeight = 19.sp) },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        pendingSamCscConfirm = false
                                        onChangeSamCsc(cscClean)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0891B2))
                                ) {
                                    Text(s.fastbootOemConfirmBtn)
                                }
                            },
                            dismissButton = {
                                OutlinedButton(onClick = { pendingSamCscConfirm = false }) {
                                    Text(s.closeBtn)
                                }
                            }
                        )
                    }
                }
            }

            // Magisk Root Toolkit & ADB Sideload Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF10B981).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = s.magiskCardTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }

                    Text(
                        text = s.magiskCardDesc,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 18.sp
                    )

                    Button(
                        onClick = onDownloadMagisk,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.magiskDownloadBtn, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = onConvertMagiskApkToZip,
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Transform, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.magiskConvertBtn, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF064E3B).copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF10B981).copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = s.magiskConvertNote,
                            fontSize = 11.sp,
                            color = Color(0xFFA7F3D0),
                            lineHeight = 16.sp
                        )
                    }

                    if (!isSideloadMode) {
                        HorizontalDivider(color = Color(0xFF1F2937))

                        Text(
                            text = s.sideloadTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF60A5FA)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    sideloadAutoSynced = false
                                    autoSyncHandledForSession = true
                                    onPickSideloadZip()
                                },
                                enabled = !isBusy,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = sideloadZipFile?.let { "${it.name} (${formatBytes(it.size)})" } ?: s.sideloadPickZip,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (sideloadZipFile != null && !isBusy) {
                                IconButton(
                                    onClick = {
                                        sideloadAutoSynced = false
                                        autoSyncHandledForSession = true
                                        onClearSideloadZip()
                                    }
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = s.clearBtn,
                                        tint = Color(0xFFFCA5A5),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = onStartSideload,
                            enabled = adbReady && sideloadZipFile != null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.sideloadFlashBtn, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            }
        }
    }

    @Composable
    private fun GuideTab(s: UiStrings) {
        var devGuideExpanded by remember { mutableStateOf(false) }
        var fullDlGuideExpanded by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF2563EB).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.guide1Title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF60A5FA)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0B1220), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = s.guide1Host,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF34D399),
                                lineHeight = 20.sp
                            )
                            Text(
                                text = s.guide1Target,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFFBBF24),
                                lineHeight = 20.sp
                            )
                        }
                    }
                    Text(
                        text = s.guide1Note,
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 18.sp
                    )
                }
            }

            // Section 2: Developer Options & USB Debugging recommendation
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = s.guideDevTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Text(text = s.guideDevBody, fontSize = 12.sp, color = Color(0xFFCBD5E1), lineHeight = 20.sp)
                }
            }

            // Separate expandable card with arrow for "How to enable Developer Options & USB Debugging"
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (devGuideExpanded) Color(0xFF10B981).copy(alpha = 0.65f) else Color(0xFF334155),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { devGuideExpanded = !devGuideExpanded }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = s.guideDevToggleTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF34D399)
                            )
                            Text(
                                text = s.guideDevToggleSubtitle,
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFF1E293B), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (devGuideExpanded) {
                                    Icons.Default.KeyboardArrowUp
                                } else {
                                    Icons.Default.KeyboardArrowDown
                                },
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = devGuideExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalDivider(color = Color(0xFF1E293B))
                            Text(
                                text = s.guideDevSteps,
                                fontSize = 12.sp,
                                color = Color(0xFFE2E8F0),
                                lineHeight = 21.sp
                            )
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = s.guide2Title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Text(text = s.guide2Body, fontSize = 12.sp, color = Color(0xFFCBD5E1), lineHeight = 20.sp)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = s.guide3Title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Text(text = s.guide3Body, fontSize = 12.sp, color = Color(0xFFCBD5E1), lineHeight = 20.sp)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = s.guide4Title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Text(text = s.guide4Body, fontSize = 12.sp, color = Color(0xFFCBD5E1), lineHeight = 20.sp)
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF10B981).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.guide5Title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF34D399)
                    )
                    Text(text = s.guide5Body, fontSize = 12.sp, color = Color(0xFFCBD5E1), lineHeight = 20.sp)
                }
            }

            // Separate collapsed-by-default Full OTG Download Mode Reference Manual with arrow toggle
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (fullDlGuideExpanded) Color(0xFF3B82F6).copy(alpha = 0.7f) else Color(0xFF334155),
                        RoundedCornerShape(16.dp)
                    )
                    .clickable { fullDlGuideExpanded = !fullDlGuideExpanded }
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = s.guideFullDlToggleTitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF60A5FA)
                            )
                            Text(
                                text = s.guideFullDlToggleSubtitle,
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Color(0xFF1E293B), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (fullDlGuideExpanded) {
                                    Icons.Default.KeyboardArrowUp
                                } else {
                                    Icons.Default.KeyboardArrowDown
                                },
                                contentDescription = null,
                                tint = Color(0xFF60A5FA),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = fullDlGuideExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalDivider(color = Color(0xFF1E293B))
                            Text(
                                text = s.guideFullDlSections,
                                fontSize = 12.sp,
                                color = Color(0xFFE2E8F0),
                                lineHeight = 21.sp
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun LogsTab(
        s: UiStrings,
        onOpenBugReport: () -> Unit
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = s.logsTitle(logs.size),
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedButton(
                        onClick = onOpenBugReport,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color(0xFFFBBF24))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.bugReportBtn, fontSize = 11.sp, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            val fullText = buildString {
                                appendLine("=== OTG FlashTool Logs ($APP_VERSION_LABEL) ===")
                                appendLine(buildAutoSpecsPreview())
                                appendLine()
                                appendLine("=== Live Logs ===")
                                appendLine(logs.joinToString("\n"))
                            }
                            copyTextToClipboard("OTG FlashTool Logs", fullText, s.logsCopiedMsg)
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.copyBtn, fontSize = 11.sp)
                    }
                    OutlinedButton(
                        onClick = { logs.clear() },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(s.clearBtn, fontSize = 11.sp)
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF020617), RoundedCornerShape(14.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(logs) { line ->
                    Text(
                        text = line,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = Color(0xFFCBD5E1),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }

    @Composable
    private fun BugReportDialog(
        s: UiStrings,
        autoSpecsPreview: String,
        userNote: String,
        onUserNoteChange: (String) -> Unit,
        onSendEmail: () -> Unit,
        onCopyReport: () -> Unit,
        onOpenGithubIssue: () -> Unit,
        onDismiss: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF111827),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCBD5E1),
            icon = {
                Icon(
                    Icons.Default.BugReport,
                    contentDescription = null,
                    tint = Color(0xFFFBBF24),
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = s.bugReportDialogTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.bugReportAutoSpecsTitle,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF34D399)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(118.dp)
                            .background(Color(0xFF020617), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(8.dp)
                    ) {
                        Text(
                            text = autoSpecsPreview,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFF93C5FD),
                            lineHeight = 14.sp
                        )
                    }
                    OutlinedTextField(
                        value = userNote,
                        onValueChange = onUserNoteChange,
                        label = { Text(s.bugReportDescLabel, fontSize = 11.sp) },
                        placeholder = { Text(s.bugReportDescHint, fontSize = 11.sp) },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(
                        onClick = onCopyReport,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.bugReportCopyBtn, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = onOpenGithubIssue,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.bugReportGithubBtn, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onSendEmail,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.bugReportSendEmailBtn, fontSize = 12.sp)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismiss) {
                    Text(s.closeBtn, fontSize = 12.sp)
                }
            }
        )
    }

    @Composable
    private fun CrashRecoveryDialog(
        s: UiStrings,
        crashTrace: String,
        onCopyTrace: () -> Unit,
        onOpenBugReport: () -> Unit,
        onDismiss: () -> Unit
    ) {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = Color(0xFF111827),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFCBD5E1),
            icon = {
                Icon(
                    Icons.Default.Warning,
                    contentDescription = null,
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(30.dp)
                )
            },
            title = {
                Text(
                    text = s.crashDialogTitle,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = s.crashDialogSubtitle,
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(Color(0xFF020617), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp)
                    ) {
                        Text(
                            text = crashTrace,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFFFCA5A5),
                            lineHeight = 14.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onCopyTrace,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.crashCopyBtn, fontSize = 12.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = onOpenBugReport,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) {
                    Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(s.crashSendBugBtn, fontSize = 12.sp)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = onDismiss) {
                    Text(s.closeBtn, fontSize = 12.sp)
                }
            }
        )
    }

    @Composable
    private fun SettingsAndAboutTab(
        s: UiStrings,
        selectedLanguage: AppLanguage,
        onSelectLanguage: (AppLanguage) -> Unit,
        rootStatus: RootStatusInfo,
        onToggleRootOptIn: (Boolean) -> Unit,
        onProbeRootNow: () -> Unit,
        autoCheckUpdates: Boolean,
        onAutoCheckUpdatesChange: (Boolean) -> Unit,
        isCheckingUpdate: Boolean,
        updateCheckResult: UpdateCheckResult?,
        updateCheckError: String?,
        onCheckUpdatesNow: () -> Unit,
        onOpenBugReport: () -> Unit,
        onShowDisclaimer: () -> Unit,
        onOpenRepo: () -> Unit,
        onOpenReleases: () -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Language Settings Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFF2563EB).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Language,
                            contentDescription = null,
                            tint = Color(0xFF60A5FA),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = s.settingsCardTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                    }
                    Text(
                        text = s.settingsLangLabel,
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (selectedLanguage == AppLanguage.FA) {
                            Button(
                                onClick = { onSelectLanguage(AppLanguage.FA) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("فارسی (FA)", fontSize = 13.sp, maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = { onSelectLanguage(AppLanguage.EN) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("English (EN)", fontSize = 13.sp, maxLines = 1)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onSelectLanguage(AppLanguage.FA) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("فارسی (FA)", fontSize = 13.sp, maxLines = 1)
                            }
                            Button(
                                onClick = { onSelectLanguage(AppLanguage.EN) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("English (EN)", fontSize = 13.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }

            // App-Wide Opt-In Root Access Card (NEVER runs su automatically on startup)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (rootStatus.isGranted) Color(0xFF10B981).copy(alpha = 0.55f) else Color(0xFF334155),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                val isFa = selectedLanguage == AppLanguage.FA
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Default.Security,
                                contentDescription = null,
                                tint = if (rootStatus.isGranted) Color(0xFF34D399) else Color(0xFFFBBF24),
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = if (isFa) "دسترسی اختیاری روت (App-Wide Root)" else "Optional Root Access (App-Wide)",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = if (isFa) {
                                        "در شروع برنامه هیچ درخواستی ارسال نمی‌شود؛ فقط با فعال‌سازی این کلید su بررسی می‌شود."
                                    } else {
                                        "Never prompted at startup; su is invoked only when you enable this switch."
                                    },
                                    fontSize = 10.sp,
                                    color = Color(0xFF94A3B8),
                                    lineHeight = 14.sp
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = rootStatus.optInEnabled, onCheckedChange = onToggleRootOptIn)
                    }
                    if (rootStatus.optInEnabled) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when {
                                    rootStatus.isGranted -> "✅ ${rootStatus.suManager} (${rootStatus.suVersion.ifBlank { "root" }})"
                                    rootStatus.checked -> "⚠️ ${rootStatus.errorDetail.ifBlank { if (isFa) "مجوز روت رد شد" else "Root denied" }}"
                                    else -> if (isFa) "آماده بررسی مجوز su..." else "Ready to verify su..."
                                },
                                fontSize = 11.sp,
                                color = if (rootStatus.isGranted) Color(0xFF34D399) else Color(0xFFFCA5A5),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedButton(
                                onClick = onProbeRootNow,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(if (isFa) "بررسی su" else "Verify su", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            // Non-Intrusive Update Checker Card (NO forced dialogs or blocking popups)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (updateCheckResult?.isUpdateAvailable == true) Color(0xFF10B981).copy(alpha = 0.65f) else Color(0xFF1E293B),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (updateCheckResult?.isUpdateAvailable == true) Icons.Default.SystemUpdate else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = if (updateCheckResult?.isUpdateAvailable == true) Color(0xFF34D399) else Color(0xFF60A5FA),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = s.updateCardTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.updateAutoCheckLabel,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFFE2E8F0)
                            )
                            Text(
                                text = s.updateAutoCheckHint,
                                fontSize = 10.sp,
                                color = Color(0xFF94A3B8),
                                lineHeight = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Switch(checked = autoCheckUpdates, onCheckedChange = onAutoCheckUpdatesChange)
                    }

                    if (isCheckingUpdate) {
                        Text(
                            text = s.updateCheckingMsg,
                            fontSize = 12.sp,
                            color = Color(0xFF60A5FA)
                        )
                    } else if (updateCheckError != null) {
                        Text(
                            text = s.updateCheckFailedMsg(updateCheckError),
                            fontSize = 12.sp,
                            color = Color(0xFFFCA5A5)
                        )
                    } else if (updateCheckResult != null) {
                        if (updateCheckResult.isUpdateAvailable) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF064E3B).copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                                    .padding(10.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = s.updateAvailableMsg(updateCheckResult.latestTag),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = Color(0xFF34D399)
                                    )
                                    Button(
                                        onClick = { openExternalUrl(updateCheckResult.releaseUrl) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(s.updateOpenReleaseBtn, fontSize = 12.sp)
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = s.updateUpToDateMsg(APP_VERSION_LABEL),
                                fontSize = 12.sp,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onCheckUpdatesNow,
                        enabled = !isCheckingUpdate,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.updateCheckBtn, fontSize = 12.sp)
                    }

                    Text(
                        text = s.updateMarketNote,
                        fontSize = 11.sp,
                        color = Color(0xFF94A3B8),
                        lineHeight = 16.sp
                    )
                }
            }

            // About Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = s.aboutTitle, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color.White)
                    Text(text = s.aboutVersionLine(APP_VERSION_LABEL), fontSize = 12.sp, color = Color(0xFF60A5FA))
                    Text(text = s.aboutDesc, fontSize = 12.sp, color = Color(0xFFCBD5E1), lineHeight = 19.sp)
                }
            }

            // Auto-Detected Host & USB Device Specs Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                val specsPreview = buildAutoSpecsPreview()
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = s.hostSpecsCardTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF020617), RoundedCornerShape(10.dp))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = specsPreview,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            color = Color(0xFF93C5FD),
                            lineHeight = 15.sp
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            copyTextToClipboard("OTG FlashTool Device Specs", specsPreview, s.hostSpecsCopiedMsg)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.hostSpecsCopyBtn, fontSize = 12.sp)
                    }
                }
            }

            // Developer GitHub Repository Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(text = s.githubCardTitle, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    Text(
                        text = GITHUB_REPO_URL,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        color = Color(0xFF60A5FA)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenRepo,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(s.githubOpenRepo, fontSize = 12.sp, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onOpenReleases,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(s.githubOpenReleases, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }

            // Social Media & Community Card + Bug Report trigger
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.socialCardTitle,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                    Text(
                        text = s.socialCardSubtitle,
                        fontSize = 12.sp,
                        color = Color(0xFF94A3B8)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { openExternalUrl(YOUTUBE_URL) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("YouTube", fontSize = 12.sp, maxLines = 1)
                        }
                        Button(
                            onClick = { openExternalUrl(TELEGRAM_URL) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Telegram", fontSize = 12.sp, maxLines = 1)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { openExternalUrl(INSTAGRAM_URL) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Instagram", fontSize = 12.sp, maxLines = 1)
                        }
                        Button(
                            onClick = { openExternalUrl(FACEBOOK_URL) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Facebook", fontSize = 12.sp, maxLines = 1)
                        }
                    }

                    HorizontalDivider(color = Color(0xFF1F2937))

                    Text(
                        text = s.contactEmailLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFCBD5E1)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { openEmailSupport() },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = DEVELOPER_EMAIL,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                copyTextToClipboard("Developer Email", DEVELOPER_EMAIL, s.contactEmailCopied)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(15.dp))
                        }
                    }

                    Button(
                        onClick = onOpenBugReport,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.bugReportDialogTitle, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Google Play Compliance Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111827)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Security,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = s.complianceCardTitle,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                    Text(text = s.complianceBody, fontSize = 12.sp, color = Color(0xFFCBD5E1), lineHeight = 20.sp)
                    OutlinedButton(
                        onClick = onShowDisclaimer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.showDisclaimerAgain, fontSize = 12.sp)
                    }
                }
            }
        }
    }

    private fun formatBytes(bytes: Long): String {
        if (bytes < 1024L) return "$bytes B"
        val kb = bytes / 1024.0
        if (kb < 1024.0) return "%.1f KB".format(Locale.US, kb)
        val mb = kb / 1024.0
        if (mb < 1024.0) return "%.1f MB".format(Locale.US, mb)
        return "%.2f GB".format(Locale.US, mb / 1024.0)
    }
}
