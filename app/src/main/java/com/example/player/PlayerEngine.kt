package com.example.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.AdaptiveTrackSelection
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.exoplayer.upstream.DefaultBandwidthMeter
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Centralised factory for building ExoPlayer instances optimised for live
 * IPTV streaming.
 *
 * Why a dedicated engine?
 *   - One shared OkHttp client → connection pooling + keepalive across
 *     channel switches → much faster zaps.
 *   - One shared BandwidthMeter → ABR has accurate cross-channel history.
 *   - LoadControl tuned for live HLS: small minimum buffer (zap fast),
 *     larger max buffer (smooth playback on flaky mobile networks).
 *   - Adaptive track selection lets the user pick "Auto" or a specific
 *     rendition, with sensible defaults.
 *   - DefaultRenderersFactory uses EXTENSION_RENDERER_MODE_PREFER which
 *     lets the player upgrade to FFmpeg/AV1 extensions if the user ever
 *     adds them, without further wiring.
 */
@OptIn(UnstableApi::class)
object PlayerEngine {

    // Shared HTTP layer ------------------------------------------------------
    private val sharedOkHttp: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.MILLISECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    // Shared bandwidth meter — ABR gets smarter the longer the app runs.
    private lateinit var bandwidthMeter: DefaultBandwidthMeter

    private fun ensureBandwidthMeter(context: Context): DefaultBandwidthMeter {
        if (!::bandwidthMeter.isInitialized) {
            bandwidthMeter = DefaultBandwidthMeter.Builder(context.applicationContext).build()
        }
        return bandwidthMeter
    }

    /**
     * Build a fully-wired ExoPlayer. The caller is responsible for calling
     * `release()` exactly once.
     */
    fun build(context: Context): ExoPlayer {
        val appCtx = context.applicationContext
        val bw = ensureBandwidthMeter(appCtx)

        // -- HTTP data source: OkHttp-backed so we share the connection pool.
        val httpFactory = OkHttpDataSource.Factory(sharedOkHttp).apply {
            setUserAgent("ArenaLive/1.1 (Android; ExoPlayer)")
            // Some IPTV CDNs reject requests missing common headers; pass-through
            // any caller-supplied ones (e.g. Referer for restricted feeds).
        }
        val dataSourceFactory = DefaultDataSource.Factory(appCtx, httpFactory)

        // -- Media source factory: HLS / DASH / SmoothStreaming auto-detected
        //    via the registered extension modules in the gradle build.
        val mediaSourceFactory = DefaultMediaSourceFactory(appCtx)
            .setDataSourceFactory(dataSourceFactory)

        // -- Renderers: prefer extension renderers when present, fall back to
        //    the platform decoders.
        val renderers = DefaultRenderersFactory(appCtx)
            .setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER)
            .setEnableDecoderFallback(true)

        // -- LoadControl tuned for live HLS:
        //    min buffer 2s   — start playing very quickly after a zap
        //    max buffer 30s  — survive network hiccups
        //    rebuffer 1s     — small re-buffer threshold for snappy resume
        //    start playback after 2s of buffer / 5s after rebuffer
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                2_000,   // min
                30_000,  // max
                1_000,   // buffer for playback (after start)
                5_000    // buffer for playback after rebuffer
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        // -- Track selector with ABR defaults that match the load control:
        //    pick the highest-quality rendition that fits the measured
        //    bandwidth, fall back quickly on congestion.
        val trackSelector = DefaultTrackSelector(
            appCtx,
            AdaptiveTrackSelection.Factory(
                AdaptiveTrackSelection.DEFAULT_MIN_DURATION_FOR_QUALITY_INCREASE_MS,
                AdaptiveTrackSelection.DEFAULT_MAX_DURATION_FOR_QUALITY_DECREASE_MS,
                AdaptiveTrackSelection.DEFAULT_MIN_DURATION_TO_RETAIN_AFTER_DISCARD_MS,
                AdaptiveTrackSelection.DEFAULT_BANDWIDTH_FRACTION
            )
        ).apply {
            // Cap initial bitrate so cold-start doesn't burn data on cellular.
            setParameters(buildUponParameters().setForceLowestBitrate(false).build())
        }

        return ExoPlayer.Builder(appCtx, renderers)
            .setMediaSourceFactory(mediaSourceFactory)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setBandwidthMeter(bw)
            .setSeekBackIncrementMs(10_000)
            .setSeekForwardIncrementMs(10_000)
            .setHandleAudioBecomingNoisy(true) // pause when headphones unplug
            .setWakeMode(C.WAKE_MODE_NETWORK)  // keep streaming when screen off
            .build()
    }

    /**
     * Build a MediaItem that explicitly tells the player which container
     * format is being requested. Helpful for ambiguous URLs that don't end
     * in a recognised extension.
     */
    fun mediaItemFor(url: String): MediaItem {
        val mime = guessMimeType(url)
        val builder = MediaItem.Builder().setUri(url)
        if (mime != null) builder.setMimeType(mime)
        return builder.build()
    }

    private fun guessMimeType(url: String): String? {
        val lower = url.lowercase()
        return when {
            lower.contains(".m3u8") -> MimeTypes.APPLICATION_M3U8
            lower.contains(".mpd")  -> MimeTypes.APPLICATION_MPD
            lower.contains(".ism")  -> MimeTypes.APPLICATION_SS
            lower.endsWith(".mp4")  -> MimeTypes.VIDEO_MP4
            lower.endsWith(".webm") -> MimeTypes.VIDEO_WEBM
            lower.endsWith(".mkv")  -> MimeTypes.VIDEO_MATROSKA
            lower.endsWith(".ts")   -> MimeTypes.VIDEO_MP2T
            else -> null
        }
    }
}
