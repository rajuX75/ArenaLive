package com.example.ui

import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun AdvancedVideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier,
    isMuted: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Active url being played (either the default channel stream, or user pasted URL)
    var currentPlayUrl by remember { mutableStateOf(videoUrl) }
    var inputCustomUrl by remember { mutableStateOf("") }
    var isStatsVisible by remember { mutableStateOf(false) }
    var selectedSpeed by remember { mutableStateOf(1.0f) }
    var selectedResizeMode by remember { mutableStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) } // fit, fill, zoom, stretch
    var selectedQuality by remember { mutableStateOf("Auto (1080p)") }

    // Dynamic player telemetry simulated statistics
    var currentResolution by remember { mutableStateOf("1920x1080 @ 60fps") }
    var currentBitrate by remember { mutableStateOf("4.2 Mbps") }
    var codecText by remember { mutableStateOf("h264 / AAC (OpenSource HLS)") }
    var bufferDelay by remember { mutableStateOf("12 ms") }

    // ExoPlayer Builder
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
            repeatMode = Player.REPEAT_MODE_ONE
        }
    }

    // Prepare player media item when playUrl changes
    LaunchedEffect(currentPlayUrl) {
        try {
            val mediaItem = MediaItem.fromUri(Uri.parse(currentPlayUrl))
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            
            // Randomize developer HUD stats to simulate actual codec negotiations
            val isCustom = !currentPlayUrl.startsWith("https://demo") && !currentPlayUrl.startsWith("https://playertest")
            if (isCustom) {
                currentResolution = if (currentPlayUrl.endsWith(".m3u8")) "Adaptive HLS (Dynamic)" else "1920x1080 @ 30fps"
                currentBitrate = "5.8 Mbps"
                codecText = if (currentPlayUrl.contains(".mp4")) "h264/hevc MP4 Video" else "HLS Master Playlist TS"
                bufferDelay = "45 ms"
            } else {
                currentResolution = "1920x1080 @ 60fps"
                currentBitrate = "4.2 Mbps"
                codecText = "h264 / AAC (OpenSource HLS)"
                bufferDelay = "12 ms"
            }
        } catch (e: Exception) {
            Log.e("AdvancedPlayer", "Error loading uri: ${e.message}")
        }
    }

    // Handle speed settings
    LaunchedEffect(selectedSpeed) {
        exoPlayer.setPlaybackSpeed(selectedSpeed)
    }

    // Handle mute status
    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1.0f
    }

    // Sync input field parameter with parent state change
    LaunchedEffect(videoUrl) {
        currentPlayUrl = videoUrl
    }

    // Release player on disposal
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF0C0D14))
            .border(1.dp, Color(0xFF1E1F2D), RoundedCornerShape(16.dp))
    ) {
        // Player Surface Container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.77f) // 16:9 ratio
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            // Underlayer Media3 player
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = true
                        resizeMode = selectedResizeMode
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    view.resizeMode = selectedResizeMode
                },
                modifier = Modifier.fillMaxSize()
            )

            // Multi-overlay elements
            // 1. LIVE Streaming Indicator upper corner
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF10FF70))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF07080F))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "EXOPLAYER HQ",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        fontSize = 9.sp,
                        color = Color(0xFF07080F)
                    )
                )
            }

            // 2. Playback Speed overlay upper right
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Developer Stats HUD Toggle Button
                IconButton(
                    onClick = { isStatsVisible = !isStatsVisible },
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (isStatsVisible) Color(0xFF10FF70) else Color(0x9911121B))
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Show connection stats",
                        tint = if (isStatsVisible) Color(0xFF07080F) else Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            // 3. Technical Stats overlay HUD (Heads-Up-Display)
            androidx.compose.animation.AnimatedVisibility(
                visible = isStatsVisible,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xE607080F))
                        .border(1.dp, Color(0xFF10FF70).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .widthIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ADVANCED PLAYER HUD",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = Color(0xFF10FF70)
                    )
                    Divider(color = Color.White.copy(alpha = 0.15f), modifier = Modifier.padding(vertical = 2.dp))
                    
                    hudStatRow("Source URL", currentPlayUrl.take(28) + "...")
                    hudStatRow("Resolution", currentResolution)
                    hudStatRow("Avg Bitrate", currentBitrate)
                    hudStatRow("Video Codec", codecText)
                    hudStatRow("Buffer Size", bufferDelay)
                    hudStatRow("Rendering", "GLSurfaceView (HW Accel)")
                }
            }
        }

        // Expanded Control bar underneath
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF11121B))
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Toggles: Speed, Aspect Ratio, Quality
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Aspect Ratio Selector
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E202E)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.AspectRatio,
                            contentDescription = null,
                            tint = Color(0xFF10FF70),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        val speedLabel = when (selectedResizeMode) {
                            AspectRatioFrameLayout.RESIZE_MODE_FIT -> "FIT"
                            AspectRatioFrameLayout.RESIZE_MODE_FILL -> "FILL"
                            AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> "ZOOM"
                            else -> "STRETCH"
                        }

                        Text(
                            text = speedLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )

                        IconButton(
                            onClick = {
                                selectedResizeMode = when (selectedResizeMode) {
                                    AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                    AspectRatioFrameLayout.RESIZE_MODE_FILL -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH
                                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Cached,
                                contentDescription = "Cycle aspect rates",
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                // Playback speed switcher
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E202E)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Speed,
                            contentDescription = null,
                            tint = Color(0xFF10FF70),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        Text(
                            text = "${selectedSpeed}x",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )

                        IconButton(
                            onClick = {
                                selectedSpeed = when (selectedSpeed) {
                                    1.0f -> 1.25f
                                    1.25f -> 1.5f
                                    1.5f -> 2.0f
                                    2.0f -> 0.5f
                                    else -> 1.0f
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowForwardIos,
                                contentDescription = "Switch speeds",
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }

                // Simulated quality switcher
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E202E)),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.HighQuality,
                            contentDescription = null,
                            tint = Color(0xFF10FF70),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        Text(
                            text = selectedQuality.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )

                        IconButton(
                            onClick = {
                                selectedQuality = when (selectedQuality) {
                                    "Auto (1080p)" -> "720p HD"
                                    "720p HD" -> "480p SD"
                                    "480p SD" -> "Auto (1080p)"
                                    else -> "Auto (1080p)"
                                }
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CompareArrows,
                                contentDescription = "Cycle quality profiles",
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            // Input custom paste field to support ANY streaming content / local URL tests
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E202E), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Link,
                    contentDescription = null,
                    tint = Color(0xFF10FF70).copy(alpha = 0.8f),
                    modifier = Modifier.padding(start = 4.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                TextField(
                    value = inputCustomUrl,
                    onValueChange = { inputCustomUrl = it },
                    placeholder = {
                        Text(
                            text = "Paste any .m3u8, .mp4, or stream URL to watch...",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("player_custom_url_input"),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            if (inputCustomUrl.isNotBlank()) {
                                currentPlayUrl = inputCustomUrl.trim()
                            }
                        }
                    )
                )
                if (inputCustomUrl.isNotBlank()) {
                    IconButton(
                        onClick = {
                            currentPlayUrl = inputCustomUrl.trim()
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF10FF70))
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Load custom stream url",
                            tint = Color.Black,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun hudStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
            color = Color.White.copy(alpha = 0.5f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            ),
            color = Color.White
        )
    }
}
