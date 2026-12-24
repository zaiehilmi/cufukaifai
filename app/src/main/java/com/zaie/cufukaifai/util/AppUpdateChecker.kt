package com.zaie.cufukaifai.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class KemaskiniTersedia(
    val tag: String,
    val versiNama: String,
    val versiKod: Int?,
    val nota: String,
    val apkUrl: String,
)

object AppUpdateChecker {

    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/zaiehilmi/cufukaifai/releases/latest"
    private val TAG_REGEX = Regex("""^v?([0-9]+(?:\.[0-9]+)*)(?:\(([0-9]+)\))?$""")

    suspend fun semakKemaskini(context: Context): KemaskiniTersedia? = withContext(Dispatchers.IO) {
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            val semasaNama = packageInfo.versionName ?: "0.0.0"
            val semasaKod = packageInfo.longVersionCode

            val conn = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            if (conn.responseCode !in 200..299) return@withContext null

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").trim()
            if (tag.isBlank() || !isVersiLebihBaru(tag, semasaNama, semasaKod)) {
                return@withContext null
            }

            val assets = json.optJSONArray("assets") ?: return@withContext null
            var apkUrl: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url")
                    break
                }
            }
            if (apkUrl.isNullOrBlank()) return@withContext null

            val parsed = parseTag(tag)
            KemaskiniTersedia(
                tag = tag,
                versiNama = parsed?.first ?: tag,
                versiKod = parsed?.second,
                nota = json.optString("body").trim(),
                apkUrl = apkUrl,
            )
        } catch (_: Exception) {
            null
        }
    }

    suspend fun muatTurunApk(
        context: Context,
        apkUrl: String,
        onProgress: (Float?) -> Unit = {},
    ): File? = withContext(Dispatchers.IO) {
        try {
            val dir = File(context.cacheDir, "kemaskini").apply { mkdirs() }
            val outputFile = File(dir, "cufukaifai-update.apk")

            val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
            }
            if (conn.responseCode !in 200..299) return@withContext null

            val totalBytes = conn.contentLengthLong
            conn.inputStream.use { input ->
                FileOutputStream(outputFile).use { output ->
                    val buffer = ByteArray(8192)
                    var readTotal = 0L
                    var read: Int
                    while (input.read(buffer).also { read = it } != -1) {
                        output.write(buffer, 0, read)
                        readTotal += read
                        if (totalBytes > 0L) {
                            onProgress((readTotal.toFloat() / totalBytes).coerceIn(0f, 1f))
                        }
                    }
                }
            }
            outputFile
        } catch (_: Exception) {
            null
        }
    }

    fun pasangApk(context: Context, failApk: File) {
        if (!context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return
        }

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            failApk,
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }

    internal fun parseTag(tag: String): Pair<String, Int?>? {
        val match = TAG_REGEX.matchEntire(tag.trim()) ?: return null
        return match.groupValues[1] to match.groupValues[2].toIntOrNull()
    }

    internal fun isVersiLebihBaru(tag: String, semasaNama: String, semasaKod: Long): Boolean {
        val (baruNama, baruKod) = parseTag(tag) ?: return false
        val baruParts = baruNama.split(".").map { it.toIntOrNull() ?: 0 }
        val semasaParts = semasaNama.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(baruParts.size, semasaParts.size)
        for (i in 0 until maxLen) {
            val b = baruParts.getOrElse(i) { 0 }
            val s = semasaParts.getOrElse(i) { 0 }
            if (b != s) return b > s
        }
        return baruKod != null && baruKod.toLong() > semasaKod
    }
}
