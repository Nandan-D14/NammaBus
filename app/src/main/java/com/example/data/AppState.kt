package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

object AppState {
    init {
        TelemetryService.startSimulation()
    }

    private val defaultRoutes = listOf(
        BusRoute("500D", "Hebbal", "Silk Board", "12 min", 94, "Moderate"),
        BusRoute("335E", "Majestic", "Whitefield", "4 min", 98, "Full"),
        BusRoute("G-3", "Brigade Road", "Electronic City", "22 min", 85, "Light"),
        BusRoute("201", "Domlur", "Hebbal", "8 min", 91, "Light"),
        BusRoute("356F", "Electronic City", "Indiranagar", "15 min", 88, "Moderate"),
        BusRoute("K-1", "Koramangala", "Majestic", "18 min", 90, "Crowded")
    )

    private val defaultSignals = listOf(
        CommunitySignal("Bus 201 reached Hebbal", "Rahul", "3 mins ago", true, 12, "location"),
        CommunitySignal("Route Diverted at Indiranagar", "Anjali", "12 mins ago", true, 45, "alert"),
        CommunitySignal("Heavy Waterlogging near Silk Board", "Vijay", "25 mins ago", true, 34, "alert")
    )

    private val _trustScore = MutableStateFlow(450)
    val trustScore = _trustScore.asStateFlow()

    private val _userReportsCount = MutableStateFlow(8)
    val userReportsCount = _userReportsCount.asStateFlow()

    private val _userUpvotesCount = MutableStateFlow(124)
    val userUpvotesCount = _userUpvotesCount.asStateFlow()

    private val _userStreak = MutableStateFlow(5)
    val userStreak = _userStreak.asStateFlow()

    fun getTrustRankName(score: Int): String {
        return when {
            score < 300 -> "Bronze Voyager"
            score < 500 -> "Silver Sentinel"
            score < 700 -> "Gold Guardian"
            score < 900 -> "Emerald Elite"
            else -> "Cosmic Captain"
        }
    }

    private val staticCompetitors = listOf(
        LeaderboardEntry(1, "Sanjana Rao", "SR", 24, 412, 920, "Cosmic Captain"),
        LeaderboardEntry(2, "Karthik M.", "KM", 18, 290, 780, "Emerald Elite"),
        LeaderboardEntry(3, "Neha Sharma", "NS", 15, 210, 680, "Gold Guardian"),
        LeaderboardEntry(5, "Rahul Gupta", "RG", 6, 88, 380, "Silver Sentinel"),
        LeaderboardEntry(6, "Anjali Sen", "AS", 4, 45, 290, "Bronze Voyager")
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _allRoutes = MutableStateFlow(defaultRoutes)
    val allRoutes = _allRoutes.asStateFlow()

    private val _signals = MutableStateFlow(defaultSignals)
    val signals = _signals.asStateFlow()

    private val _aiQuery = MutableStateFlow<String?>(null)
    val aiQuery = _aiQuery.asStateFlow()

    fun triggerVoiceQuery(query: String) {
        _aiQuery.value = query
    }

    fun clearVoiceQuery() {
        _aiQuery.value = null
    }

    fun incrementTrustScore(amount: Int) {
        _trustScore.value += amount
    }

    val leaderboard = kotlinx.coroutines.flow.combine(
        _trustScore,
        _userReportsCount,
        _userUpvotesCount
    ) { score, reports, upvotes ->
        val currentUserEntry = LeaderboardEntry(
            rank = 0,
            name = "You (Aravind K.)",
            avatarLetters = "AK",
            reportsCount = reports,
            upvotesCount = upvotes,
            trustScore = score,
            trustRankName = getTrustRankName(score),
            isCurrentUser = true
        )
        (staticCompetitors + currentUserEntry)
            .sortedByDescending { it.trustScore }
            .mapIndexed { index, entry ->
                entry.copy(rank = index + 1)
            }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateRoutes(routes: List<BusRoute>) {
        _allRoutes.value = routes
    }

    fun addSimulatedSignal(title: String, type: String, user: String) {
        val newSignal = CommunitySignal(
            title = title,
            user = user,
            time = "Just now",
            isVerified = false,
            upvotes = Random.nextInt(2, 12),
            type = type
        )
        _signals.value = listOf(newSignal) + _signals.value
    }

    fun submitSignal(title: String, type: String, user: String = "You") {
        val newSignal = CommunitySignal(
            title = title,
            user = user,
            time = "Just now",
            isVerified = true,
            upvotes = 0,
            type = type
        )
        _signals.value = listOf(newSignal) + _signals.value
        _userReportsCount.value += 1
        incrementTrustScore(50) // Reward community contribution
    }
}
