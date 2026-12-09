package com.pointradio.app.data

import com.pointradio.app.model.NowPlayingData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

object MetadataClient {

    suspend fun fetchNowPlaying(
        urlString: String,
        fallbackStationName: String,
        streamUrl: String
    ): NowPlayingData = withContext(Dispatchers.IO) {
        val trimmed = urlString.trim()
        if (trimmed.isEmpty()) {
            return@withContext NowPlayingData(
                title = fallbackStationName,
                artist = "Live Broadcast"
            )
        }

        val sep = if (trimmed.contains("?")) "&" else "?"
        val requestUrl = "$trimmed${sep}t=${System.currentTimeMillis()}"
        val connection = (URL(requestUrl).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("Cache-Control", "no-cache")
            setRequestProperty("User-Agent", "PointRadioAndroid/1.0")
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            val raw = connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val unwrapped = unwrapJsonp(raw)
            parsePayload(unwrapped, fallbackStationName, streamUrl)
        } finally {
            connection.disconnect()
        }
    }

    private fun unwrapJsonp(rawText: String): String {
        val cleaned = rawText.removePrefix("\uFEFF").trim()
        val regex = Regex("^[a-zA-Z_$][a-zA-Z0-9_$.]*\\s*\\(\\s*([\\s\\S]*)\\s*\\)\\s*;?$")
        val match = regex.find(cleaned)
        return match?.groupValues?.getOrNull(1)?.trim() ?: cleaned
    }

    private fun parsePayload(
        raw: String,
        fallbackStationName: String,
        streamUrl: String
    ): NowPlayingData {
        if (!raw.startsWith("{") && !raw.startsWith("[")) {
            val bodyRegex = Regex("<body[^>]*>([\\s\\S]*?)</body>", RegexOption.IGNORE_CASE)
            val csvText = (bodyRegex.find(raw)?.groupValues?.getOrNull(1) ?: raw).trim()
            val parts = csvText.split(",")
            if (parts.size >= 7) {
                val listeners = parts[0].trim().toIntOrNull()
                val song = parts.drop(6).joinToString(",").trim()
                val (artist, title) = splitArtistTitle(song)
                return NowPlayingData(
                    title = title.ifEmpty { fallbackStationName },
                    artist = artist.ifEmpty { "Live Broadcast" },
                    listeners = listeners
                )
            }
            val (artist, title) = splitArtistTitle(csvText)
            return NowPlayingData(
                title = title.ifEmpty { fallbackStationName },
                artist = artist.ifEmpty { "Live Broadcast" }
            )
        }

        val json = JSONObject(raw)

        // 1. Centova Cast RPC (/rpc/.../streaminfo.get)
        if (json.optString("type") == "result" && json.has("data")) {
            val arr = json.optJSONArray("data") ?: JSONArray()
            if (arr.length() > 0) {
                val mount = extractMountName(streamUrl)
                var chosen = arr.optJSONObject(0) ?: JSONObject()
                if (mount != null && arr.length() > 1) {
                    for (i in 0 until arr.length()) {
                        val entry = arr.optJSONObject(i) ?: continue
                        val mp = (entry.optString("mountpoint") + " " + entry.optString("tuneinurl")).lowercase()
                        if (mp.contains("/$mount")) {
                            chosen = entry
                            break
                        }
                    }
                }
                val track = chosen.optJSONObject("track") ?: JSONObject()
                val fallbackSong = chosen.optString("song").ifEmpty { chosen.optString("rawmeta") }
                val (fbArtist, fbTitle) = splitArtistTitle(fallbackSong)

                val title = track.optString("title").ifEmpty { fbTitle }.ifEmpty { chosen.optString("title") }.ifEmpty { fallbackStationName }
                val artist = track.optString("artist").ifEmpty { fbArtist }.ifEmpty { "Live Broadcast" }
                val rawArt = listOf(
                    track.optString("imageurl"),
                    track.optString("artwork"),
                    track.optString("cover"),
                    track.optString("image"),
                    chosen.optString("imageurl"),
                    chosen.optString("artwork"),
                    chosen.optString("cover")
                ).firstOrNull { it.isNotBlank() }.orEmpty()

                val listeners = chosen.optInt("listeners", -1).takeIf { it >= 0 }
                    ?: chosen.optInt("listenertotal", -1).takeIf { it >= 0 }

                return NowPlayingData(
                    title = title,
                    artist = artist,
                    artUrl = normalizeArtUrl(rawArt, streamUrl),
                    stationTitle = chosen.optString("title").ifEmpty { null },
                    listeners = listeners
                )
            }
        }

        // 2. Icecast (/status-json.xsl)
        if (json.has("icestats")) {
            val icestats = json.optJSONObject("icestats") ?: JSONObject()
            val rawSource = icestats.opt("source")
            val sources = mutableListOf<JSONObject>()
            when (rawSource) {
                is JSONArray -> {
                    for (i in 0 until rawSource.length()) {
                        rawSource.optJSONObject(i)?.let { sources.add(it) }
                    }
                }
                is JSONObject -> sources.add(rawSource)
            }

            val mount = extractMountName(streamUrl)
            val activeSources = sources.filter {
                it.optString("title").isNotBlank() || it.optString("yp_currently_playing").isNotBlank()
            }
            val matched = pickIcecastSource(activeSources.ifEmpty { sources }, mount)
            val rawTitle = matched.optString("title").ifEmpty { matched.optString("yp_currently_playing") }
            val explicitArtist = matched.optString("artist")
            val (artist, title) = if (explicitArtist.isNotBlank()) {
                explicitArtist to rawTitle.ifEmpty { fallbackStationName }
            } else {
                splitArtistTitle(rawTitle)
            }

            val rawArt = listOf(
                matched.optString("art"),
                matched.optString("artwork"),
                matched.optString("cover"),
                matched.optString("imageurl"),
                matched.optString("image")
            ).firstOrNull { it.isNotBlank() }.orEmpty()

            val totalListeners = computeIcecastListeners(sources, matched, mount)

            return NowPlayingData(
                title = title.ifEmpty { matched.optString("server_name") }.ifEmpty { fallbackStationName },
                artist = artist.ifEmpty { matched.optString("server_description") }.ifEmpty { "Live Broadcast" },
                artUrl = normalizeArtUrl(rawArt, streamUrl),
                stationTitle = matched.optString("server_name").ifEmpty { null },
                listeners = totalListeners
            )
        }

        // 3. AzuraCast /api/nowplaying
        if (json.has("now_playing")) {
            val np = json.optJSONObject("now_playing") ?: JSONObject()
            val song = np.optJSONObject("song") ?: JSONObject()
            val listenersObj = json.optJSONObject("listeners") ?: JSONObject()
            val listeners = listenersObj.optInt("current", -1).takeIf { it >= 0 }
                ?: listenersObj.optInt("total", -1).takeIf { it >= 0 }

            return NowPlayingData(
                title = song.optString("title").ifEmpty { fallbackStationName },
                artist = song.optString("artist").ifEmpty { "Live Broadcast" },
                artUrl = normalizeArtUrl(song.optString("art"), streamUrl),
                listeners = listeners
            )
        }

        // 4. Shoutcast v2 / Generic flat JSON
        val songTitle = json.optString("songtitle")
        if (songTitle.isNotEmpty() || json.has("currentlisteners")) {
            val (artist, title) = splitArtistTitle(songTitle)
            return NowPlayingData(
                title = title.ifEmpty { json.optString("servertitle") }.ifEmpty { fallbackStationName },
                artist = artist.ifEmpty { "Live Broadcast" },
                listeners = json.optInt("currentlisteners", -1).takeIf { it >= 0 }
            )
        }

        val songObj = json.optJSONObject("song") ?: json
        return NowPlayingData(
            title = songObj.optString("title").ifEmpty { songObj.optString("track") }.ifEmpty { fallbackStationName },
            artist = songObj.optString("artist").ifEmpty { "Live Broadcast" },
            artUrl = normalizeArtUrl(songObj.optString("art").ifEmpty { songObj.optString("imageurl") }, streamUrl),
            listeners = json.optInt("listeners", -1).takeIf { it >= 0 }
        )
    }

    private fun pickIcecastSource(sources: List<JSONObject>, mount: String?): JSONObject {
        if (sources.isEmpty()) return JSONObject()
        if (mount != null) {
            sources.firstOrNull {
                it.optString("listenurl").lowercase().endsWith("/$mount")
            }?.let { return it }

            sources.firstOrNull {
                val lu = it.optString("listenurl").lowercase()
                lu.endsWith("/${mount}_live") || lu.endsWith("/${mount}_autodj")
            }?.let { return it }

            if (mount == "stream") {
                sources.firstOrNull {
                    val lu = it.optString("listenurl").lowercase()
                    lu.endsWith("/live") || lu.endsWith("/autodj")
                }?.let { return it }
            }
        }
        return sources.first()
    }

    private fun computeIcecastListeners(
        sources: List<JSONObject>,
        matched: JSONObject,
        mount: String?
    ): Int? {
        if (mount != null && sources.isNotEmpty()) {
            val group = sources.filter {
                val lu = it.optString("listenurl").lowercase()
                lu.endsWith("/$mount") ||
                    lu.endsWith("/${mount}_live") ||
                    lu.endsWith("/${mount}_autodj") ||
                    (mount == "stream" && (lu.endsWith("/live") || lu.endsWith("/autodj")))
            }
            if (group.isNotEmpty()) {
                var sum = 0
                var hasAny = false
                for (s in group) {
                    if (s.has("listeners")) {
                        sum += s.optInt("listeners", 0)
                        hasAny = true
                    }
                }
                if (hasAny) return sum
            }
        }
        return if (matched.has("listeners")) matched.optInt("listeners") else null
    }

    private fun extractMountName(streamUrl: String): String? {
        return try {
            val uri = URI(streamUrl)
            val query = uri.rawQuery.orEmpty()
            val mpParam = query.split("&").firstOrNull { it.startsWith("mp=") }
                ?.substringAfter("mp=")
                ?.trim('/')
                ?.lowercase()
            if (!mpParam.isNullOrBlank()) return mpParam
            uri.path?.split("/")?.lastOrNull { it.isNotBlank() }?.lowercase()
        } catch (_: Exception) {
            null
        }
    }

    private fun splitArtistTitle(rawText: String): Pair<String, String> {
        val clean = rawText.trim()
        val idx = clean.indexOf(" - ")
        return if (idx > 0) {
            clean.substring(0, idx).trim() to clean.substring(idx + 3).trim()
        } else {
            "" to clean
        }
    }

    private fun normalizeArtUrl(raw: String, baseUrl: String): String {
        val s = raw.trim()
        if (s.isEmpty()) return ""
        if (Regex("nocover|no[-_]?cover|no[-_]?image", RegexOption.IGNORE_CASE).containsMatchIn(s)) {
            return ""
        }
        if (s.startsWith("//")) return "https:$s"
        if (!s.startsWith("http://", ignoreCase = true) && !s.startsWith("https://", ignoreCase = true)) {
            return try {
                URI(baseUrl).resolve(s).toString()
            } catch (_: Exception) {
                s
            }
        }
        return s
    }
}
