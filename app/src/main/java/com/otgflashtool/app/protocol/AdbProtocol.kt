package com.otgflashtool.app.protocol

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64
import com.otgflashtool.app.usb.UsbBinding
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.math.BigInteger
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPrivateKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.PKCS8EncodedKeySpec
import java.security.spec.X509EncodedKeySpec
import java.util.concurrent.CancellationException
import java.util.zip.ZipInputStream
import kotlin.math.min

class AdbProtocol(
    private val binding: UsbBinding,
    private val keyStoreDir: File? = null
) {
    companion object {
        private const val A_CNXN = 0x4E584E43
        private const val A_AUTH = 0x48545541
        private const val A_OPEN = 0x4E45504F
        private const val A_OKAY = 0x59414B4F
        private const val A_CLSE = 0x45534C43
        private const val A_WRTE = 0x45545257

        private const val AUTH_TOKEN = 1
        private const val AUTH_SIGNATURE = 2
        private const val AUTH_RSAPUBLICKEY = 3

        private const val VERSION = 0x01000001
        private const val MAX_DATA = 16384
        private const val MAX_RX_PACKET = 1024 * 1024
        private const val ANDROID_USBFS_MAX_CHUNK = 16384
        // Never land on a 512B/64B/4096B boundary: guarantees every A_WRTE terminates with a USB short packet
        private const val SAFE_WRTE_MAX_DATA = 3800
        private const val SYNC_DATA_CHUNK = 3792
    }

    private data class Packet(val cmd: Int, val arg0: Int, val arg1: Int, val payload: ByteArray)

    private var localIdCounter = 1
    private var remoteMaxData = 4096
    private val rxQueue = ArrayDeque<Byte>()
    private val usbIoLock = Any()

    var banner: String = ""
        private set

    var adbMode: String = "unknown"
        private set

    private fun checksum(data: ByteArray): Int {
        var sum = 0
        for (b in data) sum += (b.toInt() and 0xFF)
        return sum
    }

    private fun safeBulkChunkLen(requested: Int): Int {
        val maxPkt = binding.epOut.maxPacketSize.coerceAtLeast(64)
        return if (requested >= maxPkt && requested % maxPkt == 0) {
            (requested - 8).coerceAtLeast(64)
        } else {
            requested
        }
    }

    private fun resolveExactStreamSize(resolver: ContentResolver, uri: Uri, knownSize: Long): Long {
        if (knownSize > 0L) return knownSize
        val statLen = runCatching {
            resolver.openFileDescriptor(uri, "r")?.use { it.statSize } ?: 0L
        }.getOrDefault(0L)
        if (statLen > 0L) return statLen
        val afdLen = runCatching {
            resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
        }.getOrDefault(0L)
        if (afdLen > 0L) return afdLen
        var counted = 0L
        runCatching {
            resolver.openInputStream(uri)?.use { input ->
                val skipBuf = ByteArray(65536)
                while (true) {
                    val r = input.read(skipBuf)
                    if (r <= 0) break
                    counted += r.toLong()
                }
            }
        }
        return counted
    }

    private fun sendPacket(cmd: Int, arg0: Int, arg1: Int, payload: ByteArray = ByteArray(0)) {
        val header = ByteBuffer.allocate(24).order(ByteOrder.LITTLE_ENDIAN).apply {
            putInt(cmd)
            putInt(arg0)
            putInt(arg1)
            putInt(payload.size)
            putInt(checksum(payload))
            putInt(cmd xor -1)
        }.array()

        val hOut = binding.connection.bulkTransfer(binding.epOut, header, 24, 10000)
        if (hOut != 24) throw IllegalStateException("خطای ارسال هدر ADB ($hOut)")
        var sent = 0
        while (sent < payload.size) {
            val slice = min(ANDROID_USBFS_MAX_CHUNK, payload.size - sent)
            val pOut = if (sent == 0) {
                binding.connection.bulkTransfer(binding.epOut, payload, slice, 15000)
            } else {
                binding.connection.bulkTransfer(binding.epOut, payload, sent, slice, 15000)
            }
            if (pOut <= 0) throw IllegalStateException("خطای ارسال داده ADB ($pOut در بایت $sent/${payload.size})")
            sent += pOut
        }
    }

    /**
     * Buffered exact reader: any surplus bytes returned by bulkTransfer are preserved
     * in [rxQueue] so consecutive ADB headers/payloads are never dropped or desynchronized.
     */
    private fun readExact(
        length: Int,
        timeoutMs: Int,
        isCancelled: () -> Boolean = { false }
    ): ByteArray {
        val out = ByteArray(length)
        var got = 0
        while (got < length && rxQueue.isNotEmpty()) {
            out[got++] = rxQueue.removeFirst()
        }
        val readUnit = maxOf(binding.epIn.maxPacketSize, 4096)
        val deadline = System.currentTimeMillis() + timeoutMs.toLong()
        var consecutiveFastErrors = 0
        var firstFastErrorAtMs = 0L
        while (got < length) {
            if (isCancelled()) {
                rxQueue.clear()
                throw CancellationException("عملیات توسط کاربر لغو شد.")
            }
            val remaining = (deadline - System.currentTimeMillis()).toInt()
            if (remaining <= 0) {
                throw IllegalStateException("Timeout دریافت پاسخ ADB (-1)")
            }
            val sliceTimeout = min(remaining, 5000)
            val tmp = ByteArray(readUnit)
            val callStartMs = System.currentTimeMillis()
            val n = binding.connection.bulkTransfer(binding.epIn, tmp, tmp.size, sliceTimeout)
            val callElapsedMs = System.currentTimeMillis() - callStartMs
            if (n < 0) {
                if (isCancelled()) {
                    rxQueue.clear()
                    throw CancellationException("عملیات توسط کاربر لغو شد.")
                }
                if (callElapsedMs < 150L) {
                    if (consecutiveFastErrors == 0) firstFastErrorAtMs = System.currentTimeMillis()
                    consecutiveFastErrors++
                    if (consecutiveFastErrors >= 12 && System.currentTimeMillis() - firstFastErrorAtMs < 2000L) {
                        throw IllegalStateException("قطع یا قفل شدن فوری کانال USB حین انتظار پاسخ ADB ($n)")
                    }
                    runCatching { Thread.sleep(25) }
                } else {
                    consecutiveFastErrors = 0
                }
                if (System.currentTimeMillis() < deadline) {
                    continue
                }
                throw IllegalStateException("Timeout دریافت پاسخ ADB ($n)")
            }
            consecutiveFastErrors = 0
            if (n == 0) continue
            val need = length - got
            val copy = min(n, need)
            System.arraycopy(tmp, 0, out, got, copy)
            got += copy
            for (i in copy until n) {
                rxQueue.addLast(tmp[i])
            }
        }
        return out
    }

    private fun readPacket(
        timeoutMs: Int = 15000,
        isCancelled: () -> Boolean = { false }
    ): Packet {
        val header = ByteBuffer.wrap(readExact(24, timeoutMs, isCancelled)).order(ByteOrder.LITTLE_ENDIAN)
        val cmd = header.getInt(0)
        val arg0 = header.getInt(4)
        val arg1 = header.getInt(8)
        val rawLen = header.getInt(12)
        val magic = header.getInt(20)
        if (magic != (cmd xor -1) || rawLen < 0 || rawLen > MAX_RX_PACKET) {
            rxQueue.clear()
            throw IllegalStateException("خطای همگام‌سازی بسته ADB (cmd=0x%08X, len=$rawLen). کابل را جدا و مجدد متصل کنید.".format(cmd))
        }
        val payload = if (rawLen > 0) readExact(rawLen, timeoutMs, isCancelled) else ByteArray(0)
        return Packet(cmd, arg0, arg1, payload)
    }

    private fun loadOrCreateKeyPair(): Pair<RSAPublicKey, RSAPrivateKey> {
        if (keyStoreDir != null) {
            val privFile = File(keyStoreDir, "adbkey.pk8")
            val pubFile = File(keyStoreDir, "adbkey.x509")
            if (privFile.exists() && pubFile.exists()) {
                val loaded = runCatching {
                    val kf = KeyFactory.getInstance("RSA")
                    val priv = kf.generatePrivate(PKCS8EncodedKeySpec(privFile.readBytes())) as RSAPrivateKey
                    val pub = kf.generatePublic(X509EncodedKeySpec(pubFile.readBytes())) as RSAPublicKey
                    pub to priv
                }.getOrNull()
                if (loaded != null) return loaded
            }
        }
        val kpg = KeyPairGenerator.getInstance("RSA")
        kpg.initialize(2048)
        val pair = kpg.generateKeyPair()
        val pub = pair.public as RSAPublicKey
        val priv = pair.private as RSAPrivateKey
        if (keyStoreDir != null) {
            runCatching {
                File(keyStoreDir, "adbkey.pk8").writeBytes(priv.encoded)
                File(keyStoreDir, "adbkey.x509").writeBytes(pub.encoded)
            }
        }
        return pub to priv
    }

    private fun buildAndroidPublicKey(pub: RSAPublicKey): ByteArray {
        val words = 64
        val n = pub.modulus
        val e = pub.publicExponent
        val mod32 = BigInteger.ONE.shiftLeft(32)
        val n0 = n.and(mod32.subtract(BigInteger.ONE))
        val n0Inv = mod32.subtract(n0.modInverse(mod32)).mod(mod32)
        val r = BigInteger.ONE.shiftLeft(2048).mod(n)
        val rr = r.multiply(r).mod(n)

        val bb = ByteBuffer.allocate(4 + 4 + words * 4 + words * 4 + 4).order(ByteOrder.LITTLE_ENDIAN)
        bb.putInt(words)
        bb.putInt(n0Inv.toInt())

        var tmpN = n
        for (i in 0 until words) {
            bb.putInt(tmpN.and(BigInteger.valueOf(0xFFFFFFFFL)).toInt())
            tmpN = tmpN.shiftRight(32)
        }
        var tmpRr = rr
        for (i in 0 until words) {
            bb.putInt(tmpRr.and(BigInteger.valueOf(0xFFFFFFFFL)).toInt())
            tmpRr = tmpRr.shiftRight(32)
        }
        bb.putInt(e.toInt())

        val b64 = Base64.encodeToString(bb.array(), Base64.NO_WRAP)
        return "$b64 otgflashtool@android\u0000".toByteArray(Charsets.US_ASCII)
    }

    private fun signToken(token: ByteArray, priv: RSAPrivateKey): ByteArray {
        val sha1Prefix = byteArrayOf(
            0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2B, 0x0E,
            0x03, 0x02, 0x1A, 0x05, 0x00, 0x04, 0x14
        )
        val keyBytes = 256
        val em = ByteArray(keyBytes)
        val psLen = keyBytes - sha1Prefix.size - token.size - 3
        em[0] = 0x00
        em[1] = 0x01
        for (i in 0 until psLen) em[2 + i] = 0xFF.toByte()
        em[2 + psLen] = 0x00
        System.arraycopy(sha1Prefix, 0, em, 3 + psLen, sha1Prefix.size)
        System.arraycopy(token, 0, em, 3 + psLen + sha1Prefix.size, token.size)

        val m = BigInteger(1, em)
        val sigInt = m.modPow(priv.privateExponent, priv.modulus)
        val raw = sigInt.toByteArray()
        val out = ByteArray(keyBytes)
        val srcStart = maxOf(0, raw.size - keyBytes)
        val copyLen = min(raw.size, keyBytes)
        System.arraycopy(raw, srcStart, out, keyBytes - copyLen, copyLen)
        return out
    }

    fun connectAndAuth(onLog: (String) -> Unit): String = synchronized(usbIoLock) {
        rxQueue.clear()
        val (pub, priv) = loadOrCreateKeyPair()

        onLog("ارسال CNXN به adbd گوشی مقصد...")
        sendPacket(A_CNXN, VERSION, MAX_DATA, "host::\u0000".toByteArray(Charsets.US_ASCII))

        var sentSig = false
        for (i in 0 until 8) {
            val pkt = readPacket(if (sentSig) 45000 else 12000)
            if (pkt.cmd == A_CNXN) {
                remoteMaxData = if (pkt.arg1 > 0) maxOf(4096, min(pkt.arg1, MAX_DATA)) else 4096
                val rawBanner = String(pkt.payload, Charsets.UTF_8).trimEnd('\u0000')
                banner = rawBanner
                adbMode = rawBanner.substringBefore("::", "device").lowercase().ifBlank { "device" }
                onLog("اتصال ADB برقرار شد (حالت=$adbMode · maxdata=$remoteMaxData): $rawBanner")
                return rawBanner
            }
            if (pkt.cmd == A_AUTH && pkt.arg0 == AUTH_TOKEN) {
                if (!sentSig) {
                    sendPacket(A_AUTH, AUTH_SIGNATURE, 0, signToken(pkt.payload, priv))
                    sentSig = true
                } else {
                    onLog("روی صفحه گوشی مقصد گزینه «Allow USB debugging» را تایید کنید...")
                    sendPacket(A_AUTH, AUTH_RSAPUBLICKEY, 0, buildAndroidPublicKey(pub))
                }
            }
        }
        throw IllegalStateException("احراز هویت ADB تایید نشد.")
    }

    fun shell(command: String, timeoutMs: Int = 30000): String = synchronized(usbIoLock) {
        if (adbMode == "sideload") {
            throw IllegalStateException("گوشی در حالت «ADB Sideload» است و دستور Shell نمی‌پذیرد؛ از بخش «ارسال و فلش (ADB Sideload)» استفاده کنید یا Sideload را در ریکاوری لغو کنید.")
        }
        val localId = localIdCounter++
        sendPacket(A_OPEN, localId, 0, "shell:$command\u0000".toByteArray(Charsets.UTF_8))

        val out = ByteArrayOutputStream()
        var remoteId = 0
        var streamOpened = false

        while (true) {
            val pkt = readPacket(timeoutMs)
            if (pkt.arg1 != localId) continue
            when (pkt.cmd) {
                A_OKAY -> {
                    streamOpened = true
                    remoteId = pkt.arg0
                }
                A_WRTE -> {
                    out.write(pkt.payload)
                    val ackDest = if (pkt.arg0 != 0) pkt.arg0 else remoteId
                    sendPacket(A_OKAY, localId, ackDest)
                }
                A_CLSE -> {
                    val ackDest = if (pkt.arg0 != 0) pkt.arg0 else remoteId
                    if (ackDest != 0) {
                        runCatching { sendPacket(A_CLSE, localId, ackDest) }
                    }
                    if (!streamOpened && out.size() == 0) {
                        throw IllegalStateException("سرویس Shell توسط adbd بسته شد (مطمئن شوید گوشی در صفحه اصلی TWRP یا سیستم است، نه داخل صفحه ADB Sideload).")
                    }
                    break
                }
            }
        }
        return out.toString("UTF-8")
    }

    fun reboot(target: String) = synchronized(usbIoLock) {
        if (adbMode == "sideload") {
            throw IllegalStateException("در صفحه ADB Sideload امکان اجرای دستور Reboot نیست؛ ابتدا در TWRP دکمه Cancel Sideload را بزنید.")
        }
        val localId = localIdCounter++
        sendPacket(A_OPEN, localId, 0, "reboot:$target\u0000".toByteArray(Charsets.US_ASCII))
        // Drain A_OKAY / A_CLSE so leftover ACK packets never desynchronize subsequent ADB operations
        runCatching {
            val ack = readPacket(2500)
            if (ack.cmd == A_OKAY && ack.arg1 == localId && ack.arg0 != 0) {
                sendPacket(A_CLSE, localId, ack.arg0)
            }
        }
    }

    /**
     * Reboots the target into Android Safe Mode:
     * - Inside Custom Recovery (`recovery::`) or rooted Android (`su`), sets `persist.sys.safemode = 1` and reboots.
     * - On non-rooted stock Android where SELinux restricts `persist.sys.safemode`, triggers the system Power Menu
     *   (`KEYCODE_POWER --longpress`) so the user can hold "Power off" for Safe Mode, and returns `"safemode_prompted_nonroot"`.
     */
    fun rebootToSafeMode(onLog: (String) -> Unit): String {
        if (adbMode == "sideload") {
            throw IllegalStateException("در صفحه ADB Sideload امکان تغییر به حالت امن نیست؛ ابتدا Sideload را لغو کنید.")
        }
        onLog("تلاش برای ورود به حالت امن (Safe Mode) روی گوشی مقصد...")
        if (adbMode == "recovery") {
            val recOut = shell(
                "(ls /data/property >/dev/null 2>&1 || mount /data >/dev/null 2>&1); " +
                    "if resetprop persist.sys.safemode 1 >/dev/null 2>&1; then echo OK_REC; " +
                    "elif setprop persist.sys.safemode 1 >/dev/null 2>&1; then echo OK_REC; " +
                    "elif [ -d /data/property ]; then printf '1' > /data/property/persist.sys.safemode && chmod 0600 /data/property/persist.sys.safemode && echo OK_REC; " +
                    "else echo FAIL_REC; fi",
                timeoutMs = 8000
            )
            if (recOut.contains("OK_REC")) {
                onLog("فلگ حالت امن (persist.sys.safemode=1) در ریکاوری ثبت شد ✅ — در حال ریبوت به Safe Mode...")
                reboot("")
                return "safemode_rebooted"
            }
            throw IllegalStateException(
                "امکان ثبت فلگ Safe Mode در ریکاوری نبود (ممکن است /data رمزگذاری‌شده باشد؛ ابتدا از ریکاوری رمزگشایی کنید یا هنگام بوت دکمه ولوم پایین را نگه دارید)."
            )
        } else {
            val sysOut = shell(
                "if setprop persist.sys.safemode 1 >/dev/null 2>&1; then echo OK_SETPROP; " +
                    "elif su -c 'setprop persist.sys.safemode 1' >/dev/null 2>&1; then echo OK_SU; " +
                    "else echo NON_ROOT; fi",
                timeoutMs = 8000
            )
            if (sysOut.contains("OK_SETPROP") || sysOut.contains("OK_SU")) {
                onLog("فلگ حالت امن (persist.sys.safemode=1) تنظیم شد ✅ — در حال ریبوت به Safe Mode...")
                reboot("")
                return "safemode_rebooted"
            }
            runCatching {
                shell(
                    "input keyevent --longpress 26 >/dev/null 2>&1 || cmd power global-action >/dev/null 2>&1",
                    timeoutMs = 4000
                )
            }
            onLog(
                "گوشی مقصد روت نیست و SELinux تغییر مستقیم persist.sys.safemode را محدود کرده است؛ " +
                    "منوی پاور روی صفحه گوشی باز شد — انگشت خود را روی «خاموش کردن / Power off» نگه دارید تا گزینه Safe Mode ظاهر شود، " +
                    "یا هنگام روشن شدن روی لوگو دکمه «ولوم پایین» را نگه دارید."
            )
            return "safemode_prompted_nonroot"
        }
    }

    /**
     * Pushes any file URI to [remotePath] via the standard ADB `sync:` protocol (SEND/DATA/DONE).
     * Works seamlessly in Custom Recovery (TWRP / OrangeFox -> `/sdcard/...` or `/tmp/...`) and booted Android.
     */
    fun pushUri(
        resolver: ContentResolver,
        uri: Uri,
        remotePath: String,
        fileSize: Long,
        onLog: (String) -> Unit,
        onProgress: (sent: Long, total: Long) -> Unit,
        isCancelled: () -> Boolean = { false }
    ) = synchronized(usbIoLock) {
        if (adbMode == "sideload") {
            throw IllegalStateException("در حالت ADB Sideload امکان ارسال مستقیم فایل (ADB Push) وجود ندارد؛ از دکمه Sideload استفاده کنید یا به منوی اصلی TWRP برگردید.")
        }
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
        val localId = localIdCounter++
        onLog("باز کردن کانال ADB Sync برای ارسال به $remotePath...")
        sendPacket(A_OPEN, localId, 0, "sync:\u0000".toByteArray(Charsets.US_ASCII))

        var remoteId = 0
        while (true) {
            if (isCancelled()) {
                throw CancellationException("عملیات توسط کاربر لغو شد.")
            }
            val pkt = readPacket(15000, isCancelled)
            if (pkt.arg1 != localId) continue
            if (pkt.cmd == A_OKAY) {
                remoteId = pkt.arg0
                break
            }
            if (pkt.cmd == A_CLSE) {
                runCatching { sendPacket(A_CLSE, localId, pkt.arg0) }
                throw IllegalStateException("سرویس sync توسط ریکاوری/گوشی رد شد.")
            }
        }

        val syncIn = ArrayDeque<Byte>()
        val wrteLimit = safeBulkChunkLen(min(remoteMaxData, SAFE_WRTE_MAX_DATA).coerceAtLeast(1024))
        val effectiveFileSize = resolveExactStreamSize(resolver, uri, fileSize)
        val totalTarget = maxOf(effectiveFileSize, 1L)
        var ackedFileBytes = 0L
        var lastProgressBytes = -1L
        var lastProgressAtMs = 0L
        var loggedFirstDataAck = false

        fun extractSyncFailMessage(): String? {
            if (syncIn.size < 8) return null
            val arr = ByteArray(syncIn.size)
            for (i in arr.indices) arr[i] = syncIn.elementAt(i)
            if (String(arr, 0, 4, Charsets.US_ASCII) != "FAIL") return null
            val msgLen = ByteBuffer.wrap(arr, 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt()
            if (msgLen <= 0 || arr.size < 8 + msgLen) return "Sync FAIL"
            return String(arr, 8, msgLen, Charsets.UTF_8)
        }

        fun emitProgress(force: Boolean = false) {
            val now = System.currentTimeMillis()
            val capped = min(ackedFileBytes, maxOf(effectiveFileSize, ackedFileBytes))
            val denom = maxOf(effectiveFileSize, ackedFileBytes)
            if (force ||
                lastProgressBytes < 0L ||
                capped - lastProgressBytes >= 65536L ||
                now - lastProgressAtMs >= 120L
            ) {
                lastProgressBytes = capped
                lastProgressAtMs = now
                onProgress(capped, denom)
            }
        }

        fun sendSyncPayload(data: ByteArray, headerBytesCount: Int = data.size) {
            var pos = 0
            var remainingHeader = headerBytesCount.coerceIn(0, data.size)
            while (pos < data.size) {
                if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
                val len = safeBulkChunkLen(min(wrteLimit, data.size - pos))
                val part = if (pos == 0 && len == data.size) data else data.copyOfRange(pos, pos + len)
                try {
                    sendPacket(A_WRTE, localId, remoteId, part)
                    while (true) {
                        val ack = readPacket(30000, isCancelled)
                        if (ack.arg1 != localId) continue
                        if (ack.cmd == A_OKAY) break
                        if (ack.cmd == A_WRTE) {
                            for (b in ack.payload) syncIn.addLast(b)
                            sendPacket(A_OKAY, localId, remoteId)
                        } else if (ack.cmd == A_CLSE) {
                            val failMsg = extractSyncFailMessage()
                            if (failMsg != null) {
                                throw IllegalStateException("خطای ذخیره فایل در $remotePath: $failMsg")
                            }
                            throw IllegalStateException("کانال ADB Sync حین انتقال بسته شد (ارسال‌شده=${ackedFileBytes} بایت).")
                        }
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (e: IllegalStateException) {
                    if (e.message?.contains("Timeout") == true) {
                        throw IllegalStateException(
                            "${e.message} (ارسال‌شده=$ackedFileBytes/$totalTarget بایت · wrte=${wrteLimit}B · maxdata=$remoteMaxData)"
                        )
                    }
                    throw e
                }
                val usedHeader = min(remainingHeader, len)
                remainingHeader -= usedHeader
                val dataAcked = len - usedHeader
                if (dataAcked > 0) {
                    ackedFileBytes += dataAcked.toLong()
                    if (!loggedFirstDataAck) {
                        loggedFirstDataAck = true
                        onLog("اولین بسته داده روی USB تایید شد (ACK · chunk=${wrteLimit}B · maxdata=$remoteMaxData) ✅ — در حال ارسال فایل...")
                    }
                    emitProgress(force = ackedFileBytes <= wrteLimit.toLong())
                }
                pos += len
            }
        }

        fun readSyncExact(count: Int, timeoutMs: Int = 30000): ByteArray {
            val out = ByteArray(count)
            var got = 0
            while (got < count && syncIn.isNotEmpty()) {
                out[got++] = syncIn.removeFirst()
            }
            while (got < count) {
                val pkt = readPacket(timeoutMs, isCancelled)
                if (pkt.arg1 != localId) continue
                when (pkt.cmd) {
                    A_WRTE -> {
                        for (b in pkt.payload) syncIn.addLast(b)
                        sendPacket(A_OKAY, localId, remoteId)
                        while (got < count && syncIn.isNotEmpty()) {
                            out[got++] = syncIn.removeFirst()
                        }
                    }
                    A_CLSE -> {
                        val failMsg = extractSyncFailMessage()
                        if (failMsg != null) {
                            throw IllegalStateException("خطای ذخیره فایل در $remotePath: $failMsg")
                        }
                        throw IllegalStateException("پایان غیرمنتظره کانال ADB Sync.")
                    }
                }
            }
            return out
        }

        try {
            // 1. Send SEND + len + "<remotePath>,0644" first so remote open/permission issues fail fast
            val specBytes = "$remotePath,33188".toByteArray(Charsets.UTF_8) // 0100644 (regular file 0644)
            val sendHdr = ByteBuffer.allocate(8 + specBytes.size).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("SEND".toByteArray(Charsets.US_ASCII))
                putInt(specBytes.size)
                put(specBytes)
            }.array()
            sendSyncPayload(sendHdr)
            onLog("درخواست ساخت فایل روی مقصد تایید شد (SEND OK) — ارسال بسته‌های داده...")

            // 2. Stream file chunks with non-512B-multiple lengths using BufferedInputStream (fast for SD Card / USB SAF)
            val chunkCap = min(SYNC_DATA_CHUNK, (wrteLimit - 8).coerceAtLeast(1024))
            val buf = ByteArray(chunkCap)
            var sentTotal = 0L
            resolver.openInputStream(uri)?.let { raw ->
                BufferedInputStream(raw, 256 * 1024).use { input ->
                    while (true) {
                        if (isCancelled()) {
                            throw CancellationException("عملیات توسط کاربر لغو شد.")
                        }
                        val n = input.read(buf)
                        if (n <= 0) break
                        val dataPacket = ByteArray(8 + n)
                        dataPacket[0] = 'D'.code.toByte()
                        dataPacket[1] = 'A'.code.toByte()
                        dataPacket[2] = 'T'.code.toByte()
                        dataPacket[3] = 'A'.code.toByte()
                        ByteBuffer.wrap(dataPacket, 4, 4).order(ByteOrder.LITTLE_ENDIAN).putInt(n)
                        System.arraycopy(buf, 0, dataPacket, 8, n)

                        sendSyncPayload(dataPacket, headerBytesCount = 8)
                        sentTotal += n
                    }
                }
            } ?: throw IllegalStateException("امکان باز کردن فایل محلی برای ارسال وجود ندارد.")

            val mtimeSec = (System.currentTimeMillis() / 1000L).toInt()
            val donePacket = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("DONE".toByteArray(Charsets.US_ASCII))
                putInt(mtimeSec)
            }.array()
            sendSyncPayload(donePacket)

            val statusBytes = readSyncExact(8, timeoutMs = 45000)
            val statusId = String(statusBytes, 0, 4, Charsets.US_ASCII)
            val statusArg = ByteBuffer.wrap(statusBytes, 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt()
            if (statusId == "FAIL") {
                val errMsg = if (statusArg > 0) String(readSyncExact(statusArg), Charsets.UTF_8) else "Sync FAIL"
                throw IllegalStateException("خطای ذخیره فایل در $remotePath: $errMsg")
            }
            if (statusId != "OKAY") {
                throw IllegalStateException("پاسخ نامعتبر از ADB Sync: $statusId")
            }
            runCatching {
                sendSyncPayload(
                    byteArrayOf(
                        'Q'.code.toByte(), 'U'.code.toByte(), 'I'.code.toByte(), 'T'.code.toByte(),
                        0, 0, 0, 0
                    )
                )
            }
            onProgress(maxOf(effectiveFileSize, sentTotal), maxOf(effectiveFileSize, sentTotal))
            onLog("فایل با موفقیت در $remotePath ذخیره شد ($sentTotal بایت) ✅")
        } finally {
            if (remoteId != 0) {
                runCatching { sendPacket(A_CLSE, localId, remoteId) }
            }
        }
    }

    private fun readZipCentralDirectoryEntryNames(
        resolver: ContentResolver,
        uri: Uri
    ): List<String>? {
        return runCatching {
            resolver.openFileDescriptor(uri, "r")?.use { pfd ->
                FileInputStream(pfd.fileDescriptor).use { fis ->
                    val ch = fis.channel
                    val totalSize = ch.size()
                    if (totalSize < 22L) return@runCatching null
                    val tailSize = min(totalSize, 65557L).toInt()
                    val tailStart = totalSize - tailSize.toLong()
                    val tailBuf = ByteBuffer.allocate(tailSize)
                    ch.position(tailStart)
                    while (tailBuf.hasRemaining()) {
                        if (ch.read(tailBuf) <= 0) break
                    }
                    tailBuf.flip()
                    val tailBytes = tailBuf.array()
                    val limit = tailBuf.limit()

                    var eocdRel = -1
                    for (i in (limit - 22) downTo 0) {
                        if (tailBytes[i] == 0x50.toByte() &&
                            tailBytes[i + 1] == 0x4B.toByte() &&
                            tailBytes[i + 2] == 0x05.toByte() &&
                            tailBytes[i + 3] == 0x06.toByte()
                        ) {
                            val commentLen = ((tailBytes[i + 20].toInt() and 0xFF) or
                                ((tailBytes[i + 21].toInt() and 0xFF) shl 8))
                            if (i + 22 + commentLen == limit) {
                                eocdRel = i
                                break
                            }
                        }
                    }
                    if (eocdRel < 0) return@runCatching null

                    val eocd = ByteBuffer.wrap(tailBytes, eocdRel, 22).order(ByteOrder.LITTLE_ENDIAN)
                    val cdSizeUnsigned = eocd.getInt(12).toLong() and 0xFFFFFFFFL
                    val cdOffsetUnsigned = eocd.getInt(16).toLong() and 0xFFFFFFFFL
                    // ZIP64 or unreasonably large Central Directory -> let ZipInputStream handle
                    if (cdSizeUnsigned == 0xFFFFFFFFL ||
                        cdOffsetUnsigned == 0xFFFFFFFFL ||
                        cdSizeUnsigned <= 0L ||
                        cdSizeUnsigned > 16L * 1024L * 1024L ||
                        cdOffsetUnsigned + cdSizeUnsigned > totalSize
                    ) {
                        return@runCatching null
                    }

                    val cdBytes = ByteArray(cdSizeUnsigned.toInt())
                    val cdBuf = ByteBuffer.wrap(cdBytes)
                    ch.position(cdOffsetUnsigned)
                    while (cdBuf.hasRemaining()) {
                        if (ch.read(cdBuf) <= 0) break
                    }
                    if (cdBuf.hasRemaining()) return@runCatching null

                    val names = mutableListOf<String>()
                    var p = 0
                    val cdView = ByteBuffer.wrap(cdBytes).order(ByteOrder.LITTLE_ENDIAN)
                    while (p + 46 <= cdBytes.size) {
                        if (cdView.getInt(p) != 0x02014B50) break
                        val nameLen = cdView.getShort(p + 28).toInt() and 0xFFFF
                        val extraLen = cdView.getShort(p + 30).toInt() and 0xFFFF
                        val commentLen = cdView.getShort(p + 32).toInt() and 0xFFFF
                        val nextPos = p + 46 + nameLen + extraLen + commentLen
                        if (nextPos > cdBytes.size) break
                        if (nameLen > 0) {
                            names.add(String(cdBytes, p + 46, nameLen, Charsets.UTF_8))
                        }
                        p = nextPos
                    }
                    if (names.isEmpty()) null else names
                }
            }
        }.getOrNull()
    }

    /**
     * Verifies before USB transfer/sideload that the selected file is a real Android flashable
     * package (`META-INF/com/google/android/update-binary` or `anykernel.sh`), rather than a raw
     * `.img` or a plain archive containing an `.img` (which causes TWRP `Invalid zip file format!`).
     * Uses O(1) Central Directory lookup first so multi-GB ROMs on SD Cards / USB Flash verify instantly.
     */
    private fun validateRecoveryFlashablePackage(
        resolver: ContentResolver,
        uri: Uri,
        fileName: String,
        onLog: (String) -> Unit
    ) {
        val header = ByteArray(4)
        val headerRead = resolver.openInputStream(uri)?.use { it.read(header) } ?: -1
        val hasPkMagic = headerRead >= 2 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte()
        if (!hasPkMagic) {
            throw IllegalStateException(
                "فایل «$fileName» یک پکیج زیپ فلش‌شدنی (PKZIP) نیست (احتمالاً فایل خام .img است). " +
                    "فایل‌های .img را با «ADB Push» به گوشی بفرستید و داخل خود TWRP از «Install → Install Image» نصب کنید، یا به‌صورت .tar در Download Mode فلش بزنید."
            )
        }

        var hasUpdater = false
        val imageEntries = mutableListOf<String>()

        val cdNames = readZipCentralDirectoryEntryNames(resolver, uri)
        if (cdNames != null) {
            for (rawName in cdNames) {
                val normalized = rawName.replace('\\', '/').trimStart('/')
                if (normalized.equals("META-INF/com/google/android/update-binary", ignoreCase = true) ||
                    normalized.endsWith("/anykernel.sh", ignoreCase = true) ||
                    normalized.equals("anykernel.sh", ignoreCase = true)
                ) {
                    hasUpdater = true
                    break
                }
                if (normalized.endsWith(".img", ignoreCase = true) && imageEntries.size < 3) {
                    imageEntries.add(normalized)
                }
            }
        } else {
            runCatching {
                resolver.openInputStream(uri)?.use { raw ->
                    ZipInputStream(raw.buffered(65536)).use { zis ->
                        var entry = zis.nextEntry
                        while (entry != null) {
                            val normalized = entry.name.replace('\\', '/').trimStart('/')
                            if (normalized.equals("META-INF/com/google/android/update-binary", ignoreCase = true) ||
                                normalized.endsWith("/anykernel.sh", ignoreCase = true) ||
                                normalized.equals("anykernel.sh", ignoreCase = true)
                            ) {
                                hasUpdater = true
                                break
                            }
                            if (normalized.endsWith(".img", ignoreCase = true) && imageEntries.size < 3) {
                                imageEntries.add(normalized)
                            }
                            zis.closeEntry()
                            entry = zis.nextEntry
                        }
                    }
                }
            }
        }

        if (!hasUpdater) {
            val imgHint = if (imageEntries.isNotEmpty()) {
                " داخل این زیپ فقط ایمیج (${imageEntries.joinToString()}) قرار دارد."
            } else {
                ""
            }
            throw IllegalStateException(
                "فایل «$fileName» اسکریپت فلش ریکاوری (META-INF/com/google/android/update-binary) را ندارد و TWRP خطای Invalid zip file format می‌دهد!$imgHint\n" +
                    "• فایل‌های .img را با بخش «ADB Push» پایین‌تر به گوشی بفرستید و داخل خود TWRP از «Install → Install Image» نصب کنید، یا در Download Mode به‌صورت .tar فلش بزنید."
            )
        }
        onLog("ساختار پکیج فلش‌شدنی تایید شد (META-INF/update-binary) ✅")
    }

    /**
     * Triggers `twrp sideload` and treats the expected adbd USB reconnect cleanly instead of logging an error.
     */
    fun enterTwrpSideload(onLog: (String) -> Unit): String = synchronized(usbIoLock) {
        if (adbMode == "sideload") {
            onLog("گوشی هم‌اکنون در حالت ADB Sideload قرار دارد ✅")
            return "sideload"
        }
        onLog("ارسال فرمان twrp sideload به ریکاوری...")
        return try {
            val out = shell("twrp sideload", timeoutMs = 6000)
            onLog("فرمان Sideload ارسال شد ✅ — منتظر اتصال مجدد USB در حالت Sideload باشید.")
            out.ifBlank { "twrp sideload sent" }
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            val expectedReconnect = msg.contains("هدر ADB") ||
                msg.contains("Timeout") ||
                msg.contains("بسته شد") ||
                msg.contains("CLSE")
            if (expectedReconnect) {
                onLog("فرمان ورود به ADB Sideload اجرا شد ✅ — ریکاوری در حال تغییر حالت USB به Sideload است...")
                "twrp sideload triggered (USB reconnecting)"
            } else {
                throw e
            }
        }
    }

    /**
     * Cancels active waiting inside Recovery `Starting ADB sideload feature...` (`sideload::` / minadbd)
     * by sending an empty/aborted sideload stream (`sideload-host:0` or `sideload:0` + `A_CLSE`),
     * which causes TWRP's minadbd to exit cleanly back to the recovery menu so the user can choose another action.
     */
    fun cancelSideloadWait(onLog: (String) -> Unit): String = synchronized(usbIoLock) {
        if (adbMode != "sideload") {
            onLog("گوشی در حالت ADB Sideload نیست (حالت فعلی: $adbMode).")
            return adbMode
        }
        onLog("ارسال فرمان لغو حالت ADB Sideload به ریکاوری...")
        return try {
            val localId = localIdCounter++
            sendPacket(A_OPEN, localId, 0, "sideload-host:512:512\u0000".toByteArray(Charsets.US_ASCII))
            var resp = readPacket(5000)
            while (resp.arg1 != localId) {
                resp = readPacket(5000)
            }
            if (resp.cmd == A_OKAY) {
                val remoteId = resp.arg0
                runCatching { sendPacket(A_CLSE, localId, remoteId) }
                onLog("سیگنال لغو Sideload ارسال شد ✅ — ریکاوری در حال خروج از حالت Sideload است.")
                "sideload cancelled"
            } else {
                if (resp.arg0 != 0) {
                    runCatching { sendPacket(A_CLSE, localId, resp.arg0) }
                }
                val legId = localIdCounter++
                sendPacket(A_OPEN, legId, 0, "sideload:512\u0000".toByteArray(Charsets.US_ASCII))
                val legResp = runCatching { readPacket(4000) }.getOrNull()
                if (legResp != null && legResp.cmd == A_OKAY && legResp.arg0 != 0) {
                    runCatching { sendPacket(A_CLSE, legId, legResp.arg0) }
                }
                onLog("فرمان خروج از Sideload ارسال شد ✅ — اگر صفحه ریکاوری هنوز تغییر نکرد، روی خود ریکاوری Cancel را بزنید.")
                "sideload cancel attempted"
            }
        } catch (e: Exception) {
            val msg = e.message.orEmpty()
            val expectedReconnect = msg.contains("هدر ADB") ||
                msg.contains("Timeout") ||
                msg.contains("بسته شد") ||
                msg.contains("CLSE")
            if (expectedReconnect) {
                onLog("حالت ADB Sideload بسته شد ✅ — ریکاوری در حال بازگشت به منوی اصلی است...")
                "sideload exited (USB reconnecting)"
            } else {
                throw e
            }
        }
    }

    /**
     * Custom Recovery (TWRP / OrangeFox / SHRP) 1-click flash:
     * 1. Validates the flashable package contains an Android recovery updater script.
     * 2. Pushes the .zip directly into /tmp/ or /sdcard/OTG_Flash/ via ADB Sync.
     * 3. Executes `twrp install <path>` directly without requiring the user to open ADB Sideload!
     */
    fun flashZipInCustomRecovery(
        resolver: ContentResolver,
        uri: Uri,
        fileName: String,
        fileSize: Long,
        onLog: (String) -> Unit,
        onProgress: (sent: Long, total: Long) -> Unit,
        isCancelled: () -> Boolean = { false }
    ): String {
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
        val effectiveSize = resolveExactStreamSize(resolver, uri, fileSize)
        validateRecoveryFlashablePackage(resolver, uri, fileName, onLog)
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "otg_flash.zip" }
        val needKb = (effectiveSize / 1024L) + 24L * 1024L

        val tmpFreeKb = runCatching {
            shell("df -k /tmp 2>/dev/null | awk 'NR==2{print \$4}'", timeoutMs = 5000).trim().toLongOrNull() ?: 0L
        }.getOrDefault(0L)
        val sdWritable = runCatching {
            shell(
                "if [ -d /sdcard ] && (mkdir -p /sdcard/OTG_Flash 2>/dev/null || [ -d /sdcard/OTG_Flash ]) && (touch /sdcard/OTG_Flash/.wtest 2>/dev/null && rm -f /sdcard/OTG_Flash/.wtest 2>/dev/null); then echo OK; fi",
                timeoutMs = 8000
            ).contains("OK")
        }.getOrDefault(false)

        // Prefer /tmp RAM tmpfs when enough free RAM exists (fastest & avoids encrypted /data or FUSE stalls)
        val targetPath = when {
            effectiveSize > 0L && tmpFreeKb >= needKb -> "/tmp/$safeName"
            sdWritable -> "/sdcard/OTG_Flash/$safeName"
            else -> "/tmp/$safeName"
        }
        onLog("مسیر انتقال انتخاب‌شده در ریکاوری: $targetPath (tmpFree=${tmpFreeKb / 1024} MB)")

        try {
            pushUri(resolver, uri, targetPath, effectiveSize, onLog, onProgress, isCancelled = isCancelled)
        } catch (ce: CancellationException) {
            runCatching { shell("rm -f \"$targetPath\"", timeoutMs = 4000) }
            throw ce
        } catch (e: Exception) {
            if (e.message?.contains("Timeout") == true) {
                throw IllegalStateException(
                    "${e.message}\n• اگر پورت USB یا حافظه ریکاوری پاسخ نداد، در ریکاوری وارد Advanced → ADB Sideload شوید و از دکمه «ADB Sideload» همین بخش استفاده کنید."
                )
            }
            throw e
        }
        if (isCancelled()) {
            runCatching { shell("rm -f \"$targetPath\"", timeoutMs = 4000) }
            throw CancellationException("نصب در TWRP پیش از اجرا توسط کاربر لغو شد.")
        }
        try {
            onLog("اجرای نصب خودکار در ریکاوری کاستوم: twrp install $targetPath ...")
            val out = shell(
                "twrp install \"$targetPath\" 2>&1 || (which openrecoveryscript >/dev/null 2>&1 && echo 'install $targetPath' > /cache/recovery/openrecoveryscript && echo 'ORS_WRITTEN')",
                timeoutMs = 180000
            )
            onLog(out.ifBlank { "فرمان نصب در TWRP پایان یافت." })
            return out
        } finally {
            if (targetPath.startsWith("/tmp/")) {
                runCatching { shell("rm -f \"$targetPath\"", timeoutMs = 4000) }
            }
        }
    }

    fun installApk(
        resolver: ContentResolver,
        uri: Uri,
        fileName: String,
        fileSize: Long,
        onLog: (String) -> Unit,
        onProgress: (sent: Long, total: Long) -> Unit,
        isCancelled: () -> Boolean = { false }
    ): String {
        val safeName = fileName.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "app.apk" }
        val remoteApk = "/data/local/tmp/$safeName"
        try {
            pushUri(resolver, uri, remoteApk, fileSize, onLog, onProgress, isCancelled = isCancelled)
        } catch (ce: CancellationException) {
            runCatching { shell("rm -f \"$remoteApk\"", timeoutMs = 4000) }
            throw ce
        }
        if (isCancelled()) {
            runCatching { shell("rm -f \"$remoteApk\"", timeoutMs = 4000) }
            throw CancellationException("نصب APK پیش از اجرا توسط کاربر لغو شد.")
        }
        onLog("در حال نصب $safeName از طریق pm install -r ...")
        val result = shell("pm install -r \"$remoteApk\"; rm -f \"$remoteApk\"", timeoutMs = 90000)
        onLog("نتیجه نصب APK: ${result.trim()}")
        return result
    }

    /**
     * Sends a flashable .zip to a target device in Recovery ADB Sideload mode (`sideload::`).
     * Supports AOSP `sideload-host:<size>:<block_size>` (ADB >= 1.0.32), `sideload-v2:<size>`,
     * and legacy `sideload:<size>` with buffered RX handling.
     */
    fun sideloadUri(
        resolver: ContentResolver,
        uri: Uri,
        fileName: String,
        fileSize: Long,
        onLog: (String) -> Unit,
        onProgress: (sent: Long, total: Long) -> Unit,
        isCancelled: () -> Boolean = { false }
    ) = synchronized(usbIoLock) {
        val effectiveSize = resolveExactStreamSize(resolver, uri, fileSize)
        require(effectiveSize > 0L) { "حجم فایل زیپ نامعتبر است ($effectiveSize)." }
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
        if (adbMode == "recovery") {
            throw IllegalStateException(
                "گوشی اکنون در منوی اصلی ریکاوری (recovery::) است، نه حالت Sideload!\n" +
                    "می‌توانید از دکمه «ارسال و نصب مستقیم در TWRP» استفاده کنید یا دکمه «ورود خودکار به Sideload» را بزنید."
            )
        }
        validateRecoveryFlashablePackage(resolver, uri, fileName, onLog)
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")

        val blockSize = 65536
        val wrteLimit = safeBulkChunkLen(min(remoteMaxData, SAFE_WRTE_MAX_DATA).coerceAtLeast(1024))
        val localId = localIdCounter++
        onLog("شروع ADB Sideload (sideload-host:$effectiveSize:$blockSize · wrte=${wrteLimit}B · maxdata=$remoteMaxData)...")
        sendPacket(A_OPEN, localId, 0, "sideload-host:$effectiveSize:$blockSize\u0000".toByteArray(Charsets.US_ASCII))

        var openResp = readPacket(30000, isCancelled)
        while (openResp.arg1 != localId) {
            openResp = readPacket(30000, isCancelled)
        }

        if (openResp.cmd == A_CLSE) {
            runCatching { sendPacket(A_CLSE, localId, openResp.arg0) }
            onLog("حالت sideload-host پشتیبانی نشد — تلاش با حالت کلاسیک sideload:$effectiveSize...")
            val legacyId = localIdCounter++
            sendPacket(A_OPEN, legacyId, 0, "sideload:$effectiveSize\u0000".toByteArray(Charsets.US_ASCII))
            var legResp = readPacket(20000, isCancelled)
            while (legResp.arg1 != legacyId) {
                legResp = readPacket(20000, isCancelled)
            }
            if (legResp.cmd != A_OKAY) {
                throw IllegalStateException(
                    "گوشی مقصد در حالت ADB Sideload نیست (در TWRP وارد Advanced → ADB Sideload شوید، کد: 0x%X)."
                        .format(legResp.cmd)
                )
            }
            val remoteId = legResp.arg0
            try {
                resolver.openInputStream(uri)?.let { raw ->
                    BufferedInputStream(raw, 256 * 1024).use { input ->
                        val buf = ByteArray(wrteLimit)
                        var sentTotal = 0L
                        while (sentTotal < effectiveSize) {
                            if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
                            val wantNow = safeBulkChunkLen(min(buf.size.toLong(), effectiveSize - sentTotal).toInt())
                            val n = input.read(buf, 0, wantNow)
                            if (n <= 0) break
                            val chunk = if (n == buf.size) buf else buf.copyOf(n)
                            sendPacket(A_WRTE, legacyId, remoteId, chunk)
                            var ack = readPacket(60000, isCancelled)
                            while (ack.arg1 != legacyId) ack = readPacket(60000, isCancelled)
                            if (ack.cmd == A_CLSE) break
                            sentTotal += n
                            onProgress(min(sentTotal, effectiveSize), effectiveSize)
                        }
                    }
                } ?: throw IllegalStateException("امکان خواندن فایل زیپ وجود ندارد.")
                onLog("ارسال فایل ADB Sideload (حالت کلاسیک) کامل شد.")
            } finally {
                runCatching { sendPacket(A_CLSE, legacyId, remoteId) }
            }
            return@synchronized
        }

        if (openResp.cmd != A_OKAY) {
            throw IllegalStateException("گوشی مقصد آماده دریافت Sideload نیست (کد پاسخ: 0x%X).".format(openResp.cmd))
        }

        val remoteId = openResp.arg0
        val ctrlByteQueue = ArrayDeque<Byte>()
        var remoteClosed = false
        var sentBlocksBytes = 0L

        fun enqueueControlBytes(bytes: ByteArray) {
            for (b in bytes) ctrlByteQueue.addLast(b)
        }

        fun waitForOkayAndQueueWrte(timeoutMs: Int = 60000) {
            while (true) {
                val pkt = readPacket(timeoutMs, isCancelled)
                if (pkt.arg1 != localId) continue
                when (pkt.cmd) {
                    A_OKAY -> return
                    A_WRTE -> {
                        sendPacket(A_OKAY, localId, remoteId)
                        enqueueControlBytes(pkt.payload)
                    }
                    A_CLSE -> {
                        remoteClosed = true
                        return
                    }
                }
            }
        }

        fun nextControlMessage(): String {
            while (ctrlByteQueue.size < 8) {
                if (remoteClosed) return "DONEDONE"
                if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
                val pkt = readPacket(180000, isCancelled)
                if (pkt.arg1 != localId) continue
                when (pkt.cmd) {
                    A_WRTE -> {
                        sendPacket(A_OKAY, localId, remoteId)
                        enqueueControlBytes(pkt.payload)
                    }
                    A_CLSE -> {
                        remoteClosed = true
                        if (ctrlByteQueue.isEmpty()) return "DONEDONE"
                        break
                    }
                }
            }
            val takeLen = min(8, ctrlByteQueue.size)
            val msgBytes = ByteArray(takeLen)
            for (i in 0 until takeLen) msgBytes[i] = ctrlByteQueue.removeFirst()
            return String(msgBytes, Charsets.US_ASCII).trim('\u0000', ' ', '\r', '\n')
        }

        val pfd = runCatching { resolver.openFileDescriptor(uri, "r") }.getOrNull()
        val buf = ByteArray(blockSize)
        var loggedFirstBlock = false
        var seqStream: BufferedInputStream? = null
        var seqPos = 0L

        fun closeSeqStream() {
            runCatching { seqStream?.close() }
            seqStream = null
            seqPos = 0L
        }

        try {
            var fis = pfd?.let { FileInputStream(it.fileDescriptor) }
            var channel = fis?.channel
            var channelSeekable = channel != null && runCatching {
                channel.position(0L)
                true
            }.getOrDefault(false)
            if (!channelSeekable) {
                runCatching { fis?.close() }
                fis = null
                channel = null
            }
            try {
                while (true) {
                    if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
                    val msg = nextControlMessage()
                    if (msg == "DONEDONE") {
                        runCatching { sendPacket(A_CLSE, localId, remoteId) }
                        onProgress(effectiveSize, effectiveSize)
                        onLog("ADB Sideload با موفقیت روی ریکاورى تمام شد (DONEDONE).")
                        return@synchronized
                    }
                    if (msg == "FAILFAIL") {
                        runCatching { sendPacket(A_CLSE, localId, remoteId) }
                        throw IllegalStateException("ریکاورى مقصد فایل را رد کرد (FAILFAIL).")
                    }
                    val blockIdx = msg.toLongOrNull()
                        ?: throw IllegalStateException("پیام نامعتبر از Sideload ریکاوری: $msg")
                    val offset = blockIdx * blockSize.toLong()
                    val want = min(blockSize.toLong(), maxOf(0L, effectiveSize - offset)).toInt()
                    var payload: ByteArray? = null
                    if (channelSeekable && fis != null && channel != null) {
                        val seekRead = runCatching {
                            channel.position(offset)
                            var readTotal = 0
                            while (readTotal < want) {
                                val r = fis.read(buf, readTotal, want - readTotal)
                                if (r <= 0) break
                                readTotal += r
                            }
                            if (readTotal == want) {
                                if (readTotal == buf.size) buf.copyOf() else buf.copyOf(readTotal)
                            } else {
                                null
                            }
                        }.getOrNull()
                        if (seekRead != null) {
                            payload = seekRead
                        } else {
                            channelSeekable = false
                        }
                    }
                    if (payload == null) {
                        // Persistent sequential stream cursor for non-seekable SD Card / USB Flash URIs
                        if (seqStream == null || offset < seqPos) {
                            closeSeqStream()
                            val raw = resolver.openInputStream(uri)
                                ?: throw IllegalStateException("امکان باز کردن فایل زیپ برای بلاک $blockIdx وجود ندارد.")
                            seqStream = BufferedInputStream(raw, 256 * 1024)
                            seqPos = 0L
                        }
                        val activeSeq = seqStream!!
                        while (seqPos < offset) {
                            if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
                            val step = offset - seqPos
                            val s = activeSeq.skip(step)
                            if (s <= 0) {
                                if (activeSeq.read() == -1) break
                                seqPos++
                            } else {
                                seqPos += s
                            }
                        }
                        var readTotal = 0
                        while (readTotal < want) {
                            val r = activeSeq.read(buf, readTotal, want - readTotal)
                            if (r <= 0) break
                            readTotal += r
                        }
                        seqPos += readTotal.toLong()
                        if (readTotal != want) {
                            throw IllegalStateException("خواندن بلاک $blockIdx ناقص بود ($readTotal از $want بایت — ارتباط کارت حافظه/فلش را بررسی کنید).")
                        }
                        payload = buf.copyOf(readTotal)
                    }

                    if (!loggedFirstBlock) {
                        loggedFirstBlock = true
                        onLog("اولین درخواست بلاک ریکاوری (#$blockIdx · ${payload.size}B) دریافت شد — شروع ارسال...")
                    }

                    var pos = 0
                    val blockStartBytes = sentBlocksBytes
                    var lastSideloadReportAt = 0L
                    while (pos < payload.size) {
                        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
                        val partLen = safeBulkChunkLen(min(wrteLimit, payload.size - pos))
                        val part = if (pos == 0 && partLen == payload.size) payload else payload.copyOfRange(pos, pos + partLen)
                        sendPacket(A_WRTE, localId, remoteId, part)
                        waitForOkayAndQueueWrte()
                        pos += partLen
                        val now = System.currentTimeMillis()
                        if (now - lastSideloadReportAt >= 120L || pos == payload.size) {
                            lastSideloadReportAt = now
                            onProgress(min(effectiveSize, blockStartBytes + pos.toLong()), effectiveSize)
                        }
                    }
                    sentBlocksBytes = min(effectiveSize, blockStartBytes + payload.size.toLong())
                    onProgress(sentBlocksBytes, effectiveSize)
                }
            } catch (ce: CancellationException) {
                runCatching { sendPacket(A_CLSE, localId, remoteId) }
                throw ce
            } finally {
                closeSeqStream()
                runCatching { fis?.close() }
            }
        } finally {
            runCatching { pfd?.close() }
        }
    }

    /**
     * Pulls a remote file on the target device via standard ADB Sync `RECV` protocol
     * directly into [destUri] on the host phone without touching host internal temp files.
     */
    fun pullToUri(
        resolver: ContentResolver,
        remotePath: String,
        destUri: Uri,
        expectedSize: Long = 0L,
        onLog: (String) -> Unit,
        onProgress: (received: Long, total: Long) -> Unit,
        isCancelled: () -> Boolean = { false }
    ): Long = synchronized(usbIoLock) {
        if (adbMode == "sideload") {
            throw IllegalStateException("در حالت ADB Sideload امکان دریافت فایل (ADB Pull) وجود ندارد.")
        }
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
        val localId = localIdCounter++
        onLog("باز کردن کانال ADB Sync (RECV) برای دریافت $remotePath...")
        sendPacket(A_OPEN, localId, 0, "sync:\u0000".toByteArray(Charsets.US_ASCII))

        var remoteId = 0
        while (true) {
            if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
            val pkt = readPacket(15000, isCancelled)
            if (pkt.arg1 != localId) continue
            if (pkt.cmd == A_OKAY) {
                remoteId = pkt.arg0
                break
            }
            if (pkt.cmd == A_CLSE) {
                runCatching { sendPacket(A_CLSE, localId, pkt.arg0) }
                throw IllegalStateException("سرویس sync توسط ریکاوری/گوشی رد شد.")
            }
        }

        val syncIn = ArrayDeque<Byte>()
        val wrteLimit = min(remoteMaxData, SAFE_WRTE_MAX_DATA).coerceAtLeast(1024)

        fun sendSyncPayload(data: ByteArray) {
            var pos = 0
            while (pos < data.size) {
                if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
                val len = min(wrteLimit, data.size - pos)
                val part = if (pos == 0 && len == data.size) data else data.copyOfRange(pos, pos + len)
                sendPacket(A_WRTE, localId, remoteId, part)
                while (true) {
                    val ack = readPacket(30000, isCancelled)
                    if (ack.arg1 != localId) continue
                    if (ack.cmd == A_OKAY) break
                    if (ack.cmd == A_WRTE) {
                        for (b in ack.payload) syncIn.addLast(b)
                        sendPacket(A_OKAY, localId, remoteId)
                    } else if (ack.cmd == A_CLSE) {
                        throw IllegalStateException("کانال ADB Sync حین دریافت بسته شد.")
                    }
                }
                pos += len
            }
        }

        fun readSyncExact(count: Int, timeoutMs: Int = 30000): ByteArray {
            val out = ByteArray(count)
            var got = 0
            while (got < count && syncIn.isNotEmpty()) {
                out[got++] = syncIn.removeFirst()
            }
            while (got < count) {
                val pkt = readPacket(timeoutMs, isCancelled)
                if (pkt.arg1 != localId) continue
                when (pkt.cmd) {
                    A_WRTE -> {
                        for (b in pkt.payload) syncIn.addLast(b)
                        sendPacket(A_OKAY, localId, remoteId)
                        while (got < count && syncIn.isNotEmpty()) {
                            out[got++] = syncIn.removeFirst()
                        }
                    }
                    A_CLSE -> throw IllegalStateException("پایان غیرمنتظره کانال ADB Sync حین دریافت فایل.")
                }
            }
            return out
        }

        var receivedTotal = 0L
        try {
            val pathBytes = remotePath.toByteArray(Charsets.UTF_8)
            val recvReq = ByteBuffer.allocate(8 + pathBytes.size).order(ByteOrder.LITTLE_ENDIAN).apply {
                put("RECV".toByteArray(Charsets.US_ASCII))
                putInt(pathBytes.size)
                put(pathBytes)
            }.array()
            sendSyncPayload(recvReq)

            resolver.openOutputStream(destUri)?.buffered(256 * 1024)?.use { output ->
                while (true) {
                    if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
                    val chunkHdr = readSyncExact(8, timeoutMs = 45000)
                    val tag = String(chunkHdr, 0, 4, Charsets.US_ASCII)
                    val arg = ByteBuffer.wrap(chunkHdr, 4, 4).order(ByteOrder.LITTLE_ENDIAN).getInt()
                    when (tag) {
                        "DATA" -> {
                            val chunkSize = arg.coerceIn(0, 256 * 1024)
                            if (chunkSize > 0) {
                                val data = readSyncExact(chunkSize, timeoutMs = 45000)
                                output.write(data)
                                receivedTotal += chunkSize
                                val denom = maxOf(expectedSize, receivedTotal)
                                onProgress(receivedTotal, denom)
                            }
                        }
                        "DONE" -> {
                            output.flush()
                            break
                        }
                        "FAIL" -> {
                            val msg = if (arg > 0) String(readSyncExact(arg), Charsets.UTF_8) else "RECV FAIL"
                            throw IllegalStateException("خطای دریافت فایل از $remotePath: $msg")
                        }
                        else -> throw IllegalStateException("پاسخ نامعتبر ADB Sync RECV: $tag")
                    }
                }
            } ?: throw IllegalStateException("امکان باز کردن فایل مقصد روی حافظه گوشی میزبان وجود ندارد.")

            runCatching {
                sendSyncPayload(
                    byteArrayOf(
                        'Q'.code.toByte(), 'U'.code.toByte(), 'I'.code.toByte(), 'T'.code.toByte(),
                        0, 0, 0, 0
                    )
                )
            }
            onProgress(receivedTotal, maxOf(expectedSize, receivedTotal))
            onLog("دریافت فایل با موفقیت کامل شد ($receivedTotal بایت) ✅")
            return receivedTotal
        } finally {
            if (remoteId != 0) {
                runCatching { sendPacket(A_CLSE, localId, remoteId) }
            }
        }
    }

    private data class RecoveryPartitionTarget(
        val blockPath: String,
        val sizeBytes: Long,
        val useSu: Boolean,
        val stagingFile: String
    )

    private fun detectRecoveryBlockDevice(
        stagingFileName: String,
        onLog: (String) -> Unit
    ): RecoveryPartitionTarget {
        val probeScript = """
            UID=${'$'}(id -u 2>/dev/null || echo 2000)
            USE_SU=0
            if [ "${'$'}UID" != "0" ]; then
              if su -c 'id -u' 2>/dev/null | grep -qx '0'; then
                USE_SU=1
              else
                echo "NO_ROOT"
                exit 0
              fi
            fi
            run_cmd() {
              if [ "${'$'}USE_SU" = "1" ]; then
                su -c "${'$'}1"
              else
                sh -c "${'$'}1"
              fi
            }
            SLOT=${'$'}(getprop ro.boot.slot_suffix 2>/dev/null)
            PART=${'$'}(run_cmd "for p in /dev/block/bootdevice/by-name/recovery\${'$'}SLOT /dev/block/bootdevice/by-name/recovery /dev/block/bootdevice/by-name/RECOVERY\${'$'}SLOT /dev/block/bootdevice/by-name/RECOVERY /dev/block/by-name/recovery\${'$'}SLOT /dev/block/by-name/recovery /dev/block/by-name/RECOVERY\${'$'}SLOT /dev/block/by-name/RECOVERY /dev/block/platform/*/by-name/recovery\${'$'}SLOT /dev/block/platform/*/by-name/recovery /dev/block/platform/*/by-name/RECOVERY\${'$'}SLOT /dev/block/platform/*/by-name/RECOVERY /dev/block/platform/*/*/by-name/recovery\${'$'}SLOT /dev/block/platform/*/*/by-name/recovery /dev/block/platform/*/*/by-name/RECOVERY\${'$'}SLOT /dev/block/platform/*/*/by-name/RECOVERY; do if [ -e \"\${'$'}p\" ]; then echo \"\${'$'}p\"; break; fi; done" 2>/dev/null)
            if [ -z "${'$'}PART" ]; then
              PART=${'$'}(run_cmd "for f in /etc/twrp.fstab /etc/recovery.fstab /vendor/etc/recovery.fstab; do if [ -r \"\${'$'}f\" ]; then hit=\$(grep -E '(^|[ \t])/recovery([ \t]|$)' \"\${'$'}f\" 2>/dev/null | tr ' \t' '\n' | grep '^/dev/block/' | head -n 1); if [ -n \"\${'$'}hit\" ] && [ -e \"\${'$'}hit\" ]; then echo \"\${'$'}hit\"; break; fi; fi; done" 2>/dev/null)
            fi
            if [ -z "${'$'}PART" ]; then
              VBOOT=${'$'}(run_cmd "for p in /dev/block/bootdevice/by-name/vendor_boot\${'$'}SLOT /dev/block/by-name/vendor_boot\${'$'}SLOT /dev/block/platform/*/*/by-name/vendor_boot\${'$'}SLOT; do if [ -e \"\${'$'}p\" ]; then echo \"\${'$'}p\"; break; fi; done" 2>/dev/null)
              echo "NO_REC|${'$'}VBOOT"
              exit 0
            fi
            SIZE=${'$'}(run_cmd "blockdev --getsize64 '${'$'}PART' 2>/dev/null || wc -c < '${'$'}PART' 2>/dev/null || echo 0")
            STAGE=""
            if [ -d /sdcard ] && (mkdir -p /sdcard/OTG_Flash 2>/dev/null || [ -d /sdcard/OTG_Flash ]) && (touch "/sdcard/OTG_Flash/.wtest" 2>/dev/null && rm -f "/sdcard/OTG_Flash/.wtest" 2>/dev/null); then
              STAGE="/sdcard/OTG_Flash/$stagingFileName"
            elif [ -d /data/local/tmp ] && (touch "/data/local/tmp/.wtest" 2>/dev/null && rm -f "/data/local/tmp/.wtest" 2>/dev/null); then
              STAGE="/data/local/tmp/$stagingFileName"
            else
              STAGE="/tmp/$stagingFileName"
            fi
            echo "OK|${'$'}PART|${'$'}SIZE|${'$'}USE_SU|${'$'}STAGE"
        """.trimIndent().replace("\n", "; ")

        val out = shell(probeScript, timeoutMs = 15000).trim()
        val line = out.lineSequence().lastOrNull { it.isNotBlank() }.orEmpty()
        if (line == "NO_ROOT") {
            throw IllegalStateException(
                "دسترسی Root روی ADB برای خواندن/نوشتن مستقیم پارتیشن recovery وجود ندارد. " +
                    "گوشی مقصد را وارد ریکاوری کاستوم (TWRP / OrangeFox) کنید (یا روت Magisk/su داشته باشید)؛ برای بازگردانی می‌توانید از حالت Fastboot هم استفاده کنید."
            )
        }
        if (line.startsWith("NO_REC|")) {
            val vboot = line.substringAfter("NO_REC|", "").trim()
            val extra = if (vboot.isNotBlank()) " (این دستگاه از پارتیشن یکپارچه vendor_boot برای ریکاوری استفاده می‌کند؛ از بخش Fastboot مدیریت کنید)" else ""
            throw IllegalStateException("پارتیشن اختصاصی recovery روی گوشی مقصد پیدا نشد.$extra")
        }
        if (!line.startsWith("OK|")) {
            throw IllegalStateException("امکان شناسایی پارتیشن recovery وجود نداشت ($line).")
        }
        val parts = line.split("|")
        val blockPath = parts.getOrNull(1).orEmpty().trim()
        val sizeBytes = parts.getOrNull(2)?.trim()?.toLongOrNull() ?: 0L
        val useSu = parts.getOrNull(3)?.trim() == "1"
        val stage = parts.getOrNull(4).orEmpty().trim().ifBlank { "/tmp/$stagingFileName" }
        onLog("پارتیشن ریکاوری شناسایی شد: $blockPath (حجم=${if (sizeBytes > 0) "${sizeBytes / (1024 * 1024)} MB" else "نامشخص"} · su=$useSu) ✅")
        return RecoveryPartitionTarget(blockPath, sizeBytes, useSu, stage)
    }

    private fun validateRecoveryImageForRestore(
        resolver: ContentResolver,
        uri: Uri,
        fileName: String,
        onLog: (String) -> Unit
    ) {
        val header = ByteArray(512)
        val readCount = resolver.openInputStream(uri)?.use { it.read(header) } ?: -1
        if (readCount <= 0) {
            throw IllegalStateException("فایل ایمیج انتخاب‌شده ($fileName) قابل خواندن نیست یا خالی است.")
        }
        if (readCount >= 4 && header[0] == 0x50.toByte() && header[1] == 0x4B.toByte() &&
            header[2] == 0x03.toByte() && header[3] == 0x04.toByte()
        ) {
            throw IllegalStateException("فایل «$fileName» یک آرشیو ZIP است، نه فایل .img! برای بازگردانی ریکاوری باید فایل استخراج‌شده .img را انتخاب کنید.")
        }
        if ((readCount >= 4 && header[0] == 0x04.toByte() && header[1] == 0x22.toByte() &&
                header[2] == 0x4D.toByte() && header[3] == 0x18.toByte()) ||
            (readCount >= 2 && header[0] == 0x1F.toByte() && header[1] == 0x8B.toByte()) ||
            (readCount >= 263 && String(header, 257, 5, Charsets.US_ASCII) == "ustar")
        ) {
            throw IllegalStateException("فایل «$fileName» فشرده (LZ4 / GZIP / TAR) است! ابتدا فایل recovery.img را استخراج کنید.")
        }
        val kind = when {
            readCount >= 8 && String(header, 0, 8, Charsets.US_ASCII) == "ANDROID!" -> "Android Boot/Recovery Image (ANDROID!)"
            readCount >= 4 && String(header, 0, 4, Charsets.US_ASCII) == "AVB0" -> "Android Verified Boot Image (AVB0)"
            else -> "Raw Recovery Image (.img)"
        }
        onLog("بررسی فایل بازگردانی ($fileName): $kind ✅")
    }

    fun backupRecoveryToUri(
        resolver: ContentResolver,
        destUri: Uri,
        destName: String,
        onLog: (String) -> Unit,
        onProgress: (doneBytes: Long, totalBytes: Long) -> Unit,
        isCancelled: () -> Boolean = { false }
    ): Long {
        if (adbMode == "sideload") {
            throw IllegalStateException("در حالت ADB Sideload امکان بکاپ گرفتن نیست؛ ابتدا Sideload را لغو کنید.")
        }
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
        val target = detectRecoveryBlockDevice("otg_recovery_backup.img", onLog)
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")

        val ddRaw = "dd if=\"${target.blockPath}\" of=\"${target.stagingFile}\" bs=1048576 2>&1 && chmod 0644 \"${target.stagingFile}\" && wc -c < \"${target.stagingFile}\""
        val ddCmd = if (target.useSu) {
            "su -c '${ddRaw.replace("'", "'\\''")}'"
        } else {
            ddRaw
        }

        try {
            onLog("در حال خواندن و استخراج پارتیشن ریکاوری روی دستگاه مقصد...")
            val dumpOut = shell(ddCmd, timeoutMs = 120000).trim()
            if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
            val dumpedSize = dumpOut.lineSequence().lastOrNull { it.trim().all { ch -> ch.isDigit() } }?.trim()?.toLongOrNull()
                ?: target.sizeBytes
            if (dumpedSize <= 0L) {
                throw IllegalStateException("استخراج پارتیشن ریکاوری ناموفق بود: $dumpOut")
            }
            onLog("ایمیج موقت ریکاوری استخراج شد (${dumpedSize / (1024 * 1024)} MB) — شروع انتقال به گوشی میزبان ($destName)...")
            return pullToUri(
                resolver = resolver,
                remotePath = target.stagingFile,
                destUri = destUri,
                expectedSize = dumpedSize,
                onLog = onLog,
                onProgress = onProgress,
                isCancelled = isCancelled
            )
        } finally {
            val rmCmd = if (target.useSu) "su -c 'rm -f \"${target.stagingFile}\"'" else "rm -f \"${target.stagingFile}\""
            runCatching { shell(rmCmd, timeoutMs = 5000) }
        }
    }

    fun restoreRecoveryFromUri(
        resolver: ContentResolver,
        uri: Uri,
        fileName: String,
        fileSize: Long,
        onLog: (String) -> Unit,
        onProgress: (sent: Long, total: Long) -> Unit,
        isCancelled: () -> Boolean = { false }
    ): String {
        if (adbMode == "sideload") {
            throw IllegalStateException("در حالت ADB Sideload امکان فلش مستقیم پارتیشن .img نیست؛ Sideload را لغو کنید.")
        }
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
        validateRecoveryImageForRestore(resolver, uri, fileName, onLog)
        if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")

        val target = detectRecoveryBlockDevice("otg_recovery_restore.img", onLog)
        if (target.sizeBytes > 0L && fileSize > target.sizeBytes) {
            throw IllegalStateException(
                "حجم فایل «$fileName» (${fileSize} بایت) از ظرفیت پارتیشن recovery دستگاه (${target.sizeBytes} بایت) بزرگ‌تر است!"
            )
        }

        try {
            pushUri(resolver, uri, target.stagingFile, fileSize, onLog, onProgress, isCancelled = isCancelled)
            if (isCancelled()) throw CancellationException("عملیات توسط کاربر لغو شد.")
            onLog("در حال نوشتن $fileName روی پارتیشن ${target.blockPath}...")
            val writeRaw = "dd if=\"${target.stagingFile}\" of=\"${target.blockPath}\" bs=1048576 conv=fsync 2>&1 && sync"
            val writeCmd = if (target.useSu) {
                "su -c '${writeRaw.replace("'", "'\\''")}'"
            } else {
                writeRaw
            }
            val writeOut = shell(writeCmd, timeoutMs = 180000).trim()
            onLog("بازگردانی پارتیشن ریکاوری با موفقیت انجام شد ✅\n${writeOut.take(200)}")
            return writeOut
        } finally {
            val rmCmd = if (target.useSu) "su -c 'rm -f \"${target.stagingFile}\"'" else "rm -f \"${target.stagingFile}\""
            runCatching { shell(rmCmd, timeoutMs = 5000) }
        }
    }
}
