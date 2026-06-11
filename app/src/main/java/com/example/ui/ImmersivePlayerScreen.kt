package com.example.ui

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.ChatMessage
import com.example.data.SportMatch
import com.example.viewmodel.SportsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(UnstableApi::class)
@Composable
fun ImmersivePlayerScreen(
    matchId: String,
    viewModel: SportsViewModel,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val language by viewModel.currentLanguage.collectAsState()
    val liveMatches by viewModel.liveMatches.collectAsState()
    val chatMessages by viewModel.chatMessages.collectAsState()

    val match = remember(liveMatches, matchId) {
        liveMatches.find { it.id == matchId } ?: run {
            com.example.data.SportDataProvider.channels.find { it.id == matchId }?.let { channel ->
                com.example.data.SportMatch(
                    id = channel.id,
                    teamA = channel.name,
                    teamB = "ArenaLive",
                    flagA = channel.flag,
                    flagB = "📺",
                    scoreA = 0,
                    scoreB = 0,
                    status = if (channel.isLive) "LIVE" else "FINISHED",
                    timeRemaining = channel.viewers,
                    eventName = channel.category,
                    videoUrl = channel.streamUrl,
                    audioFeeds = mapOf(
                        "en" to "English Commentary",
                        "es" to "Español En Vivo",
                        "ar" to "بث مباشر عربي",
                        "fr" to "Français Direct"
                    ),
                    favoriteRequiredId = "IPTV"
                )
            }
        }
    }

    if (match == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Match not found", color = Color.White)
        }
        return
    }

    // Selected Audio feed language
    var selectedAudioCode by remember { mutableStateOf("en") }
    val activeAudioName = match.audioFeeds[selectedAudioCode] ?: "Default Audio Feed"



    // Chat scroll controller
    val chatListState = rememberLazyListState()
    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            chatListState.animateScrollToItem(chatMessages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07080F))
            .navigationBarsPadding()
            .statusBarsPadding()
            .testTag("immersive_player_root")
    ) {
        // Upper Title Bar / Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${match.teamA} vs ${match.teamB}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = match.eventName,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.5f)
                )
            }

            // Share Score Button
            IconButton(
                onClick = {
                    val shareTemplate = viewModel.getTranslation("share_text")
                    val shareString = String.format(
                        shareTemplate,
                        match.teamA,
                        match.teamB,
                        match.scoreA,
                        match.scoreB
                    )
                    val sendIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, "$shareString\n\nWatch FREE on ArenaLive! 🏆⚽")
                        type = "text/plain"
                    }
                    val shareIntent = Intent.createChooser(sendIntent, "Share Live Scorecard")
                    context.startActivity(shareIntent)
                },
                modifier = Modifier.testTag("share_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = "Social Share integration",
                    tint = Color(0xFF10FF70)
                )
            }
        }

        // Live Video Player Container (Using Advanced Modular Player)
        AdvancedVideoPlayer(
            videoUrl = match.videoUrl,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF2E3147), RoundedCornerShape(12.dp)),
            isMuted = false
        )

        // Selected matches and commentators (Bento Panel)
        Surface(
            color = Color(0xFF11121B),
            modifier = Modifier.fillMaxWidth(),
            border = androidx.compose.foundation.BorderStroke(0.5.dp, Color(0xFF2E3147))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${match.flagA} ${match.teamA}  ${match.scoreA}  -  ${match.scoreB}  ${match.teamB} ${match.flagB}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        ),
                        color = Color.White
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = "Spectator count indicator",
                            tint = Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "2.4M ${viewModel.getTranslation("spectators")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Commentary Audio switcher
                Text(
                    text = viewModel.getTranslation("multilang_commentary").uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    ),
                    color = Color(0xFF10FF70)
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    match.audioFeeds.forEach { (code, name) ->
                        val isSelected = selectedAudioCode == code
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) Color(0xFF10FF70) else Color(0xFF1B1C26))
                                .clickable {
                                    selectedAudioCode = code
                                    viewModel.sendChatMessage("Commentary feed set to: $name")
                                }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = code.uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) Color(0xFF07080F) else Color.White
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "🎤 $activeAudioName",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Fan Interactive Chat Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFF07080F))
                .padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.ChatBubble,
                    contentDescription = null,
                    tint = Color(0xFF10FF70),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = viewModel.getTranslation("chat_title").uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.5.sp
                    ),
                    color = Color.White
                )
            }

            // Message list
            LazyColumn(
                state = chatListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatMessages) { msg ->
                    ChatBubbleItem(message = msg)
                }
            }

            // Input field
            var textInputValue by remember { mutableStateOf("") }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF11121B))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = textInputValue,
                    onValueChange = { textInputValue = it },
                    placeholder = {
                        Text(
                            text = viewModel.getTranslation("chat_placeholder"),
                            color = Color.White.copy(alpha = 0.4f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_input_field"),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    ),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (textInputValue.trim().isNotEmpty()) {
                                viewModel.sendChatMessage(textInputValue)
                                textInputValue = ""
                            }
                        }
                    ),
                    maxLines = 1
                )

                IconButton(
                    onClick = {
                        if (textInputValue.trim().isNotEmpty()) {
                            viewModel.sendChatMessage(textInputValue)
                            textInputValue = ""
                        }
                    },
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send message",
                        tint = Color(0xFF10FF70)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatBubbleItem(message: ChatMessage) {
    val isMe = message.role == "user"
    val isSystem = message.author.contains("System")
    val isAI = message.role == "AI"

    if (isSystem) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message.message,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF10FF70).copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
        return
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        val bubbleColor = when {
            isMe -> Color(0x2710FF70)
            isAI -> Color(0xFF2A1C12) // Glowing orange highlight co-commentator feed
            else -> Color(0xFF1B1C26)
        }

        val borderStroke = when {
            isMe -> BorderStroke(1.dp, Color(0xFF10FF70).copy(alpha = 0.5f))
            isAI -> BorderStroke(1.dp, Color(0xFFFF9800).copy(alpha = 0.5f))
            else -> null
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMe) 16.dp else 0.dp,
                bottomEnd = if (isMe) 0.dp else 16.dp
            ),
            color = bubbleColor,
            border = borderStroke,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message.author,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = when {
                            isMe -> Color(0xFF10FF70)
                            isAI -> Color(0xFFFF9800)
                            else -> Color.White.copy(alpha = 0.7f)
                        }
                    )

                    if (isAI) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFFF9800))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                "CO-COMMENTATOR AI",
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
        }
    }
}
