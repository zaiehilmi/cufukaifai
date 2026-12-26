package com.zaie.cufukaifai.util

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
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

data class VersiAplikasi(
    val nama: String,
    val kod: Long,
)

data class KemaskiniTersedia(
    val tag: String,
    val versiNama: String,
    val versiKod: Int?,
    val nota: String,
    val apkUrl: String,
) {
    val labelVersi: String
        get() = AppUpdateChecker.formatLabelVersi(tag)
}

sealed interface ItemNotaKemaskini {
    data class Tajuk(val teks: String) : ItemNotaKemaskini
    data class Butiran(val teks: String) : ItemNotaKemaskini
}

data class NotaKemaskini(
    val item: List<ItemNotaKemaskini>,
    val pautanChangelog: String? = null,
    val julatVersi: String? = null,
)

sealed interface HasilSemakanKemaskini {
    data class Tersedia(val kemaskini: KemaskiniTersedia) : HasilSemakanKemaskini
    data object Terkini : HasilSemakanKemaskini
    data object Ralat : HasilSemakanKemaskini
}

object AppUpdateChecker {

    const val REPO_URL = "https://github.com/zaiehilmi/cufukaifai"
    const val RELEASES_URL = "https://github.com/zaiehilmi/cufukaifai/releases"
    private const val LATEST_RELEASE_URL =
        "https://api.github.com/repos/zaiehilmi/cufukaifai/releases/latest"
    private const val CACHE_DIR_NAME = "kemaskini"
    private const val APK_FILE_NAME = "cufukaifai-update.apk"
    private const val APK_PART_FILE_NAME = "cufukaifai-update.apk.part"
    private val TAG_REGEX = Regex("""^v?([0-9]+(?:\.[0-9]+)*)(?:\(([0-9]+)\))?$""")
    private val FULL_CHANGELOG_REGEX =
        Regex("""^\*{0,2}(?:Full Changelog|Log Perubahan Penuh)\*{0,2}\s*:\s*(https?://\S+)$""", RegexOption.IGNORE_CASE)
    private val COMPARE_RANGE_REGEX = Regex("""/compare/([^/\s]+)\.\.\.([^/\s]+)""")
    private val MARKDOWN_HEADING_REGEX = Regex("""^#{1,6}\s+""")
    private val MARKDOWN_BULLET_REGEX = Regex("""^[-*]\s+""")
    private val MARKDOWN_BOLD_REGEX = Regex("""\*\*(.+?)\*\*|__(.+?)__""")

    fun dapatkanVersiSemasa(context: Context): VersiAplikasi {
        val packageInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(0),
        )
        return VersiAplikasi(
            nama = packageInfo.versionName ?: "0.0.0",
            kod = packageInfo.longVersionCode,
        )
    }

    suspend fun semakKemaskini(context: Context): HasilSemakanKemaskini = withContext(Dispatchers.IO) {
        try {
            val semasa = dapatkanVersiSemasa(context)

            val conn = (URL(LATEST_RELEASE_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            if (conn.responseCode !in 200..299) return@withContext HasilSemakanKemaskini.Ralat

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").trim()
            if (tag.isBlank() || !isVersiLebihBaru(tag, semasa.nama, semasa.kod)) {
                return@withContext HasilSemakanKemaskini.Terkini
            }

            val assets = json.optJSONArray("assets") ?: return@withContext HasilSemakanKemaskini.Terkini
            var apkUrl: String? = null
            for (i in 0 until assets.length()) {
                val asset = assets.getJSONObject(i)
                val name = asset.optString("name")
                if (name.endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url")
                    break
                }
            }
            if (apkUrl.isNullOrBlank()) return@withContext HasilSemakanKemaskini.Terkini

            val parsed = parseTag(tag)
            HasilSemakanKemaskini.Tersedia(
                KemaskiniTersedia(
                    tag = tag,
                    versiNama = parsed?.first ?: tag,
                    versiKod = parsed?.second,
                    nota = json.optString("body").trim(),
                    apkUrl = apkUrl,
                )
            )
        } catch (_: Exception) {
            HasilSemakanKemaskini.Ralat
        }
    }

    suspend fun muatTurunApk(
        context: Context,
        apkUrl: String,
        onProgress: (Float?) -> Unit = {},
    ): File? = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, CACHE_DIR_NAME)
        val partFile = File(dir, APK_PART_FILE_NAME)
        val outputFile = File(dir, APK_FILE_NAME)
        try {
            dir.mkdirs()
            dir.listFiles()?.forEach { it.delete() }

            val conn = (URL(apkUrl).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = true
            }
            if (conn.responseCode !in 200..299) {
                partFile.delete()
                if (dir.listFiles().isNullOrEmpty()) dir.delete()
                return@withContext null
            }

            val totalBytes = conn.contentLengthLong
            conn.inputStream.use { input ->
                FileOutputStream(partFile).use { output ->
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

            if (outputFile.exists()) outputFile.delete()
            if (!partFile.renameTo(outputFile)) {
                partFile.copyTo(outputFile, overwrite = true)
                partFile.delete()
            }
            outputFile
        } catch (_: Exception) {
            partFile.delete()
            if (dir.listFiles().isNullOrEmpty()) dir.delete()
            null
        }
    }

    suspend fun bersihkanCacheKemaskiniJikaPerlu(context: Context) = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, CACHE_DIR_NAME)
        if (!dir.exists()) return@withContext

        val semasa = dapatkanVersiSemasa(context)
        bersihkanFailCache(dir) { file ->
            val archiveInfo = context.packageManager.getPackageArchiveInfo(
                file.absolutePath,
                PackageManager.PackageInfoFlags.of(0),
            ) ?: return@bersihkanFailCache false
            isVersiLebihBaru(
                baruNama = archiveInfo.versionName ?: "0.0.0",
                baruKod = archiveInfo.longVersionCode,
                semasaNama = semasa.nama,
                semasaKod = semasa.kod,
            )
        }
    }

    suspend fun bersihkanSemuaCacheKemaskini(context: Context) = withContext(Dispatchers.IO) {
        File(context.cacheDir, CACHE_DIR_NAME).deleteRecursively()
    }

    internal fun bersihkanFailCache(dir: File, isApkLebihBaru: (File) -> Boolean) {
        if (!dir.exists()) return
        dir.listFiles()?.forEach { file ->
            val kekalkan = file.isFile &&
                file.name.endsWith(".apk", ignoreCase = true) &&
                isApkLebihBaru(file)
            if (!kekalkan) {
                file.deleteRecursively()
            }
        }
        if (dir.listFiles().isNullOrEmpty()) {
            dir.delete()
        }
    }

    fun pasangApk(context: Context, failApk: File): Boolean {
        if (!context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return false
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
        return true
    }

    fun parseNotaKemaskini(nota: String): NotaKemaskini {
        val item = mutableListOf<ItemNotaKemaskini>()
        var pautanChangelog: String? = null
        var julatVersi: String? = null

        nota.lines().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty()) return@forEach

            val changelogMatch = FULL_CHANGELOG_REGEX.matchEntire(trimmed)
            if (changelogMatch != null) {
                val url = changelogMatch.groupValues[1]
                pautanChangelog = url
                julatVersi = COMPARE_RANGE_REGEX.find(url)?.let {
                    "${formatLabelVersi(it.groupValues[1])} → ${formatLabelVersi(it.groupValues[2])}"
                }
                return@forEach
            }

            if (MARKDOWN_HEADING_REGEX.containsMatchIn(trimmed)) {
                val tajuk = trimmed
                    .replace(MARKDOWN_HEADING_REGEX, "")
                    .replace(MARKDOWN_BOLD_REGEX) { match ->
                        match.groupValues[1].ifEmpty { match.groupValues[2] }
                    }
                    .trim()
                if (tajuk.isNotEmpty()) {
                    item.add(ItemNotaKemaskini.Tajuk(tajuk))
                }
                return@forEach
            }

            val butiran = trimmed
                .replace(MARKDOWN_BULLET_REGEX, "• ")
                .replace(MARKDOWN_BOLD_REGEX) { match ->
                    match.groupValues[1].ifEmpty { match.groupValues[2] }
                }
                .trim()

            if (butiran.isNotEmpty()) {
                item.add(ItemNotaKemaskini.Butiran(butiran))
            }
        }

        return NotaKemaskini(
            item = item,
            pautanChangelog = pautanChangelog,
            julatVersi = julatVersi,
        )
    }

    fun formatLabelVersi(tag: String): String {
        val [versiNama, _] = parseTag(tag) ?: return tag.trim()
        return "v$versiNama"
    }

    internal fun parseTag(tag: String): Pair<String, Int?>? {
        val match = TAG_REGEX.matchEntire(tag.trim()) ?: return null
        return match.groupValues[1] to match.groupValues[2].toIntOrNull()
    }

    internal fun isVersiLebihBaru(
        baruNama: String,
        baruKod: Long?,
        semasaNama: String,
        semasaKod: Long,
    ): Boolean {
        val baruParts = baruNama.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val semasaParts = semasaNama.trim().removePrefix("v").split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(baruParts.size, semasaParts.size)
        for (i in 0 until maxLen) {
            val b = baruParts.getOrElse(i) { 0 }
            val s = semasaParts.getOrElse(i) { 0 }
            if (b != s) return b > s
        }
        return baruKod != null && baruKod > semasaKod
    }

    internal fun isVersiLebihBaru(tag: String, semasaNama: String, semasaKod: Long): Boolean {
        val [baruNama, baruKod] = parseTag(tag) ?: return false
        return isVersiLebihBaru(baruNama, baruKod?.toLong(), semasaNama, semasaKod)
    }
}
