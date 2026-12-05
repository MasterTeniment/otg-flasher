package com.otgflashtool.app.util

import android.os.Build
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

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

object BugReportBuilder {
    fun buildReport(
        appVersion: String,
        hasUsbHost: Boolean,
        attachedSummary: List<String>,
        userNote: String,
        logs: List<String>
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
            appendLine()
            appendLine("--- User Description ---")
            appendLine(noteClean)
            appendLine()
            appendLine("--- Recent USB / Protocol Logs ---")
            appendLine(recentLogs)
        }
    }
}
