package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppState
import com.example.data.LeaderboardEntry

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen() {
    val trustScore by AppState.trustScore.collectAsState()
    val reportsCount by AppState.userReportsCount.collectAsState()
    val upvotesCount by AppState.userUpvotesCount.collectAsState()
    val streakCount by AppState.userStreak.collectAsState()
    val leaderboardList by AppState.leaderboard.collectAsState(initial = emptyList())

    val rankName = AppState.getTrustRankName(trustScore)

    // Calculate progression details
    val (prevThreshold, nextThreshold, nextRankName) = when {
        trustScore < 300 -> Triple(0, 300, "Silver Sentinel")
        trustScore < 500 -> Triple(300, 500, "Gold Guardian")
        trustScore < 700 -> Triple(500, 700, "Emerald Elite")
        trustScore < 900 -> Triple(700, 900, "Cosmic Captain")
        else -> Triple(900, 1500, "Interstellar Overlord")
    }
    val progressFraction = ((trustScore - prevThreshold).toFloat() / (nextThreshold - prevThreshold).toFloat()).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CenterAlignedTopAppBar(
            title = { Text("Profile & Community", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(bottom = 110.dp)
        ) {
            // PROFILE CARD
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .shadow(12.dp, RoundedCornerShape(28.dp), spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Header Gradient Strip
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondary)
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Avatar overlapping the gradient block
                            Box(
                                modifier = Modifier
                                    .offset(y = (-56).dp)
                                    .size(80.dp)
                                    .shadow(8.dp, CircleShape)
                                    .border(4.dp, MaterialTheme.colorScheme.onPrimary, CircleShape)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surfaceVariant)
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "AK",
                                    color = MaterialTheme.colorScheme.secondary, // Cyber neon green
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.offset(y = (-40).dp)
                            ) {
                                Text(
                                    text = "Aravind K.",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(6.dp))

                                // Trust Rank Badge
                                Box(
                                    modifier = Modifier
                                        .shadow(4.dp, RoundedCornerShape(50), spotColor = MaterialTheme.colorScheme.secondary)
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondary)
                                            ),
                                            shape = RoundedCornerShape(50)
                                        )
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MilitaryTech,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = rankName.uppercase(),
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.5.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                // Level progression bar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "$trustScore Points",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Next: $nextRankName ($nextThreshold pts)",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { progressFraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = Color(0xFFE0E0E0)
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // Stats Grid
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    ProfileStatItem(
                                        icon = Icons.Default.Campaign,
                                        value = reportsCount.toString(),
                                        label = "Reports",
                                        tint = MaterialTheme.colorScheme.secondary
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(40.dp)
                                            .background(Color(0xFFE0E0E0))
                                    )
                                    ProfileStatItem(
                                        icon = Icons.Default.ThumbUp,
                                        value = upvotesCount.toString(),
                                        label = "Upvotes",
                                        tint = Color(0xFFFF9800)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(1.dp)
                                            .height(40.dp)
                                            .background(Color(0xFFE0E0E0))
                                    )
                                    ProfileStatItem(
                                        icon = Icons.Default.Whatshot,
                                        value = "$streakCount Days",
                                        label = "Streak",
                                        tint = Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // LEADERBOARD HEADER
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "COMMUNITY LEADERBOARD",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFF1F8E9))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "LIVE RANKINGS",
                            color = Color(0xFF33691E),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }
            }

            // LEADERBOARD LIST
            items(leaderboardList) { entry ->
                LeaderboardCard(entry = entry)
            }
        }
    }
}

@Composable
fun ProfileStatItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun LeaderboardCard(entry: LeaderboardEntry) {
    val containerColor = if (entry.isCurrentUser) {
        Color(0xFFF8FAFC)
    } else {
        MaterialTheme.colorScheme.onPrimary
    }

    val borderModifier = if (entry.isCurrentUser) {
        Modifier.border(
            width = 2.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondary)
            ),
            shape = RoundedCornerShape(20.dp)
        )
    } else {
        Modifier
    }

    val rankIconColor = when (entry.rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> Color.Transparent
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .then(borderModifier)
            .shadow(
                elevation = if (entry.isCurrentUser) 6.dp else 1.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Rank Number or Medal
            Box(
                modifier = Modifier
                    .size(36.dp),
                contentAlignment = Alignment.Center
            ) {
                if (entry.rank <= 3) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Rank Medal",
                        tint = rankIconColor,
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    Text(
                        text = "#${entry.rank}",
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Avatar circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (entry.isCurrentUser) {
                            Brush.linearGradient(colors = listOf(MaterialTheme.colorScheme.onSurface, MaterialTheme.colorScheme.surfaceVariant))
                        } else {
                            Brush.linearGradient(colors = listOf(Color(0xFFF1F5F9), Color(0xFFE0E0E0)))
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.avatarLetters,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (entry.isCurrentUser) MaterialTheme.colorScheme.secondary else Color(0xFF475569)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Name and Badge
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = entry.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (entry.isCurrentUser) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFF1F8E9))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "YOU",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF059669)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MilitaryTech,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = entry.trustRankName,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Score Badge
            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = "${entry.trustScore}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "${entry.reportsCount} reps",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
