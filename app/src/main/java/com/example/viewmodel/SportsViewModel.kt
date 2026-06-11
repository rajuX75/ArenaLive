package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class SportsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dao = db.sportsDao

    // App state
    val currentLanguage = MutableStateFlow("en")
    val activeMatchId = MutableStateFlow<String?>("w1")
    val splashCountdown = MutableStateFlow(4) // 4 seconds splash
    val liveMatches = MutableStateFlow<List<SportMatch>>(SportDataProvider.matches)
    val standings = MutableStateFlow<List<Standing>>(SportDataProvider.standings)
    val recentAlerts = MutableStateFlow<List<String>>(emptyList())

    // IPTV channels state — starts with the curated catalog and is extended
    // at runtime with the live iptv-org public playlist.
    val iptvChannels = MutableStateFlow<List<IptvChannel>>(SportDataProvider.channels)
    val isLoadingExtraChannels = MutableStateFlow(false)
    val channelSearchQuery = MutableStateFlow("")

    // Picture-in-Picture state surfaced to the Activity host.
    val isPipMode = MutableStateFlow(false)

    val filteredChannels: StateFlow<List<IptvChannel>> = channelSearchQuery
        .combine(iptvChannels) { query, list ->
            if (query.isBlank()) {
                list
            } else {
                list.filter {
                    it.name.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SportDataProvider.channels)

    // Chat observable
    val chatMessages: StateFlow<List<ChatMessage>> = activeMatchId
        .flatMapLatest { matchId ->
            if (matchId != null) {
                dao.getChatMessages(matchId)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Favorite teams list (re-populated on startup as needed)
    val favoriteTeams: StateFlow<List<FavoriteTeam>> = dao.getFavoriteTeams()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Run splash countdown
        viewModelScope.launch {
            while (splashCountdown.value > 0) {
                delay(1000)
                splashCountdown.value -= 1
            }
        }

        // Initialize table of favorite_teams in Room if empty
        viewModelScope.launch {
            dao.getFavoriteTeams().first().let { current ->
                if (current.isEmpty()) {
                    val initialTeams = listOf(
                        FavoriteTeam("ARG", "Argentina", false),
                        FavoriteTeam("BRA", "Brazil", false),
                        FavoriteTeam("FRA", "France", false),
                        FavoriteTeam("GER", "Germany", false),
                        FavoriteTeam("ENG", "England", false),
                        FavoriteTeam("ESP", "Spain", false),
                        FavoriteTeam("JPN", "Japan", false),
                        FavoriteTeam("USA", "USA", false)
                    )
                    initialTeams.forEach { dao.insertFavoriteTeam(it) }
                }
            }
        }

        // Periodically simulate live action, scores updating, goal highlights, and chat banter
        viewModelScope.launch {
            while (true) {
                delay(20000) // Every 20 seconds, a random check for live events
                simulateLiveUpdate()
            }
        }

        // Initialize chat with some default enthusiast commentaries
        viewModelScope.launch {
            matchesWithMockMessages().forEach {
                dao.insertChatMessage(it)
            }
        }

        // Fetch the live iptv-org "sports" + "news" categories on a background
        // dispatcher and append the results to the channel list. Failures are
        // silent — the curated set keeps working offline.
        viewModelScope.launch(Dispatchers.IO) {
            isLoadingExtraChannels.value = true
            val extra = listOf("sports", "news")
                .flatMap { runCatching { IptvRepository.fetchExtraCategory(it, limit = 18) }.getOrDefault(emptyList()) }
                .distinctBy { it.streamUrl }
            if (extra.isNotEmpty()) {
                iptvChannels.value = iptvChannels.value + extra
            }
            isLoadingExtraChannels.value = false
        }
    }

    fun setPipMode(enabled: Boolean) { isPipMode.value = enabled }

    private suspend fun simulateLiveUpdate() {
        val currentLives = liveMatches.value.map { it.copy() }
        val liveItems = currentLives.filter { it.status == "LIVE" }
        if (liveItems.isEmpty()) return

        // Pick one random match to score a goals
        val matchToUpdate = liveItems.random()
        val scoreForA = Random.nextBoolean()
        var scorerName = ""

        if (scoreForA) {
            matchToUpdate.scoreA += 1
            scorerName = matchToUpdate.teamA
        } else {
            matchToUpdate.scoreB += 1
            scorerName = matchToUpdate.teamB
        }

        // Update matches
        liveMatches.value = currentLives.map {
            if (it.id == matchToUpdate.id) matchToUpdate else it
        }

        // Check favorite teams to send real-time notification
        val favTeams = dao.getFavoriteTeams().first().filter { it.isFavorite }.map { it.id }
        val isFavAlert = favTeams.contains(matchToUpdate.favoriteRequiredId) || 
                         (matchToUpdate.id == "w1" && favTeams.contains("ARG")) || // Link match teams to key teamId
                         (matchToUpdate.id == "w2" && favTeams.contains("BRA"))

        val localizedGoal = if (currentLanguage.value == "es") "¡¡¡GOOOOL!!! de" 
                            else if (currentLanguage.value == "ar") "هدف لصالح!!!" 
                            else if (currentLanguage.value == "fr") "BUT POUR!!!" 
                            else "GOAL FOR!!!"

        val alertMsg = "🔥 $localizedGoal $scorerName! (${matchToUpdate.teamA} ${matchToUpdate.scoreA} - ${matchToUpdate.scoreB} ${matchToUpdate.teamB}) at ${matchToUpdate.timeRemaining}"
        
        recentAlerts.value = listOf(alertMsg) + recentAlerts.value.take(4)

        // Inject high energy chat response automatically
        val customAuthor = listOf("Kaka_Fan99", "Lionel_Goat", "NeymarJR_Fan", "Mbappe_Speedy", "EnglandFanatic").random()
        dao.insertChatMessage(
            ChatMessage(
                author = customAuthor,
                role = "fan",
                message = "GOOOOOOAAAAAALLLLLL!!! $scorerName!!! ⚽🎉💥",
                matchId = matchToUpdate.id,
                language = currentLanguage.value
            )
        )
    }

    fun toggleFavoriteTeam(teamId: String) {
        viewModelScope.launch {
            val favs = favoriteTeams.value
            val target = favs.find { it.id == teamId }
            if (target != null) {
                dao.updateFavoriteStatus(teamId, !target.isFavorite)
                val localizedAlert = if (currentLanguage.value == "es") "Siguiendo a" 
                                      else if (currentLanguage.value == "ar") "تم تفعيل التنبيهات لـ"
                                      else if (currentLanguage.value == "fr") "Suivi de"
                                      else "Subscribed to live events for"
                recentAlerts.value = listOf("🔔 $localizedAlert ${target.name}!") + recentAlerts.value.take(4)
            }
        }
    }

    fun setLanguage(lang: String) {
        currentLanguage.value = lang
    }

    fun getTranslation(key: String): String {
        val lang = currentLanguage.value
        return SportDataProvider.translations[lang]?.get(key)
            ?: SportDataProvider.translations["en"]?.get(key)
            ?: key
    }

    fun clearAlerts() {
        recentAlerts.value = emptyList()
    }

    fun selectMatch(matchId: String) {
        activeMatchId.value = matchId
    }

    fun sendChatMessage(messageStr: String) {
        val matchId = activeMatchId.value ?: return
        if (messageStr.trim().isEmpty()) return

        viewModelScope.launch {
            // 1. Insert user message
            val userMsg = ChatMessage(
                author = "Me (You)",
                role = "user",
                message = messageStr,
                matchId = matchId,
                language = currentLanguage.value
            )
            dao.insertChatMessage(userMsg)

            // 2. Play immersive fan response using Gemini AI in background!
            val selectedMatch = liveMatches.value.find { it.id == matchId } ?: return@launch
            val responseText = GeminiChatSimulator.getAiFanBanter(selectedMatch, messageStr, currentLanguage.value)
            
            val aiResponseMsg = ChatMessage(
                author = "ArenaCommentator",
                role = "AI",
                message = responseText,
                matchId = matchId,
                language = currentLanguage.value
            )
            dao.insertChatMessage(aiResponseMsg)
        }
    }

    private fun matchesWithMockMessages(): List<ChatMessage> {
        return listOf(
            ChatMessage(author = "SuperFan_Arg", role = "fan", message = "Vamos Vamos Argentina! 🇦🇷 What a beautiful day for the World Cup!", matchId = "w1", language = "en"),
            ChatMessage(author = "LeBleu_Paris", role = "fan", message = "Allez les Bleus! Mbappé hat-trick incoming! 🇫🇷⚽", matchId = "w1", language = "en"),
            ChatMessage(author = "SambaGucho", role = "fan", message = "Penta campeão! Brazil's midfield is looking extremely solid today! 🇧🇷💎", matchId = "w2", language = "en"),
            ChatMessage(author = "Kaiser_12", role = "fan", message = "Auf geht's Deutschland! Strong tactical pressing.", matchId = "w2", language = "en")
        )
    }
}

class SportsViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SportsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return SportsViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
