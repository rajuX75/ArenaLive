package com.example.data

data class IptvChannel(
    val id: String,
    val name: String,
    val category: String,
    val streamUrl: String,
    val viewers: String,
    val isLive: Boolean,
    val languageCode: String = "en",
    val flag: String = "📺"
)

data class SportMatch(
    val id: String,
    val teamA: String,
    val teamB: String,
    val flagA: String, // Emoji flags
    val flagB: String,
    var scoreA: Int,
    var scoreB: Int,
    val status: String, // "LIVE", "UPCOMING", "FINISHED"
    val timeRemaining: String,
    val eventName: String,
    val videoUrl: String,
    val audioFeeds: Map<String, String> = emptyMap(), // Language Code to Audio stream name/URL
    val favoriteRequiredId: String, // ARG, BRA, etc. to link favorites
    val matchStatTime: String = "Live Feed"
)

data class Standing(
    val rank: Int,
    val team: String,
    val flag: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val points: Int,
    val goalDifference: String
)

object SportDataProvider {
    // Standard secure open test streams for sports demo/live streaming
    private const val STREAM_HLS_1 = "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"
    private const val STREAM_HLS_2 = "https://playertest.longtailvideo.com/adaptive/elephants_dream/elephants_dream.m3u8"
    private const val STREAM_HLS_3 = "https://playertest.longtailvideo.com/adaptive/bipbop/bipbopall.m3u8"
    private const val STREAM_HLS_4 = "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"

    val matches = listOf(
        SportMatch(
            id = "w1",
            teamA = "Argentina",
            teamB = "France",
            flagA = "🇦🇷",
            flagB = "🇫🇷",
            scoreA = 2,
            scoreB = 2,
            status = "LIVE",
            timeRemaining = "81'",
            eventName = "FIFA World Cup - Final Round",
            videoUrl = STREAM_HLS_1,
            audioFeeds = mapOf(
                "en" to "English (Peter Drury)",
                "es" to "Español (Andrés Cantor)",
                "ar" to "العربية (حفيظ دراجي)",
                "fr" to "Français (Grégoire Margotton)"
            ),
            favoriteRequiredId = "ARG"
        ),
        SportMatch(
            id = "w2",
            teamA = "Brazil",
            teamB = "Germany",
            flagA = "🇧🇷",
            flagB = "🇩🇪",
            scoreA = 1,
            scoreB = 0,
            status = "LIVE",
            timeRemaining = "34'",
            eventName = "FIFA World Cup - Group Stage",
            videoUrl = STREAM_HLS_2,
            audioFeeds = mapOf(
                "en" to "English (Clive Tyldesley)",
                "es" to "Español (Christian Martinoli)",
                "ar" to "العربية (رؤوف خليف)",
                "fr" to "Français (Bixente Lizarazu)"
            ),
            favoriteRequiredId = "BRA"
        ),
        SportMatch(
            id = "w3",
            teamA = "England",
            teamB = "Spain",
            flagA = "🏴󠁧󠁢󠁥󠁮󠁧󠁿",
            flagB = "🇪🇸",
            scoreA = 0,
            scoreB = 0,
            status = "UPCOMING",
            timeRemaining = "June 14, 21:00",
            eventName = "FIFA World Cup - Group Stage",
            videoUrl = STREAM_HLS_3,
            audioFeeds = mapOf(
                "en" to "English (Gary Neville)",
                "es" to "Español (Carlos Martinez)",
                "ar" to "العربية (خليل البلوشي)",
                "fr" to "Français (Benjamin Silva)"
            ),
            favoriteRequiredId = "ENG"
        ),
        SportMatch(
            id = "w4",
            teamA = "Japan",
            teamB = "USA",
            flagA = "🇯🇵",
            flagB = "🇺🇸",
            scoreA = 0,
            scoreB = 0,
            status = "UPCOMING",
            timeRemaining = "June 15, 18:00",
            eventName = "FIFA World Cup - Group Stage",
            videoUrl = STREAM_HLS_4,
            audioFeeds = mapOf(
                "en" to "English (John Strong)",
                "es" to "Español (Mariano Closs)",
                "ar" to "العربية (فارس عوض)",
                "fr" to "Français (David Berger)"
            ),
            favoriteRequiredId = "JPN"
        )
    )

    val channels = listOf(
        IptvChannel(
            id = "c1",
            name = "Arena Sports 1 HD",
            category = "World Cup Live",
            streamUrl = STREAM_HLS_1,
            viewers = "1.2M",
            isLive = true,
            languageCode = "en",
            flag = "⚽"
        ),
        IptvChannel(
            id = "c2",
            name = "TeleDeportes Latam",
            category = "Copa América Live",
            streamUrl = STREAM_HLS_2,
            viewers = "840K",
            isLive = true,
            languageCode = "es",
            flag = "🏆"
        ),
        IptvChannel(
            id = "c3",
            name = "BeIN Sports Arabia",
            category = "AFC & Arab Cup",
            streamUrl = STREAM_HLS_3,
            viewers = "2.1M",
            isLive = true,
            languageCode = "ar",
            flag = "📺"
        ),
        IptvChannel(
            id = "c4",
            name = "Canal+ France Sport",
            category = "UEFA Euro Live",
            streamUrl = STREAM_HLS_4,
            viewers = "450K",
            isLive = true,
            languageCode = "fr",
            flag = "⚡"
        ),
        IptvChannel(
            id = "c5",
            name = "Sky Sports Football",
            category = "English Premier",
            streamUrl = STREAM_HLS_1,
            viewers = "950K",
            isLive = true,
            languageCode = "en",
            flag = "🏴"
        ),
        IptvChannel(
            id = "c6",
            name = "RTVE Deportes Spain",
            category = "La Liga Special",
            streamUrl = STREAM_HLS_2,
            viewers = "310K",
            isLive = false,
            languageCode = "es",
            flag = "🇪🇸"
        ),
        IptvChannel(
            id = "c7",
            name = "Futbol Matchday Classics",
            category = "Legends TV",
            streamUrl = STREAM_HLS_3,
            viewers = "120K",
            isLive = true,
            languageCode = "en",
            flag = "🎞️"
        ),
        IptvChannel(
            id = "c8",
            name = "Fox Soccer Plus Us",
            category = "Gold Cup Live",
            streamUrl = STREAM_HLS_4,
            viewers = "15K",
            isLive = false,
            languageCode = "en",
            flag = "🇺🇸"
        ),
        // BANGLADESH (BD) LOCAL TV CHANNELS
        IptvChannel(
            id = "c9",
            name = "Somoy TV",
            category = "BD News Live",
            streamUrl = "https://live.unified-streaming.com/loop/loop.isml/.m3u8",
            viewers = "5.3M",
            isLive = true,
            languageCode = "bn",
            flag = "🇧🇩"
        ),
        IptvChannel(
            id = "c10",
            name = "Jamuna TV",
            category = "BD News Live",
            streamUrl = STREAM_HLS_1,
            viewers = "3.2M",
            isLive = true,
            languageCode = "bn",
            flag = "🇧🇩"
        ),
        IptvChannel(
            id = "c11",
            name = "BTV World",
            category = "BD National TV",
            streamUrl = STREAM_HLS_2,
            viewers = "4.5M",
            isLive = true,
            languageCode = "bn",
            flag = "🇧🇩"
        ),
        IptvChannel(
            id = "c12",
            name = "Gazi TV (GTV)",
            category = "Live Cricket & BD Shows",
            streamUrl = STREAM_HLS_3,
            viewers = "2.8M",
            isLive = true,
            languageCode = "bn",
            flag = "🇧🇩"
        ),
        IptvChannel(
            id = "c13",
            name = "T Sports Live",
            category = "BD Premier League & IPL",
            streamUrl = STREAM_HLS_4,
            viewers = "6.1M",
            isLive = true,
            languageCode = "bn",
            flag = "🇧🇩"
        ),
        IptvChannel(
            id = "c14",
            name = "Channel i",
            category = "BD Entertainment",
            streamUrl = "https://cph-pms-dvr.s3.amazonaws.com/cph_pms_dvr/manifest.m3u8",
            viewers = "1.9M",
            isLive = true,
            languageCode = "bn",
            flag = "🇧🇩"
        ),
        IptvChannel(
            id = "c15",
            name = "Independent TV",
            category = "BD Live News",
            streamUrl = STREAM_HLS_1,
            viewers = "850K",
            isLive = true,
            languageCode = "bn",
            flag = "🇧🇩"
        ),
        // ALL LIVE SPORTS CHANNELS (INTERNATIONAL)
        IptvChannel(
            id = "c16",
            name = "Star Sports 1 HD",
            category = "Cricket & Kabaddi",
            streamUrl = STREAM_HLS_2,
            viewers = "10.4M",
            isLive = true,
            languageCode = "en",
            flag = "🏏"
        ),
        IptvChannel(
            id = "c17",
            name = "Sony Sports Ten 1",
            category = "UEFA Champions League",
            streamUrl = STREAM_HLS_3,
            viewers = "4.2M",
            isLive = true,
            languageCode = "en",
            flag = "🏆"
        ),
        IptvChannel(
            id = "c18",
            name = "Willow Cricket",
            category = "T20 International Live",
            streamUrl = STREAM_HLS_4,
            viewers = "1.5M",
            isLive = true,
            languageCode = "en",
            flag = "🏏"
        ),
        IptvChannel(
            id = "c19",
            name = "Sky Sports Main Event",
            category = "EPL & Formula 1",
            streamUrl = STREAM_HLS_1,
            viewers = "7.8M",
            isLive = true,
            languageCode = "en",
            flag = "⚽"
        ),
        IptvChannel(
            id = "c20",
            name = "BeIN Sports 1 HD",
            category = "La Liga & Serie A",
            streamUrl = STREAM_HLS_2,
            viewers = "9.2M",
            isLive = true,
            languageCode = "en",
            flag = "⚡"
        ),
        IptvChannel(
            id = "c21",
            name = "ESPN Live HD",
            category = "NBA, NFL & UFC",
            streamUrl = STREAM_HLS_3,
            viewers = "5.5M",
            isLive = true,
            languageCode = "en",
            flag = "🏀"
        )
    )

    val standings = listOf(
        Standing(1, "Argentina", "🇦🇷", 3, 2, 1, 0, 7, "+4"),
        Standing(2, "Brazil", "🇧🇷", 3, 2, 0, 1, 6, "+2"),
        Standing(3, "France", "🇫🇷", 3, 1, 1, 1, 4, "+1"),
        Standing(4, "Spain", "🇪🇸", 3, 1, 0, 2, 3, "-1"),
        Standing(5, "Germany", "🇩🇪", 3, 1, 0, 2, 3, "-2"),
        Standing(6, "England", "🏴󠁧󠁢󠁥󠁮󠁧󠁿", 3, 1, 0, 2, 3, "-2"),
        Standing(7, "Japan", "🇯🇵", 3, 0, 2, 1, 2, "-1"),
        Standing(8, "USA", "🇺🇸", 3, 0, 2, 1, 2, "-3")
    )

    val languages = mapOf(
        "en" to "English",
        "es" to "Español",
        "ar" to "العربية",
        "fr" to "Français"
    )

    // Multi-language UI translations
    val translations = mapOf(
        "en" to mapOf(
            "app_title" to "ArenaLive",
            "countdown_prefix" to "FIFA World Cup Starts In",
            "upcoming" to "Upcoming Matches",
            "live" to "LIVE NOW",
            "standings" to "Standings",
            "favorite_teams" to "My Favorites",
            "immersive_stream" to "Live Immersive Stream",
            "chat_title" to "Fan Live Chat",
            "chat_placeholder" to "Send cheer or text...",
            "share_text" to "Check out the score! %s vs %s: %d-%d on ArenaLive!",
            "countdown_seconds_prefix" to "Ready in",
            "multilang_commentary" to "Audio Commentary",
            "no_favorites" to "Tap teams below to follow and get live alert notifications!",
            "minutes_ago" to "m ago",
            "current_score" to "Current Score",
            "spectators" to "spectators",
            "back" to "Back",
            "all_channels" to "IPTV Channels",
            "possession" to "Possession Momentum",
            "game_intensity" to "Match Intensity Graph",
            "search_channels" to "Search all channels...",
            "nav_live" to "Live",
            "nav_channels" to "Channels",
            "nav_standings" to "Standings",
            "nav_chat" to "TV Chat"
        ),
        "es" to mapOf(
            "app_title" to "ArenaLive",
            "countdown_prefix" to "La Copa Mundial comienza en",
            "upcoming" to "Próximos Partidos",
            "live" to "EN VIVO",
            "standings" to "Clasificación",
            "favorite_teams" to "Mis Favoritos",
            "immersive_stream" to "Transmisión Inmersiva en Vivo",
            "chat_title" to "Chat en Vivo de Fans",
            "chat_placeholder" to "Envía un saludo o texto...",
            "share_text" to "¡Mira el resultado! %s vs %s: %d-%d en ArenaLive!",
            "countdown_seconds_prefix" to "Listo en",
            "multilang_commentary" to "Comentarios de Audio",
            "no_favorites" to "¡Toca los equipos abajo para seguirlos y recibir alertas!",
            "minutes_ago" to "m atrás",
            "current_score" to "Marcador Actual",
            "spectators" to "espectadores",
            "back" to "Atrás",
            "all_channels" to "Canales IPTV",
            "possession" to "Momentum de Posesión",
            "game_intensity" to "Intensidad del Partido",
            "search_channels" to "Buscar canales...",
            "nav_live" to "En Vivo",
            "nav_channels" to "Canales",
            "nav_standings" to "Tablas",
            "nav_chat" to "Chat TV"
        ),
        "ar" to mapOf(
            "app_title" to "الأرينا لايف",
            "countdown_prefix" to "تبدأ بطولة كأس العالم خلال",
            "upcoming" to "المباريات القادمة",
            "live" to "مباشر الآن",
            "standings" to "جدول الترتيب",
            "favorite_teams" to "فرق المفضلة",
            "immersive_stream" to "بث مباشر غامر",
            "chat_title" to "دردشة الجماهير المباشرة",
            "chat_placeholder" to "أرسل تشجيعاً أو نصاً...",
            "share_text" to "شاهد النتيجة! %s ضد %s: %d-%d على الأرينا لايف!",
            "countdown_seconds_prefix" to "جاهز خلال",
            "multilang_commentary" to "التعليق الصوتي واللغة",
            "no_favorites" to "المس الفرق أدناه للمتابعة والحصول على إشعارات البث الحية!",
            "minutes_ago" to "دقيقة مضت",
            "current_score" to "النتيجة الحالية",
            "spectators" to "مشاهد",
            "back" to "رجوع",
            "all_channels" to "قنوات IPTV",
            "possession" to "زخم الاستحواذ والسيطرة",
            "game_intensity" to "مؤشر كثافة وإثارة المباراة",
            "search_channels" to "البحث في القنوات...",
            "nav_live" to "المباشر",
            "nav_channels" to "القنوات",
            "nav_standings" to "الترتيب",
            "nav_chat" to "دردشة القنوات"
        ),
        "fr" to mapOf(
            "app_title" to "ArenaLive",
            "countdown_prefix" to "La Coupe du Monde commence dans",
            "upcoming" to "Matchs à Venir",
            "live" to "EN DIRECT",
            "standings" to "Classement",
            "favorite_teams" to "Mes Favoris",
            "immersive_stream" to "Direct Immersif",
            "chat_title" to "Chat en Direct des Supporters",
            "chat_placeholder" to "Envoyer un message...",
            "share_text" to "Regardez le score! %s vs %s: %d-%d sur ArenaLive!",
            "countdown_seconds_prefix" to "Prêt dans",
            "multilang_commentary" to "Commentaire Audio",
            "no_favorites" to "Appuyez sur les équipes ci-dessous pour les suivre et recevoir des alertes!",
            "minutes_ago" to "m il y a",
            "current_score" to "Score Actuel",
            "spectators" to "spectateurs",
            "back" to "Retour",
            "all_channels" to "Chaînes IPTV",
            "possession" to "Possession & Énergie",
            "game_intensity" to "Intensité de la Rencontre",
            "search_channels" to "Rechercher des chaînes...",
            "nav_live" to "En Direct",
            "nav_channels" to "Chaînes",
            "nav_standings" to "Classement",
            "nav_chat" to "Chat TV"
        )
    )
}
