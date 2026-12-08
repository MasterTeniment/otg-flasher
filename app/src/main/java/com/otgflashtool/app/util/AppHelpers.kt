package com.otgflashtool.app.util

import android.content.ContentResolver
import android.net.Uri
import android.os.Build
import android.provider.DocumentsContract
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

data class UpdateCheckResult(
    val currentVersion: String,
    val latestTag: String,
    val releaseUrl: String,
    val isUpdateAvailable: Boolean,
    val releaseNotes: String = ""
)

object UpdateChecker {
    private const val LATEST_RELEASE_API = "https://api.github.com/repos/MasterTeniment/otg-flasher/releases/latest"
    const val RELEASES_PAGE_URL = "https://github.com/MasterTeniment/otg-flasher/releases"

    fun checkLatestRelease(currentVersion: String): UpdateCheckResult {
        val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 6000
            readTimeout = 6000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "OTGFlashTool/${currentVersion.removePrefix("v")}")
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", currentVersion)
            val htmlUrl = json.optString("html_url", RELEASES_PAGE_URL)
            val notes = json.optString("body", "").take(500)
            return UpdateCheckResult(
                currentVersion = currentVersion,
                latestTag = tag,
                releaseUrl = htmlUrl,
                isUpdateAvailable = isNewerVersion(tag, currentVersion),
                releaseNotes = notes
            )
        } finally {
            conn.disconnect()
        }
    }

    fun isNewerVersion(remoteTag: String, localTag: String): Boolean {
        val r = parseSemver(remoteTag)
        val l = parseSemver(localTag)
        val maxLen = maxOf(r.size, l.size)
        for (i in 0 until maxLen) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv > lv) return true
            if (rv < lv) return false
        }
        return false
    }

    private fun parseSemver(tag: String): List<Int> {
        return tag.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .split('.')
            .map { it.toIntOrNull() ?: 0 }
    }
}

data class SafTreeFileEntry(
    val uri: Uri,
    val name: String,
    val relativePath: String,
    val size: Long,
    val detectedSlot: String?, // BL, AP, CP, CSC, UMS, PIT, ZIP, IMG, APK, or null
    val isHomeCsc: Boolean = false
)

object SafTreeBrowser {
    private val ALLOWED_EXTENSIONS = listOf(
        ".tar.md5", ".tar", ".md5", ".lz4", ".pit", ".zip", ".apk", ".img", ".bin"
    )

    fun listFirmwareFiles(
        resolver: ContentResolver,
        treeUri: Uri,
        maxDepth: Int = 4,
        maxResults: Int = 250
    ): List<SafTreeFileEntry> {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.LOLLIPOP) return emptyList()
        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val results = mutableListOf<SafTreeFileEntry>()
        val skippedDirs = setOf(
            "android", "lost.dir", "system volume information", "\$recycle.bin", "trash"
        )

        fun resolveFallbackSize(docUri: Uri, reportedSize: Long): Long {
            if (reportedSize > 0L) return reportedSize
            val afdLen = runCatching {
                resolver.openAssetFileDescriptor(docUri, "r")?.use { it.length } ?: 0L
            }.getOrDefault(0L)
            if (afdLen > 0L) return afdLen
            return runCatching {
                resolver.openFileDescriptor(docUri, "r")?.use { it.statSize } ?: 0L
            }.getOrDefault(0L)
        }

        fun walk(parentDocId: String, prefix: String, depth: Int) {
            if (depth > maxDepth || results.size >= maxResults) return
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_SIZE
            )
            runCatching {
                resolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                    val subDirs = mutableListOf<Pair<String, String>>()

                    while (cursor.moveToNext() && results.size < maxResults) {
                        val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                        val name = if (nameIdx >= 0) cursor.getString(nameIdx) ?: continue else continue
                        if (name.startsWith(".")) continue
                        val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) ?: "" else ""
                        val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L

                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            if (depth < maxDepth && name.lowercase(Locale.US) !in skippedDirs) {
                                val nextPrefix = if (prefix.isEmpty()) name else "$prefix/$name"
                                subDirs.add(docId to nextPrefix)
                            }
                        } else {
                            val lower = name.lowercase(Locale.US)
                            if (ALLOWED_EXTENSIONS.any { lower.endsWith(it) }) {
                                val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                                val relPath = if (prefix.isEmpty()) name else "$prefix/$name"
                                val finalSize = resolveFallbackSize(docUri, size)
                                results.add(
                                    SafTreeFileEntry(
                                        uri = docUri,
                                        name = name,
                                        relativePath = relPath,
                                        size = maxOf(0L, finalSize),
                                        detectedSlot = detectSlotHint(name),
                                        isHomeCsc = lower.startsWith("home_csc")
                                    )
                                )
                            }
                        }
                    }

                    for ((subId, subPrefix) in subDirs) {
                        if (results.size >= maxResults) break
                        walk(subId, subPrefix, depth + 1)
                    }
                }
            }
        }

        walk(rootDocId, "", 0)
        return results.sortedWith(compareBy({ slotSortOrder(it.detectedSlot) }, { it.relativePath.lowercase(Locale.US) }))
    }

    fun detectSlotHint(fileName: String): String? {
        val upper = fileName.uppercase(Locale.US)
        return when {
            upper.endsWith(".PIT") -> "PIT"
            upper.endsWith(".ZIP") -> "ZIP"
            upper.endsWith(".APK") -> "APK"
            upper.endsWith(".IMG") -> "IMG"
            upper.endsWith(".TAR") || upper.endsWith(".TAR.MD5") || upper.endsWith(".MD5") || upper.endsWith(".LZ4") -> when {
                upper.startsWith("BL_") || upper.startsWith("BL-") -> "BL"
                upper.startsWith("AP_") || upper.startsWith("AP-") -> "AP"
                upper.startsWith("CP_") || upper.startsWith("CP-") || upper.startsWith("MODEM_") -> "CP"
                upper.startsWith("HOME_CSC_") || upper.startsWith("CSC_") || upper.startsWith("CSC-") -> "CSC"
                upper.startsWith("USERDATA_") || upper.startsWith("UMS_") -> "UMS"
                else -> "AP"
            }
            else -> null
        }
    }

    private fun slotSortOrder(slot: String?): Int = when (slot) {
        "BL" -> 0
        "AP" -> 1
        "CP" -> 2
        "CSC" -> 3
        "UMS" -> 4
        "PIT" -> 5
        "ZIP" -> 6
        "APK" -> 7
        "IMG" -> 8
        else -> 9
    }
}

object BugReportBuilder {
    fun buildReport(
        appVersion: String,
        hasUsbHost: Boolean,
        attachedSummary: List<String>,
        userNote: String,
        logs: List<String>,
        lastCrashTrace: String = ""
    ): String {
        val recentLogs = logs.take(90).joinToString("\n").ifBlank { "(No logs recorded)" }
        val devicesText = if (attachedSummary.isEmpty()) "None" else attachedSummary.joinToString("\n  - ", prefix = "\n  - ")
        val noteClean = userNote.trim().ifBlank { "(No extra note provided)" }

        return buildString {
            appendLine("=== OTG FlashTool Diagnostic & Bug Report ===")
            appendLine("App Version: $appVersion")
            appendLine("Host Device: ${Build.MANUFACTURER} ${Build.MODEL} (${Build.DEVICE})")
            appendLine("Android OS: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("USB Host Supported: $hasUsbHost")
            appendLine("Attached USB Devices: $devicesText")
            if (lastCrashTrace.isNotBlank()) {
                appendLine()
                appendLine("--- Last Captured Crash Stacktrace ---")
                appendLine(lastCrashTrace.take(6000))
            }
            appendLine()
            appendLine("--- User Description ---")
            appendLine(noteClean)
            appendLine()
            appendLine("--- Recent USB / Protocol Logs ---")
            appendLine(recentLogs)
        }
    }
}
