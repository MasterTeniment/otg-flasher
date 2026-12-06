package com.otgflashtool.app.usb

import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import android.os.Build

enum class DetectedProtocol {
    DOWNLOAD_MODE,
    SAMSUNG_AT_MODEM,
    ADB,
    FASTBOOT,
    EDL_9008,
    MTK_BROM,
    MTP_ONLY,
    UNKNOWN
}

data class UsbDriverProfile(
    val vendorName: String,
    val driverLabel: String
)

object UsbDriverRegistry {
    private val VENDOR_NAMES = mapOf(
        0x04E8 to "Samsung",
        0x18D1 to "Google / AOSP",
        0x05C6 to "Qualcomm",
        0x0E8D to "MediaTek (MTK)",
        0x1782 to "Unisoc / Spreadtrum",
        0x2717 to "Xiaomi / Redmi / Poco",
        0x2A70 to "OnePlus",
        0x22D9 to "Oppo / Realme",
        0x2D95 to "Vivo / iQOO",
        0x12D1 to "Huawei / Honor",
        0x22B8 to "Motorola",
        0x0FCE to "Sony Xperia",
        0x1004 to "LG Electronics",
        0x0BB4 to "HTC",
        0x0B05 to "ASUS / ROG",
        0x17EF to "Lenovo",
        0x19D2 to "ZTE / Nubia",
        0x0489 to "Nokia / Foxconn",
        0x2E04 to "HMD / Nokia",
        0x2B0E to "Nothing",
        0x2AE5 to "Fairphone",
        0x2A45 to "Meizu",
        0x2E17 to "Essential",
        0x2207 to "Rockchip",
        0x1F3A to "Allwinner",
        0x0955 to "NVIDIA",
        0x8087 to "Intel Android",
        0x1D6B to "Linux USB Gadget"
    )

    fun identify(device: UsbDevice, protocol: DetectedProtocol): UsbDriverProfile {
        val vid = device.vendorId
        val pid = device.productId
        val vendor = VENDOR_NAMES[vid] ?: "Android USB"

        val label = when {
            vid == 0x04E8 && protocol == DetectedProtocol.DOWNLOAD_MODE ->
                "Samsung Download Mode / Loke CDC-ACM"
            vid == 0x04E8 && protocol == DetectedProtocol.SAMSUNG_AT_MODEM ->
                "Samsung Composite USB Modem / CSC AT (CDC-ACM)"
            vid == 0x04E8 && protocol == DetectedProtocol.ADB ->
                "Samsung Composite ADB / Recovery + Modem"
            vid == 0x18D1 && pid == 0xD001 ->
                "Google / TWRP ADB Sideload Driver"
            vid == 0x18D1 && pid == 0xD00D ->
                "Google Fastbootd / Userspace Bootloader"
            vid == 0x18D1 && protocol == DetectedProtocol.ADB ->
                "Google / AOSP ADB & Recovery Driver"
            vid in setOf(0x2A70, 0x22D9) && protocol == DetectedProtocol.FASTBOOT ->
                "$vendor Fastboot / Bootloader Driver"
            vid == 0x2717 && protocol == DetectedProtocol.FASTBOOT ->
                "Xiaomi / Mi Fastboot Bootloader Driver"
            vid == 0x2D95 && protocol == DetectedProtocol.FASTBOOT ->
                "Vivo / iQOO Fastboot Bootloader Driver"
            vid == 0x05C6 && pid == 0x9008 ->
                "Qualcomm HS-USB QDLoader 9008 (EDL)"
            vid == 0x05C6 && protocol == DetectedProtocol.ADB ->
                "Qualcomm Composite ADB Driver"
            vid == 0x0E8D && pid in setOf(0x0003, 0x2000, 0x2001) ->
                "MediaTek Preloader / BROM / DA VCOM"
            vid == 0x0E8D && protocol == DetectedProtocol.ADB ->
                "MediaTek Composite ADB Driver"
            protocol == DetectedProtocol.ADB ->
                "$vendor ADB Interface Driver"
            protocol == DetectedProtocol.FASTBOOT ->
                "$vendor Fastboot Bootloader Driver"
            protocol == DetectedProtocol.DOWNLOAD_MODE ->
                "$vendor Download Mode Driver"
            protocol == DetectedProtocol.MTP_ONLY ->
                "$vendor MTP / PTP (USB Debugging Disabled)"
            else -> "$vendor USB Device"
        }
        return UsbDriverProfile(vendorName = vendor, driverLabel = label)
    }
}

data class UsbBinding(
    val device: UsbDevice,
    val connection: UsbDeviceConnection,
    val protocol: DetectedProtocol,
    val driverProfile: UsbDriverProfile,
    val dataInterface: UsbInterface,
    var controlInterface: UsbInterface?,
    val epIn: UsbEndpoint,
    val epOut: UsbEndpoint,
    val companionCdcCtrl: UsbInterface? = null,
    val companionCdcData: UsbInterface? = null,
    val companionCdcEpIn: UsbEndpoint? = null,
    val companionCdcEpOut: UsbEndpoint? = null
) {
    val supportsSamsungAtModem: Boolean
        get() = protocol == DetectedProtocol.SAMSUNG_AT_MODEM ||
            (device.vendorId == NativeUsbCore.TARGET_VENDOR_ID &&
                companionCdcData != null && companionCdcEpIn != null && companionCdcEpOut != null)

    fun resetDataInterface(onLog: ((String) -> Unit)? = null): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                var ok = connection.setInterface(dataInterface)
                if (!ok) {
                    clearEndpointHalts()
                    connection.claimInterface(dataInterface, true)
                    ok = connection.setInterface(dataInterface)
                }
                onLog?.invoke("تنظیم alt-setting اینترفیس داده #${dataInterface.id} (SET_INTERFACE=$ok).")
                ok
            } else {
                true
            }
        } catch (e: Exception) {
            onLog?.invoke("هشدار SET_INTERFACE: ${e.message}")
            false
        }
    }

    fun enableCdcControlFallback(onLog: ((String) -> Unit)? = null): Boolean {
        val ctrl = controlInterface ?: return false
        return try {
            val claimed = connection.claimInterface(ctrl, true)
            if (!claimed) {
                // Never send CDC DTR/RTS to wIndex=0 on an unclaimed interface (avoids -1 / control pipe stall)
                onLog?.invoke("تلاش جایگزین CDC-ACM صرف‌نظر شد (اینترفیس کنترلی #${ctrl.id} تصاحب نشد).")
                return false
            }
            val dtrRes = connection.controlTransfer(0x21, 0x22, 0x0003, ctrl.id, null, 0, 350)
            onLog?.invoke("تلاش جایگزین CDC-ACM (Ctrl #${ctrl.id} · claimed=true · DTR/RTS=$dtrRes).")
            dtrRes >= 0
        } catch (e: Exception) {
            onLog?.invoke("هشدار CDC-ACM جایگزین: ${e.message}")
            false
        }
    }

    fun clearEndpointHalts() {
        try {
            // USB Standard Request: CLEAR_FEATURE (0x01), Feature ENDPOINT_HALT (0x00), Recipient Endpoint (0x02)
            connection.controlTransfer(0x02, 0x01, 0, epIn.address, null, 0, 500)
            connection.controlTransfer(0x02, 0x01, 0, epOut.address, null, 0, 500)
        } catch (_: Exception) {
        }
    }

    fun drainStaleRx(maxPackets: Int = 4) {
        val buf = ByteArray(maxOf(64, epIn.maxPacketSize))
        for (i in 0 until maxPackets) {
            val r = try {
                connection.bulkTransfer(epIn, buf, buf.size, 40)
            } catch (_: Exception) {
                -1
            }
            if (r <= 0) break
        }
    }

    fun close() {
        runCatching { companionCdcCtrl?.let { connection.releaseInterface(it) } }
        runCatching { companionCdcData?.let { connection.releaseInterface(it) } }
        runCatching { controlInterface?.let { connection.releaseInterface(it) } }
        runCatching { connection.releaseInterface(dataInterface) }
        runCatching { connection.close() }
    }
}

object NativeUsbCore {
    const val TARGET_VENDOR_ID = 0x04E8
    private val DOWNLOAD_MODE_PIDS = setOf(0x685D, 0x6601, 0x68C3, 0x68A9, 0x685E)
    private val SAMSUNG_AT_COMPOSITE_PIDS = setOf(0x6860, 0x6861, 0x6863, 0x6864, 0x6865, 0x6866, 0x6868, 0x6877)
    private val MTK_PRELOADER_PIDS = setOf(0x0003, 0x2000, 0x2001)

    private const val ADB_CLASS = 0xFF
    private const val ADB_SUBCLASS = 0x42
    private const val ADB_PROTOCOL = 0x01
    private const val FASTBOOT_PROTOCOL = 0x03

    private const val CDC_CTRL_CLASS = 0x02
    private const val CDC_DATA_CLASS = 0x0A

    fun listAttachedDevices(usbManager: UsbManager): List<UsbDevice> {
        return usbManager.deviceList.values.toList()
    }

    fun detectProtocol(device: UsbDevice): DetectedProtocol {
        var hasAdb = false
        var hasFastboot = false
        var hasCdcData = false
        var hasMtp = false

        for (i in 0 until device.interfaceCount) {
            val iface = device.getInterface(i)
            if (iface.interfaceClass == ADB_CLASS && iface.interfaceSubclass == ADB_SUBCLASS) {
                if (iface.interfaceProtocol == FASTBOOT_PROTOCOL) hasFastboot = true
                if (iface.interfaceProtocol == ADB_PROTOCOL) hasAdb = true
            }
            if (iface.interfaceClass == CDC_DATA_CLASS) {
                val (inEp, outEp) = findBulkEndpoints(iface)
                if (inEp != null && outEp != null) hasCdcData = true
            }
            if (iface.interfaceClass == 0x06 || iface.interfaceClass == 0x08) {
                hasMtp = true
            }
        }

        val isSamsung = device.vendorId == TARGET_VENDOR_ID
        val isDownloadPid = isSamsung && device.productId in DOWNLOAD_MODE_PIDS

        return when {
            hasFastboot -> DetectedProtocol.FASTBOOT
            isDownloadPid && !hasMtp && !hasAdb -> DetectedProtocol.DOWNLOAD_MODE
            hasAdb -> DetectedProtocol.ADB
            isSamsung && hasCdcData && (hasMtp || device.productId in SAMSUNG_AT_COMPOSITE_PIDS) ->
                DetectedProtocol.SAMSUNG_AT_MODEM
            isSamsung && hasCdcData && !hasMtp -> DetectedProtocol.DOWNLOAD_MODE
            device.vendorId == 0x05C6 && device.productId == 0x9008 -> DetectedProtocol.EDL_9008
            device.vendorId == 0x0E8D && device.productId in MTK_PRELOADER_PIDS -> DetectedProtocol.MTK_BROM
            hasMtp -> DetectedProtocol.MTP_ONLY
            else -> DetectedProtocol.UNKNOWN
        }
    }

    fun describeDriver(device: UsbDevice): UsbDriverProfile {
        return UsbDriverRegistry.identify(device, detectProtocol(device))
    }

    fun describeDevice(device: UsbDevice): String {
        val vidHex = "0x%04X".format(device.vendorId)
        val pidHex = "0x%04X".format(device.productId)
        val name = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            device.productName ?: device.manufacturerName ?: "USB Device"
        } else {
            device.deviceName
        }
        return "$name ($vidHex:$pidHex)"
    }

    /**
     * Opens the external USB device via official Android UsbManager (No Root required),
     * sets configuration cleanly for legacy hosts and targets, force-claims interfaces,
     * clears endpoint halts across Download Mode, ADB, Fastboot, and Samsung AT Modem, and drains stale RX bytes.
     */
    fun bindDevice(
        usbManager: UsbManager,
        device: UsbDevice,
        onLog: (String) -> Unit
    ): UsbBinding {
        val protocol = detectProtocol(device)
        val profile = UsbDriverRegistry.identify(device, protocol)
        onLog("تشخیص خودکار هسته USB: $protocol [${profile.driverLabel}] — ${describeDevice(device)} (Interfaces=${device.interfaceCount})")

        if (protocol == DetectedProtocol.MTP_ONLY) {
            throw IllegalStateException(
                "کابل OTG سالم است و گوشی (${profile.vendorName}) شناسایی شد، اما فقط در حالت MTP است. گوشی مقصد را وارد Download Mode / Fastboot کنید یا USB Debugging را روشن نمایید."
            )
        }
        if (protocol == DetectedProtocol.EDL_9008) {
            throw IllegalStateException(
                "دستگاه در حالت Qualcomm EDL 9008 شناسایی شد. برای فلش OTG از Download Mode (سامسونگ)، Fastboot یا ADB/TWRP استفاده کنید."
            )
        }
        if (protocol == DetectedProtocol.MTK_BROM) {
            throw IllegalStateException(
                "دستگاه در حالت MediaTek BROM/Preloader شناسایی شد. برای فلش از این اپلیکیشن وارد Fastboot یا Recovery/ADB شوید."
            )
        }

        val conn = usbManager.openDevice(device)
            ?: throw IllegalStateException("دسترسی به پورت USB صادر نشد. مجوز USB را تایید کنید.")

        var ctrlIface: UsbInterface? = null
        var dataIface: UsbInterface? = null
        var epIn: UsbEndpoint? = null
        var epOut: UsbEndpoint? = null

        var compCdcCtrl: UsbInterface? = null
        var compCdcData: UsbInterface? = null
        var compCdcEpIn: UsbEndpoint? = null
        var compCdcEpOut: UsbEndpoint? = null

        for (i in 0 until device.interfaceCount) {
            val iface = device.getInterface(i)
            if (iface.interfaceClass == CDC_CTRL_CLASS && compCdcCtrl == null) {
                compCdcCtrl = iface
            }
            if (iface.interfaceClass == CDC_DATA_CLASS && compCdcData == null) {
                val (inEp, outEp) = findBulkEndpoints(iface)
                if (inEp != null && outEp != null) {
                    compCdcData = iface
                    compCdcEpIn = inEp
                    compCdcEpOut = outEp
                }
            }

            val matchesTarget = when (protocol) {
                DetectedProtocol.FASTBOOT ->
                    iface.interfaceClass == ADB_CLASS &&
                        iface.interfaceSubclass == ADB_SUBCLASS &&
                        iface.interfaceProtocol == FASTBOOT_PROTOCOL

                DetectedProtocol.ADB ->
                    iface.interfaceClass == ADB_CLASS &&
                        iface.interfaceSubclass == ADB_SUBCLASS &&
                        iface.interfaceProtocol == ADB_PROTOCOL

                DetectedProtocol.DOWNLOAD_MODE, DetectedProtocol.SAMSUNG_AT_MODEM -> {
                    if (iface.interfaceClass == CDC_CTRL_CLASS && ctrlIface == null) {
                        ctrlIface = iface
                    }
                    iface.interfaceClass == CDC_DATA_CLASS
                }

                else -> true
            }

            if (matchesTarget && dataIface == null) {
                val (inEp, outEp) = findBulkEndpoints(iface)
                if (inEp != null && outEp != null) {
                    dataIface = iface
                    epIn = inEp
                    epOut = outEp
                }
            }
        }

        // Fallback: any interface with Bulk IN + Bulk OUT (important for composite descriptors)
        if (dataIface == null) {
            for (i in 0 until device.interfaceCount) {
                val iface = device.getInterface(i)
                val (inEp, outEp) = findBulkEndpoints(iface)
                if (inEp != null && outEp != null) {
                    dataIface = iface
                    epIn = inEp
                    epOut = outEp
                    break
                }
            }
        }

        if (dataIface == null || epIn == null || epOut == null) {
            conn.close()
            throw IllegalStateException("کانال Bulk IN/OUT روی دستگاه یافت نشد.")
        }

        val connAndClaimed = claimInterfaceWithRetry(
            usbManager = usbManager,
            device = device,
            initialConn = conn,
            iface = dataIface,
            allowSetConfig = protocol != DetectedProtocol.DOWNLOAD_MODE,
            onLog = onLog
        )
        val activeConn = connAndClaimed.first
        val claimedPrimary = connAndClaimed.second

        if (!claimedPrimary) {
            val ifSummary = summarizeInterfaces(device)
            activeConn.close()
            throw IllegalStateException(
                "تصاحب اینترفیس داده #${dataIface.id} ناموفق بود ($protocol). " +
                    "برنامه یا سرویس دیگری روی گوشی میزبان (مثل MTP / File Manager یا یک ابزار USB دیگر) دسترسی این پورت را گرفته است. " +
                    "تمام برنامه‌های USB/OTG دیگر را ببندید، حالت USB گوشی مقصد را از File Transfer به PTP یا Charging Only (با USB Debugging روشن) تغییر دهید و دوباره اسکن بزنید. " +
                    "[$ifSummary]"
            )
        }

        // For composite Samsung ADB + CDC-ACM Modem devices, also claim the companion CDC-ACM interface cleanly
        val attachCompanionCdc = protocol == DetectedProtocol.ADB &&
            device.vendorId == TARGET_VENDOR_ID &&
            compCdcData != null &&
            compCdcData.id != dataIface.id
        if (attachCompanionCdc && compCdcData != null) {
            val claimedCompanion = runCatching { activeConn.claimInterface(compCdcData, true) }.getOrDefault(false)
            if (!claimedCompanion) {
                compCdcCtrl = null
                compCdcData = null
                compCdcEpIn = null
                compCdcEpOut = null
            }
        } else {
            compCdcCtrl = null
            compCdcData = null
            compCdcEpIn = null
            compCdcEpOut = null
        }

        val binding = UsbBinding(
            device = device,
            connection = activeConn,
            protocol = protocol,
            driverProfile = profile,
            dataInterface = dataIface,
            controlInterface = ctrlIface,
            epIn = epIn,
            epOut = epOut,
            companionCdcCtrl = compCdcCtrl,
            companionCdcData = compCdcData,
            companionCdcEpIn = compCdcEpIn,
            companionCdcEpOut = compCdcEpOut
        )

        if (protocol == DetectedProtocol.DOWNLOAD_MODE) {
            // Exact Heimdall BridgeManager::SetupDeviceInterface() for Download Mode without premature DTR/RTS
            binding.resetDataInterface(onLog)
            try {
                Thread.sleep(80)
            } catch (_: InterruptedException) {
            }
        } else if (protocol == DetectedProtocol.SAMSUNG_AT_MODEM) {
            binding.clearEndpointHalts()
            binding.drainStaleRx(maxPackets = 6)
        } else if (protocol == DetectedProtocol.ADB || protocol == DetectedProtocol.FASTBOOT) {
            // Ensure clean DATA0/DATA1 endpoints and flush any leftover packets from previous recovery/sideload sessions
            binding.clearEndpointHalts()
            binding.drainStaleRx(maxPackets = 8)
            try {
                Thread.sleep(50)
            } catch (_: InterruptedException) {
            }
        }

        onLog(
            "اتصال سخت‌افزاری برقرار شد: ${profile.driverLabel} · Interface #${dataIface.id} · OUT=0x%02X · IN=0x%02X (%dB)"
                .format(epOut.address, epIn.address, epIn.maxPacketSize)
        )

        return binding
    }

    private fun claimInterfaceWithRetry(
        usbManager: UsbManager,
        device: UsbDevice,
        initialConn: UsbDeviceConnection,
        iface: UsbInterface,
        allowSetConfig: Boolean,
        onLog: (String) -> Unit
    ): Pair<UsbDeviceConnection, Boolean> {
        var currentConn = initialConn
        if (runCatching { currentConn.claimInterface(iface, true) }.getOrDefault(false)) {
            return currentConn to true
        }

        onLog("تلاش مجدد برای تصاحب اینترفیس #${iface.id} (انتظار رهاسازی سرویس‌های سیستمی USB)...")
        runCatching { Thread.sleep(180) }
        if (runCatching { currentConn.claimInterface(iface, true) }.getOrDefault(false)) {
            return currentConn to true
        }

        if (allowSetConfig && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && device.configurationCount > 0) {
            val setCfg = runCatching { currentConn.setConfiguration(device.getConfiguration(0)) }.getOrDefault(false)
            onLog("تنظیم مجدد پیکربندی USB (setConfiguration=$setCfg)...")
            runCatching { Thread.sleep(140) }
            if (runCatching { currentConn.claimInterface(iface, true) }.getOrDefault(false)) {
                return currentConn to true
            }
        }

        runCatching { currentConn.close() }
        runCatching { Thread.sleep(240) }
        val reopened = usbManager.openDevice(device) ?: return currentConn to false
        currentConn = reopened
        val okForce = runCatching { currentConn.claimInterface(iface, true) }.getOrDefault(false)
        if (okForce) return currentConn to true
        val okSoft = runCatching { currentConn.claimInterface(iface, false) }.getOrDefault(false)
        return currentConn to okSoft
    }

    private fun summarizeInterfaces(device: UsbDevice): String {
        val parts = mutableListOf<String>()
        for (i in 0 until device.interfaceCount) {
            val f = device.getInterface(i)
            parts.add(
                "#${f.id}:0x%02X/0x%02X/0x%02X(%dep)".format(
                    f.interfaceClass,
                    f.interfaceSubclass,
                    f.interfaceProtocol,
                    f.endpointCount
                )
            )
        }
        return parts.joinToString(", ")
    }

    private fun findBulkEndpoints(iface: UsbInterface): Pair<UsbEndpoint?, UsbEndpoint?> {
        var inEp: UsbEndpoint? = null
        var outEp: UsbEndpoint? = null
        for (j in 0 until iface.endpointCount) {
            val ep = iface.getEndpoint(j)
            if (ep.type == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                if (ep.direction == UsbConstants.USB_DIR_IN) inEp = ep
                if (ep.direction == UsbConstants.USB_DIR_OUT) outEp = ep
            }
        }
        return inEp to outEp
    }
}
