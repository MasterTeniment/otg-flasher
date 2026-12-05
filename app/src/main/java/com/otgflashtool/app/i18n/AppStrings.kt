package com.otgflashtool.app.i18n

enum class AppLanguage(val code: String) {
    FA("fa"),
    EN("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == "en") EN else FA
    }
}

data class UiStrings(
    val appTitle: String,
    val appSubtitle: String,
    // Bottom nav
    val navFlash: String,
    val navAdb: String,
    val navGuide: String,
    val navLogs: String,
    val navAbout: String,
    // Language dialog
    val langDialogTitle: String,
    val langDialogSubtitle: String,
    val langPersianLabel: String,
    val langEnglishLabel: String,
    // Disclaimer dialog
    val disclaimerTitle: String,
    val disclaimerLead: String,
    val disclaimerBullet1: String,
    val disclaimerBullet2: String,
    val disclaimerBullet3: String,
    val disclaimerCheckbox: String,
    val disclaimerConfirm: String,
    val closeBtn: String,
    // USB Connection card
    val usbConnectedTitle: String,
    val usbStatusTitle: String,
    val usbReadyDefault: String,
    val usbNoDevice: String,
    val usbNoHostWarning: String,
    val usbDevicesFound: (Int) -> String,
    val usbDisconnect: String,
    val usbScanConnect: String,
    val usbConnect: String,
    val usbDetectedProto: (String) -> String,
    val usbDriverLabel: (String) -> String,
    val usbConnecting: String,
    val usbDisconnectedMsg: String,
    val usbPermDenied: String,
    val processing: String,
    val cancelBtn: String,
    val cancellingLabel: String,
    val operationCancelledMsg: String,
    val clearAllFilesBtn: String,
    // 5-file Download Mode tab + Wireless + Multi-target
    val usbWirelessToggleTitle: String,
    val wirelessIpLabel: String,
    val wirelessPortLabel: String,
    val wirelessConnectBtn: String,
    val wirelessConnectedMsg: (String) -> String,
    val wirelessConnectingMsg: String,
    val slotsTitle: String,
    val slotsDesc: String,
    val slotBlTitle: String,
    val slotBlHint: String,
    val slotApTitle: String,
    val slotApHint: String,
    val slotCpTitle: String,
    val slotCpHint: String,
    val slotCscTitle: String,
    val slotCscHint: String,
    val slotUmsTitle: String,
    val slotUmsHint: String,
    val postFlashActionTitle: String,
    val rebootActionNormal: String,
    val rebootActionRedownload: String,
    val rebootActionShutdown: String,
    val rebootActionStay: String,
    val verifyMd5Label: String,
    val enhancedSpeedLabel: String,
    val enhancedSpeedHint: String,
    val advancedOptionsTitle: String,
    val autoRepartitionCscLabel: String,
    val autoRepartitionCscHint: String,
    val eraseUserdataLabel: String,
    val eraseUserdataHint: String,
    val tflashLabel: String,
    val tflashHint: String,
    val repartitionLabel: String,
    val repartitionHint: String,
    val pickPitBtn: String,
    val clearPitText: String,
    val abSlotTitle: String,
    val abAutoLabel: String,
    val abSlotALabel: String,
    val abSlotBLabel: String,
    val abBothLabel: String,
    val inspectPartitionsBtn: String,
    val partitionsSelectedTitle: (Int, Int) -> String,
    val rebootDeviceBtn: String,
    val redownloadBtn: String,
    val shutdownBtn: String,
    val rebootDeviceSentMsg: String,
    val flashDangerConfirmTitle: String,
    val flashDangerConfirmBtn: String,
    val readPitBtn: String,
    val startFlashBtn: String,
    val startFlashMultiBtn: (Int) -> String,
    val flashAllUsbBtn: (Int) -> String,
    val multiTargetStatusTitle: String,
    val pitTableTitle: (Int) -> String,
    val flashPassMsg: String,
    val notifFlashTitle: String,
    val notifFlashKeepConnected: String,
    val notifFastbootTitle: (String) -> String,
    // ADB & Fastboot tab
    val adbCardTitle: String,
    val adbModeBadge: (String) -> String,
    val adbSideloadModeHint: String,
    val adbCmdLabel: String,
    val adbRunShellBtn: String,
    val adbEmptyOutput: String,
    val adbRebootSent: (String) -> String,
    val twrpCardTitle: String,
    val twrpCardDesc: String,
    val twrpSideloadActiveNotice: String,
    val twrpPickZipBtn: String,
    val twrpDirectFlashBtn: String,
    val twrpFlashDone: (String) -> String,
    val twrpStartSideloadBtn: String,
    val twrpCancelSideloadBtn: String,
    val twrpCancelSideloadDone: String,
    val twrpWipeCacheBtn: String,
    val twrpWipeCacheDone: String,
    val adbPushTitle: String,
    val adbPushPathLabel: String,
    val adbPushPickBtn: String,
    val adbPushSendBtn: String,
    val adbPushDone: (String) -> String,
    val adbInstallApkBtn: String,
    val adbInstallApkDone: (String) -> String,
    val fastbootCardTitle: String,
    val fastbootPartLabel: String,
    val fastbootPickImg: String,
    val fastbootFlashBtn: String,
    val fastbootRebootBtn: String,
    val fastbootFlashDone: (String) -> String,
    val fastbootOemSectionTitle: String,
    val fastbootOemSectionDesc: String,
    val fastbootCheckUnlockBtn: String,
    val fastbootUnlockBtn: String,
    val fastbootLockBtn: String,
    val fastbootOemConfirmTitle: String,
    val fastbootOemUnlockConfirmBody: String,
    val fastbootOemLockConfirmBody: String,
    val fastbootOemConfirmBtn: String,
    val fastbootInspectBtn: String,
    val fastbootFastbootdBtn: String,
    val fastbootSlotABtn: String,
    val fastbootSlotBBtn: String,
    val fastbootProtectedConfirmTitle: String,
    val fastbootProtectedConfirmBody: (String) -> String,
    val fastbootProtectedConfirmBtn: String,
    // Samsung OTG AT Modem & CSC Changer
    val samCscCardTitle: String,
    val samCscCardDesc: String,
    val samCscCodeLabel: String,
    val samCscReadInfoBtn: String,
    val samCscChangeBtn: String,
    val samCscRebootBtn: String,
    val samCscChangedMsg: (String) -> String,
    val samCscConfirmTitle: String,
    val samCscConfirmBody: (String) -> String,
    // Magisk & ADB Sideload toolkit
    val magiskCardTitle: String,
    val magiskCardDesc: String,
    val magiskDownloadBtn: String,
    val magiskConvertBtn: String,
    val magiskConvertNote: String,
    val magiskConvertDone: (String) -> String,
    val magiskInvalidApkError: String,
    val sideloadTitle: String,
    val sideloadPickZip: String,
    val sideloadFlashBtn: String,
    val sideloadDoneMsg: String,
    // Guide tab
    val guide1Title: String,
    val guide1Host: String,
    val guide1Target: String,
    val guide1Note: String,
    val guideDevTitle: String,
    val guideDevBody: String,
    val guideDevToggleTitle: String,
    val guideDevToggleSubtitle: String,
    val guideDevSteps: String,
    val guide2Title: String,
    val guide2Body: String,
    val guide3Title: String,
    val guide3Body: String,
    val guide4Title: String,
    val guide4Body: String,
    val guide5Title: String,
    val guide5Body: String,
    val guideFullDlToggleTitle: String,
    val guideFullDlToggleSubtitle: String,
    val guideFullDlSections: String,
    // Logs & Bug report
    val logsTitle: (Int) -> String,
    val copyBtn: String,
    val clearBtn: String,
    val logsCopiedMsg: String,
    val bugReportBtn: String,
    val bugReportDialogTitle: String,
    val bugReportDescLabel: String,
    val bugReportDescHint: String,
    val bugReportSendEmailBtn: String,
    val bugReportCopyBtn: String,
    val bugReportGithubBtn: String,
    val bugReportCopiedMsg: String,
    // About & Settings tab & Non-intrusive Update Checker
    val settingsCardTitle: String,
    val settingsLangLabel: String,
    val updateCardTitle: String,
    val updateCheckBtn: String,
    val updateCheckingMsg: String,
    val updateUpToDateMsg: (String) -> String,
    val updateAvailableMsg: (String) -> String,
    val updateCheckFailedMsg: (String) -> String,
    val updateMarketNote: String,
    val updateOpenReleaseBtn: String,
    val updateAutoCheckLabel: String,
    val updateAutoCheckHint: String,
    val aboutTitle: String,
    val aboutVersionLine: (String) -> String,
    val aboutDesc: String,
    val githubCardTitle: String,
    val githubOpenRepo: String,
    val githubOpenReleases: String,
    val socialCardTitle: String,
    val socialCardSubtitle: String,
    val contactEmailLabel: String,
    val contactEmailCopied: String,
    val complianceCardTitle: String,
    val complianceBody: String,
    val showDisclaimerAgain: String
)

object AppStrings {
    private val fa = UiStrings(
        appTitle = "فلش‌تول \u2066OTG\u2069",
        appSubtitle = "Mobile USB Firmware Flasher · ADB · Fastboot",
        navFlash = "فلش",
        navAdb = "ADB",
        navGuide = "راهنما",
        navLogs = "گزارش",
        navAbout = "تنظیمات",
        langDialogTitle = "انتخاب زبان / Choose Language",
        langDialogSubtitle = "لطفاً زبان برنامه را انتخاب کنید (بعداً در تنظیمات قابل تغییر است):\nPlease select your preferred app language:",
        langPersianLabel = "فارسی (Persian)",
        langEnglishLabel = "English (انگلیسی)",
        disclaimerTitle = "هشدار ایمنی و سلب مسئولیت حرفه‌ای",
        disclaimerLead = "این اپلیکیشن یک ابزار تخصصی USB OTG برای توسعه‌دهندگان و تعمیرکاران حرفه‌ای است.",
        disclaimerBullet1 = "• تمام مسئولیت بریک شدن (Brick) دستگاه مقصد، از دست رفتن اطلاعات، نصب فایل رام اشتباه یا ابطال گارانتی، کاملاً بر عهده کاربر است.",
        disclaimerBullet2 = "• این برنامه هیچ تغییری در سیستم‌عامل گوشی میزبان (Host) ایجاد نمی‌کند، نیاز به Root ندارد و هیچ فایل رامی را میزبانی یا دانلود نمی‌کند.",
        disclaimerBullet3 = "• تمام عملیات فقط از طریق رابط رسمی Android USB Host API (UsbManager) روی دستگاه خارجی متصل به کابل OTG انجام می‌شود.",
        disclaimerCheckbox = "شرایط بالا را خواندم و مسئولیت استفاده روی دستگاه خارجی را می‌پذیرم.",
        disclaimerConfirm = "تایید و ادامه",
        closeBtn = "بستن",
        usbConnectedTitle = "اتصال سخت‌افزاری USB برقرار است",
        usbStatusTitle = "وضعیت پورت USB OTG",
        usbReadyDefault = "آماده اتصال — سر OTG به گوشی مبدا و سر کابل شارژر به گوشی مقصد وصل شود",
        usbNoDevice = "دستگاهی روی پورت OTG یافت نشد — جهت کابل OTG را بررسی کنید",
        usbNoHostWarning = "هشدار: این گوشی میزبان ویژگی سخت‌افزاری USB OTG Host را گزارش نکرده است",
        usbDevicesFound = { n -> "$n دستگاه خارجی USB شناسایی شد — برای اتصال لمس کنید" },
        usbDisconnect = "قطع",
        usbScanConnect = "اسکن و اتصال",
        usbConnect = "اتصال",
        usbDetectedProto = { p -> "پروتکل تشخیص‌داده‌شده: \u2066$p\u2069" },
        usbDriverLabel = { d -> "درایور داخلی: \u2066$d\u2069" },
        usbConnecting = "در حال اتصال و تشخیص خودکار پروتکل...",
        usbDisconnectedMsg = "اتصال قطع شد",
        usbPermDenied = "مجوز دسترسی به پورت USB رد شد",
        processing = "در حال پردازش...",
        cancelBtn = "لغو",
        cancellingLabel = "در حال لغو ایمن عملیات...",
        operationCancelledMsg = "عملیات توسط کاربر لغو شد",
        clearAllFilesBtn = "پاک کردن همه",
        usbWirelessToggleTitle = "حالت بی‌سیم (Galaxy Watch / Wi-Fi TCP 13579)",
        wirelessIpLabel = "آدرس IP",
        wirelessPortLabel = "پورت TCP",
        wirelessConnectBtn = "اتصال بی‌سیم",
        wirelessConnectedMsg = { ep -> "Download Mode بی‌سیم متصل شد ($ep)" },
        wirelessConnectingMsg = "در حال اتصال بی‌سیم به Download Mode...",
        slotsTitle = "اسلات‌های رام ۵ فایله (Download Mode)",
        slotsDesc = "فایل‌های محلی خود (.tar، .tar.md5 یا .lz4) را از حافظه انتخاب کنید. پشتیبانی از پروتکل‌های v2، v3، بسته پرسرعت 1MB، ساعت هوشمند بی‌سیم و هاب USB چنددستگاهی.",
        slotBlTitle = "بوت‌لودر",
        slotBlHint = "فایل BL_...tar.md5",
        slotApTitle = "سیستم و کرنل",
        slotApHint = "فایل AP_...tar.md5",
        slotCpTitle = "مودم و آنتن",
        slotCpHint = "فایل CP_...tar.md5",
        slotCscTitle = "منطقه و تنظیمات",
        slotCscHint = "فایل CSC یا HOME_CSC",
        slotUmsTitle = "داده کاربر (USERDATA)",
        slotUmsHint = "فایل UMS / USERDATA_...tar.md5",
        postFlashActionTitle = "عملیات پس از پایان فلش:",
        rebootActionNormal = "ریبوت",
        rebootActionRedownload = "دانلود مجدد",
        rebootActionShutdown = "خاموش",
        rebootActionStay = "ماندن",
        verifyMd5Label = "بررسی خودکار امضای .tar.md5 پیش از فلش",
        enhancedSpeedLabel = "حالت سرعت بالا (بسته 1MB در Loke v3+)",
        enhancedSpeedHint = "کاهش چشمگیر رفت‌وبرگشت USB؛ در صورت عدم پشتیبانی بوت‌لودر به‌صورت خودکار به 128KB برمی‌گردد.",
        advancedOptionsTitle = "گزینه‌های پیشرفته (A/B، PIT، TFlash، Userdata، سرعت)",
        autoRepartitionCscLabel = "Re-Partition هوشمند از فایل CSC عادی",
        autoRepartitionCscHint = "در صورت انتخاب CSC عادی (غیر HOME_CSC) جدول PIT استخراج و اعمال می‌شود.",
        eraseUserdataLabel = "پاک‌سازی کامل Userdata (Erase Userdata)",
        eraseUserdataHint = "تمام اطلاعات کاربر (Userdata) پاک و از نو ساخته می‌شود (معادل ریست فکتوری).",
        tflashLabel = "حالت TFlash (فلش روی کارت حافظه SD)",
        tflashHint = "ارسال فرمان فلش روی کارت حافظه خارجی (فقط در بوت‌لودرهای سازگار).",
        repartitionLabel = "بازچینی دستی پارتیشن‌ها (Re-Partition با PIT)",
        repartitionHint = "ارسال فایل .pit انتخابی یا استخراج از CSC پیش از فلش پارتیشن‌ها.",
        pickPitBtn = "انتخاب فایل .pit",
        clearPitText = "حذف PIT",
        abSlotTitle = "انتخاب اسلات در گوشی‌های A/B واقعی (مثل A55 / S25)",
        abAutoLabel = "خودکار",
        abSlotALabel = "اسلات A",
        abSlotBLabel = "اسلات B",
        abBothLabel = "هر دو (A+B)",
        inspectPartitionsBtn = "اسکن و انتخاب پارتیشن‌ها",
        partitionsSelectedTitle = { sel, total -> "پارتیشن‌های انتخاب‌شده برای فلش ($sel از $total)" },
        rebootDeviceBtn = "ریبوت سیستم",
        redownloadBtn = "دانلود مجدد",
        shutdownBtn = "خاموش کردن",
        rebootDeviceSentMsg = "فرمان خروج از Download Mode ارسال شد",
        flashDangerConfirmTitle = "تایید گزینه‌های حساس فلش",
        flashDangerConfirmBtn = "تایید و شروع فلش",
        readPitBtn = "خواندن PIT",
        startFlashBtn = "شروع فلش",
        startFlashMultiBtn = { n -> "شروع فلش ($n)" },
        flashAllUsbBtn = { n -> "فلش هم‌زمان همه $n دستگاه USB (هاب)" },
        multiTargetStatusTitle = "وضعیت فلش هم‌زمان چند دستگاه (USB Hub)",
        pitTableTitle = { n -> "جدول پارتیشن PIT گوشی مقصد ($n پارتیشن)" },
        flashPassMsg = "PASS! همه فایل‌ها با موفقیت فلش شدند",
        notifFlashTitle = "فلش USB OTG",
        notifFlashKeepConnected = "کابل OTG را تا پایان عملیات جدا نکنید",
        notifFastbootTitle = { p -> "فلش Fastboot ($p)" },
        adbCardTitle = "کنترل ADB (انتقال به دانلود مود و Shell)",
        adbModeBadge = { m -> "حالت فعال ADB: $m" },
        adbSideloadModeHint = "گوشی اکنون در حالت «ADB Sideload» است؛ در این حالت Shell و Reboot غیرفعال هستند و فقط ارسال فایل ZIP Sideload پذیرفته می‌شود.",
        adbCmdLabel = "دستور ADB Shell",
        adbRunShellBtn = "اجرای دستور Shell",
        adbEmptyOutput = "(خروجی خالی)",
        adbRebootSent = { t -> "دستور انتقال به $t ارسال شد" },
        twrpCardTitle = "فلش و انتقال مستقیم در ریکاوری کاستوم (TWRP / OrangeFox)",
        twrpCardDesc = "وقتی گوشی مقصد داخل منوی اصلی ریکاوری کاستوم (حالت recovery::) است، بدون نیاز به وارد شدن به Sideload فایل فلش‌شدنی (مثل Magisk، رام کاستوم یا GApps) را مستقیماً به گوشی بفرستید و نصب کنید یا هر فایلی را از طریق ADB Push منتقل کنید.",
        twrpSideloadActiveNotice = "⚠️ گوشی اکنون در حالت ADB Sideload است؛ دکمه‌های نصب مستقیم TWRP و ADB Push تا زمان زدن Cancel Sideload روی گوشی غیرفعال هستند. می‌توانید فایل را از کارت «ADB Sideload» در پایین بفرستید.",
        twrpPickZipBtn = "انتخاب فایل فلش‌شدنی (.zip / Magisk .apk)",
        twrpDirectFlashBtn = "ارسال و نصب مستقیم در TWRP",
        twrpFlashDone = { name -> "فایل $name به ریکاوری منتقل و فرمان نصب اجرا شد ✅" },
        twrpStartSideloadBtn = "ورود خودکار به Sideload",
        twrpCancelSideloadBtn = "لغو حالت Sideload",
        twrpCancelSideloadDone = "درخواست خروج از حالت Sideload به ریکاوری ارسال شد",
        twrpWipeCacheBtn = "پاک‌سازی Cache و Dalvik",
        twrpWipeCacheDone = "پاک‌سازی Cache و Dalvik در ریکاوری انجام شد",
        adbPushTitle = "انتقال مستقیم فایل به حافظه گوشی مقصد (ADB Push / Sync)",
        adbPushPathLabel = "مسیر ذخیره در گوشی مقصد",
        adbPushPickBtn = "انتخاب فایل از گوشی مبدا",
        adbPushSendBtn = "ارسال فایل (ADB Push)",
        adbPushDone = { path -> "فایل با موفقیت به $path منتقل شد ✅" },
        adbInstallApkBtn = "نصب مستقیم APK روی گوشی مقصد (pm install)",
        adbInstallApkDone = { name -> "بسته $name روی گوشی مقصد نصب شد ✅" },
        fastbootCardTitle = "فلشر Fastboot (شیائومی، پیکسل، وان‌پلاس...)",
        fastbootPartLabel = "نام پارتیشن (مثلاً boot, recovery, vbmeta)",
        fastbootPickImg = "انتخاب فایل ایمیج (.img)",
        fastbootFlashBtn = "فلش پارتیشن",
        fastbootRebootBtn = "ریبوت",
        fastbootFlashDone = { p -> "پارتیشن $p با موفقیت فلش شد" },
        fastbootOemSectionTitle = "باز کردن رسمی بوت‌لودر (OEM Unlocking)",
        fastbootOemSectionDesc = "فقط زمانی کار می‌کند که مالک دستگاه قبلاً گزینه OEM unlocking را در Developer options روشن کرده باشد. این دستور رسمی اندروید باعث پاک شدن کامل اطلاعات (Factory Reset) می‌شود.",
        fastbootCheckUnlockBtn = "بررسی وضعیت قفل",
        fastbootUnlockBtn = "باز کردن (flashing unlock)",
        fastbootLockBtn = "قفل مجدد (flashing lock)",
        fastbootOemConfirmTitle = "تایید دستور رسمی بوت‌لودر",
        fastbootOemUnlockConfirmBody = "دستور رسمی «fastboot flashing unlock» به گوشی مقصد ارسال می‌شود.\n\n• ابتدا باید گزینه OEM unlocking توسط مالک دستگاه در Developer options فعال شده باشد.\n• تایید این عملیات روی صفحه گوشی مقصد باعث پاک شدن کامل اطلاعات (Factory Reset) می‌شود.",
        fastbootOemLockConfirmBody = "دستور رسمی «fastboot flashing lock» به گوشی مقصد ارسال می‌شود.\n\n• فقط روی رام رسمی (Stock) اجرا کنید؛ قفل کردن بوت‌لودر روی رام یا ریکاوری غیررسمی می‌تواند باعث بوت‌لوپ شود و اطلاعات را پاک می‌کند.",
        fastbootOemConfirmBtn = "ارسال دستور",
        fastbootInspectBtn = "خواندن متغیرها (getvar)",
        fastbootFastbootdBtn = "Fastbootd",
        fastbootSlotABtn = "اسلات A",
        fastbootSlotBBtn = "اسلات B",
        fastbootProtectedConfirmTitle = "هشدار پارتیشن حساس و حیاتی",
        fastbootProtectedConfirmBody = { p ->
            "⚠️ پارتیشن «$p» جزو پارتیشن‌های حیاتی یا اطلاعات شخصی (IMEI / کالیبراسیون / Userdata / FRP) است.\n\nفلش اشتباه این پارتیشن می‌تواند باعث پریدن آنتن، خرابی سنسورها یا پاک شدن کامل اطلاعات شود. آیا از فلش کردن «$p» مطمئن هستید؟"
        },
        fastbootProtectedConfirmBtn = "تایید و فلش پارتیشن",
        samCscCardTitle = "تغییر CSC و اطلاعات مودم سامسونگ (USB AT OTG)",
        samCscCardDesc = "از طریق درگاه مودم CDC-ACM سامسونگ (بدون نیاز به روت یا کامپیوتر) مشخصات رام، CSC فعال فعلی و تغییر CSC را روی رام‌های Multi-CSC (مثل KSA, XSG, THR, EUR, BTU) اجرا کنید. گوشی مقصد در حالت روشن و با صفحه باز متصل شود.",
        samCscCodeLabel = "کد ۳ حرفی CSC مقصد (مثلاً XSG, KSA, THR, INS)",
        samCscReadInfoBtn = "خواندن مشخصات و CSC",
        samCscChangeBtn = "تغییر CSC با OTG",
        samCscRebootBtn = "ریبوت (AT+CFUN=1,1)",
        samCscChangedMsg = { csc -> "تغییر CSC به «$csc» انجام شد ✅ (برای اعمال نهایی گوشی را ریبوت کنید)" },
        samCscConfirmTitle = "تایید تغییر منطقه (CSC) سامسونگ",
        samCscConfirmBody = { csc ->
            "کد CSC هدف به «$csc» تغییر داده می‌شود (ارسال دستورهای AT+SWATD=0 و AT+PRECONFG=2,$csc).\n\n• توجه: کد $csc حتماً باید داخل بسته Multi-CSC فعلی رام گوشی مقصد موجود باشد.\n• برخی دستگاه‌ها پس از تغییر CSC نیاز به ریبوت یا ریست خودکار دارند."
        },
        magiskCardTitle = "ابزار روت با Magisk (دانلود رسمی، تبدیل به ZIP و Sideload)",
        magiskCardDesc = "Magisk یک ابزار متن‌باز مدیریت روت، ماژول‌ها و Zygisk است. آخرین نسخه رسمی را از گیت‌هاب دانلود کنید؛ معمولاً همین فایل .apk رسمی مستقیماً قابل فلش در TWRP / ADB Sideload است (یا در صورت نیاز می‌توانید آن را به .zip تبدیل کنید، و برای روش دوم boot/init_boot پچ‌شده را با Fastboot فلش بزنید).",
        magiskDownloadBtn = "دریافت آخرین نسخه Magisk از گیت‌هاب",
        magiskConvertBtn = "تبدیل Magisk.apk به فایل فلش‌شدنی (.zip)",
        magiskConvertNote = "💡 نکته: معمولاً برای فایل فلش‌شدنی نیازی نیست Magisk را از .apk به .zip تبدیل کنید؛ همین .apk بودن برای فلش کردن در بیشتر ریکاوری‌های کاستوم (TWRP / OrangeFox) و ADB Sideload کفایت می‌کند. این دکمه فقط زمانی لازم است که ریکاوری قدیمی باشد و فایل‌های .apk را نمایش ندهد.",
        magiskConvertDone = { name -> "فایل فلش‌شدنی $name با موفقیت ساخته شد" },
        magiskInvalidApkError = "فایل انتخاب‌شده یک APK/ZIP معتبر نیست (هدر PK یافت نشد).",
        sideloadTitle = "فلش در ریکاوری کاستوم (ADB Sideload)",
        sideloadPickZip = "انتخاب فایل فلش‌شدنی (.zip / .apk) برای Sideload",
        sideloadFlashBtn = "ارسال و فلش (ADB Sideload)",
        sideloadDoneMsg = "ADB Sideload با موفقیت کامل شد",
        guide1Title = "۱. جهت صحیح وصل کردن کابل OTG (بسیار مهم)",
        guide1Host = "• گوشی مبدا (گوشی که فایل را می‌ریزد): سر آداپتور OTG باید به این گوشی وصل شود.",
        guide1Target = "• گوشی مقصد (گوشی که فایل رویش نصب می‌شود): سر کابل شارژر عادی باید به این گوشی وصل شود.",
        guide1Note = "نکته: اگر سر OTG را برعکس به گوشی مقصد بزنید، گوشی مبدا هیچ دستگاهی را روی پورت USB نخواهد دید.",
        guideDevTitle = "۲. فعال‌سازی Developer Options و USB Debugging",
        guideDevBody = "• برای استفاده از بخش ADB (انتقال به دانلود مود/ریکاورى با یک کلیک یا دستورات Shell)، فعال کردن گزینه‌های توسعه‌دهنده (Developer Options) و اشکال‌زدایی USB (USB Debugging) در تنظیمات گوشی مقصد ضروری است.\n" +
            "• برای فلش مستقیم در حالت Download Mode الزام قطعی نیست، اما ترجیحاً قبل از شروع این دو گزینه را در تنظیمات گوشی مقصد فعال کنید تا در صورت نیاز به ریبوت از طریق ADB یا بررسی قفل OEM به مشکل نخورید.",
        guideDevToggleTitle = "بلد نیستید Developer Options و USB Debugging را فعال کنید؟",
        guideDevToggleSubtitle = "برای مشاهده آموزش گام‌به‌گام لمس کنید",
        guideDevSteps = "۱) وارد تنظیمات (Settings) گوشی شوید و به پایین بروید و روی «درباره تلفن» (About phone) بزنید.\n" +
            "۲) وارد «اطلاعات نرم‌افزار» (Software information) شوید (در برخی گوشی‌ها گزینه بعدی همین صفحه است).\n" +
            "۳) روی «شماره ساخت» (Build number) ۷ بار پشت سر هم بزنید تا پیام «حالت توسعه‌دهنده فعال شد» ظاهر شود (در صورت درخواست، رمز یا الگوی گوشی را وارد کنید).\n" +
            "۴) به صفحه اصلی تنظیمات برگردید؛ در پایین‌ترین قسمت، منوی جدید «گزینه‌های توسعه‌دهنده» (Developer options) اضافه شده است. وارد آن شوید.\n" +
            "۵) گزینه «اشکال‌زدایی USB» (USB debugging) را روشن کنید و OK بزنید.\n" +
            "۶) هنگام اتصال کابل OTG در حالت روشن (ADB)، پیغام «Allow USB debugging?» روی صفحه گوشی مقصد ظاهر می‌شود؛ تیک Always allow را بزنید و Allow را لمس کنید.",
        guide2Title = "۳. نکات مهم برای گوشی‌های Micro-USB و مدل‌های قدیمی‌تر",
        guide2Body = "• برخی گوشی‌های Micro-USB (مثل J7 Prime / SM-G610F) هنگام میزبان بودن (Host)، جریان خروجی پورت USB ضعیف‌تری نسبت به گوشی‌های Type-C (مثل A13 / SM-A137F) دارند. اگر گوشی دوم شناسایی نشد:\n" +
            "  ۱) شارژ گوشی مبدا حداقل بالای ۵۰٪ باشد.\n" +
            "  ۲) در تنظیمات گوشی مبدا چک کنید گزینه OTG Connection روشن باشد.\n" +
            "  ۳) از تبدیل OTG سالم با پین ID استاندارد (یا کابل OTG برق‌دار Y-Cable) استفاده کنید.\n" +
            "• برای مدل‌های قدیمی‌تر (مثل Note 2 / GT-N7100 با پروتکل v2)، برنامه به‌طور خودکار اندازه سکانس را روی ۸ مگابایت تنظیم کرده و خطاهای بافر USB را پاک‌سازی می‌کند.",
        guide3Title = "۴. مراحل صحیح فلش ۵ فایله، بی‌سیم و چنددستگاهی (Download Mode)",
        guide3Body = "۱) گوشی مقصد را خاموش کنید و وارد Download Mode شوید. پس از دیدن صفحه هشدار آبی، یک‌بار «ولوم بالا» (Continue) را بزنید تا عبارت Downloading... نمایش داده شود (یا برای Galaxy Watch وارد Wireless Download Mode شده و به وای‌فای ساعت متصل شوید و از بخش اتصال بی‌سیم با IP 192.168.49.1:13579 متصل شوید).\n" +
            "۲) کابل OTG را مطابق جهت مرحله ۱ وصل کنید و دکمه «اسکن و اتصال» را بزنید تا جدول پارتیشن PIT خوانده شود. در صورت اتصال هم‌زمان چند گوشی از طریق هاب USB، دکمه «فلش هم‌زمان همه دستگاه‌ها» فعال می‌شود.\n" +
            "۳) فایل‌های BL، AP، CP، CSC و در صورت نیاز UMS (USERDATA) را انتخاب کنید. استفاده از HOME_CSC اطلاعات را حفظ می‌کند ولی CSC عادی یا گزینه «Erase Userdata» گوشی را ریست فکتوری می‌کند.\n" +
            "۴) قابلیت‌های پیشرفته: حالت سرعت بالا (1MB در Loke v3+)، بررسی خودکار MD5، انتخاب پارتیشن‌های خاص یا اسلات A/B واقعی (A55/S25)، حالت TFlash، Re-Partition دستی یا هوشمند از CSC، و انتخاب وضعیت پایانی (ریبوت، دانلود مجدد، خاموش یا ماندن).\n" +
            "۵) تا پایان پیام PASS! اتصال را قطع نکنید. اگر وسط فلش خطایی رخ داد، گوشی مقصد را با «ولوم پایین + پاور (۷ ثانیه)» ریستارت کرده و مجدد وارد Downloading... شوید.",
        guide4Title = "۵. راهنمای ADB، Fastboot و OEM Unlocking",
        guide4Body = "• برای ADB: در گوشی مقصد USB Debugging را روشن کنید و پس از اتصال، پیغام Allow USB Debugging را روی صفحه گوشی مقصد تایید کنید. سپس می‌توانید با یک کلیک گوشی را به Download Mode، Fastboot یا Recovery ببرید.\n" +
            "• برای Fastboot: گوشی مقصد را در حالت Fastboot قرار دهید، نام پارتیشن (مثلاً boot یا recovery) و فایل .img را انتخاب کرده و فلش کنید. از دکمه «خواندن متغیرها» برای مشاهده product/slot/fastbootd و از کلیدهای سریع Fastbootd و Slot A/B استفاده کنید.\n" +
            "• برای تغییر CSC سامسونگ بدون کامپیوتر: گوشی روشن را با کابل OTG وصل کنید (مودم USB Modem / CDC-ACM خودکار شناسایی می‌شود) و از کارت «تغییر CSC و اطلاعات مودم سامسونگ» در تب ADB کد جدید مثل XSG یا KSA را ثبت کنید.\n" +
            "• برای OEM Unlocking رسمی: ابتدا در گوشی مقصد وارد Settings → Developer options شوید و گزینه «OEM unlocking» را با رمز خودتان روشن کنید، سپس گوشی را به Fastboot ببرید و از دکمه «بررسی وضعیت قفل» یا «flashing unlock» استفاده کنید (تایید نهایی روی صفحه گوشی مقصد انجام شده و باعث ریست فکتوری استاندارد اندروید می‌شود).",
        guide5Title = "۶. راهنمای روت با Magisk Manager (تبدیل APK به ZIP، Sideload و Fastboot)",
        guide5Body = "• ویژگی‌های Magisk: مدیریت دسترسی Root برنامه‌ها، نصب ماژول‌های Magisk و قابلیت Zygisk (متن‌باز در گیت‌هاب topjohnwu/Magisk).\n" +
            "• پیش‌نیاز مهم: نصب فایل APK به‌تنهایی گوشی را روت نمی‌کند! بوت‌لودر گوشی مقصد حتماً باید آنلاک باشد و روش نصب به ریکاوری یا نسخه اندروید دستگاه بستگی دارد.\n" +
            "• روش ۱ (دارای ریکاوری کاستوم مثل TWRP / OrangeFox):\n" +
            "  ۱) از تب ADB دکمه «دریافت آخرین نسخه Magisk از گیت‌هاب» را بزنید و فایل Magisk-vXX.X.apk را دانلود کنید.\n" +
            "  ۲) 💡 نکته مهم: معمولاً برای فایل فلش‌شدنی نیازی به تبدیل Magisk از .apk به .zip نیست و همین .apk بودن برای فلش کردن در TWRP، OrangeFox و ADB Sideload کفایت می‌کند. تبدیل به .zip فقط برای ریکاوری‌های قدیمی‌تری است که پسوند .apk را نشان نمی‌دهند.\n" +
            "  ۳) گوشی مقصد را به ریکاوری کاستوم ببرید و از بخش «فلش مستقیم در TWRP» یا «ADB Sideload» داخل همین برنامه فایل .apk (یا .zip تبدیل‌شده) را فلش کنید.\n" +
            "• روش ۲ (بدون ریکاوری کاستوم — گوشی‌های جدیدتر با Fastboot):\n" +
            "  فایل boot.img (یا init_boot.img در اندروید ۱۳ به بالا) را داخل برنامه Magisk پچ کنید و سپس فایل magisk_patched را در بخش Fastboot همین برنامه روی پارتیشن boot یا init_boot فلش بزنید.\n" +
            "⚠️ هشدار: روت کردن ممکن است برخی برنامه‌های بانکی را از کار بیندازد یا در صورت فایل اشتباه باعث مشکل بوت شود؛ حتماً قبل از شروع بکاپ تهیه کنید.",
        guideFullDlToggleTitle = "راهنمای جامع و کامل فلش OTG سامسونگ (ساختار فایل‌ها، A/B، خطاهای رایج و پرسش‌های متداول)",
        guideFullDlToggleSubtitle = "بخش مرجع کامل — برای باز/بسته کردن جزئیات کامل کلیک کنید",
        guideFullDlSections = "【 ۱. پیش‌نیازها و محدودیت‌های سخت‌افزاری (Host و Target) 】\n" +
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
            "• خطای SW REV. CHECK FAIL (Fused/Binary) روی صفحه گوشی مقصد؟ یعنی باینری (کاراکتر پنجم از آخر ورژن رام، مثلاً U9 یا S8) فایل انتخابی قدیمی‌تر از باینری فعلی گوشی است؛ سامسونگ اجازه دانگرید باینری را نمی‌دهد و باید رام با باینری مساوی یا بالاتر دانلود کنید.\n" +
            "• خطای KG State / RMM / Prenormal؟ به دلیل قفل امنیتی KnoxGuard/OEM امکان فلش فایل غیررسمی وجود ندارد و فقط باید رام رسمی امضاشده همان مدل فلش شود.\n" +
            "• توقف روی SetupConnection یا قطع ناگهانی؟ یک‌بار با «ولوم پایین + پاور (۷ تا ۱۰ ثانیه)» گوشی مقصد را ریستارت اجباری کنید، دوباره به Downloading... بروید و گزینه Enhanced Speed 1MB را خاموش کرده و مجدد تست کنید.",
        logsTitle = { n -> "گزارش زنده USB ($n)" },
        copyBtn = "کپی",
        clearBtn = "پاک",
        logsCopiedMsg = "گزارش در حافظه کپی شد",
        bugReportBtn = "ارسال باگ و لاگ",
        bugReportDialogTitle = "ارسال گزارش باگ و لاگ به توسعه‌دهنده",
        bugReportDescLabel = "توضیح مشکل (مدل گوشی مبدا/مقصد و خطا)",
        bugReportDescHint = "مثلاً: روی سامسونگ SM-A300H داخل TWRP خطا گرفتم...",
        bugReportSendEmailBtn = "ارسال با ایمیل",
        bugReportCopyBtn = "کپی گزارش کامل",
        bugReportGithubBtn = "ثبت در GitHub",
        bugReportCopiedMsg = "گزارش کامل باگ در حافظه کپی شد",
        settingsCardTitle = "تنظیمات زبان (Language)",
        settingsLangLabel = "زبان رابط کاربری برنامه را انتخاب کنید:",
        updateCardTitle = "بررسی نسخه جدید (غیرمزاحم و اختیاری)",
        updateCheckBtn = "بررسی نسخه جدید",
        updateCheckingMsg = "در حال بررسی آخرین نسخه در گیت‌هاب...",
        updateUpToDateMsg = { v -> "شما در حال استفاده از آخرین نسخه ($v) هستید ✅" },
        updateAvailableMsg = { v -> "نسخه جدید $v منتشر شده است!" },
        updateCheckFailedMsg = { err -> "امکان بررسی نسخه جدید فراهم نشد ($err)" },
        updateMarketNote = "هیچ پنجره اجباری روی صفحه ظاهر نمی‌شود؛ می‌توانید هر زمان از گیت‌هاب یا سایر مارکت‌های اندرویدی برنامه را به‌روزرسانی کنید.",
        updateOpenReleaseBtn = "مشاهده و دانلود نسخه جدید در گیت‌هاب",
        updateAutoCheckLabel = "بررسی بی‌صدا در پس‌زمینه تنظیمات",
        updateAutoCheckHint = "فقط وضعیت آپدیت را در همین بخش به‌روز می‌کند (بدون هیچ پیام اجباری روی صفحه).",
        aboutTitle = "فلش‌تول OTG — OTG FlashTool",
        aboutVersionLine = { v -> "نسخه $v · ابزار متن‌باز فلش موبایل به موبایل بدون نیاز به کامپیوتر" },
        aboutDesc = "توسعه‌یافته با Kotlin و Jetpack Compose برای ارتباط مستقیم با دستگاه دوم از طریق رابط استاندارد USB Host اندروید (Download Mode v2/v3، بی‌سیم TCP 13579، ADB، ریکاوری کاستوم و Fastboot) با درایورهای داخلی سامسونگ و سایر برندها.",
        githubCardTitle = "سورس‌کد و دریافت آپدیت‌ها (GitHub)",
        githubOpenRepo = "صفحه گیت‌هاب",
        githubOpenReleases = "نسخه‌های APK",
        socialCardTitle = "ارتباط با ما و شبکه‌های اجتماعی (Teniment)",
        socialCardSubtitle = "برای آموزش‌های ویدیویی، نسخه‌های جدید و پشتیبانی ما را دنبال کنید:",
        contactEmailLabel = "ایمیل پشتیبانی و توسعه‌دهنده:",
        contactEmailCopied = "ایمیل در حافظه کپی شد",
        complianceCardTitle = "استانداردهای امنیتی و انطباق با گوگل پلی و F-Droid",
        complianceBody = "• استفاده انحصاری از Android USB Host API رسمی (بدون نیاز به Root و بدون تغییر در سیستم‌عامل گوشی مبدا).\n" +
            "• مجوز INTERNET فقط برای اتصال محلی Wi-Fi TCP پورت 13579 و بررسی اختیاری/غیرمزاحم نسخه جدید در گیت‌هاب استفاده می‌شود — بدون هیچ ردیاب یا تبلیغات.\n" +
            "• ارسال لاگ و گزارش باگ کاملاً ارادی و با کلیک کاربر (از طریق ایمیل یا کپی متن) انجام می‌شود و هیچ اطلاعاتی خودکار ارسال نمی‌گردد.\n" +
            "• انتخاب فایل‌ها از طریق Storage Access Framework (SAF) — بدون درخواست مجوز حساس MANAGE_EXTERNAL_STORAGE.\n" +
            "• مجهز به Foreground Service با نوتیفیکیشن شفاف پیشرفت برای جلوگیری از توقف وسط فلش.",
        showDisclaimerAgain = "مشاهده مجدد هشدار ایمنی و سلب مسئولیت"
    )

    private val en = UiStrings(
        appTitle = "OTG FlashTool",
        appSubtitle = "Mobile USB Firmware Flasher · ADB · Fastboot",
        navFlash = "Flash",
        navAdb = "ADB",
        navGuide = "Guide",
        navLogs = "Logs",
        navAbout = "Settings",
        langDialogTitle = "Choose Language / انتخاب زبان",
        langDialogSubtitle = "Select your preferred app language (can be changed anytime in Settings):",
        langPersianLabel = "فارسی (Persian)",
        langEnglishLabel = "English",
        disclaimerTitle = "Safety Warning & Liability Disclaimer",
        disclaimerLead = "This application is an advanced USB OTG utility designed for developers and technicians.",
        disclaimerBullet1 = "• You accept full responsibility for any device bricking, data loss, wrong firmware selection, or voided warranty on the target device.",
        disclaimerBullet2 = "• This app makes zero modifications to the host device OS, requires no Root access, and neither hosts nor distributes any copyrighted firmware files.",
        disclaimerBullet3 = "• All operations run strictly over the official Android USB Host API (UsbManager) to an external target device connected via OTG.",
        disclaimerCheckbox = "I have read the terms above and accept full responsibility for flashing an external device.",
        disclaimerConfirm = "Accept & Continue",
        closeBtn = "Close",
        usbConnectedTitle = "USB Hardware Connected",
        usbStatusTitle = "USB OTG Port Status",
        usbReadyDefault = "Ready — connect OTG adapter to host phone and regular USB cable to target phone",
        usbNoDevice = "No USB device detected — verify OTG cable direction",
        usbNoHostWarning = "Warning: This host phone does not report Android USB OTG Host support",
        usbDevicesFound = { n -> "$n external USB device(s) detected — tap to connect" },
        usbDisconnect = "Disconnect",
        usbScanConnect = "Scan & Connect",
        usbConnect = "Connect",
        usbDetectedProto = { p -> "Detected protocol: $p" },
        usbDriverLabel = { d -> "Built-in driver: $d" },
        usbConnecting = "Connecting & auto-detecting protocol...",
        usbDisconnectedMsg = "Disconnected",
        usbPermDenied = "USB permission was denied",
        processing = "Processing...",
        cancelBtn = "Cancel",
        cancellingLabel = "Cancelling operation safely...",
        operationCancelledMsg = "Operation cancelled by user",
        clearAllFilesBtn = "Clear All",
        usbWirelessToggleTitle = "Wireless Mode (Galaxy Watch / Wi-Fi TCP 13579)",
        wirelessIpLabel = "Host IP",
        wirelessPortLabel = "TCP Port",
        wirelessConnectBtn = "Connect Wi-Fi",
        wirelessConnectedMsg = { ep -> "Wireless Download Mode connected ($ep)" },
        wirelessConnectingMsg = "Connecting wirelessly to Download Mode...",
        slotsTitle = "5-File Firmware Slots (Download Mode)",
        slotsDesc = "Pick local .tar, .tar.md5, or .lz4 firmware files via Android SAF. Supports protocol v2/v3, 1MB Enhanced Speed, Wireless TCP 13579, and Multi-Target USB Hub flashing.",
        slotBlTitle = "Bootloader",
        slotBlHint = "BL_...tar.md5 file",
        slotApTitle = "System & Kernel",
        slotApHint = "AP_...tar.md5 file",
        slotCpTitle = "Modem / Baseband",
        slotCpHint = "CP_...tar.md5 file",
        slotCscTitle = "Region & Carrier",
        slotCscHint = "CSC or HOME_CSC file",
        slotUmsTitle = "Userdata (UMS)",
        slotUmsHint = "UMS / USERDATA_...tar.md5 file",
        postFlashActionTitle = "Post-Flash Target Action:",
        rebootActionNormal = "Reboot",
        rebootActionRedownload = "Redownload",
        rebootActionShutdown = "Shutdown",
        rebootActionStay = "Stay",
        verifyMd5Label = "Verify .tar.md5 Checksum before flashing",
        enhancedSpeedLabel = "Enhanced Speed Mode (1MB parts on Loke v3+)",
        enhancedSpeedHint = "Minimizes USB ACK round-trips; automatically falls back to 128KB if the target bootloader rejects 1MB.",
        advancedOptionsTitle = "Advanced Options (A/B, PIT, TFlash, Userdata, Speed)",
        autoRepartitionCscLabel = "Smart Auto Re-Partition from regular CSC",
        autoRepartitionCscHint = "Automatically extracts & applies .pit when a non-HOME CSC package is loaded.",
        eraseUserdataLabel = "Erase / Recreate Userdata",
        eraseUserdataHint = "Wipes and recreates the target userdata partition (factory reset).",
        tflashLabel = "TFlash Mode (SD Card Target)",
        tflashHint = "Directs compatible legacy bootloaders to flash onto an inserted microSD card.",
        repartitionLabel = "Manual Re-Partition (Apply PIT Table)",
        repartitionHint = "Writes a selected .pit file (or extracts .pit from CSC) before flashing.",
        pickPitBtn = "Pick .pit File",
        clearPitText = "Clear PIT",
        abSlotTitle = "Target A/B Slot (Real A/B models e.g. A55 / S25)",
        abAutoLabel = "Auto",
        abSlotALabel = "Slot A",
        abSlotBLabel = "Slot B",
        abBothLabel = "Both (A+B)",
        inspectPartitionsBtn = "Inspect & Select Partitions",
        partitionsSelectedTitle = { sel, total -> "Selected Partitions to Flash ($sel / $total)" },
        rebootDeviceBtn = "Reboot",
        redownloadBtn = "Redownload",
        shutdownBtn = "Shutdown",
        rebootDeviceSentMsg = "Power/Reboot command sent from Download Mode",
        flashDangerConfirmTitle = "Confirm Advanced Flash Options",
        flashDangerConfirmBtn = "Confirm & Flash",
        readPitBtn = "Read PIT",
        startFlashBtn = "Start Flash",
        startFlashMultiBtn = { n -> "Flash ($n files)" },
        flashAllUsbBtn = { n -> "Flash All $n USB Targets (Hub)" },
        multiTargetStatusTitle = "Concurrent Multi-Target Progress (USB Hub)",
        pitTableTitle = { n -> "Target Device PIT Table ($n partitions)" },
        flashPassMsg = "PASS! All selected firmware slots flashed successfully",
        notifFlashTitle = "USB OTG Flashing",
        notifFlashKeepConnected = "Do not disconnect the OTG cable until flashing finishes",
        notifFastbootTitle = { p -> "Fastboot Flash ($p)" },
        adbCardTitle = "ADB Controls (Reboot Modes & Shell)",
        adbModeBadge = { m -> "Active ADB Mode: $m" },
        adbSideloadModeHint = "Target is currently in 'ADB Sideload' mode; Shell & Reboot are disabled here—only Sideload .zip transfers are accepted.",
        adbCmdLabel = "ADB Shell Command",
        adbRunShellBtn = "Run Shell Command",
        adbEmptyOutput = "(empty output)",
        adbRebootSent = { t -> "Reboot command sent to: $t" },
        twrpCardTitle = "Custom Recovery (TWRP / OrangeFox) Direct OTG Flash & Push",
        twrpCardDesc = "When the target phone is inside Custom Recovery (recovery:: mode), push and install a flashable package (.zip / Magisk .apk) directly without entering Sideload, or transfer any file via ADB Push.",
        twrpSideloadActiveNotice = "⚠️ Target is currently in ADB Sideload mode; Direct TWRP Install & ADB Push are disabled until you tap Cancel Sideload on the phone, or scroll down to flash via ADB Sideload.",
        twrpPickZipBtn = "Select Flashable (.zip / Magisk .apk)",
        twrpDirectFlashBtn = "Push & Install directly in TWRP",
        twrpFlashDone = { name -> "$name pushed & installed in Custom Recovery ✅" },
        twrpStartSideloadBtn = "Enter Sideload",
        twrpCancelSideloadBtn = "Cancel Sideload",
        twrpCancelSideloadDone = "Sideload cancel signal sent to recovery",
        twrpWipeCacheBtn = "Wipe Cache / Dalvik",
        twrpWipeCacheDone = "Cache & Dalvik wiped in Custom Recovery",
        adbPushTitle = "Push Any File to Target Storage (ADB Push / Sync)",
        adbPushPathLabel = "Target remote path",
        adbPushPickBtn = "Select Source File",
        adbPushSendBtn = "Send File (ADB Push)",
        adbPushDone = { path -> "File pushed to $path ✅" },
        adbInstallApkBtn = "Direct Install APK on Target (pm install)",
        adbInstallApkDone = { name -> "APK $name installed on target ✅" },
        fastbootCardTitle = "Fastboot Flasher (Pixel, Xiaomi, OnePlus...)",
        fastbootPartLabel = "Partition name (e.g. boot, recovery, vbmeta)",
        fastbootPickImg = "Select Image File (.img)",
        fastbootFlashBtn = "Flash Partition",
        fastbootRebootBtn = "Reboot",
        fastbootFlashDone = { p -> "Partition $p flashed successfully" },
        fastbootOemSectionTitle = "Official Bootloader / OEM Unlocking",
        fastbootOemSectionDesc = "Requires the device owner to first enable 'OEM unlocking' in Developer options. Official Android bootloader unlock performs a mandatory factory data wipe.",
        fastbootCheckUnlockBtn = "Check Lock Status",
        fastbootUnlockBtn = "Unlock (flashing unlock)",
        fastbootLockBtn = "Re-Lock (flashing lock)",
        fastbootOemConfirmTitle = "Confirm Official Bootloader Command",
        fastbootOemUnlockConfirmBody = "This sends the standard Android 'fastboot flashing unlock' command to the target device.\n\n• 'OEM unlocking' must already be enabled by the owner in Developer options.\n• Confirming on the target screen wipes all user data (factory reset).",
        fastbootOemLockConfirmBody = "This sends the standard Android 'fastboot flashing lock' command to the target device.\n\n• Only re-lock with stock signed firmware; locking with custom images may cause a bootloop and wipes user data.",
        fastbootOemConfirmBtn = "Send Command",
        fastbootInspectBtn = "Inspect Vars (getvar)",
        fastbootFastbootdBtn = "Fastbootd",
        fastbootSlotABtn = "Slot A",
        fastbootSlotBBtn = "Slot B",
        fastbootProtectedConfirmTitle = "Protected / Critical Partition Guard",
        fastbootProtectedConfirmBody = { p ->
            "⚠️ Partition '$p' is a critical calibration, identity, or userdata partition (IMEI / EFS / NVRAM / Persist / FRP / Userdata).\n\nFlashing the wrong image to '$p' can erase cellular baseband calibration or user data. Are you sure you want to proceed?"
        },
        fastbootProtectedConfirmBtn = "Confirm & Flash",
        samCscCardTitle = "Samsung OTG CSC Changer & Modem Info (USB AT)",
        samCscCardDesc = "Inspect device firmware & active CSC or switch region CSC directly over Samsung CDC-ACM USB Modem (no Root or PC needed) across Multi-CSC firmwares (e.g. KSA, XSG, THR, EUR, BTU). Connect target phone powered ON and screen unlocked.",
        samCscCodeLabel = "Target 3-letter CSC code (e.g. XSG, KSA, THR, INS)",
        samCscReadInfoBtn = "Read Info & CSC",
        samCscChangeBtn = "Change CSC (OTG)",
        samCscRebootBtn = "Reboot (AT+CFUN=1,1)",
        samCscChangedMsg = { csc -> "CSC changed to '$csc' ✅ (reboot target device to apply fully)" },
        samCscConfirmTitle = "Confirm Samsung CSC Region Change",
        samCscConfirmBody = { csc ->
            "This sends AT+SWATD=0 and AT+PRECONFG=2,$csc to the Samsung USB Modem.\n\n• '$csc' must exist inside the installed Multi-CSC firmware package.\n• Some Samsung devices perform an automatic carrier/CSC reconfiguration or require a reboot afterward."
        },
        magiskCardTitle = "Magisk Root Toolkit (Official GitHub, APK → ZIP & Sideload)",
        magiskCardDesc = "Magisk is an open-source root management suite supporting root permissions, modules, and Zygisk. Download the latest official release from GitHub; usually the official .apk itself can be flashed directly in TWRP / ADB Sideload (convert to .zip only if needed, or flash patched boot/init_boot via Fastboot).",
        magiskDownloadBtn = "Get Latest Official Magisk (GitHub)",
        magiskConvertBtn = "Convert Magisk.apk to Flashable .zip",
        magiskConvertNote = "💡 Tip: Usually you do NOT need to convert Magisk.apk to .zip — keeping it as .apk is already enough for flashing in most custom recoveries (TWRP / OrangeFox) and ADB Sideload. Only convert to .zip if an older recovery hides .apk files.",
        magiskConvertDone = { name -> "Flashable $name saved successfully" },
        magiskInvalidApkError = "Selected file is not a valid APK/ZIP archive (missing PK signature).",
        sideloadTitle = "Custom Recovery Flash (ADB Sideload)",
        sideloadPickZip = "Select Flashable (.zip / .apk) for Sideload",
        sideloadFlashBtn = "Flash via ADB Sideload",
        sideloadDoneMsg = "ADB Sideload completed successfully",
        guide1Title = "1. Correct OTG Cable Direction (Critical)",
        guide1Host = "• Host Phone (sending firmware files): Plug the OTG adapter end into THIS phone.",
        guide1Target = "• Target Phone (receiving firmware): Plug the regular USB charging cable end into THIS phone.",
        guide1Note = "Note: Plugging the OTG adapter into the target phone instead of the host phone will prevent USB detection.",
        guideDevTitle = "2. Enable Developer Options & USB Debugging",
        guideDevBody = "• For ADB features (1-click reboot to Download/Fastboot/Recovery or Shell), enabling Developer Options and USB Debugging in the target phone's Settings is required.\n" +
            "• For direct Download Mode flashing it is not strictly required once already in Download Mode, but it is strongly recommended to enable both beforehand so you can reboot via ADB or check OEM Unlocking if needed.",
        guideDevToggleTitle = "Don't know how to enable Developer Options & USB Debugging?",
        guideDevToggleSubtitle = "Tap here to expand the step-by-step tutorial",
        guideDevSteps = "1) Open Settings on the target phone and scroll down to 'About phone'.\n" +
            "2) Tap 'Software information' (on some phones Build number is directly inside About phone).\n" +
            "3) Tap 'Build number' 7 times in a row until 'Developer mode has been turned on' appears (enter your PIN/pattern if prompted).\n" +
            "4) Return to the main Settings screen — a new 'Developer options' menu now appears at the bottom. Open it.\n" +
            "5) Switch ON 'USB debugging' and confirm OK.\n" +
            "6) When connecting via OTG for ADB, tap 'Allow' on the 'Allow USB debugging?' dialog on the target phone.",
        guide2Title = "3. Tips for Micro-USB Hosts & Legacy Targets",
        guide2Body = "• Some Micro-USB host phones (e.g. SM-G610F / J7 Prime) supply lower USB OTG power than USB Type-C hosts (e.g. SM-A137F). If the target device is not detected:\n" +
            "  1) Keep host battery above 50%.\n" +
            "  2) Ensure OTG Connection is enabled in host Settings.\n" +
            "  3) Use a quality OTG adapter (or a powered Y-OTG cable).\n" +
            "• For legacy v2 targets (such as GT-N7100 / Note 2), the engine automatically switches to safe 8 MB sequences and clears USB endpoint halts.",
        guide3Title = "4. Flashing 5-File, Wireless & Multi-Device (Download Mode)",
        guide3Body = "1) Power off the target device and boot into Download Mode. Press Volume Up (Continue) so 'Downloading...' appears (or for Galaxy Watch, enter Wireless Download Mode, join its Wi-Fi AP, and connect to 192.168.49.1:13579).\n" +
            "2) Connect the OTG cable using the direction in Step 1, then tap 'Scan & Connect' to read the PIT table. When multiple Download Mode devices are attached via a USB hub, 'Flash All USB Targets' becomes available.\n" +
            "3) Select BL, AP, CP, CSC, and optional UMS (USERDATA) files. HOME_CSC preserves user data, while regular CSC or 'Erase Userdata' performs a factory wipe.\n" +
            "4) Advanced features: 1MB Enhanced Speed (Loke v3+), automatic .tar.md5 checksum validation, individual partition & Real A/B slot selection (A55/S25), TFlash SD card mode, manual/CSC-auto PIT Re-Partition, and 4 post-flash actions (Reboot, Redownload, Shutdown, Stay).\n" +
            "5) Never unplug until PASS! appears. If a flash fails midway, force-reboot the target device (Volume Down + Power for 7s) and re-enter 'Downloading...' before retrying.",
        guide4Title = "5. ADB, Fastboot & OEM Unlocking Guide",
        guide4Body = "• ADB: Enable USB Debugging on the target phone, connect via OTG, and tap 'Allow USB Debugging' on the target screen. You can then reboot straight into Download Mode, Fastboot, or Recovery.\n" +
            "• Fastboot: Boot the target into Fastboot mode, enter the target partition (e.g. boot or recovery), pick the .img file, and flash. Use 'Inspect Vars' to inspect product/slot/fastbootd status and quick buttons for Fastbootd & Slot A/B.\n" +
            "• Samsung OTG CSC Changer: Connect a powered-on Samsung phone via OTG (CDC-ACM Modem is detected automatically) and use the Samsung CSC card in the ADB tab to read device info or switch CSC.\n" +
            "• Official OEM Unlocking: On the target phone go to Settings → Developer options and switch ON 'OEM unlocking' with your PIN/password, then reboot to Fastboot and use 'Check Lock Status' or 'flashing unlock' (confirm on the target phone; Android automatically factory-resets user data for security).",
        guide5Title = "6. Magisk Root Guide (APK → ZIP, ADB Sideload & Fastboot)",
        guide5Body = "• About Magisk: Open-source root manager supporting root permissions, Magisk modules, and Zygisk (github.com/topjohnwu/Magisk).\n" +
            "• Important: Simply installing the Magisk APK does NOT root the phone. Your target bootloader must be unlocked, and installation depends on your device/recovery.\n" +
            "• Method 1 (Custom Recovery e.g. TWRP / OrangeFox):\n" +
            "  1) Tap 'Get Latest Official Magisk (GitHub)' in the ADB tab to download the latest Magisk-vXX.X.apk.\n" +
            "  2) 💡 Important Tip: Usually you do NOT need to convert Magisk from .apk to .zip — keeping it as .apk is already enough for flashing in TWRP, OrangeFox, and ADB Sideload. Only convert to .zip if an older recovery cannot list .apk files.\n" +
            "  3) Boot the target phone into Custom Recovery and flash the .apk (or converted .zip) directly via 'Direct TWRP Install' or 'ADB Sideload' inside this app.\n" +
            "• Method 2 (No Custom Recovery — Modern Android via Fastboot):\n" +
            "  Patch your stock boot.img (or init_boot.img on Android 13+) inside the Magisk app, then flash magisk_patched.img to 'boot' or 'init_boot' in the Fastboot section above.\n" +
            "⚠️ Warning: Rooting may break banking/Play Integrity apps or cause boot issues if the wrong image is flashed. Always back up important data first.",
        guideFullDlToggleTitle = "Complete OTG Download Mode Reference Guide (Files, A/B, Pitfalls & FAQ)",
        guideFullDlToggleSubtitle = "Comprehensive manual — tap to expand or collapse all sections",
        guideFullDlSections = "[ 1. Requirements & Hardware Limitations (Host & Target) ]\n" +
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
            "• Target screen says 'SW REV. CHECK FAIL'? Your firmware binary revision (5th char from end) is older than what is installed; Samsung blocks bootloader downgrades—flash equal or newer binary.\n" +
            "• KG State / RMM / Prenormal? Only official stock signed firmware matching the model can be flashed.\n" +
            "• Stuck on SetupConnection or mid-transfer? Force reboot the target phone (Volume Down + Power for 7–10s), re-enter 'Downloading...', disable Enhanced Speed 1MB if needed, and retry.",
        logsTitle = { n -> "Live USB Hardware Logs ($n)" },
        copyBtn = "Copy",
        clearBtn = "Clear",
        logsCopiedMsg = "Logs copied to clipboard",
        bugReportBtn = "Send Bug / Logs",
        bugReportDialogTitle = "Send Bug Report & USB Logs to Developer",
        bugReportDescLabel = "Describe the issue (host/target models & error)",
        bugReportDescHint = "e.g. Samsung SM-A300H in TWRP failed while sideloading...",
        bugReportSendEmailBtn = "Send via Email",
        bugReportCopyBtn = "Copy Full Report",
        bugReportGithubBtn = "Open GitHub Issue",
        bugReportCopiedMsg = "Full diagnostic report copied to clipboard",
        settingsCardTitle = "Language Settings / تنظیمات زبان",
        settingsLangLabel = "Choose interface language:",
        updateCardTitle = "App Updates (Non-Intrusive & Optional)",
        updateCheckBtn = "Check for Updates",
        updateCheckingMsg = "Checking latest GitHub release...",
        updateUpToDateMsg = { v -> "You are already on the latest version ($v) ✅" },
        updateAvailableMsg = { v -> "New version $v is available!" },
        updateCheckFailedMsg = { err -> "Could not check updates ($err)" },
        updateMarketNote = "Zero forced popups or overlays are shown; you can always update from GitHub or any other Android app market/store you installed from.",
        updateOpenReleaseBtn = "Open New Release on GitHub",
        updateAutoCheckLabel = "Quiet background check in Settings",
        updateAutoCheckHint = "Updates the status inside Settings only — never interrupts you with popups.",
        aboutTitle = "OTG FlashTool",
        aboutVersionLine = { v -> "Version $v · Open-Source Mobile-to-Mobile USB Flasher" },
        aboutDesc = "Built with Kotlin & Jetpack Compose for direct communication with an external target device via official Android USB Host API (Download Mode v2/v3, Wireless TCP 13579, ADB, Custom Recovery & Fastboot) with built-in Samsung and universal OEM USB drivers.",
        githubCardTitle = "Source Code & APK Updates (GitHub)",
        githubOpenRepo = "GitHub Repo",
        githubOpenReleases = "APK Releases",
        socialCardTitle = "Follow Us & Community (Teniment)",
        socialCardSubtitle = "Follow our official channels for tutorials, updates, and apps:",
        contactEmailLabel = "Developer & Support Email:",
        contactEmailCopied = "Email copied to clipboard",
        complianceCardTitle = "Security, Google Play & F-Droid Compliance",
        complianceBody = "• Uses official Android USB Host API (UsbManager) exclusively — no Root required and zero host OS changes.\n" +
            "• INTERNET permission is used only for local Wi-Fi TCP 13579 Wireless Download Mode and optional, non-intrusive GitHub Releases checks — zero ads, zero trackers.\n" +
            "• Bug reports and logs are 100% user-initiated via Email or clipboard — nothing is ever uploaded silently.\n" +
            "• Uses Storage Access Framework (SAF / ACTION_OPEN_DOCUMENT) — no MANAGE_EXTERNAL_STORAGE permission.\n" +
            "• Runs an Android Foreground Service (dataSync) with live progress notification to prevent mid-flash termination.",
        showDisclaimerAgain = "Review Safety Warning & Disclaimer"
    )

    fun of(lang: AppLanguage): UiStrings = if (lang == AppLanguage.EN) en else fa
}
