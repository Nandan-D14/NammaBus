package com.example.data

data class BusRoute(
    val routeNumber: String,
    val source: String,
    val destination: String,
    val eta: String,
    val confidence: Int,
    val crowdLevel: String
)

data class CommunitySignal(
    val title: String,
    val user: String,
    val time: String,
    val isVerified: Boolean,
    val upvotes: Int,
    val type: String
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val avatarLetters: String,
    val reportsCount: Int,
    val upvotesCount: Int,
    val trustScore: Int,
    val trustRankName: String,
    val isCurrentUser: Boolean = false
)
