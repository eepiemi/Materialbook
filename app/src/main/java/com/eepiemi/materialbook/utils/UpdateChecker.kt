package com.eepiemi.materialbook.utils

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.request.get
import io.ktor.client.request.prepareGet
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.utils.io.jvm.javaio.copyTo
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

const val REPO = "eepiemi/Materialbook"
private const val RELEASES = "https://api.github.com/repos/$REPO/releases?per_page=50"
private const val DAY_MILLIS = 24 * 60 * 60 * 1000L

data class Release(
    val version: String,
    val pageUrl: String,
    val apkUrl: String?,
    val notes: String,
    val releasedAt: Long
) {
    fun isOldEnough(delayDays: Int): Boolean =
        delayDays <= 0 || System.currentTimeMillis() - releasedAt >= delayDays * DAY_MILLIS
}

private fun parseTime(value: String): Long? = runCatching {
    SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .parse(value)?.time
}.getOrNull()

private fun toRelease(release: JSONObject): Release {
    val assets = release.optJSONArray("assets")
    val apk = (0 until (assets?.length() ?: 0))
        .map { assets!!.getJSONObject(it) }
        .firstOrNull { it.getString("browser_download_url").endsWith(".apk") }
    val published = parseTime(release.optString("published_at"))
    val uploaded = apk?.let { parseTime(it.optString("updated_at")) }
    val releasedAt = if (published == null || (apk != null && uploaded == null)) Long.MAX_VALUE
    else maxOf(published, uploaded ?: published)
    return Release(
        version = release.getString("tag_name").removePrefix("v"),
        pageUrl = release.getString("html_url"),
        apkUrl = apk?.getString("browser_download_url"),
        notes = if (release.isNull("body")) "" else release.getString("body").trim(),
        releasedAt = releasedAt
    )
}

fun parseRelease(json: String): Release = toRelease(JSONObject(json))

suspend fun fetchReleases(): Result<List<Release>> = try {
    withContext(Dispatchers.IO) {
        HttpClient(OkHttp).use { client ->
            val response = client.get(RELEASES)
            check(response.status.isSuccess()) { "GitHub answered ${response.status}" }
            val array = JSONArray(response.bodyAsText())
            val releases = (0 until array.length())
                .map { array.getJSONObject(it) }
                .filterNot { it.optBoolean("draft") || it.optBoolean("prerelease") }
                .map(::toRelease)
                .sortedWith { a, b ->
                    when {
                        isNewer(a.version, b.version) -> -1
                        isNewer(b.version, a.version) -> 1
                        else -> 0
                    }
                }
            check(releases.isNotEmpty()) { "No releases found" }
            Result.success(releases)
        }
    }
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}

fun isNewer(remote: String, local: String): Boolean {
    fun parts(version: String) = version.substringBefore('-').split(".").map { it.toIntOrNull() ?: 0 }
    val r = parts(remote)
    val l = parts(local)
    for (i in 0 until maxOf(r.size, l.size)) {
        val a = r.getOrElse(i) { 0 }
        val b = l.getOrElse(i) { 0 }
        if (a != b) return a > b
    }
    return false
}

suspend fun downloadAndInstall(context: Context, apkUrl: String): Boolean = try {
    val file = File(context.cacheDir, "updates/update.apk")
    withContext(Dispatchers.IO) {
        file.parentFile?.mkdirs()
        HttpClient(OkHttp).use { client ->
            client.prepareGet(apkUrl).execute { response ->
                check(response.status.isSuccess())
                file.outputStream().use { response.bodyAsChannel().copyTo(it) }
            }
        }
    }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    context.startActivity(
        Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    )
    true
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    false
}