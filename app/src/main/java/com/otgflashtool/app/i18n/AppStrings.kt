package com.otgflashtool.app.i18n

enum class AppLanguage(val code: String) {
    FA("fa"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == "en") EN else FA
    }
}

interface UiStrings {
    val appTitle: String
    val appSubtitle: String
    // Bottom nav
    val navFlash: String
    val navAdb: String
    val navRoot: String
    val navGuide: String
    val navLogs: String
    val navAbout: String
    // Language dialog
    val langDialogTitle: String
    val langDialogSubtitle: String
    val langPersianLabel: String
    val langEnglishLabel: String
    // Disclaimer dialog
    val disclaimerTitle: String
    val disclaimerLead: String
    val disclaimerBullet1: String
    val disclaimerBullet2: String
    val disclaimerBullet3: String
    val disclaimerCheckbox: String
    val disclaimerConfirm: String
    val closeBtn: String
    // USB Connection card
    val usbConnectedTitle: String
    val usbStatusTitle: String
    val usbReadyDefault: String
    val usbNoDevice: String
    val usbNoHostWarning: String
    val usbDevicesFound: (Int) -> String
    val usbDisconnect: String
    val usbScanConnect: String
    val usbConnect: String
    val usbDetectedProto: (String) -> String
    val usbDriverLabel: (String) -> String
    val usbConnecting: String
    val usbDisconnectedMsg: String
    val usbPermDenied: String
    val usbMassStorageStatus: (String) -> String
    val usbBrowseFlashBtn: String
    val safBrowserTitle: String
    val safBrowserDesc: String
    val safBrowserEmpty: String
    val safBrowserAutoFillSamBtn: (Int) -> String
    val safBrowserAutoFillDone: (Int) -> String
    val safBrowserLoadSlotDone: (String, String) -> String
    val safBrowserPickAnotherBtn: String
    val processing: String
    val cancelBtn: String
    val cancellingLabel: String
    val operationCancelledMsg: String
    val clearAllFilesBtn: String
    // 5-file Download Mode tab + Wireless + Multi-target
    val usbWirelessToggleTitle: String
    val wirelessIpLabel: String
    val wirelessPortLabel: String
    val wirelessConnectBtn: String
    val wirelessConnectedMsg: (String) -> String
    val wirelessConnectingMsg: String
    val slotsTitle: String
    val slotsDesc: String
    val slotBlTitle: String
    val slotBlHint: String
    val slotApTitle: String
    val slotApHint: String
    val slotCpTitle: String
    val slotCpHint: String
    val slotCscTitle: String
    val slotCscHint: String
    val slotUmsTitle: String
    val slotUmsHint: String
    val postFlashActionTitle: String
    val rebootActionNormal: String
    val rebootActionRedownload: String
    val rebootActionShutdown: String
    val rebootActionStay: String
    val verifyMd5Label: String
    val enhancedSpeedLabel: String
    val enhancedSpeedHint: String
    val advancedOptionsTitle: String
    val autoRepartitionCscLabel: String
    val autoRepartitionCscHint: String
    val eraseUserdataLabel: String
    val eraseUserdataHint: String
    val tflashLabel: String
    val tflashHint: String
    val repartitionLabel: String
    val repartitionHint: String
    val pickPitBtn: String
    val clearPitText: String
    val abSlotTitle: String
    val abAutoLabel: String
    val abSlotALabel: String
    val abSlotBLabel: String
    val abBothLabel: String
    val inspectPartitionsBtn: String
    val partitionsSelectedTitle: (Int, Int) -> String
    val rebootDeviceBtn: String
    val redownloadBtn: String
    val shutdownBtn: String
    val rebootDeviceSentMsg: String
    val flashDangerConfirmTitle: String
    val flashDangerConfirmBtn: String
    val readPitBtn: String
    val startFlashBtn: String
    val startFlashMultiBtn: (Int) -> String
    val flashAllUsbBtn: (Int) -> String
    val multiTargetStatusTitle: String
    val pitTableTitle: (Int) -> String
    val flashPassMsg: String
    val notifFlashTitle: String
    val notifFlashKeepConnected: String
    val notifFastbootTitle: (String) -> String
    // ADB & Fastboot tab
    val adbCardTitle: String
    val adbModeBadge: (String) -> String
    val adbSideloadModeHint: String
    val adbCmdLabel: String
    val adbRunShellBtn: String
    val adbEmptyOutput: String
    val adbRebootSent: (String) -> String
    val adbRestartBtn: String
    val adbEdlBtn: String
    val adbSafeModeBtn: String
    val adbSafeModeSentMsg: String
    val adbSafeModeNonRootMsg: String
    val twrpCardTitle: String
    val twrpCardDesc: String
    val twrpSideloadActiveNotice: String
    val twrpPickZipBtn: String
    val twrpDirectFlashBtn: String
    val twrpFlashDone: (String) -> String
    val twrpStartSideloadBtn: String
    val twrpCancelSideloadBtn: String
    val twrpCancelSideloadDone: String
    val twrpWipeCacheBtn: String
    val twrpWipeCacheDone: String
    val adbPushTitle: String
    val adbPushPathLabel: String
    val adbPushPickBtn: String
    val adbPushSendBtn: String
    val adbPushDone: (String) -> String
    val adbInstallApkBtn: String
    val adbInstallApkDone: (String) -> String
    val recoveryBackupCardTitle: String
    val recoveryBackupCardDesc: String
    val recoveryBackupStartBtn: String
    val recoveryBackupDoneMsg: (String) -> String
    val recoveryRestorePickBtn: String
    val recoveryRestoreStartBtn: String
    val recoveryRestoreDoneMsg: (String) -> String
    val recoveryRestoreConfirmTitle: String
    val recoveryRestoreConfirmBody: (String) -> String
    val recoveryRestoreConfirmBtn: String
    val fastbootCardTitle: String
    val fastbootPartLabel: String
    val fastbootPickImg: String
    val fastbootFlashBtn: String
    val fastbootRebootBtn: String
    val fastbootFlashDone: (String) -> String
    val fastbootOemSectionTitle: String
    val fastbootOemSectionDesc: String
    val fastbootCheckUnlockBtn: String
    val fastbootUnlockBtn: String
    val fastbootLockBtn: String
    val fastbootOemConfirmTitle: String
    val fastbootOemUnlockConfirmBody: String
    val fastbootOemLockConfirmBody: String
    val fastbootOemConfirmBtn: String
    val fastbootInspectBtn: String
    val fastbootFastbootdBtn: String
    val fastbootSlotABtn: String
    val fastbootSlotBBtn: String
    val fastbootProtectedConfirmTitle: String
    val fastbootProtectedConfirmBody: (String) -> String
    val fastbootProtectedConfirmBtn: String
    val fastbootRecoveryBtn: String
    val fastbootBootloaderBtn: String
    val fastbootEdlBtn: String
    val edlConfirmTitle: String
    val edlConfirmBody: String
    val edlConfirmBtn: String
    // Samsung OTG AT Modem & CSC Changer
    val samCscCardTitle: String
    val samCscCardDesc: String
    val samCscCodeLabel: String
    val samCscReadInfoBtn: String
    val samCscChangeBtn: String
    val samCscRebootBtn: String
    val samCscChangedMsg: (String) -> String
    val samCscConfirmTitle: String
    val samCscConfirmBody: (String) -> String
    // Magisk & ADB Sideload toolkit
    val magiskCardTitle: String
    val magiskCardDesc: String
    val magiskDownloadBtn: String
    val magiskConvertBtn: String
    val magiskConvertNote: String
    val magiskConvertDone: (String) -> String
    val magiskInvalidApkError: String
    val sideloadTitle: String
    val sideloadReadyTitle: String
    val sideloadAutoSyncedNote: (String) -> String
    val adbToolsCollapsedInSideloadTitle: (Boolean) -> String
    val sideloadPickZip: String
    val sideloadFlashBtn: String
    val sideloadDoneMsg: String
    // Guide tab
    val guide1Title: String
    val guide1Host: String
    val guide1Target: String
    val guide1Note: String
    val guideDevTitle: String
    val guideDevBody: String
    val guideDevToggleTitle: String
    val guideDevToggleSubtitle: String
    val guideDevSteps: String
    val guide2Title: String
    val guide2Body: String
    val guide3Title: String
    val guide3Body: String
    val guide4Title: String
    val guide4Body: String
    val guide5Title: String
    val guide5Body: String
    val guideFullDlToggleTitle: String
    val guideFullDlToggleSubtitle: String
    val guideFullDlSections: String
    // Logs & Bug report
    val logsTitle: (Int) -> String
    val copyBtn: String
    val clearBtn: String
    val logsCopiedMsg: String
    val bugReportBtn: String
    val bugReportDialogTitle: String
    val bugReportAutoSpecsTitle: String
    val bugReportDescLabel: String
    val bugReportDescHint: String
    val bugReportSendEmailBtn: String
    val bugReportCopyBtn: String
    val bugReportGithubBtn: String
    val bugReportCopiedMsg: String
    val hostSpecsCardTitle: String
    val hostSpecsCopyBtn: String
    val hostSpecsCopiedMsg: String
    // About & Settings tab & Non-intrusive Update Checker
    val settingsCardTitle: String
    val settingsLangLabel: String
    val updateCardTitle: String
    val updateCheckBtn: String
    val updateCheckingMsg: String
    val updateUpToDateMsg: (String) -> String
    val updateAvailableMsg: (String) -> String
    val updateCheckFailedMsg: (String) -> String
    val updateMarketNote: String
    val updateOpenReleaseBtn: String
    val updateAutoCheckLabel: String
    val updateAutoCheckHint: String
    val aboutTitle: String
    val aboutVersionLine: (String) -> String
    val aboutDesc: String
    val githubCardTitle: String
    val githubOpenRepo: String
    val githubOpenReleases: String
    val socialCardTitle: String
    val socialCardSubtitle: String
    val contactEmailLabel: String
    val contactEmailCopied: String
    val complianceCardTitle: String
    val complianceBody: String
    val showDisclaimerAgain: String
    // Crash recovery dialog
    val crashDialogTitle: String
    val crashDialogSubtitle: String
    val crashCopyBtn: String
    val crashSendBugBtn: String
    val crashCopiedMsg: String
}

object AppStrings {
    private val fa: UiStrings = object : UiStrings {
        override val appTitle = "فلش‌تول \u2066OTG\u2069"
        override val appSubtitle = "Mobile USB Firmware Flasher · ADB · Fastboot"
        override val navFlash = "فلش"
        override val navAdb = "ADB"
        override val navRoot = "روت"
        override val navGuide = "راهنما"
        override val navLogs = "گزارش"
        override val navAbout = "تنظیمات"
        override val langDialogTitle = "انتخاب زبان / Choose Language"
        override val langDialogSubtitle = "لطفاً زبان برنامه را انتخاب کنید (بعداً در تنظیمات قابل تغییر است):\nPlease select your preferred app language:"
        override val langPersianLabel = "فارسی (Persian)"
        override val langEnglishLabel = "English (انگلیسی)"
        override val disclaimerTitle = "هشدار ایمنی و سلب مسئولیت حرفه‌ای"
        override val disclaimerLead = "این اپلیکیشن یک ابزار تخصصی USB OTG برای توسعه‌دهندگان و تعمیرکاران حرفه‌ای است."
        override val disclaimerBullet1 = "• تمام مسئولیت بریک شدن (Brick) دستگاه مقصد، از دست رفتن اطلاعات، نصب فایل رام اشتباه یا ابطال گارانتی، کاملاً بر عهده کاربر است."
        override val disclaimerBullet2 = "• این برنامه هیچ تغییری در سیستم‌عامل گوشی میزبان (Host) ایجاد نمی‌کند، نیاز به Root ندارد و هیچ فایل رامی را میزبانی یا دانلود نمی‌کند."
        override val disclaimerBullet3 = "• تمام عملیات فقط از طریق رابط رسمی Android USB Host API (UsbManager) روی دستگاه خارجی متصل به کابل OTG انجام می‌شود."
        override val disclaimerCheckbox = "شرایط بالا را خواندم و مسئولیت استفاده روی دستگاه خارجی را می‌پذیرم."
        override val disclaimerConfirm = "تایید و ادامه"
        override val closeBtn = "بستن"
        override val usbConnectedTitle = "اتصال سخت‌افزاری USB برقرار است"
        override val usbStatusTitle = "وضعیت پورت USB OTG"
        override val usbReadyDefault = "آماده اتصال — سر OTG به گوشی مبدا و سر کابل شارژر به گوشی مقصد وصل شود"
        override val usbNoDevice = "دستگاهی روی پورت OTG یافت نشد — جهت کابل OTG را بررسی کنید"
        override val usbNoHostWarning = "هشدار: این گوشی میزبان ویژگی سخت‌افزاری USB OTG Host را گزارش نکرده است"
        override val usbDevicesFound: (Int) -> String = { n -> "$n دستگاه خارجی USB شناسایی شد — برای اتصال لمس کنید" }
        override val usbDisconnect = "قطع"
        override val usbScanConnect = "اسکن و اتصال"
        override val usbConnect = "اتصال"
        override val usbDetectedProto: (String) -> String = { p -> "پروتکل تشخیص‌داده‌شده: \u2066$p\u2069" }
        override val usbDriverLabel: (String) -> String = { d -> "درایور داخلی: \u2066$d\u2069" }
        override val usbConnecting = "در حال اتصال و تشخیص خودکار پروتکل..."
        override val usbDisconnectedMsg = "اتصال قطع شد"
        override val usbPermDenied = "مجوز دسترسی به پورت USB رد شد"
        override val usbMassStorageStatus: (String) -> String = { d -> "فلش مموری USB ($d) شناسایی شد — کابل OTG سالم است ✅. درایور usb-storage برای دسترسی SAF فعال است؛ از دکمه «مرور فلش USB» فایل رام یا ZIP را انتخاب کنید." }
        override val usbBrowseFlashBtn = "مرور فلش USB / پوشه (SAF)"
        override val safBrowserTitle = "مرورگر فایل‌های فلش USB و پوشه رام (SAF)"
        override val safBrowserDesc = "فایل‌های رام، بوت، ریکاوری و ZIP داخل فلش مموری USB یا پوشه انتخاب‌شده را مستقیماً برای فلش بارگذاری کنید:"
        override val safBrowserEmpty = "هیچ فایل قابل فلشی (.tar، .tar.md5، .zip، .apk، .img، .pit) در این مسیر پیدا نشد."
        override val safBrowserAutoFillSamBtn: (Int) -> String = { n -> "بارگذاری خودکار $n فایل رام سامسونگ (BL/AP/CP/CSC)" }
        override val safBrowserAutoFillDone: (Int) -> String = { n -> "$n اسلات رام سامسونگ به‌صورت خودکار بارگذاری شد ✅" }
        override val safBrowserLoadSlotDone: (String, String) -> String = { name, slot -> "فایل $name در بخش $slot بارگذاری شد ✅" }
        override val safBrowserPickAnotherBtn = "انتخاب پوشه / فلش دیگر"
        override val processing = "در حال پردازش..."
        override val cancelBtn = "لغو"
        override val cancellingLabel = "در حال لغو ایمن عملیات..."
        override val operationCancelledMsg = "عملیات توسط کاربر لغو شد"
        override val clearAllFilesBtn = "پاک کردن همه"
        override val usbWirelessToggleTitle = "حالت بی‌سیم (Galaxy Watch / Wi-Fi TCP 13579)"
        override val wirelessIpLabel = "آدرس IP"
        override val wirelessPortLabel = "پورت TCP"
        override val wirelessConnectBtn = "اتصال بی‌سیم"
        override val wirelessConnectedMsg: (String) -> String = { ep -> "Download Mode بی‌سیم متصل شد ($ep)" }
        override val wirelessConnectingMsg = "در حال اتصال بی‌سیم به Download Mode..."
        override val slotsTitle = "اسلات‌های رام ۵ فایله (Download Mode)"
        override val slotsDesc = "فایل‌های محلی خود (.tar، .tar.md5 یا .lz4) را از حافظه انتخاب کنید. پشتیبانی از پروتکل‌های v2، v3، بسته پرسرعت 1MB، ساعت هوشمند بی‌سیم و هاب USB چنددستگاهی."
        override val slotBlTitle = "بوت‌لودر"
        override val slotBlHint = "فایل BL_...tar.md5"
        override val slotApTitle = "سیستم و کرنل"
        override val slotApHint = "فایل AP_...tar.md5"
        override val slotCpTitle = "مودم و آنتن"
        override val slotCpHint = "فایل CP_...tar.md5"
        override val slotCscTitle = "منطقه و تنظیمات"
        override val slotCscHint = "فایل CSC یا HOME_CSC"
        override val slotUmsTitle = "داده کاربر (USERDATA)"
        override val slotUmsHint = "فایل UMS / USERDATA_...tar.md5"
        override val postFlashActionTitle = "عملیات پس از پایان فلش:"
        override val rebootActionNormal = "ریبوت"
        override val rebootActionRedownload = "دانلود مجدد"
        override val rebootActionShutdown = "خاموش"
        override val rebootActionStay = "ماندن"
        override val verifyMd5Label = "بررسی خودکار امضای .tar.md5 پیش از فلش"
        override val enhancedSpeedLabel = "حالت سرعت بالا (بسته 1MB در Loke v3+)"
        override val enhancedSpeedHint = "کاهش چشمگیر رفت‌وبرگشت USB؛ در صورت عدم پشتیبانی بوت‌لودر به‌صورت خودکار به 128KB برمی‌گردد."
        override val advancedOptionsTitle = "گزینه‌های پیشرفته (A/B، PIT، TFlash، Userdata، سرعت)"
        override val autoRepartitionCscLabel = "Re-Partition هوشمند از فایل CSC عادی"
        override val autoRepartitionCscHint = "در صورت انتخاب CSC عادی (غیر HOME_CSC) جدول PIT استخراج و اعمال می‌شود."
        override val eraseUserdataLabel = "پاک‌سازی کامل Userdata (Erase Userdata)"
        override val eraseUserdataHint = "تمام اطلاعات کاربر (Userdata) پاک و از نو ساخته می‌شود (معادل ریست فکتوری)."
        override val tflashLabel = "حالت TFlash (فلش روی کارت حافظه SD)"
        override val tflashHint = "ارسال فرمان فلش روی کارت حافظه خارجی (فقط در بوت‌لودرهای سازگار)."
        override val repartitionLabel = "بازچینی دستی پارتیشن‌ها (Re-Partition با PIT)"
        override val repartitionHint = "ارسال فایل .pit انتخابی یا استخراج از CSC پیش از فلش پارتیشن‌ها."
        override val pickPitBtn = "انتخاب فایل .pit"
        override val clearPitText = "حذف PIT"
        override val abSlotTitle = "انتخاب اسلات در گوشی‌های A/B واقعی (مثل A55 / S25)"
        override val abAutoLabel = "خودکار"
        override val abSlotALabel = "اسلات A"
        override val abSlotBLabel = "اسلات B"
        override val abBothLabel = "هر دو (A+B)"
        override val inspectPartitionsBtn = "اسکن و انتخاب پارتیشن‌ها"
        override val partitionsSelectedTitle: (Int, Int) -> String = { sel, total -> "پارتیشن‌های انتخاب‌شده برای فلش ($sel از $total)" }
        override val rebootDeviceBtn = "ریبوت سیستم"
        override val redownloadBtn = "دانلود مجدد"
        override val shutdownBtn = "خاموش کردن"
        override val rebootDeviceSentMsg = "فرمان خروج از Download Mode ارسال شد"
        override val flashDangerConfirmTitle = "تایید گزینه‌های حساس فلش"
        override val flashDangerConfirmBtn = "تایید و شروع فلش"
        override val readPitBtn = "خواندن PIT"
        override val startFlashBtn = "شروع فلش"
        override val startFlashMultiBtn: (Int) -> String = { n -> "شروع فلش ($n)" }
        override val flashAllUsbBtn: (Int) -> String = { n -> "فلش هم‌زمان همه $n دستگاه USB (هاب)" }
        override val multiTargetStatusTitle = "وضعیت فلش هم‌زمان چند دستگاه (USB Hub)"
        override val pitTableTitle: (Int) -> String = { n -> "جدول پارتیشن PIT گوشی مقصد ($n پارتیشن)" }
        override val flashPassMsg = "PASS! همه فایل‌ها با موفقیت فلش شدند"
        override val notifFlashTitle = "فلش USB OTG"
        override val notifFlashKeepConnected = "کابل OTG را تا پایان عملیات جدا نکنید"
        override val notifFastbootTitle: (String) -> String = { p -> "فلش Fastboot ($p)" }
        override val adbCardTitle = "کنترل ADB (انتقال به دانلود مود و Shell)"
        override val adbModeBadge: (String) -> String = { m -> "حالت فعال ADB: $m" }
        override val adbSideloadModeHint = "گوشی اکنون در حالت «ADB Sideload» است؛ در این حالت Shell و Reboot غیرفعال هستند و فقط ارسال فایل ZIP Sideload پذیرفته می‌شود."
        override val adbCmdLabel = "دستور ADB Shell"
        override val adbRunShellBtn = "اجرای دستور Shell"
        override val adbEmptyOutput = "(خروجی خالی)"
        override val adbRebootSent: (String) -> String = { t -> "دستور انتقال به $t ارسال شد" }
        override val adbRestartBtn = "ریبوت سیستم"
        override val adbEdlBtn = "EDL (9008)"
        override val adbSafeModeBtn = "حالت امن"
        override val adbSafeModeSentMsg = "دستور ورود به حالت امن (Safe Mode) ارسال شد ✅"
        override val adbSafeModeNonRootMsg = "منوی پاور روی گوشی مقصد باز شد؛ «خاموش کردن» را نگه دارید تا Safe Mode بیاید (گوشی غیرروت است)."
        override val twrpCardTitle = "فلش و انتقال مستقیم در ریکاوری کاستوم (TWRP / OrangeFox / CWM / AOSP)"
        override val twrpCardDesc = "سازگار با همه ریکاوری‌های کاستوم: خانواده TWRP (OrangeFox، PitchBlack، SkyHawk، RedWolf، Pterodon)، ریکاوری‌های کلاسیک (CWM، PhilZ، Carliv، 4EXT) و LineageOS / CyanogenMod / OmniROM / AOSP. در حالت recovery:: فایل فلش‌شدنی را مستقیماً یا با اسکریپت خودکار نصب کنید یا با ADB Push منتقل نمایید."
        override val twrpSideloadActiveNotice = "⚠️ گوشی اکنون در حالت ADB Sideload است؛ نصب مستقیم و ADB Push تا زمان خروج از Sideload غیرفعال هستند. فایل را از کارت «ADB Sideload» در بالا بفرستید یا در ریکاوری لغو کنید."
        override val twrpPickZipBtn = "انتخاب فایل فلش‌شدنی (.zip / Magisk .apk)"
        override val twrpDirectFlashBtn = "ارسال و نصب مستقیم در ریکاوری کاستوم"
        override val twrpFlashDone: (String) -> String = { name -> "فایل $name به ریکاوری منتقل و فرمان نصب اجرا شد ✅" }
        override val twrpStartSideloadBtn = "ورود خودکار به Sideload"
        override val twrpCancelSideloadBtn = "لغو حالت Sideload"
        override val twrpCancelSideloadDone = "درخواست خروج از حالت Sideload به ریکاوری ارسال شد"
        override val twrpWipeCacheBtn = "پاک‌سازی Cache و Dalvik"
        override val twrpWipeCacheDone = "پاک‌سازی Cache و Dalvik در ریکاوری انجام شد"
        override val adbPushTitle = "انتقال مستقیم فایل به حافظه گوشی مقصد (ADB Push / Sync)"
        override val adbPushPathLabel = "مسیر ذخیره در گوشی مقصد"
        override val adbPushPickBtn = "انتخاب فایل از گوشی مبدا"
        override val adbPushSendBtn = "ارسال فایل (ADB Push)"
        override val adbPushDone: (String) -> String = { path -> "فایل با موفقیت به $path منتقل شد ✅" }
        override val adbInstallApkBtn = "نصب مستقیم APK روی گوشی مقصد (pm install)"
        override val adbInstallApkDone: (String) -> String = { name -> "بسته $name روی گوشی مقصد نصب شد ✅" }
        override val recoveryBackupCardTitle = "بکاپ و بازگردانی پارتیشن ریکاوری (Recovery Backup / Restore)"
        override val recoveryBackupCardDesc = "بکاپ گرفتن از ریکاوری فعلی گوشی مقصد (.img) و ذخیره روی گوشی مبدا در همه ریکاوری‌های کاستوم (TWRP، OrangeFox، CWM، PhilZ، LineageOS) یا ADB روت‌شده، و بازگردانی ایمیج ریکاوری از طریق ADB یا Fastboot/FastbootD."
        override val recoveryBackupStartBtn = "گرفتن بکاپ از ریکاوری (.img)"
        override val recoveryBackupDoneMsg: (String) -> String = { name -> "بکاپ ریکاوری با موفقیت در $name ذخیره شد ✅" }
        override val recoveryRestorePickBtn = "انتخاب فایل بکاپ ریکاوری (.img)"
        override val recoveryRestoreStartBtn = "بازگردانی ریکاوری (Restore)"
        override val recoveryRestoreDoneMsg: (String) -> String = { name -> "فایل $name با موفقیت روی پارتیشن ریکاوری بازگردانی شد ✅" }
        override val recoveryRestoreConfirmTitle = "تایید بازگردانی پارتیشن ریکاوری"
        override val recoveryRestoreConfirmBody: (String) -> String = { name ->
            "فایل «$name» روی پارتیشن recovery گوشی مقصد نوشته می‌شود.\n\n• مطمئن شوید این فایل .img دقیقاً مخصوص همین مدل گوشی است.\n• فایل‌های اشتباه یا ناسازگار می‌توانند مانع ورود گوشی به ریکاوری شوند."
        }
        override val recoveryRestoreConfirmBtn = "تایید و بازگردانی"
        override val fastbootCardTitle = "فلشر Fastboot (شیائومی، پیکسل، وان‌پلاس...)"
        override val fastbootPartLabel = "نام پارتیشن (مثلاً boot, recovery, vbmeta)"
        override val fastbootPickImg = "انتخاب فایل ایمیج (.img)"
        override val fastbootFlashBtn = "فلش پارتیشن"
        override val fastbootRebootBtn = "ریبوت"
        override val fastbootFlashDone: (String) -> String = { p -> "پارتیشن $p با موفقیت فلش شد" }
        override val fastbootOemSectionTitle = "باز کردن رسمی بوت‌لودر (OEM Unlocking)"
        override val fastbootOemSectionDesc = "فقط زمانی کار می‌کند که مالک دستگاه قبلاً گزینه OEM unlocking را در Developer options روشن کرده باشد. این دستور رسمی اندروید باعث پاک شدن کامل اطلاعات (Factory Reset) می‌شود."
        override val fastbootCheckUnlockBtn = "بررسی وضعیت قفل"
        override val fastbootUnlockBtn = "باز کردن (flashing unlock)"
        override val fastbootLockBtn = "قفل مجدد (flashing lock)"
        override val fastbootOemConfirmTitle = "تایید دستور رسمی بوت‌لودر"
        override val fastbootOemUnlockConfirmBody = "دستور رسمی «fastboot flashing unlock» به گوشی مقصد ارسال می‌شود.\n\n• ابتدا باید گزینه OEM unlocking توسط مالک دستگاه در Developer options فعال شده باشد.\n• تایید این عملیات روی صفحه گوشی مقصد باعث پاک شدن کامل اطلاعات (Factory Reset) می‌شود."
        override val fastbootOemLockConfirmBody = "دستور رسمی «fastboot flashing lock» به گوشی مقصد ارسال می‌شود.\n\n• فقط روی رام رسمی (Stock) اجرا کنید؛ قفل کردن بوت‌لودر روی رام یا ریکاوری غیررسمی می‌تواند باعث بوت‌لوپ شود و اطلاعات را پاک می‌کند."
        override val fastbootOemConfirmBtn = "ارسال دستور"
        override val fastbootInspectBtn = "خواندن متغیرها (getvar)"
        override val fastbootFastbootdBtn = "Fastbootd"
        override val fastbootSlotABtn = "اسلات A"
        override val fastbootSlotBBtn = "اسلات B"
        override val fastbootProtectedConfirmTitle = "هشدار پارتیشن حساس و حیاتی"
        override val fastbootProtectedConfirmBody: (String) -> String = { p ->
            "⚠️ پارتیشن «$p» جزو پارتیشن‌های حیاتی یا اطلاعات شخصی (IMEI / کالیبراسیون / Userdata / FRP) است.\n\nفلش اشتباه این پارتیشن می‌تواند باعث پریدن آنتن، خرابی سنسورها یا پاک شدن کامل اطلاعات شود. آیا از فلش کردن «$p» مطمئن هستید؟"
        }
        override val fastbootProtectedConfirmBtn = "تایید و فلش پارتیشن"
        override val fastbootRecoveryBtn = "Recovery"
        override val fastbootBootloaderBtn = "Bootloader"
        override val fastbootEdlBtn = "EDL (9008)"
        override val edlConfirmTitle = "ورود به حالت Qualcomm EDL (9008)"
        override val edlConfirmBody = "دستور ورود به حالت اضطراری Qualcomm EDL 9008 به گوشی مقصد ارسال می‌شود.\n\n• در حالت EDL صفحه گوشی مقصد کاملاً سیاه می‌شود و روشن نمی‌ماند.\n• برای خروج از EDL (در صورت نیاز)، دکمه پاور را ۱۰ تا ۱۵ ثانیه نگه دارید.\n• توجه: در برخی مدل‌های جدید شیائومی و کوالکام ورود نرم‌افزاری به EDL بدون آنلاک بوت‌لودر یا تست‌پوینت مسدود است."
        override val edlConfirmBtn = "ورود به EDL"
        override val samCscCardTitle = "تغییر CSC و اطلاعات مودم سامسونگ (USB AT OTG)"
        override val samCscCardDesc = "از طریق درگاه مودم CDC-ACM سامسونگ (بدون نیاز به روت یا کامپیوتر) مشخصات رام، CSC فعال فعلی و تغییر CSC را روی رام‌های Multi-CSC (مثل KSA, XSG, THR, EUR, BTU) اجرا کنید. گوشی مقصد در حالت روشن و با صفحه باز متصل شود."
        override val samCscCodeLabel = "کد ۳ حرفی CSC مقصد (مثلاً XSG, KSA, THR, INS)"
        override val samCscReadInfoBtn = "خواندن مشخصات و CSC"
        override val samCscChangeBtn = "تغییر CSC با OTG"
        override val samCscRebootBtn = "ریبوت (AT+CFUN=1,1)"
        override val samCscChangedMsg: (String) -> String = { csc -> "تغییر CSC به «$csc» انجام شد ✅ (برای اعمال نهایی گوشی را ریبوت کنید)" }
        override val samCscConfirmTitle = "تایید تغییر منطقه (CSC) سامسونگ"
        override val samCscConfirmBody: (String) -> String = { csc ->
            "کد CSC هدف به «$csc» تغییر داده می‌شود (ارسال دستورهای AT+SWATD=0 و AT+PRECONFG=2,$csc).\n\n• توجه: کد $csc حتماً باید داخل بسته Multi-CSC فعلی رام گوشی مقصد موجود باشد.\n• برخی دستگاه‌ها پس از تغییر CSC نیاز به ریبوت یا ریست خودکار دارند."
        }
        override val magiskCardTitle = "ابزار روت با Magisk (دانلود رسمی، تبدیل به ZIP و Sideload)"
        override val magiskCardDesc = "Magisk یک ابزار متن‌باز مدیریت روت، ماژول‌ها و Zygisk است. آخرین نسخه رسمی را از گیت‌هاب دانلود کنید؛ معمولاً همین فایل .apk رسمی مستقیماً قابل فلش در TWRP / ADB Sideload است (یا در صورت نیاز می‌توانید آن را به .zip تبدیل کنید، و برای روش دوم boot/init_boot پچ‌شده را با Fastboot فلش بزنید)."
        override val magiskDownloadBtn = "دریافت آخرین نسخه Magisk از گیت‌هاب"
        override val magiskConvertBtn = "تبدیل Magisk.apk به فایل فلش‌شدنی (.zip)"
        override val magiskConvertNote = "💡 نکته: معمولاً برای فایل فلش‌شدنی نیازی نیست Magisk را از .apk به .zip تبدیل کنید؛ همین .apk بودن برای فلش کردن در بیشتر ریکاوری‌های کاستوم (TWRP / OrangeFox / PBRP) و ADB Sideload کفایت می‌کند. این دکمه برای ریکاوری‌های قدیمی‌تر (مثل CWM / PhilZ / Carliv / AOSP) است که فقط .zip را نمایش می‌دهند یا نصب می‌کنند."
        override val magiskConvertDone: (String) -> String = { name -> "فایل فلش‌شدنی $name با موفقیت ساخته شد" }
        override val magiskInvalidApkError = "فایل انتخاب‌شده یک APK/ZIP معتبر نیست (هدر PK یافت نشد)."
        override val sideloadTitle = "فلش در ریکاوری کاستوم (ADB Sideload)"
        override val sideloadReadyTitle = "حالت ADB Sideload فعال است — آماده فلش مستقیم"
        override val sideloadAutoSyncedNote: (String) -> String = { name -> "فایل «$name» به‌صورت خودکار برای Sideload آماده شد ✅" }
        override val adbToolsCollapsedInSideloadTitle: (Boolean) -> String = { open ->
            if (open) "بستن سایر ابزارهای غیرفعال در حالت Sideload"
            else "نمایش سایر ابزارهای ADB / ریکاوری کاستوم و Fastboot (غیرفعال در Sideload)"
        }
        override val sideloadPickZip = "انتخاب فایل فلش‌شدنی (.zip / .apk) برای Sideload"
        override val sideloadFlashBtn = "ارسال و فلش (ADB Sideload)"
        override val sideloadDoneMsg = "ADB Sideload با موفقیت کامل شد"
        override val guide1Title = "۱. جهت صحیح وصل کردن کابل OTG (بسیار مهم)"
        override val guide1Host = "• گوشی مبدا (گوشی که فایل را می‌ریزد): سر آداپتور OTG باید به این گوشی وصل شود."
        override val guide1Target = "• گوشی مقصد (گوشی که فایل رویش نصب می‌شود): سر کابل شارژر عادی باید به این گوشی وصل شود."
        override val guide1Note = "نکته: اگر سر OTG را برعکس به گوشی مقصد بزنید، گوشی مبدا هیچ دستگاهی را روی پورت USB نخواهد دید."
        override val guideDevTitle = "۲. فعال‌سازی Developer Options و USB Debugging"
        override val guideDevBody = "• برای استفاده از بخش ADB (انتقال به دانلود مود/ریکاورى با یک کلیک یا دستورات Shell)، فعال کردن گزینه‌های توسعه‌دهنده (Developer Options) و اشکال‌زدایی USB (USB Debugging) در تنظیمات گوشی مقصد ضروری است.\n" +
            "• برای فلش مستقیم در حالت Download Mode الزام قطعی نیست، اما ترجیحاً قبل از شروع این دو گزینه را در تنظیمات گوشی مقصد فعال کنید تا در صورت نیاز به ریبوت از طریق ADB یا بررسی قفل OEM به مشکل نخورید."
        override val guideDevToggleTitle = "بلد نیستید Developer Options و USB Debugging را فعال کنید؟"
        override val guideDevToggleSubtitle = "برای مشاهده آموزش گام‌به‌گام لمس کنید"
        override val guideDevSteps = "۱) وارد تنظیمات (Settings) گوشی شوید و به پایین بروید و روی «درباره تلفن» (About phone) بزنید.\n" +
            "۲) وارد «اطلاعات نرم‌افزار» (Software information) شوید (در برخی گوشی‌ها گزینه بعدی همین صفحه است).\n" +
            "۳) روی «شماره ساخت» (Build number) ۷ بار پشت سر هم بزنید تا پیام «حالت توسعه‌دهنده فعال شد» ظاهر شود (در صورت درخواست، رمز یا الگوی گوشی را وارد کنید).\n" +
            "۴) به صفحه اصلی تنظیمات برگردید؛ در پایین‌ترین قسمت، منوی جدید «گزینه‌های توسعه‌دهنده» (Developer options) اضافه شده است. وارد آن شوید.\n" +
            "۵) گزینه «اشکال‌زدایی USB» (USB debugging) را روشن کنید و OK بزنید.\n" +
            "۶) هنگام اتصال کابل OTG در حالت روشن (ADB)، پیغام «Allow USB debugging?» روی صفحه گوشی مقصد ظاهر می‌شود؛ تیک Always allow را بزنید و Allow را لمس کنید."
        override val guide2Title = "۳. نکات مهم برای گوشی‌های Micro-USB و مدل‌های قدیمی‌تر"
        override val guide2Body = "• برخی گوشی‌های Micro-USB (مثل J7 Prime / SM-G610F) هنگام میزبان بودن (Host)، جریان خروجی پورت USB ضعیف‌تری نسبت به گوشی‌های Type-C (مثل A13 / SM-A137F) دارند. اگر گوشی دوم شناسایی نشد:\n" +
            "  ۱) شارژ گوشی مبدا حداقل بالای ۵۰٪ باشد.\n" +
            "  ۲) در تنظیمات گوشی مبدا چک کنید گزینه OTG Connection روشن باشد.\n" +
            "  ۳) از تبدیل OTG سالم با پین ID استاندارد (یا کابل OTG برق‌دار Y-Cable) استفاده کنید.\n" +
            "• برای مدل‌های قدیمی‌تر (مثل Note 2 / GT-N7100 با پروتکل v2)، برنامه به‌طور خودکار اندازه سکانس را روی ۸ مگابایت تنظیم کرده و خطاهای بافر USB را پاک‌سازی می‌کند."
        override val guide3Title = "۴. مراحل صحیح فلش ۵ فایله، بی‌سیم و چنددستگاهی (Download Mode)"
        override val guide3Body = "۱) گوشی مقصد را خاموش کنید و وارد Download Mode شوید. پس از دیدن صفحه هشدار آبی، یک‌بار «ولوم بالا» (Continue) را بزنید تا عبارت Downloading... نمایش داده شود (یا برای Galaxy Watch وارد Wireless Download Mode شده و به وای‌فای ساعت متصل شوید و از بخش اتصال بی‌سیم با IP 192.168.49.1:13579 متصل شوید).\n" +
            "۲) کابل OTG را مطابق جهت مرحله ۱ وصل کنید و دکمه «اسکن و اتصال» را بزنید تا جدول پارتیشن PIT خوانده شود. در صورت اتصال هم‌زمان چند گوشی از طریق هاب USB، دکمه «فلش هم‌زمان همه دستگاه‌ها» فعال می‌شود.\n" +
            "۳) فایل‌های BL، AP، CP، CSC و در صورت نیاز UMS (USERDATA) را انتخاب کنید. استفاده از HOME_CSC اطلاعات را حفظ می‌کند ولی CSC عادی یا گزینه «Erase Userdata» گوشی را ریست فکتوری می‌کند.\n" +
            "۴) قابلیت‌های پیشرفته: حالت سرعت بالا (1MB در Loke v3+)، بررسی خودکار MD5، انتخاب پارتیشن‌های خاص یا اسلات A/B واقعی (A55/S25)، حالت TFlash، Re-Partition دستی یا هوشمند از CSC، و انتخاب وضعیت پایانی (ریبوت، دانلود مجدد، خاموش یا ماندن).\n" +
            "۵) تا پایان پیام PASS! اتصال را قطع نکنید. اگر وسط فلش خطایی رخ داد، گوشی مقصد را با «ولوم پایین + پاور (۷ ثانیه)» ریستارت کرده و مجدد وارد Downloading... شوید."
        override val guide4Title = "۵. راهنمای ADB، Fastboot و OEM Unlocking"
        override val guide4Body = "• برای ADB: در گوشی مقصد USB Debugging را روشن کنید و پس از اتصال، پیغام Allow USB Debugging را روی صفحه گوشی مقصد تایید کنید. سپس می‌توانید با یک کلیک گوشی را ریستارت کنید یا به Download Mode، Fastboot، Recovery، حالت Qualcomm EDL (9008) و حالت امن (Safe Mode) ببرید.\n" +
            "• برای Fastboot: گوشی مقصد را در حالت Fastboot قرار دهید، نام پارتیشن (مثلاً boot یا recovery) و فایل .img را انتخاب کرده و فلش کنید. از دکمه «خواندن متغیرها» برای مشاهده product/slot/fastbootd و از کلیدهای سریع Fastbootd، Recovery، Bootloader، EDL و Slot A/B استفاده کنید.\n" +
            "• برای تغییر CSC سامسونگ بدون کامپیوتر: گوشی روشن را با کابل OTG وصل کنید (مودم USB Modem / CDC-ACM خودکار شناسایی می‌شود) و از کارت «تغییر CSC و اطلاعات مودم سامسونگ» در تب ADB کد جدید مثل XSG یا KSA را ثبت کنید.\n" +
            "• برای OEM Unlocking رسمی: ابتدا در گوشی مقصد وارد Settings → Developer options شوید و گزینه «OEM unlocking» را با رمز خودتان روشن کنید، سپس گوشی را به Fastboot ببرید و از دکمه «بررسی وضعیت قفل» یا «flashing unlock» استفاده کنید (تایید نهایی روی صفحه گوشی مقصد انجام شده و باعث ریست فکتوری استاندارد اندروید می‌شود)."
        override val guide5Title = "۶. راهنمای روت با Magisk Manager (تبدیل APK به ZIP، Sideload و Fastboot)"
        override val guide5Body = "• ویژگی‌های Magisk: مدیریت دسترسی Root برنامه‌ها، نصب ماژول‌های Magisk و قابلیت Zygisk (متن‌باز در گیت‌هاب topjohnwu/Magisk).\n" +
            "• پیش‌نیاز مهم: نصب فایل APK به‌تنهایی گوشی را روت نمی‌کند! بوت‌لودر گوشی مقصد حتماً باید آنلاک باشد و روش نصب به ریکاوری یا نسخه اندروید دستگاه بستگی دارد.\n" +
            "• روش ۱ (دارای ریکاوری کاستوم مثل TWRP / OrangeFox):\n" +
            "  ۱) از تب ADB دکمه «دریافت آخرین نسخه Magisk از گیت‌هاب» را بزنید و فایل Magisk-vXX.X.apk را دانلود کنید.\n" +
            "  ۲) 💡 نکته مهم: معمولاً برای فایل فلش‌شدنی نیازی به تبدیل Magisk از .apk به .zip نیست و همین .apk بودن برای فلش کردن در TWRP، OrangeFox و ADB Sideload کفایت می‌کند. تبدیل به .zip فقط برای ریکاوری‌های قدیمی‌تری است که پسوند .apk را نشان نمی‌دهند.\n" +
            "  ۳) گوشی مقصد را به ریکاوری کاستوم ببرید و از بخش «فلش مستقیم در TWRP» یا «ADB Sideload» داخل همین برنامه فایل .apk (یا .zip تبدیل‌شده) را فلش کنید.\n" +
            "• روش ۲ (بدون ریکاوری کاستوم — گوشی‌های جدیدتر با Fastboot):\n" +
            "  فایل boot.img (یا init_boot.img در اندروید ۱۳ به بالا) را داخل برنامه Magisk پچ کنید و سپس فایل magisk_patched را در بخش Fastboot همین برنامه روی پارتیشن boot یا init_boot فلش بزنید.\n" +
            "⚠️ هشدار: روت کردن ممکن است برخی برنامه‌های بانکی را از کار بیندازد یا در صورت فایل اشتباه باعث مشکل بوت شود؛ حتماً قبل از شروع بکاپ تهیه کنید."
        override val guideFullDlToggleTitle = "راهنمای جامع و کامل فلش OTG سامسونگ (ساختار فایل‌ها، A/B، خطاهای رایج و پرسش‌های متداول)"
        override val guideFullDlToggleSubtitle = "بخش مرجع کامل — برای باز/بسته کردن جزئیات کامل کلیک کنید"
        override val guideFullDlSections = "【 ۱. پیش‌نیازها و محدودیت‌های سخت‌افزاری (Host و Target) 】\n" +
            "• گوشی میزبان (Host): باید سخت‌افزار USB Host (OTG) را پشتیبانی کند (Android 5.0+ با تایید قابلیت FEATURE_USB_HOST).\n" +
            "• دستگاه‌های خاص مثل Android TV یا برخی کروم‌بوک‌ها ممکن است دسترسی سطح پایین UsbManager را محدود کنند یا جریان USB کافی نداشته باشند.\n" +
            "• دستگاه‌های دارای A/B واقعی در سامسونگ (مثل Galaxy A55 و سری S25): این گوشی‌ها دو اسلات پارتیشن دارند؛ حالت «خودکار» یا انتخاب دستی Slot A / Slot B / Both در بخش گزینه‌های پیشرفته را با دقت بررسی کنید.\n" +
            "• قبل از شروع، حتماً فایل‌های رام را از منابع معتبر دقیقاً مطابق با مدل دستگاه (Model Number مثل SM-A137F) و کد باینری (Bootloader Revision مثل U9/S9) دریافت کنید؛ دانلود رام مدل اشتباه باعث بریک یا SW REV CHECK FAIL می‌شود.\n\n" +
            "【 ۲. شناخت کامل فایل‌های ۵ فایله رام سامسونگ 】\n" +
            "• BL (Bootloader): بوت‌لودر سطح پایین و اجزای راه‌انداز اولیه (sboot، param، up_param). معمولاً برای آپدیت‌های جدیدتر ضروری است.\n" +
            "• AP (System & Kernel): بزرگ‌ترین فایل رام؛ شامل boot.img، init_boot، recovery، super.img (system/vendor/product) و کرنل.\n" +
            "• CP (Modem / Baseband): فریمور مودم شبکه، آنتن، 4G/5G و برقراری تماس (modem.bin / radio).\n" +
            "• CSC در مقابل HOME_CSC (بسیار مهم):\n" +
            "  – CSC_...: فایل منطقه همراه با اسکریپت ریست فکتوری و جدول PIT داخلی؛ فلش این فایل تمام اطلاعات کاربر (Userdata) را پاک می‌کند و برای حل مشکل بوت‌لوپ یا تغییر کامل منطقه پیشنهاد می‌شود.\n" +
            "  – HOME_CSC_...: فایل منطقه برای آپدیت رام بدون پاک شدن اطلاعات و برنامه‌های کاربر.\n" +
            "• UMS / USERDATA: مخصوص رام‌های اپراتوری یا پکیج‌های سفارشی کاربر.\n\n" +
            "【 ۳. آماده‌سازی قبل از فلش و نکات پایداری در پس‌زمینه 】\n" +
            "• شارژ گوشی مبدا و گوشی مقصد هر دو ترجیحاً بالای ۵۰٪ باشد تا وسط انتقال فایل سنگین AP برق قطع نشود.\n" +
            "• در تنظیمات باتری گوشی مبدا (Host)، مصرف باتری برنامه را روی «بدون محدودیت» (Unrestricted) بگذارید تا سیستم‌عامل وسط انتقال ۴ تا ۸ گیگابایتی پردازش پس‌زمینه را نبندد (برنامه خودکار از Foreground Service + Keep Screen On استفاده می‌کند).\n" +
            "• در طول فلش گوشی را تکان ندهید و از تبدیل‌های OTG لق یا کابل‌های فرسوده استفاده نکنید.\n\n" +
            "【 ۴. گام‌به‌گام ورود به Download Mode و فلش ایمن 】\n" +
            "۱) گوشی مقصد را کاملاً خاموش کنید.\n" +
            "۲) کلیدهای «ولوم بالا + ولوم پایین» را هم‌زمان نگه دارید و کابل USB را به گوشی مقصد وصل کنید (در گوشی‌های قدیمی‌تر دارای دکمه Home: کلیدهای Home + ولوم پایین + پاور را هم‌زمان نگه دارید).\n" +
            "۳) در صفحه هشدار آبی/فیروزه‌ای، یک‌بار «ولوم بالا» (Continue) را بزنید تا وارد محیط Downloading... شوید.\n" +
            "۴) در برنامه روی «اسکن و اتصال» بزنید و دسترسی USB Host را تایید کنید تا وضعیت Added! نمایش داده شود.\n" +
            "۵) اسلات‌های BL/AP/CP/CSC را پر کنید؛ تیک بررسی MD5 برای اطمینان از سالم بودن دانلود پیشنهاد می‌شود.\n" +
            "۶) روی «شروع فلش» بزنید و تا ظاهر شدن پیام سبز PASS! صبر کنید.\n" +
            "• نکته خروج سریع بدون فایل: اگر گوشی مقصد داخل Download Mode گیر کرده و فقط می‌خواهید خارج شوید، با اسلات‌های خالی مستقیماً دکمه «ریبوت سیستم»، «دانلود مجدد» یا «خاموش کردن» را بزنید.\n\n" +
            "【 ۵. گزینه‌های پیشرفته و قابلیت‌های ویژه 】\n" +
            "• حالت سرعت بالا (Enhanced Speed 1MB): سرعت انتقال رام AP را در بوت‌لودرهای Loke v3+ چند برابر می‌کند و در صورت ناسازگاری به‌صورت خودکار به 128KB برمی‌گردد.\n" +
            "• Re-Partition (دستی با PIT یا خودکار از CSC عادی): فقط زمانی فعال کنید که فایل PIT مطمئنی دارید یا پارتیشن‌بندی دستگاه تغییر کرده است.\n" +
            "• اسکن و انتخاب پارتیشن‌های خاص: پیش از فلش می‌توانید فقط پارتیشن مورد نیاز (مثلاً فقط boot یا recovery) را از داخل فایل .tar/.tar.md5 تیک بزنید.\n" +
            "• TFlash: ارسال دستور فلش روی کارت حافظه SD در بوت‌لودرهای خاص قدیمی.\n" +
            "• فلش هم‌زمان چند دستگاه (USB Hub) و حالت بی‌سیم Wi-Fi TCP 13579 (برای Galaxy Watch در حالت Wireless Download Mode).\n\n" +
            "【 ۶. عیب‌یابی خطاهای رایج و پرسش‌های متداول (FAQ) 】\n" +
            "• گوشی شناسایی نمی‌شود؟ جهت کابل OTG را چک کنید (سر OTG فقط به گوشی مبدا)، پورت شارژ را تمیز کنید و در گوشی‌های شیائومی/اوپو/ویوو/ریلمی گزینه «OTG Connection» را در تنظیمات گوشی مبدا روشن نمایید.\n" +
            "• خطای قفل پورت 0x04E8:0x6860 روی سامسونگ؟ اگر گوشی مقصد داخل TWRP است وارد منوی Mount → «Disable MTP» شوید؛ اگر داخل اندروید عادی است حالت USB مقصد را از File Transfer به PTP یا MIDI تغییر دهید.\n" +
            "• استفاده از فلش مموری USB و هاب OTG؟ هنگام اتصال فلش مموری USB (با هاب USB یا مستقیم)، کافی است از دکمه «مرور فلش USB / پوشه (SAF)» پوشه فلش را انتخاب کنید تا رام ۵ فایله یا فایل ZIP/IMG مستقیم بارگذاری شود.\n" +
            "• خطای SW REV. CHECK FAIL (Fused/Binary) روی صفحه گوشی مقصد؟ یعنی باینری (کاراکتر پنجم از آخر ورژن رام، مثلاً U9 یا S8) فایل انتخابی قدیمی‌تر از باینری فعلی گوشی است؛ سامسونگ اجازه دانگرید باینری را نمی‌دهد و باید رام با باینری مساوی یا بالاتر دانلود کنید.\n" +
            "• خطای KG State / RMM / Prenormal؟ به دلیل قفل امنیتی KnoxGuard/OEM امکان فلش فایل غیررسمی وجود ندارد و فقط باید رام رسمی امضاشده همان مدل فلش شود.\n" +
            "• توقف روی SetupConnection یا قطع ناگهانی؟ یک‌بار با «ولوم پایین + پاور (۷ تا ۱۰ ثانیه)» گوشی مقصد را ریستارت اجباری کنید، دوباره به Downloading... بروید و گزینه Enhanced Speed 1MB را خاموش کرده و مجدد تست کنید."
        override val logsTitle: (Int) -> String = { n -> "گزارش زنده USB ($n)" }
        override val copyBtn = "کپی"
        override val clearBtn = "پاک"
        override val logsCopiedMsg = "گزارش در حافظه کپی شد"
        override val bugReportBtn = "ارسال باگ و لاگ"
        override val bugReportDialogTitle = "ارسال گزارش باگ و لاگ به توسعه‌دهنده"
        override val bugReportAutoSpecsTitle = "مشخصات خودکار استخراج‌شده گوشی مبدا و مقصد (ضمیمه گزارش):"
        override val bugReportDescLabel = "توضیح مشکل (اختیاری — مشخصات گوشی خودکار ضمیمه می‌شود)"
        override val bugReportDescHint = "فقط توضیح دهید چه اتفاقی افتاد (مدل گوشی، اندروید، ABI و لاگ‌ها خودکار ثبت شده‌اند)..."
        override val bugReportSendEmailBtn = "ارسال با ایمیل"
        override val bugReportCopyBtn = "کپی گزارش کامل"
        override val bugReportGithubBtn = "ثبت در GitHub"
        override val bugReportCopiedMsg = "گزارش کامل باگ در حافظه کپی شد"
        override val hostSpecsCardTitle = "مشخصات سخت‌افزاری و سیستمی این گوشی (Host)"
        override val hostSpecsCopyBtn = "کپی مشخصات گوشی و USB"
        override val hostSpecsCopiedMsg = "مشخصات کامل گوشی مبدا و دستگاه‌های USB در حافظه کپی شد"
        override val settingsCardTitle = "تنظیمات زبان (Language)"
        override val settingsLangLabel = "زبان رابط کاربری برنامه را انتخاب کنید:"
        override val updateCardTitle = "بررسی نسخه جدید (غیرمزاحم و اختیاری)"
        override val updateCheckBtn = "بررسی نسخه جدید"
        override val updateCheckingMsg = "در حال بررسی آخرین نسخه در گیت‌هاب..."
        override val updateUpToDateMsg: (String) -> String = { v -> "شما در حال استفاده از آخرین نسخه ($v) هستید ✅" }
        override val updateAvailableMsg: (String) -> String = { v -> "نسخه جدید $v منتشر شده است!" }
        override val updateCheckFailedMsg: (String) -> String = { err -> "امکان بررسی نسخه جدید فراهم نشد ($err)" }
        override val updateMarketNote = "هیچ پنجره اجباری روی صفحه ظاهر نمی‌شود؛ می‌توانید هر زمان از گیت‌هاب یا سایر مارکت‌های اندرویدی برنامه را به‌روزرسانی کنید."
        override val updateOpenReleaseBtn = "مشاهده و دانلود نسخه جدید در گیت‌هاب"
        override val updateAutoCheckLabel = "بررسی بی‌صدا در پس‌زمینه تنظیمات"
        override val updateAutoCheckHint = "فقط وضعیت آپدیت را در همین بخش به‌روز می‌کند (بدون هیچ پیام اجباری روی صفحه)."
        override val aboutTitle = "فلش‌تول OTG — OTG FlashTool"
        override val aboutVersionLine: (String) -> String = { v -> "نسخه $v · ابزار متن‌باز فلش موبایل به موبایل بدون نیاز به کامپیوتر" }
        override val aboutDesc = "توسعه‌یافته با Kotlin و Jetpack Compose برای ارتباط مستقیم با دستگاه دوم از طریق رابط استاندارد USB Host اندروید (Download Mode v2/v3، بی‌سیم TCP 13579، ADB، ریکاوری کاستوم و Fastboot) با درایورهای داخلی سامسونگ و سایر برندها."
        override val githubCardTitle = "سورس‌کد و دریافت آپدیت‌ها (GitHub)"
        override val githubOpenRepo = "صفحه گیت‌هاب"
        override val githubOpenReleases = "نسخه‌های APK"
        override val socialCardTitle = "ارتباط با ما و شبکه‌های اجتماعی (Teniment)"
        override val socialCardSubtitle = "برای آموزش‌های ویدیویی، نسخه‌های جدید و پشتیبانی ما را دنبال کنید:"
        override val contactEmailLabel = "ایمیل پشتیبانی و توسعه‌دهنده:"
        override val contactEmailCopied = "ایمیل در حافظه کپی شد"
        override val complianceCardTitle = "استانداردهای امنیتی و انطباق با گوگل پلی و F-Droid"
        override val complianceBody = "• استفاده انحصاری از Android USB Host API رسمی برای فلش OTG موبایل به موبایل (بدون نیاز اجباری به Root) + ماژول کاملاً اختیاری Root در صورت فعال‌سازی دستی توسط کاربر.\n" +
            "• مجوز INTERNET فقط برای اتصال محلی Wi-Fi TCP پورت 13579 و بررسی اختیاری/غیرمزاحم نسخه جدید در گیت‌هاب استفاده می‌شود — بدون هیچ ردیاب یا تبلیغات.\n" +
            "• ارسال لاگ و گزارش باگ کاملاً ارادی و با کلیک کاربر (از طریق ایمیل یا کپی متن) انجام می‌شود و هیچ اطلاعاتی خودکار ارسال نمی‌گردد.\n" +
            "• انتخاب فایل‌ها از طریق Storage Access Framework (SAF) — بدون درخواست مجوز حساس MANAGE_EXTERNAL_STORAGE.\n" +
            "• مجهز به Foreground Service با نوتیفیکیشن شفاف پیشرفت برای جلوگیری از توقف وسط فلش."
        override val showDisclaimerAgain = "مشاهده مجدد هشدار ایمنی و سلب مسئولیت"
        override val crashDialogTitle = "گزارش خطای اجرای قبلی"
        override val crashDialogSubtitle = "برنامه در اجرای قبلی به‌صورت ناگهانی بسته شده است. جزئیات فنی خطا ذخیره شد تا قابل بررسی یا ارسال باشد:"
        override val crashCopyBtn = "کپی متن خطا"
        override val crashSendBugBtn = "ارسال گزارش باگ"
        override val crashCopiedMsg = "متن خطای کرش در حافظه کپی شد"

    }

    private val en: UiStrings = object : UiStrings {
        override val appTitle = "OTG FlashTool"
        override val appSubtitle = "Mobile USB Firmware Flasher · ADB · Fastboot"
        override val navFlash = "Flash"
        override val navAdb = "ADB"
        override val navRoot = "Root"
        override val navGuide = "Guide"
        override val navLogs = "Logs"
        override val navAbout = "Settings"
        override val langDialogTitle = "Choose Language / انتخاب زبان"
        override val langDialogSubtitle = "Select your preferred app language (can be changed anytime in Settings):"
        override val langPersianLabel = "فارسی (Persian)"
        override val langEnglishLabel = "English"
        override val disclaimerTitle = "Safety Warning & Liability Disclaimer"
        override val disclaimerLead = "This application is an advanced USB OTG utility designed for developers and technicians."
        override val disclaimerBullet1 = "• You accept full responsibility for any device bricking, data loss, wrong firmware selection, or voided warranty on the target device."
        override val disclaimerBullet2 = "• This app makes zero modifications to the host device OS, requires no Root access, and neither hosts nor distributes any copyrighted firmware files."
        override val disclaimerBullet3 = "• All operations run strictly over the official Android USB Host API (UsbManager) to an external target device connected via OTG."
        override val disclaimerCheckbox = "I have read the terms above and accept full responsibility for flashing an external device."
        override val disclaimerConfirm = "Accept & Continue"
        override val closeBtn = "Close"
        override val usbConnectedTitle = "USB Hardware Connected"
        override val usbStatusTitle = "USB OTG Port Status"
        override val usbReadyDefault = "Ready — connect OTG adapter to host phone and regular USB cable to target phone"
        override val usbNoDevice = "No USB device detected — verify OTG cable direction"
        override val usbNoHostWarning = "Warning: This host phone does not report Android USB OTG Host support"
        override val usbDevicesFound: (Int) -> String = { n -> "$n external USB device(s) detected — tap to connect" }
        override val usbDisconnect = "Disconnect"
        override val usbScanConnect = "Scan & Connect"
        override val usbConnect = "Connect"
        override val usbDetectedProto: (String) -> String = { p -> "Detected protocol: $p" }
        override val usbDriverLabel: (String) -> String = { d -> "Built-in driver: $d" }
        override val usbConnecting = "Connecting & auto-detecting protocol..."
        override val usbDisconnectedMsg = "Disconnected"
        override val usbPermDenied = "USB permission was denied"
        override val usbMassStorageStatus: (String) -> String = { d -> "USB Flash Drive ($d) detected — OTG cable is healthy ✅. Keeping usb-storage active for Android SAF; tap 'Browse USB Flash / Folder (SAF)' to load firmware or ZIP files." }
        override val usbBrowseFlashBtn = "Browse USB Flash / Folder (SAF)"
        override val safBrowserTitle = "USB Flash Drive & Folder Firmware Browser (SAF)"
        override val safBrowserDesc = "Load Samsung 5-file archives, TWRP ZIPs, APKs, or Fastboot/Recovery .img files directly from your attached USB flash drive or folder:"
        override val safBrowserEmpty = "No flashable files (.tar, .tar.md5, .zip, .apk, .img, .pit) found in this folder."
        override val safBrowserAutoFillSamBtn: (Int) -> String = { n -> "Auto-Load $n Samsung Slots (BL/AP/CP/CSC)" }
        override val safBrowserAutoFillDone: (Int) -> String = { n -> "$n Samsung firmware slots loaded automatically ✅" }
        override val safBrowserLoadSlotDone: (String, String) -> String = { name, slot -> "Loaded $name into $slot ✅" }
        override val safBrowserPickAnotherBtn = "Choose Another Drive / Folder"
        override val processing = "Processing..."
        override val cancelBtn = "Cancel"
        override val cancellingLabel = "Cancelling operation safely..."
        override val operationCancelledMsg = "Operation cancelled by user"
        override val clearAllFilesBtn = "Clear All"
        override val usbWirelessToggleTitle = "Wireless Mode (Galaxy Watch / Wi-Fi TCP 13579)"
        override val wirelessIpLabel = "Host IP"
        override val wirelessPortLabel = "TCP Port"
        override val wirelessConnectBtn = "Connect Wi-Fi"
        override val wirelessConnectedMsg: (String) -> String = { ep -> "Wireless Download Mode connected ($ep)" }
        override val wirelessConnectingMsg = "Connecting wirelessly to Download Mode..."
        override val slotsTitle = "5-File Firmware Slots (Download Mode)"
        override val slotsDesc = "Pick local .tar, .tar.md5, or .lz4 firmware files via Android SAF. Supports protocol v2/v3, 1MB Enhanced Speed, Wireless TCP 13579, and Multi-Target USB Hub flashing."
        override val slotBlTitle = "Bootloader"
        override val slotBlHint = "BL_...tar.md5 file"
        override val slotApTitle = "System & Kernel"
        override val slotApHint = "AP_...tar.md5 file"
        override val slotCpTitle = "Modem / Baseband"
        override val slotCpHint = "CP_...tar.md5 file"
        override val slotCscTitle = "Region & Carrier"
        override val slotCscHint = "CSC or HOME_CSC file"
        override val slotUmsTitle = "Userdata (UMS)"
        override val slotUmsHint = "UMS / USERDATA_...tar.md5 file"
        override val postFlashActionTitle = "Post-Flash Target Action:"
        override val rebootActionNormal = "Reboot"
        override val rebootActionRedownload = "Redownload"
        override val rebootActionShutdown = "Shutdown"
        override val rebootActionStay = "Stay"
        override val verifyMd5Label = "Verify .tar.md5 Checksum before flashing"
        override val enhancedSpeedLabel = "Enhanced Speed Mode (1MB parts on Loke v3+)"
        override val enhancedSpeedHint = "Minimizes USB ACK round-trips; automatically falls back to 128KB if the target bootloader rejects 1MB."
        override val advancedOptionsTitle = "Advanced Options (A/B, PIT, TFlash, Userdata, Speed)"
        override val autoRepartitionCscLabel = "Smart Auto Re-Partition from regular CSC"
        override val autoRepartitionCscHint = "Automatically extracts & applies .pit when a non-HOME CSC package is loaded."
        override val eraseUserdataLabel = "Erase / Recreate Userdata"
        override val eraseUserdataHint = "Wipes and recreates the target userdata partition (factory reset)."
        override val tflashLabel = "TFlash Mode (SD Card Target)"
        override val tflashHint = "Directs compatible legacy bootloaders to flash onto an inserted microSD card."
        override val repartitionLabel = "Manual Re-Partition (Apply PIT Table)"
        override val repartitionHint = "Writes a selected .pit file (or extracts .pit from CSC) before flashing."
        override val pickPitBtn = "Pick .pit File"
        override val clearPitText = "Clear PIT"
        override val abSlotTitle = "Target A/B Slot (Real A/B models e.g. A55 / S25)"
        override val abAutoLabel = "Auto"
        override val abSlotALabel = "Slot A"
        override val abSlotBLabel = "Slot B"
        override val abBothLabel = "Both (A+B)"
        override val inspectPartitionsBtn = "Inspect & Select Partitions"
        override val partitionsSelectedTitle: (Int, Int) -> String = { sel, total -> "Selected Partitions to Flash ($sel / $total)" }
        override val rebootDeviceBtn = "Reboot"
        override val redownloadBtn = "Redownload"
        override val shutdownBtn = "Shutdown"
        override val rebootDeviceSentMsg = "Power/Reboot command sent from Download Mode"
        override val flashDangerConfirmTitle = "Confirm Advanced Flash Options"
        override val flashDangerConfirmBtn = "Confirm & Flash"
        override val readPitBtn = "Read PIT"
        override val startFlashBtn = "Start Flash"
        override val startFlashMultiBtn: (Int) -> String = { n -> "Flash ($n files)" }
        override val flashAllUsbBtn: (Int) -> String = { n -> "Flash All $n USB Targets (Hub)" }
        override val multiTargetStatusTitle = "Concurrent Multi-Target Progress (USB Hub)"
        override val pitTableTitle: (Int) -> String = { n -> "Target Device PIT Table ($n partitions)" }
        override val flashPassMsg = "PASS! All selected firmware slots flashed successfully"
        override val notifFlashTitle = "USB OTG Flashing"
        override val notifFlashKeepConnected = "Do not disconnect the OTG cable until flashing finishes"
        override val notifFastbootTitle: (String) -> String = { p -> "Fastboot Flash ($p)" }
        override val adbCardTitle = "ADB Controls (Reboot Modes & Shell)"
        override val adbModeBadge: (String) -> String = { m -> "Active ADB Mode: $m" }
        override val adbSideloadModeHint = "Target is currently in 'ADB Sideload' mode; Shell & Reboot are disabled here—only Sideload .zip transfers are accepted."
        override val adbCmdLabel = "ADB Shell Command"
        override val adbRunShellBtn = "Run Shell Command"
        override val adbEmptyOutput = "(empty output)"
        override val adbRebootSent: (String) -> String = { t -> "Reboot command sent to: $t" }
        override val adbRestartBtn = "Restart"
        override val adbEdlBtn = "EDL (9008)"
        override val adbSafeModeBtn = "Safe Mode"
        override val adbSafeModeSentMsg = "Safe Mode reboot command sent ✅"
        override val adbSafeModeNonRootMsg = "Target power menu opened — long-press 'Power off' for Safe Mode (target is non-rooted)."
        override val twrpCardTitle = "Custom Recovery (TWRP / OrangeFox / CWM / AOSP) Flash & Push"
        override val twrpCardDesc = "Supports all custom recoveries: TWRP family (OrangeFox, PitchBlack/PBRP, SkyHawk/SHRP, RedWolf, Pterodon, OrangeWolf), Classic (CWM, PhilZ Touch, Carliv/CTR, 4EXT, Amon_RA, RZ), and LineageOS / CyanogenMod / OmniROM / AOSP. Push & install directly or queue recovery scripts automatically."
        override val twrpSideloadActiveNotice = "⚠️ Target is currently in ADB Sideload mode; Direct Recovery Install & ADB Push are disabled until Sideload exits. Send your ZIP using the 'ADB Sideload' card above or cancel Sideload on the phone."
        override val twrpPickZipBtn = "Select Flashable (.zip / Magisk .apk)"
        override val twrpDirectFlashBtn = "Push & Install in Custom Recovery"
        override val twrpFlashDone: (String) -> String = { name -> "$name pushed & installed in Custom Recovery ✅" }
        override val twrpStartSideloadBtn = "Enter Sideload"
        override val twrpCancelSideloadBtn = "Cancel Sideload"
        override val twrpCancelSideloadDone = "Sideload exit signal sent to recovery"
        override val twrpWipeCacheBtn = "Wipe Cache / Dalvik"
        override val twrpWipeCacheDone = "Cache & Dalvik wiped in Custom Recovery"
        override val adbPushTitle = "Push Any File to Target Storage (ADB Push / Sync)"
        override val adbPushPathLabel = "Target remote path"
        override val adbPushPickBtn = "Select Source File"
        override val adbPushSendBtn = "Send File (ADB Push)"
        override val adbPushDone: (String) -> String = { path -> "File pushed to $path ✅" }
        override val adbInstallApkBtn = "Direct Install APK on Target (pm install)"
        override val adbInstallApkDone: (String) -> String = { name -> "APK $name installed on target ✅" }
        override val recoveryBackupCardTitle = "Recovery Partition Backup & Restore (.img)"
        override val recoveryBackupCardDesc = "Back up the target phone's recovery partition directly over OTG (works in TWRP, OrangeFox, CWM, PhilZ, LineageOS recovery, or Rooted ADB), and restore any saved recovery.img via ADB or Fastboot/FastbootD."
        override val recoveryBackupStartBtn = "Backup Recovery (.img)"
        override val recoveryBackupDoneMsg: (String) -> String = { name -> "Recovery backup saved to $name ✅" }
        override val recoveryRestorePickBtn = "Select Recovery Image (.img)"
        override val recoveryRestoreStartBtn = "Restore Recovery (.img)"
        override val recoveryRestoreDoneMsg: (String) -> String = { name -> "$name restored to recovery partition ✅" }
        override val recoveryRestoreConfirmTitle = "Confirm Recovery Partition Restore"
        override val recoveryRestoreConfirmBody: (String) -> String = { name ->
            "This will overwrite the target device's recovery partition with '$name'.\n\n• Make sure this .img matches the exact target phone model.\n• Flashing an incompatible recovery image can prevent booting into recovery."
        }
        override val recoveryRestoreConfirmBtn = "Confirm & Restore"
        override val fastbootCardTitle = "Fastboot Flasher (Pixel, Xiaomi, OnePlus...)"
        override val fastbootPartLabel = "Partition name (e.g. boot, recovery, vbmeta)"
        override val fastbootPickImg = "Select Image File (.img)"
        override val fastbootFlashBtn = "Flash Partition"
        override val fastbootRebootBtn = "Reboot"
        override val fastbootFlashDone: (String) -> String = { p -> "Partition $p flashed successfully" }
        override val fastbootOemSectionTitle = "Official Bootloader / OEM Unlocking"
        override val fastbootOemSectionDesc = "Requires the device owner to first enable 'OEM unlocking' in Developer options. Official Android bootloader unlock performs a mandatory factory data wipe."
        override val fastbootCheckUnlockBtn = "Check Lock Status"
        override val fastbootUnlockBtn = "Unlock (flashing unlock)"
        override val fastbootLockBtn = "Re-Lock (flashing lock)"
        override val fastbootOemConfirmTitle = "Confirm Official Bootloader Command"
        override val fastbootOemUnlockConfirmBody = "This sends the standard Android 'fastboot flashing unlock' command to the target device.\n\n• 'OEM unlocking' must already be enabled by the owner in Developer options.\n• Confirming on the target screen wipes all user data (factory reset)."
        override val fastbootOemLockConfirmBody = "This sends the standard Android 'fastboot flashing lock' command to the target device.\n\n• Only re-lock with stock signed firmware; locking with custom images may cause a bootloop and wipes user data."
        override val fastbootOemConfirmBtn = "Send Command"
        override val fastbootInspectBtn = "Inspect Vars (getvar)"
        override val fastbootFastbootdBtn = "Fastbootd"
        override val fastbootSlotABtn = "Slot A"
        override val fastbootSlotBBtn = "Slot B"
        override val fastbootProtectedConfirmTitle = "Protected / Critical Partition Guard"
        override val fastbootProtectedConfirmBody: (String) -> String = { p ->
            "⚠️ Partition '$p' is a critical calibration, identity, or userdata partition (IMEI / EFS / NVRAM / Persist / FRP / Userdata).\n\nFlashing the wrong image to '$p' can erase cellular baseband calibration or user data. Are you sure you want to proceed?"
        }
        override val fastbootProtectedConfirmBtn = "Confirm & Flash"
        override val fastbootRecoveryBtn = "Recovery"
        override val fastbootBootloaderBtn = "Bootloader"
        override val fastbootEdlBtn = "EDL (9008)"
        override val edlConfirmTitle = "Enter Qualcomm EDL Mode (9008)"
        override val edlConfirmBody = "This sends the command to enter Qualcomm Emergency Download (EDL / QDLoader 9008) mode.\n\n• The target phone screen will turn completely black.\n• To exit EDL if needed, hold the Power button for 10–15 seconds.\n• Note: Newer Qualcomm/Xiaomi bootloaders may block software EDL unless the bootloader is unlocked or hardware test points are used."
        override val edlConfirmBtn = "Enter EDL"
        override val samCscCardTitle = "Samsung OTG CSC Changer & Modem Info (USB AT)"
        override val samCscCardDesc = "Inspect device firmware & active CSC or switch region CSC directly over Samsung CDC-ACM USB Modem (no Root or PC needed) across Multi-CSC firmwares (e.g. KSA, XSG, THR, EUR, BTU). Connect target phone powered ON and screen unlocked."
        override val samCscCodeLabel = "Target 3-letter CSC code (e.g. XSG, KSA, THR, INS)"
        override val samCscReadInfoBtn = "Read Info & CSC"
        override val samCscChangeBtn = "Change CSC (OTG)"
        override val samCscRebootBtn = "Reboot (AT+CFUN=1,1)"
        override val samCscChangedMsg: (String) -> String = { csc -> "CSC changed to '$csc' ✅ (reboot target device to apply fully)" }
        override val samCscConfirmTitle = "Confirm Samsung CSC Region Change"
        override val samCscConfirmBody: (String) -> String = { csc ->
            "This sends AT+SWATD=0 and AT+PRECONFG=2,$csc to the Samsung USB Modem.\n\n• '$csc' must exist inside the installed Multi-CSC firmware package.\n• Some Samsung devices perform an automatic carrier/CSC reconfiguration or require a reboot afterward."
        }
        override val magiskCardTitle = "Magisk Root Toolkit (Official GitHub, APK → ZIP & Sideload)"
        override val magiskCardDesc = "Magisk is an open-source root management suite supporting root permissions, modules, and Zygisk. Download the latest official release from GitHub; usually the official .apk itself can be flashed directly in TWRP / ADB Sideload (convert to .zip only if needed, or flash patched boot/init_boot via Fastboot)."
        override val magiskDownloadBtn = "Get Latest Official Magisk (GitHub)"
        override val magiskConvertBtn = "Convert Magisk.apk to Flashable .zip"
        override val magiskConvertNote = "💡 Tip: Usually you do NOT need to convert Magisk.apk to .zip — keeping it as .apk works directly in TWRP, OrangeFox, PBRP, and modern ADB Sideload. Convert to .zip for classic recoveries (CWM / PhilZ / Carliv / AOSP) that only show or flash .zip files."
        override val magiskConvertDone: (String) -> String = { name -> "Flashable $name saved successfully" }
        override val magiskInvalidApkError = "Selected file is not a valid APK/ZIP archive (missing PK signature)."
        override val sideloadTitle = "Custom Recovery Flash (ADB Sideload)"
        override val sideloadReadyTitle = "ADB Sideload Mode Active — Ready to Flash"
        override val sideloadAutoSyncedNote: (String) -> String = { name -> "Auto-loaded '$name' for ADB Sideload ✅" }
        override val adbToolsCollapsedInSideloadTitle: (Boolean) -> String = { open ->
            if (open) "Hide Other Tools (Disabled in Sideload Mode)"
            else "Show Other ADB / Custom Recovery & Fastboot Tools (Disabled in Sideload)"
        }
        override val sideloadPickZip = "Select Flashable (.zip / .apk) for Sideload"
        override val sideloadFlashBtn = "Flash via ADB Sideload"
        override val sideloadDoneMsg = "ADB Sideload completed successfully"
        override val guide1Title = "1. Correct OTG Cable Direction (Critical)"
        override val guide1Host = "• Host Phone (sending firmware files): Plug the OTG adapter end into THIS phone."
        override val guide1Target = "• Target Phone (receiving firmware): Plug the regular USB charging cable end into THIS phone."
        override val guide1Note = "Note: Plugging the OTG adapter into the target phone instead of the host phone will prevent USB detection."
        override val guideDevTitle = "2. Enable Developer Options & USB Debugging"
        override val guideDevBody = "• For ADB features (1-click reboot to Download/Fastboot/Recovery or Shell), enabling Developer Options and USB Debugging in the target phone's Settings is required.\n" +
            "• For direct Download Mode flashing it is not strictly required once already in Download Mode, but it is strongly recommended to enable both beforehand so you can reboot via ADB or check OEM Unlocking if needed."
        override val guideDevToggleTitle = "Don't know how to enable Developer Options & USB Debugging?"
        override val guideDevToggleSubtitle = "Tap here to expand the step-by-step tutorial"
        override val guideDevSteps = "1) Open Settings on the target phone and scroll down to 'About phone'.\n" +
            "2) Tap 'Software information' (on some phones Build number is directly inside About phone).\n" +
            "3) Tap 'Build number' 7 times in a row until 'Developer mode has been turned on' appears (enter your PIN/pattern if prompted).\n" +
            "4) Return to the main Settings screen — a new 'Developer options' menu now appears at the bottom. Open it.\n" +
            "5) Switch ON 'USB debugging' and confirm OK.\n" +
            "6) When connecting via OTG for ADB, tap 'Allow' on the 'Allow USB debugging?' dialog on the target phone."
        override val guide2Title = "3. Tips for Micro-USB Hosts & Legacy Targets"
        override val guide2Body = "• Some Micro-USB host phones (e.g. SM-G610F / J7 Prime) supply lower USB OTG power than USB Type-C hosts (e.g. SM-A137F). If the target device is not detected:\n" +
            "  1) Keep host battery above 50%.\n" +
            "  2) Ensure OTG Connection is enabled in host Settings.\n" +
            "  3) Use a quality OTG adapter (or a powered Y-OTG cable).\n" +
            "• For legacy v2 targets (such as GT-N7100 / Note 2), the engine automatically switches to safe 8 MB sequences and clears USB endpoint halts."
        override val guide3Title = "4. Flashing 5-File, Wireless & Multi-Device (Download Mode)"
        override val guide3Body = "1) Power off the target device and boot into Download Mode. Press Volume Up (Continue) so 'Downloading...' appears (or for Galaxy Watch, enter Wireless Download Mode, join its Wi-Fi AP, and connect to 192.168.49.1:13579).\n" +
            "2) Connect the OTG cable using the direction in Step 1, then tap 'Scan & Connect' to read the PIT table. When multiple Download Mode devices are attached via a USB hub, 'Flash All USB Targets' becomes available.\n" +
            "3) Select BL, AP, CP, CSC, and optional UMS (USERDATA) files. HOME_CSC preserves user data, while regular CSC or 'Erase Userdata' performs a factory wipe.\n" +
            "4) Advanced features: 1MB Enhanced Speed (Loke v3+), automatic .tar.md5 checksum validation, individual partition & Real A/B slot selection (A55/S25), TFlash SD card mode, manual/CSC-auto PIT Re-Partition, and 4 post-flash actions (Reboot, Redownload, Shutdown, Stay).\n" +
            "5) Never unplug until PASS! appears. If a flash fails midway, force-reboot the target device (Volume Down + Power for 7s) and re-enter 'Downloading...' before retrying."
        override val guide4Title = "5. ADB, Fastboot & OEM Unlocking Guide"
        override val guide4Body = "• ADB: Enable USB Debugging on the target phone, connect via OTG, and tap 'Allow USB Debugging' on the target screen. You can then restart normally or reboot straight into Download Mode, Fastboot, Recovery, Qualcomm EDL (9008), or Safe Mode.\n" +
            "• Fastboot: Boot the target into Fastboot mode, enter the target partition (e.g. boot or recovery), pick the .img file, and flash. Use 'Inspect Vars' to inspect product/slot/fastbootd status and quick buttons for Fastbootd, Recovery, Bootloader, EDL, and Slot A/B.\n" +
            "• Samsung OTG CSC Changer: Connect a powered-on Samsung phone via OTG (CDC-ACM Modem is detected automatically) and use the Samsung CSC card in the ADB tab to read device info or switch CSC.\n" +
            "• Official OEM Unlocking: On the target phone go to Settings → Developer options and switch ON 'OEM unlocking' with your PIN/password, then reboot to Fastboot and use 'Check Lock Status' or 'flashing unlock' (confirm on the target phone; Android automatically factory-resets user data for security)."
        override val guide5Title = "6. Magisk Root Guide (APK → ZIP, ADB Sideload & Fastboot)"
        override val guide5Body = "• About Magisk: Open-source root manager supporting root permissions, Magisk modules, and Zygisk (github.com/topjohnwu/Magisk).\n" +
            "• Important: Simply installing the Magisk APK does NOT root the phone. Your target bootloader must be unlocked, and installation depends on your device/recovery.\n" +
            "• Method 1 (Custom Recovery e.g. TWRP / OrangeFox):\n" +
            "  1) Tap 'Get Latest Official Magisk (GitHub)' in the ADB tab to download the latest Magisk-vXX.X.apk.\n" +
            "  2) 💡 Important Tip: Usually you do NOT need to convert Magisk from .apk to .zip — keeping it as .apk is already enough for flashing in TWRP, OrangeFox, and ADB Sideload. Only convert to .zip if an older recovery cannot list .apk files.\n" +
            "  3) Boot the target phone into Custom Recovery and flash the .apk (or converted .zip) directly via 'Direct TWRP Install' or 'ADB Sideload' inside this app.\n" +
            "• Method 2 (No Custom Recovery — Modern Android via Fastboot):\n" +
            "  Patch your stock boot.img (or init_boot.img on Android 13+) inside the Magisk app, then flash magisk_patched.img to 'boot' or 'init_boot' in the Fastboot section above.\n" +
            "⚠️ Warning: Rooting may break banking/Play Integrity apps or cause boot issues if the wrong image is flashed. Always back up important data first."
        override val guideFullDlToggleTitle = "Complete OTG Download Mode Reference Guide (Files, A/B, Pitfalls & FAQ)"
        override val guideFullDlToggleSubtitle = "Comprehensive manual — tap to expand or collapse all sections"
        override val guideFullDlSections = "[ 1. Requirements & Hardware Limitations (Host & Target) ]\n" +
            "• Host Device: Must support Android USB Host (OTG) hardware (FEATURE_USB_HOST on Android 5.0+).\n" +
            "• Non-standard hosts such as Android TV boxes or some Chromebooks may restrict low-level UsbManager access or supply insufficient OTG power.\n" +
            "• True A/B Samsung Devices (e.g., Galaxy A55, S25 series): These have A/B slots; verify 'Auto', 'Slot A', 'Slot B', or 'Both' carefully under Advanced Options.\n" +
            "• Always verify that your firmware archive matches the exact target Model Number (e.g., SM-A137F) and Bootloader Binary revision (U/S bit) before downloading or flashing.\n\n" +
            "[ 2. Understanding Samsung 5-File Firmware Slots ]\n" +
            "• BL (Bootloader): Low-level bootloader & early boot images (sboot, param, up_param).\n" +
            "• AP (System & Kernel): Largest archive containing boot.img, init_boot, recovery, super.img (system/vendor/product), and kernel.\n" +
            "• CP (Modem / Baseband): Cellular radio firmware responsible for signal, calls, and 4G/5G.\n" +
            "• CSC vs HOME_CSC (Critical Difference):\n" +
            "  – CSC_...: Carrier/region config plus factory reset & PIT table; wipes user data cleanly (recommended for bootloops or region switches).\n" +
            "  – HOME_CSC_...: Updates firmware while preserving existing apps and user data.\n" +
            "• UMS / USERDATA: Optional carrier or custom userdata packages.\n\n" +
            "[ 3. Preparation & Background Stability ]\n" +
            "• Keep both host and target batteries above 50% before flashing large AP packages.\n" +
            "• Set battery optimization for this app to 'Unrestricted' on the host phone so Android does not suspend multi-gigabyte USB transfers (the app also keeps screen awake and runs a Foreground Service).\n" +
            "• Avoid moving the OTG adapter or using loose cables during flashing.\n\n" +
            "[ 4. Step-by-Step OTG Download Mode Flow ]\n" +
            "1) Power off the target phone completely.\n" +
            "2) Hold Volume Up + Volume Down together while plugging the USB cable into the target phone (older Home-button models: Home + Volume Down + Power).\n" +
            "3) On the teal warning screen, press Volume Up once (Continue) until 'Downloading...' is shown.\n" +
            "4) Tap 'Scan & Connect' and grant Android USB Host permission until 'Added!' appears.\n" +
            "5) Load your BL/AP/CP/CSC slots (keep MD5 Checksum enabled to detect corrupted downloads).\n" +
            "6) Tap 'Start Flash' and wait until PASS! appears.\n" +
            "• Quick Exit Tip (Empty Slots): You can leave all firmware slots empty and tap Reboot, Redownload, or Shutdown anytime to cleanly exit Download Mode.\n\n" +
            "[ 5. Advanced Features (Speed, PIT, Partition Filter, Hub & Wireless) ]\n" +
            "• Enhanced Speed (1MB packets on Loke v3+): Dramatically speeds up large AP flashes and automatically falls back to 128KB if unsupported.\n" +
            "• Re-Partition (manual PIT or auto from regular CSC) & TFlash (SD-card target on compatible bootloaders).\n" +
            "• Inspect & Select Partitions: Cherry-pick individual partitions (e.g., boot or recovery only) from any .tar/.tar.md5 package.\n" +
            "• Concurrent Multi-Target USB Hub flashing and Wireless Download Mode (Wi-Fi TCP 13579 for Galaxy Watch).\n\n" +
            "[ 6. Troubleshooting & FAQ ]\n" +
            "• Device not detected? Check OTG adapter direction (OTG end in Host only), clean ports, and enable 'OTG Connection' in Host Settings (Xiaomi/Oppo/Vivo/Realme).\n" +
            "• Samsung 0x04E8:0x6860 ADB port locked (cfg=2)? If target is in TWRP, tap Mount → 'Disable MTP'; if in normal Android, switch USB mode from File Transfer to PTP or MIDI.\n" +
            "• Using a USB Flash Drive or USB Hub? Use 'Browse USB Flash / Folder (SAF)' to pick your USB drive directly and auto-load BL/AP/CP/CSC or ZIP/IMG files.\n" +
            "• Target screen says 'SW REV. CHECK FAIL'? Your firmware binary revision (5th char from end) is older than what is installed; Samsung blocks bootloader downgrades—flash equal or newer binary.\n" +
            "• KG State / RMM / Prenormal? Only official stock signed firmware matching the model can be flashed.\n" +
            "• Stuck on SetupConnection or mid-transfer? Force reboot the target phone (Volume Down + Power for 7–10s), re-enter 'Downloading...', disable Enhanced Speed 1MB if needed, and retry."
        override val logsTitle: (Int) -> String = { n -> "Live USB Hardware Logs ($n)" }
        override val copyBtn = "Copy"
        override val clearBtn = "Clear"
        override val logsCopiedMsg = "Logs copied to clipboard"
        override val bugReportBtn = "Send Bug / Logs"
        override val bugReportDialogTitle = "Send Bug Report & USB Logs to Developer"
        override val bugReportAutoSpecsTitle = "Auto-Detected Host & Target Specs (Included in Report):"
        override val bugReportDescLabel = "Describe the issue (optional — device specs auto-attached)"
        override val bugReportDescHint = "Briefly describe what happened (phone model, OS, ABI, USB & logs are attached automatically)..."
        override val bugReportSendEmailBtn = "Send via Email"
        override val bugReportCopyBtn = "Copy Full Report"
        override val bugReportGithubBtn = "Open GitHub Issue"
        override val bugReportCopiedMsg = "Full diagnostic report copied to clipboard"
        override val hostSpecsCardTitle = "Auto-Detected Host & USB Device Specs"
        override val hostSpecsCopyBtn = "Copy Device & USB Specs"
        override val hostSpecsCopiedMsg = "Full host & connected USB device specs copied to clipboard"
        override val settingsCardTitle = "Language Settings / تنظیمات زبان"
        override val settingsLangLabel = "Choose interface language:"
        override val updateCardTitle = "App Updates (Non-Intrusive & Optional)"
        override val updateCheckBtn = "Check for Updates"
        override val updateCheckingMsg = "Checking latest GitHub release..."
        override val updateUpToDateMsg: (String) -> String = { v -> "You are already on the latest version ($v) ✅" }
        override val updateAvailableMsg: (String) -> String = { v -> "New version $v is available!" }
        override val updateCheckFailedMsg: (String) -> String = { err -> "Could not check updates ($err)" }
        override val updateMarketNote = "Zero forced popups or overlays are shown; you can always update from GitHub or any other Android app market/store you installed from."
        override val updateOpenReleaseBtn = "Open New Release on GitHub"
        override val updateAutoCheckLabel = "Quiet background check in Settings"
        override val updateAutoCheckHint = "Updates the status inside Settings only — never interrupts you with popups."
        override val aboutTitle = "OTG FlashTool"
        override val aboutVersionLine: (String) -> String = { v -> "Version $v · Open-Source Mobile-to-Mobile USB Flasher" }
        override val aboutDesc = "Built with Kotlin & Jetpack Compose for direct communication with an external target device via official Android USB Host API (Download Mode v2/v3, Wireless TCP 13579, ADB, Custom Recovery & Fastboot) with built-in Samsung and universal OEM USB drivers."
        override val githubCardTitle = "Source Code & APK Updates (GitHub)"
        override val githubOpenRepo = "GitHub Repo"
        override val githubOpenReleases = "APK Releases"
        override val socialCardTitle = "Follow Us & Community (Teniment)"
        override val socialCardSubtitle = "Follow our official channels for tutorials, updates, and apps:"
        override val contactEmailLabel = "Developer & Support Email:"
        override val contactEmailCopied = "Email copied to clipboard"
        override val complianceCardTitle = "Security, Google Play & F-Droid Compliance"
        override val complianceBody = "• Uses official Android USB Host API (UsbManager) for mobile-to-mobile OTG flashing with zero mandatory Root requirement — optional Root tools run strictly when user opts in.\n" +
            "• INTERNET permission is used only for local Wi-Fi TCP 13579 Wireless Download Mode and optional, non-intrusive GitHub Releases checks — zero ads, zero trackers.\n" +
            "• Bug reports and logs are 100% user-initiated via Email or clipboard — nothing is ever uploaded silently.\n" +
            "• Uses Storage Access Framework (SAF / ACTION_OPEN_DOCUMENT) — no MANAGE_EXTERNAL_STORAGE permission.\n" +
            "• Runs an Android Foreground Service (dataSync) with live progress notification to prevent mid-flash termination."
        override val showDisclaimerAgain = "Review Safety Warning & Disclaimer"
        override val crashDialogTitle = "Previous Crash Log Detected"
        override val crashDialogSubtitle = "The app closed unexpectedly on its last run. Full diagnostic details were captured for troubleshooting:"
        override val crashCopyBtn = "Copy Crash Log"
        override val crashSendBugBtn = "Send Bug Report"
        override val crashCopiedMsg = "Crash stacktrace copied to clipboard"

    }

    fun of(lang: AppLanguage): UiStrings = if (lang == AppLanguage.EN) en else fa
}
