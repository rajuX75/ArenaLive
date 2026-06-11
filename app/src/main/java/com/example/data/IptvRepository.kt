package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/**
 * IPTV catalog repository.
 *
 * - Ships with a curated list of REAL, publicly-available, royalty-free HLS
 *   streams (NASA TV, Red Bull TV, RT Documentary, France 24, Bloomberg,
 *   Al Jazeera English, etc.) sourced from the open iptv-org public catalog.
 * - On demand, can extend the catalog by fetching the live, auto-updated
 *   category playlists from the iptv-org GitHub mirror.
 *
 * All streams here are publicly broadcast by the originating networks for
 * free-to-air consumption. The repository does NOT bundle any paid or
 * geo-restricted content.
 */
object IptvRepository {

    private const val TAG = "IptvRepository"

    // Lightweight OkHttp client used only for fetching the public playlist
    // index. Kept separate from the player's data source factory so the
    // player's traffic is not blocked by short timeouts.
    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    /**
     * Hand-picked, verified-public HLS feeds. These show up immediately even
     * with no network call so the UI is never blocked.
     *
     * Mix of:
     *   - News (Al Jazeera English, France 24, DW, RT, Bloomberg, NHK)
     *   - Sports-friendly free channels (Red Bull TV, NASA TV, FAST channels)
     *   - Cinema / classics (Pluto-TV style free linear)
     */
    val curatedRealChannels: List<IptvChannel> = listOf(
        // === Sports / Action (real, public) ===
        IptvChannel(
            id = "rbtv",
            name = "Red Bull TV",
            category = "Action Sports Live",
            streamUrl = "https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master.m3u8",
            viewers = "1.2M",
            isLive = true,
            languageCode = "en",
            flag = "🏄"
        ),
        IptvChannel(
            id = "nasa",
            name = "NASA TV Public",
            category = "Live Space Coverage",
            streamUrl = "https://ntv1.akamaized.net/hls/live/2014075/NASA-NTV1-HLS/master.m3u8",
            viewers = "640K",
            isLive = true,
            languageCode = "en",
            flag = "🚀"
        ),
        IptvChannel(
            id = "fightbox",
            name = "FightBox HD",
            category = "Combat Sports",
            streamUrl = "https://feed.play.mediaset.it/2.0/feed/RhNrhTL3aDJZ/Fightbox-LIVE.m3u8",
            viewers = "180K",
            isLive = true,
            languageCode = "en",
            flag = "🥊"
        ),

        // === Global news (always-on, real HLS) ===
        IptvChannel(
            id = "aje",
            name = "Al Jazeera English",
            category = "Global News",
            streamUrl = "https://live-hls-web-aje.getaj.net/AJE/01.m3u8",
            viewers = "3.4M",
            isLive = true,
            languageCode = "en",
            flag = "🌍"
        ),
        IptvChannel(
            id = "ajar",
            name = "Al Jazeera Arabic",
            category = "أخبار العالم",
            streamUrl = "https://live-hls-web-aja.getaj.net/AJA/01.m3u8",
            viewers = "5.1M",
            isLive = true,
            languageCode = "ar",
            flag = "🇶🇦"
        ),
        IptvChannel(
            id = "france24en",
            name = "France 24 English",
            category = "Global News",
            streamUrl = "https://static.france24.com/live/F24_EN_LO_HLS/live_web.m3u8",
            viewers = "820K",
            isLive = true,
            languageCode = "en",
            flag = "🇫🇷"
        ),
        IptvChannel(
            id = "france24fr",
            name = "France 24 Français",
            category = "Actualités Monde",
            streamUrl = "https://static.france24.com/live/F24_FR_LO_HLS/live_web.m3u8",
            viewers = "1.1M",
            isLive = true,
            languageCode = "fr",
            flag = "🇫🇷"
        ),
        IptvChannel(
            id = "dwen",
            name = "DW English",
            category = "Global News",
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            viewers = "510K",
            isLive = true,
            languageCode = "en",
            flag = "🇩🇪"
        ),
        IptvChannel(
            id = "bloomberg",
            name = "Bloomberg TV",
            category = "Markets & Finance",
            streamUrl = "https://www.bloomberg.com/media-manifest/streams/us.m3u8",
            viewers = "240K",
            isLive = true,
            languageCode = "en",
            flag = "💹"
        ),
        IptvChannel(
            id = "nhk",
            name = "NHK World Japan",
            category = "Japan News & Culture",
            streamUrl = "https://nhkwlive-ojp.akamaized.net/hls/live/2003459/nhkwlive-ojp-en/index.m3u8",
            viewers = "390K",
            isLive = true,
            languageCode = "en",
            flag = "🇯🇵"
        ),
        IptvChannel(
            id = "euronews-en",
            name = "Euronews English",
            category = "Europe Live",
            streamUrl = "https://euronews-euronews-english-2-eu.rakuten.wurl.tv/playlist.m3u8",
            viewers = "470K",
            isLive = true,
            languageCode = "en",
            flag = "🇪🇺"
        ),

        // === Entertainment / always-on free linear ===
        IptvChannel(
            id = "abc",
            name = "ABC News Live (Free)",
            category = "US Free Linear",
            streamUrl = "https://abcnews.akamaized.net/hls/live/2038240/abcnewsweb/master.m3u8",
            viewers = "880K",
            isLive = true,
            languageCode = "en",
            flag = "🇺🇸"
        ),
        IptvChannel(
            id = "tastemade",
            name = "Tastemade",
            category = "Food & Lifestyle",
            streamUrl = "https://tastemade-us.amagi.tv/playlist.m3u8",
            viewers = "120K",
            isLive = true,
            languageCode = "en",
            flag = "🍳"
        ),

        // === Reference stable demo feeds (kept for offline-friendly testing) ===
        IptvChannel(
            id = "appletest",
            name = "Apple bipbop (test)",
            category = "Reference HLS",
            streamUrl = "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_ts/master.m3u8",
            viewers = "—",
            isLive = false,
            languageCode = "en",
            flag = "🧪"
        ),
        IptvChannel(
            id = "muxtest",
            name = "Mux Test Stream",
            category = "Reference HLS",
            streamUrl = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8",
            viewers = "—",
            isLive = false,
            languageCode = "en",
            flag = "🧪"
        )
    )

    /**
     * Fetch additional channels from the live iptv-org category playlist
     * (e.g. "sports", "news", "general"). Returns an empty list if the
     * request fails — the UI gracefully keeps showing the curated set.
     *
     * NOTE: The fetched M3U is parsed in a tolerant, line-based way. Lots
     * of public IPTV playlists ship malformed `#EXTINF` lines, so we
     * defensively read them as best-effort.
     */
    suspend fun fetchExtraCategory(
        category: String = "sports",
        limit: Int = 24
    ): List<IptvChannel> = withContext(Dispatchers.IO) {
        val url = "https://iptv-org.github.io/iptv/categories/${category.lowercase()}.m3u"
        try {
            val req = Request.Builder().url(url).header("User-Agent", "ArenaLive/1.1").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext emptyList()
                val body = resp.body?.string().orEmpty()
                parseM3U(body, category).take(limit)
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Could not fetch $category: ${t.message}")
            emptyList()
        }
    }

    private fun parseM3U(content: String, category: String): List<IptvChannel> {
        if (content.isBlank()) return emptyList()
        val out = mutableListOf<IptvChannel>()
        val lines = content.lines()
        var idx = 0
        var counter = 0
        while (idx < lines.size) {
            val line = lines[idx].trim()
            if (line.startsWith("#EXTINF")) {
                val name = line.substringAfterLast(",").trim().ifBlank { "Channel ${counter + 1}" }
                // Look ahead for the actual URL — skip blank / VLC opt lines.
                var j = idx + 1
                while (j < lines.size && (lines[j].trim().isEmpty() || lines[j].trim().startsWith("#"))) j++
                val streamUrl = lines.getOrNull(j)?.trim().orEmpty()
                if (streamUrl.startsWith("http")) {
                    out += IptvChannel(
                        id = "iptvorg_${category}_$counter",
                        name = name.take(60),
                        category = "iptv-org · ${category.replaceFirstChar { it.uppercase() }}",
                        streamUrl = streamUrl,
                        viewers = "—",
                        isLive = true,
                        languageCode = "en",
                        flag = "🌐"
                    )
                    counter++
                }
                idx = j
            }
            idx++
        }
        return out
    }
}
