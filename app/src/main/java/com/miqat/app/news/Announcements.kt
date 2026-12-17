package com.miqat.app.news

import com.miqat.app.data.CacheDao
import com.miqat.app.data.CacheEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.time.Instant
import java.time.LocalDate

/**
 * An official announcement (start of Ramadan, Eid, ...) from a country's religious authority.
 * An entry is only accepted if it names its source and carries an https link to it.
 */
data class Announcement(
    val id: String,
    val countryCode: String,
    val country: String,
    val authority: String,
    val event: String,
    val title: String,
    val date: LocalDate,
    val announcedAt: String,
    val note: String,
    val sourceName: String,
    val sourceUrl: String
) {
    /** True for the first [hours] hours after it was announced (or when the time is not readable). */
    fun isRecent(nowMs: Long, hours: Long = 48): Boolean {
        val t = runCatching { Instant.parse(announcedAt).toEpochMilli() }.getOrNull() ?: return true
        return nowMs - t in 0..(hours * 3_600_000L)
    }
}

data class ParsedFeed(val updated: String?, val items: List<Announcement>)

object NewsParser {
    private fun str(o: JSONObject, k: String): String = if (o.isNull(k)) "" else o.optString(k, "").trim()

    private fun titleFor(event: String): String = when (event) {
        "RAMADAN_START" -> "First day of Ramadan"
        "EID_AL_FITR" -> "Eid al-Fitr"
        "EID_AL_ADHA" -> "Eid al-Adha"
        "ISLAMIC_NEW_YEAR" -> "Islamic New Year"
        else -> "Official announcement"
    }

    /** Reads the feed. Entries missing an id, country, valid date, source name or https source link are dropped. */
    fun parse(json: String): ParsedFeed {
        val root = JSONObject(json)
        val arr = root.optJSONArray("items") ?: JSONArray()
        val out = ArrayList<Announcement>()
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val id = str(o, "id")
            val country = str(o, "countryName")
            val sourceName = str(o, "sourceName")
            val sourceUrl = str(o, "sourceUrl")
            val date = runCatching { LocalDate.parse(str(o, "date")) }.getOrNull()
            if (id.isEmpty() || country.isEmpty() || sourceName.isEmpty() || !sourceUrl.startsWith("https://") || date == null) continue
            val event = str(o, "event").uppercase().ifEmpty { "OTHER" }
            out.add(
                Announcement(
                    id = id, countryCode = str(o, "country").uppercase(), country = country,
                    authority = str(o, "authority"), event = event,
                    title = str(o, "title").ifEmpty { titleFor(event) },
                    date = date, announcedAt = str(o, "announcedAt"), note = str(o, "note"),
                    sourceName = sourceName, sourceUrl = sourceUrl
                )
            )
        }
        val sorted = out.distinctBy { it.id }.sortedByDescending { it.announcedAt }
        return ParsedFeed(str(root, "updated").ifEmpty { null }, sorted)
    }
}

class NewsResult(val items: List<Announcement>, val feedUpdated: String?, val fetchedAt: Long, val stale: Boolean)

/** Downloads the announcements file kept in the project's GitHub repo and caches it for offline use. */
class NewsRepository(private val dao: CacheDao, private val http: OkHttpClient) {

    suspend fun load(force: Boolean = false): NewsResult? = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val cached = dao.get(KEY)
        if (!force && cached != null && now - cached.fetchedAt < FRESH_MS) {
            runCatching { NewsParser.parse(cached.json) }.getOrNull()?.let {
                return@withContext NewsResult(it.items, it.updated, cached.fetchedAt, false)
            }
        }
        try {
            val body = fetch()
            val parsed = NewsParser.parse(body) // throws on broken JSON, so a bad edit never replaces good data
            dao.put(CacheEntry(KEY, body, now))
            NewsResult(parsed.items, parsed.updated, now, false)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val old = cached?.let { c -> runCatching { NewsParser.parse(c.json) }.getOrNull()?.let { Pair(c, it) } }
            if (old != null) NewsResult(old.second.items, old.second.updated, old.first.fetchedAt, true) else null
        }
    }

    private fun fetch(): String {
        // A per-minute parameter keeps GitHub's cache from serving an older copy for long.
        val url = "$FEED_URL?t=${System.currentTimeMillis() / 60_000}"
        val req = Request.Builder().url(url).header("Cache-Control", "no-cache").build()
        http.newCall(req).execute().use { r ->
            if (!r.isSuccessful) throw IOException("News HTTP ${r.code}")
            return r.body?.string() ?: throw IOException("Empty response")
        }
    }

    companion object {
        /** The announcements.json file in the root of the GitHub repo (change if the repo or branch is renamed). */
        const val FEED_URL = "https://raw.githubusercontent.com/Eroseif/MIQAT/main/announcements.json"
        const val KEY = "news:feed"
        const val FRESH_MS = 45_000L
    }
}
