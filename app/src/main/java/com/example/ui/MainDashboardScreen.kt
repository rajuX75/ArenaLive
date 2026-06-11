package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SportDataProvider
import com.example.data.SportMatch
import com.example.viewmodel.SportsViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MainDashboardScreen(
    viewModel: SportsViewModel,
    onNavigateToPlayer: (String) -> Unit
) {
    val language by viewModel.currentLanguage.collectAsState()
    val liveMatches by viewModel.liveMatches.collectAsState()
    val standings by viewModel.standings.collectAsState()
    val favoriteTeams by viewModel.favoriteTeams.collectAsState()
    val alerts by viewModel.recentAlerts.collectAsState()
    val channelsList by viewModel.filteredChannels.collectAsState()

    var activeTab by remember { mutableStateOf("live") } // "live", "channels", "standings", "chat"
    var searchQuery by remember { mutableStateOf("") }
    
    // Dedicated TV Chat page states
    var activeChatChannel by remember { mutableStateOf(com.example.data.SportDataProvider.channels.first()) }
    var chatTextInputValue by remember { mutableStateOf("") }

    val chatMessages by viewModel.chatMessages.collectAsState()

    LaunchedEffect(searchQuery) {
        viewModel.channelSearchQuery.value = searchQuery
    }

    // Interactive World Cup Countdown flow
    var minutesCount by remember { mutableStateOf(1440 * 5 + 432) } // 5 days, 7 hours, etc
    LaunchedEffect(Unit) {
        while (true) {
            delay(60000)
            if (minutesCount > 0) minutesCount -= 1
        }
    }

    val days = minutesCount / 1440
    val hours = (minutesCount % 1440) / 60
    val minutes = minutesCount % 60

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_root"),
        containerColor = Color(0xFF07080F), // Pitch black stadium background
        bottomBar = {
            NavigationBar(
                modifier = Modifier
                    .background(Color(0xFF07080F))
                    .windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = Color(0xFF11121B),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == "live",
                    onClick = { activeTab = "live" },
                    icon = { Icon(imageVector = Icons.Default.Tv, contentDescription = null) },
                    label = { 
                        Text(
                            text = viewModel.getTranslation("nav_live"), 
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF07080F),
                        selectedTextColor = Color(0xFF10FF70),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f),
                        indicatorColor = Color(0xFF10FF70)
                    )
                )

                NavigationBarItem(
                    selected = activeTab == "channels",
                    onClick = { activeTab = "channels" },
                    icon = { Icon(imageVector = Icons.Default.List, contentDescription = null) },
                    label = { 
                        Text(
                            text = viewModel.getTranslation("nav_channels"), 
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF07080F),
                        selectedTextColor = Color(0xFF10FF70),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f),
                        indicatorColor = Color(0xFF10FF70)
                    )
                )

                NavigationBarItem(
                    selected = activeTab == "standings",
                    onClick = { activeTab = "standings" },
                    icon = { Icon(imageVector = Icons.Default.Star, contentDescription = null) },
                    label = { 
                        Text(
                            text = viewModel.getTranslation("nav_standings"), 
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF07080F),
                        selectedTextColor = Color(0xFF10FF70),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f),
                        indicatorColor = Color(0xFF10FF70)
                    )
                )

                NavigationBarItem(
                    selected = activeTab == "chat",
                    onClick = { activeTab = "chat" },
                    icon = { Icon(imageVector = Icons.Default.Chat, contentDescription = null) },
                    label = { 
                        Text(
                            text = viewModel.getTranslation("nav_chat"), 
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ) 
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF07080F),
                        selectedTextColor = Color(0xFF10FF70),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f),
                        indicatorColor = Color(0xFF10FF70)
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Live Floating Alerts Notification Bar
            AnimatedVisibility(
                visible = alerts.isNotEmpty(),
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                alerts.firstOrNull()?.let { activeAlert ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF10FF70))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("notification_banner"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Active Notifications Alert",
                                tint = Color(0xFF07080F),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = activeAlert,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFF07080F)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { viewModel.clearAlerts() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss Alerts",
                                tint = Color(0xFF07080F)
                            )
                        }
                    }
                }
            }

            // Top action bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = viewModel.getTranslation("app_title"),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            fontFamily = FontFamily.SansSerif
                        ),
                        color = Color.White
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF10FF70))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "IPTV REAL-TIME DATA",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF10FF70)
                        )
                    }
                }

                // Language drop down selector
                var dropdownExpanded by remember { mutableStateOf(false) }
                Box {
                    Button(
                        onClick = { dropdownExpanded = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1B1C26),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("lang_toggle")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Language toggle selection",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = SportDataProvider.languages[language] ?: language.uppercase(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null)
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(Color(0xFF1B1C26))
                    ) {
                        SportDataProvider.languages.forEach { (code, name) ->
                            DropdownMenuItem(
                                text = { Text(name, color = Color.White) },
                                onClick = {
                                    viewModel.setLanguage(code)
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Tab-specific Scrollable Bento Grid Content
            when (activeTab) {
                "live" -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Countdown card widget (Bento Box 1)
                        item {
                            BentoCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("countdown_bento_box"),
                                backgroundColor = Color(0xFF11121B)
                            ) {
                                Text(
                                    text = viewModel.getTranslation("countdown_prefix").uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 2.sp
                                    ),
                                    color = Color(0xFF10FF70)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CountdownUnit(valNum = days, label = "DAYS")
                                    CountdownSeparator()
                                    CountdownUnit(valNum = hours, label = "HRS")
                                    CountdownSeparator()
                                    CountdownUnit(valNum = minutes, label = "MINS")
                                    Spacer(modifier = Modifier.weight(1f))
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0x1A10FF70))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "FREE ACC",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                            color = Color(0xFF10FF70)
                                        )
                                    }
                                }
                            }
                        }

                        // Header section
                        item {
                            Text(
                                text = viewModel.getTranslation("live").uppercase(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.5.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                            )
                        }

                        // Live matches list items (Bento Box 2 & 3 Interactive Scorecards)
                        val liveGames = liveMatches.filter { it.status == "LIVE" }
                        items(liveGames) { match ->
                            GlowBentoCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("scorecard_${match.id}"),
                                glowColor = Color(0xFF10FF70),
                                onClick = { onNavigateToPlayer(match.id) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.Red)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "LIVE",
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                color = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = match.eventName,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                    }
                                    Text(
                                        text = match.timeRemaining,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = FontFamily.Monospace
                                        ),
                                        color = Color(0xFF10FF70)
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Match Teams & Scores
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    // Team A
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = match.flagA,
                                            fontSize = 32.sp,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                        Text(
                                            text = match.teamA,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Score display
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    ) {
                                        Text(
                                            text = match.scoreA.toString(),
                                            style = MaterialTheme.typography.displaySmall.copy(
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.testTag("scoreA_${match.id}")
                                        )
                                        Text(
                                            text = " - ",
                                            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White.copy(alpha = 0.4f)
                                        )
                                        Text(
                                            text = match.scoreB.toString(),
                                            style = MaterialTheme.typography.displaySmall.copy(
                                                fontWeight = FontWeight.Black,
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.testTag("scoreB_${match.id}")
                                        )
                                    }

                                    // Team B
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = match.flagB,
                                            fontSize = 32.sp,
                                            modifier = Modifier.padding(bottom = 4.dp)
                                        )
                                        Text(
                                            text = match.teamB,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Modern native momentum graph of team momentum percentages and intensity
                                LiveMomentumGraph(
                                    matchId = match.id,
                                    teamA = match.teamA,
                                    teamB = match.teamB,
                                    modifier = Modifier.padding(bottom = 12.dp)
                                )

                                // Button Stream Now
                                Button(
                                    onClick = { onNavigateToPlayer(match.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp)
                                        .testTag("stream_button_${match.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10FF70)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFF07080F)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "WATCH IPTV MULTI-AUDIO MATCH",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF07080F)
                                        )
                                    )
                                }
                            }
                        }

                        // Upcoming Matches List (Bento Box 6)
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    text = viewModel.getTranslation("upcoming").uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.5.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(start = 2.dp)
                                )

                                val upcomingGames = liveMatches.filter { it.status == "UPCOMING" }
                                upcomingGames.forEach { match ->
                                    BentoCard(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("upcoming_${match.id}"),
                                        backgroundColor = Color(0xFF141520)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(text = match.flagA, fontSize = 24.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = match.teamA,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = " vs ",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.5f)
                                                )
                                                Text(text = match.flagB, fontSize = 24.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = match.teamB,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(Color(0xFF2E3147))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = match.timeRemaining,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.Monospace
                                                    ),
                                                    color = Color.White.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "channels" -> {
                    // IPTV Bento Grid channels tab
                    Column(modifier = Modifier.fillMaxSize()) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .testTag("channel_search_input"),
                            placeholder = { 
                                Text(
                                    text = viewModel.getTranslation("search_channels"), 
                                    color = Color.White.copy(alpha = 0.5f)
                                ) 
                            },
                            leadingIcon = { 
                                Icon(
                                    imageVector = Icons.Default.Search, 
                                    contentDescription = null, 
                                    tint = Color(0xFF10FF70)
                                ) 
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF1B1C26),
                                unfocusedContainerColor = Color(0xFF1B1C26),
                                focusedBorderColor = Color(0xFF10FF70),
                                unfocusedBorderColor = Color(0xFF2E3147),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f),
                            contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            if (channelsList.isEmpty()) {
                                item {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1B1C26)),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFF2E3147))
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(24.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Tv,
                                                contentDescription = null,
                                                tint = Color.White.copy(alpha = 0.3f),
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Text(
                                                text = "No channels match your search",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            } else {
                                val chunked = channelsList.chunked(2)
                                items(chunked) { pair ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        pair.forEach { channel ->
                                            Card(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("channel_card_${channel.id}")
                                                    .clickable { onNavigateToPlayer(channel.id) },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = Color(0xFF161722)
                                                ),
                                                shape = RoundedCornerShape(16.dp),
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (channel.isLive) Color(0xFF10FF70).copy(alpha = 0.4f) else Color(0xFF2E3147)
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(28.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(0xFF2E3147).copy(alpha = 0.4f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(channel.flag, fontSize = 14.sp)
                                                        }
                                                        
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            if (channel.isLive) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .size(6.dp)
                                                                        .clip(CircleShape)
                                                                        .background(Color(0xFF10FF70))
                                                                )
                                                                Spacer(modifier = Modifier.width(4.dp))
                                                                Text(
                                                                    text = channel.viewers,
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                    color = Color(0xFF10FF70)
                                                                )
                                                            } else {
                                                                Text(
                                                                    text = "OFFLINE",
                                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                                    color = Color.White.copy(alpha = 0.4f)
                                                                )
                                                            }
                                                        }
                                                    }

                                                    Spacer(modifier = Modifier.height(16.dp))

                                                    Text(
                                                        text = channel.name,
                                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Black),
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )

                                                    Text(
                                                        text = channel.category,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                                        color = Color.White.copy(alpha = 0.5f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )

                                                    Spacer(modifier = Modifier.height(12.dp))

                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(if (channel.isLive) Color(0x1B10FF70) else Color(0xFF1B1C26))
                                                            .padding(vertical = 6.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(
                                                                imageVector = Icons.Default.PlayArrow,
                                                                contentDescription = null,
                                                                tint = if (channel.isLive) Color(0xFF10FF70) else Color.White.copy(alpha = 0.4f),
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Spacer(modifier = Modifier.width(4.dp))
                                                            Text(
                                                                text = "WATCH FEED",
                                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                                                color = if (channel.isLive) Color(0xFF10FF70) else Color.White.copy(alpha = 0.4f)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        if (pair.size < 2) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "standings" -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Text(
                                    text = viewModel.getTranslation("standings").uppercase(),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.5.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(start = 2.dp)
                                )

                                // Standing List card (Bento Box 4)
                                BentoCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("standings_bento_box")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "GROUP RANKINGS",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White.copy(alpha = 0.5f)
                                        )
                                        Text(
                                            text = "FIFA Qatar 2026",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF10FF70)
                                        )
                                    }

                                    // Standing header
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFF2E3147).copy(alpha = 0.3f), RoundedCornerShape(6.dp))
                                            .padding(vertical = 4.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "#", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.width(24.dp))
                                        Text(text = "TEAM", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.weight(1f))
                                        Text(text = "P", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                                        Text(text = "GD", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, modifier = Modifier.width(34.dp), textAlign = TextAlign.Center)
                                        Text(text = "PTS", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = Color(0xFF10FF70), modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                                    }

                                    standings.forEach { row ->
                                        val isHighlight = favoriteTeams.find { it.name == row.team }?.isFavorite == true
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp, horizontal = 8.dp)
                                                .background(
                                                    if (isHighlight) Color(0x1B10FF70) else Color.Transparent,
                                                    RoundedCornerShape(6.dp)
                                                ),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(text = row.rank.toString(), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.6f), modifier = Modifier.width(24.dp))
                                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                                Text(row.flag, fontSize = 16.sp)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(text = row.team, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Text(text = row.played.toString(), style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.width(28.dp), textAlign = TextAlign.Center)
                                            Text(text = row.goalDifference, style = MaterialTheme.typography.labelMedium, color = Color.White, modifier = Modifier.width(34.dp), textAlign = TextAlign.Center)
                                            Text(text = row.points.toString(), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF10FF70), modifier = Modifier.width(36.dp), textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }

                        // Notifications configuration & Favorite Team Toggle (Bento Box 5)
                        item {
                            BentoCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("favorites_bento_box")
                            ) {
                                Text(
                                    text = viewModel.getTranslation("favorite_teams").uppercase(),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    ),
                                    color = Color(0xFF10FF70)
                                )
                                Text(
                                    text = viewModel.getTranslation("no_favorites"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                                )

                                // 2 Column Grid for favorite select
                                val halfSize = favoriteTeams.size / 2
                                Column {
                                    for (i in 0 until halfSize) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val leftTeam = favoriteTeams.getOrNull(i * 2)
                                            val rightTeam = favoriteTeams.getOrNull(i * 2 + 1)

                                            if (leftTeam != null) {
                                                FavoriteChip(
                                                    teamId = leftTeam.id,
                                                    name = leftTeam.name,
                                                    isFav = leftTeam.isFavorite,
                                                    modifier = Modifier.weight(1f),
                                                    onToggle = { viewModel.toggleFavoriteTeam(leftTeam.id) }
                                                )
                                            }
                                            if (rightTeam != null) {
                                                FavoriteChip(
                                                    teamId = rightTeam.id,
                                                    name = rightTeam.name,
                                                    isFav = rightTeam.isFavorite,
                                                    modifier = Modifier.weight(1f),
                                                    onToggle = { viewModel.toggleFavoriteTeam(rightTeam.id) }
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                "chat" -> {
                    val chatListState = rememberLazyListState()
                    
                    // Keep the active match flow synced to active channel when entering the chat tab
                    LaunchedEffect(activeChatChannel) {
                        viewModel.selectMatch(activeChatChannel.id)
                    }
                    
                    LaunchedEffect(chatMessages.size) {
                        if (chatMessages.isNotEmpty()) {
                            chatListState.animateScrollToItem(chatMessages.size - 1)
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Header Title
                        Text(
                            text = "IPTV CHAT LOUNGE",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.5.sp
                            ),
                            color = Color.White,
                            modifier = Modifier.padding(top = 4.dp, start = 2.dp)
                        )

                        // Advanced Video Player instance
                        AdvancedVideoPlayer(
                            videoUrl = activeChatChannel.streamUrl,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, Color(0xFF2E3147), RoundedCornerShape(12.dp)),
                            isMuted = false
                        )

                        // Channel Selector Header
                        Text(
                            text = "SELECT LIVE CHANNEL TO WATCH & CHAT",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = Color(0xFF10FF70).copy(alpha = 0.9f)
                        )

                        // Horizontal Channel Chip List
                        val bdChannels = SportDataProvider.channels.filter { it.languageCode == "bn" || it.flag == "🇧🇩" }
                        val internationalSports = SportDataProvider.channels.filter { it.languageCode != "bn" && it.flag != "🇧🇩" }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121B)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E3147))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("🇧🇩", fontSize = 11.sp)
                                        Text(
                                            "Bangladesh TV",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    androidx.compose.foundation.lazy.LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        contentPadding = PaddingValues(vertical = 2.dp)
                                    ) {
                                        items(bdChannels) { channel ->
                                            val isSelected = activeChatChannel.id == channel.id
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) Color(0xFF10FF70) else Color(0xFF1B1C26))
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) Color(0xFF10FF70) else Color(0xFF2E3147),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        activeChatChannel = channel
                                                        viewModel.selectMatch(channel.id)
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(channel.flag, fontSize = 11.sp)
                                                    Text(
                                                        text = channel.name,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                                        color = if (isSelected) Color(0xFF07080F) else Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF11121B)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E3147))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("🏆", fontSize = 11.sp)
                                        Text(
                                            "Live Sports",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black, fontSize = 9.sp),
                                            color = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    androidx.compose.foundation.lazy.LazyRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        contentPadding = PaddingValues(vertical = 2.dp)
                                    ) {
                                        items(internationalSports) { channel ->
                                            val isSelected = activeChatChannel.id == channel.id
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (isSelected) Color(0xFF10FF70) else Color(0xFF1B1C26))
                                                    .border(
                                                        1.dp,
                                                        if (isSelected) Color(0xFF10FF70) else Color(0xFF2E3147),
                                                        RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        activeChatChannel = channel
                                                        viewModel.selectMatch(channel.id)
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(channel.flag, fontSize = 11.sp)
                                                    Text(
                                                        text = channel.name,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                                                        color = if (isSelected) Color(0xFF07080F) else Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Chat Window Section
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF11121B)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2E3147))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                            ) {
                                // Section header
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF10FF70))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "LIVE ${activeChatChannel.name.uppercase()} FAN CHAT",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        text = "• ${activeChatChannel.viewers} watching",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White.copy(alpha = 0.5f)
                                    )
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
                                Spacer(modifier = Modifier.height(4.dp))

                                // Chat scroll
                                LazyColumn(
                                    state = chatListState,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    contentPadding = PaddingValues(bottom = 4.dp)
                                ) {
                                    if (chatMessages.isEmpty()) {
                                        item {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "Be the first to chat in ${activeChatChannel.name}! 🚀",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.4f),
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    } else {
                                        items(chatMessages) { message ->
                                            DashboardChatBubble(message)
                                        }
                                    }
                                }

                                // Message keyboard input
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFF1B1C26), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextField(
                                        value = chatTextInputValue,
                                        onValueChange = { chatTextInputValue = it },
                                        placeholder = {
                                            Text(
                                                text = "Chat with fans / AI co-commentator...",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.4f)
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(44.dp),
                                        colors = TextFieldDefaults.colors(
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White,
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            disabledContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        keyboardActions = KeyboardActions(
                                            onSend = {
                                                if (chatTextInputValue.isNotBlank()) {
                                                    viewModel.sendChatMessage(chatTextInputValue)
                                                    chatTextInputValue = ""
                                                }
                                            }
                                        )
                                    )
                                    IconButton(
                                        onClick = {
                                            if (chatTextInputValue.isNotBlank()) {
                                                viewModel.sendChatMessage(chatTextInputValue)
                                                chatTextInputValue = ""
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Send,
                                            contentDescription = "Send match cheer",
                                            tint = Color(0xFF10FF70),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardChatBubble(message: com.example.data.ChatMessage) {
    val isMe = message.role == "user"
    val isAI = message.role == "AI"
    val isSystem = message.author.contains("System")

    if (isSystem) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = message.message,
                color = Color(0xFF10FF70).copy(alpha = 0.8f),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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
            isMe -> Color(0x1B10FF70)
            isAI -> Color(0xFF2A1C12) // co-commentator AI highlight orange
            else -> Color(0xFF1E202E)
        }

        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 10.dp,
                        topEnd = 10.dp,
                        bottomStart = if (isMe) 10.dp else 0.dp,
                        bottomEnd = if (isMe) 0.dp else 10.dp
                    )
                )
                .background(bubbleColor)
                .border(
                    width = 0.5.dp,
                    color = when {
                        isMe -> Color(0xFF10FF70).copy(alpha = 0.4f)
                        isAI -> Color(0xFFFF9800).copy(alpha = 0.4f)
                        else -> Color.Transparent
                    },
                    shape = RoundedCornerShape(
                        topStart = 10.dp,
                        topEnd = 10.dp,
                        bottomStart = if (isMe) 10.dp else 0.dp,
                        bottomEnd = if (isMe) 0.dp else 10.dp
                    )
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .widthIn(max = 240.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message.author,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black,
                        color = when {
                            isMe -> Color(0xFF10FF70)
                            isAI -> Color(0xFFFF9800)
                            else -> Color.White.copy(alpha = 0.6f)
                        }
                    )
                    if (isAI) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(Color(0xFFFF9800))
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text(
                                text = "CO-COMMENTATOR AI",
                                fontSize = 6.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = message.message,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun CountdownUnit(valNum: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(55.dp)
                .height(45.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1B1C26)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format("%02d", valNum),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                ),
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
            color = Color.White.copy(alpha = 0.5f)
        )
    }
}

@Composable
fun CountdownSeparator() {
    Text(
        text = ":",
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
        color = Color.White.copy(alpha = 0.4f),
        modifier = Modifier.padding(bottom = 12.dp)
    )
}

@Composable
fun FavoriteChip(
    teamId: String,
    name: String,
    isFav: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (isFav) Color(0x1B10FF70) else Color(0xFF141520))
            .border(
                1.dp,
                if (isFav) Color(0xFF10FF70) else Color(0xFF2E3147),
                RoundedCornerShape(10.dp)
            )
            .clickable { onToggle() }
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val flagStr = when (teamId) {
            "ARG" -> "🇦🇷"
            "BRA" -> "🇧🇷"
            "FRA" -> "🇫🇷"
            "GER" -> "🇩🇪"
            "ENG" -> "🏴"
            "ESP" -> "🇪🇸"
            "JPN" -> "🇯🇵"
            "USA" -> "🇺🇸"
            else -> "⚽"
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Text(text = flagStr, fontSize = 16.sp)
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = if (isFav) Icons.Default.Notifications else Icons.Default.NotificationsOff,
            contentDescription = null,
            tint = if (isFav) Color(0xFF10FF70) else Color.White.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
    }
}
