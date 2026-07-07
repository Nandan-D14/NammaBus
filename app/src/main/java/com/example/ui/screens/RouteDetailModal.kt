package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.BusRoute
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RouteDetailModal(
    route: BusRoute,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    // Dialog displaying from bottom to top
    Dialog(
        onDismissRequest = {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable { onDismiss() },
            contentAlignment = Alignment.BottomCenter
        ) {
            // Main sliding-up container
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.92f)
                    .clickable(enabled = false) {} // Prevent click-through
                    .shadow(24.dp, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F172A) // Sleek space-navy base
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 16.dp)
                ) {
                    // Pull handles and Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp, bottom = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 48.dp, height = 4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.DarkGray)
                        )
                    }

                    // Header row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFF00E5FF), Color(0xFF006A6A))
                                        )
                                    )
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = route.routeNumber,
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "to ${route.destination}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Status: arriving in ${route.eta}",
                                    fontSize = 12.sp,
                                    color = Color(0xFF00E5FF)
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDismiss()
                            },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFF1E293B))
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }

                    HorizontalDivider(color = Color(0xFF1E293B), modifier = Modifier.padding(vertical = 8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // AI ANALYTICS SUMMARY HERO
                        item {
                            RouteAIHeroCard(routeNumber = route.routeNumber)
                        }

                        // SCHEDULES & TIMINGS
                        item {
                            TimingCardSection(route = route)
                        }

                        // CROWDEDNESS FORECAST
                        item {
                            CrowdProfileSection(currentLevel = route.crowdLevel)
                        }

                        // AIR QUALITY INDEX
                        item {
                            AirQualitySection()
                        }

                        // FARES & TICKETING
                        item {
                            FarePricingSection()
                        }

                        // REVIEWS
                        item {
                            ReviewsSection(routeNumber = route.routeNumber)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RouteAIHeroCard(routeNumber: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFF00E5FF), Color(0xFF39FF14))
                ),
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color(0xFF39FF14),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI COPILOT METRICS",
                    color = Color(0xFF39FF14),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.2.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Based on local signals, route $routeNumber has high overall consistency today. Air filters inside are operating at maximum capacity, and delays near bottlenecks are down by 15%. Recommended departure is within 8 minutes to secure optimal seating.",
                color = Color.LightGray,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun TimingCardSection(route: BusRoute) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            DetailHeader(icon = Icons.Default.Schedule, title = "Timings & Schedules", tint = Color(0xFF00E5FF))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TimingBullet(label = "First Bus", time = "05:30 AM")
                TimingBullet(label = "Last Bus", time = "10:45 PM")
                TimingBullet(label = "Peak Frequency", time = "Every 8 mins")
            }

            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A))
                    .padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF39FF14),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Next arrival in ${route.eta} is on-time.",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
fun TimingBullet(label: String, time: String) {
    Column {
        Text(text = label, color = Color.Gray, fontSize = 11.sp)
        Text(text = time, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun CrowdProfileSection(currentLevel: String) {
    val (color, label, index) = when (currentLevel.lowercase()) {
        "empty", "light" -> Triple(Color(0xFF10B981), "Light (10-30% occupancy)", 0.2f)
        "moderate" -> Triple(Color(0xFFF59E0B), "Moderate (45-65% occupancy)", 0.55f)
        "full", "crowded" -> Triple(Color(0xFFEF4444), "Highly Crowded (85-98% occupancy)", 0.9f)
        else -> Triple(Color.Gray, "Unknown", 0.1f)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            DetailHeader(icon = Icons.Default.Groups, title = "Crowdedness Profile", tint = Color(0xFFEF4444))
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Current State: $label",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Graph representation: Hourly predictions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                val hours = listOf("08:00 AM", "11:00 AM", "02:00 PM", "05:00 PM", "08:00 PM")
                val values = listOf(0.95f, 0.40f, 0.30f, 0.88f, 0.45f)

                values.forEachIndexed { i, valFraction ->
                    val isCurrentTime = i == 0 // simulated current block is 8:00 AM based on metadata
                    val blockColor = if (isCurrentTime) color else Color.Gray.copy(alpha = 0.5f)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(12.dp)
                                .fillMaxHeight(valFraction)
                                .clip(RoundedCornerShape(50))
                                .background(blockColor)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = hours[i].substringBefore(" "),
                            fontSize = 9.sp,
                            color = if (isCurrentTime) Color.White else Color.Gray
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AirQualitySection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            DetailHeader(icon = Icons.Default.Air, title = "On-Board Environment", tint = Color(0xFF10B981))
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Air Quality Index", color = Color.Gray, fontSize = 11.sp)
                    Text(text = "AQI 24 - Healthy", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "CO2 Sensors", color = Color.Gray, fontSize = 11.sp)
                    Text(text = "520 ppm (Ideal)", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .fillMaxWidth()
            ) {
                Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "HEPA & Active Charcoal filters are turned ON.",
                    color = Color.LightGray,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun FarePricingSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            DetailHeader(icon = Icons.Default.ConfirmationNumber, title = "Fares & Payment Modes", tint = Color(0xFFFFB300))
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Base Fare", color = Color.Gray, fontSize = 11.sp)
                    Text(text = "₹15.00", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Column {
                    Text(text = "AC Volvos", color = Color.Gray, fontSize = 11.sp)
                    Text(text = "₹35.00", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "Transit Pass", color = Color.Gray, fontSize = 11.sp)
                    Text(text = "Accepted", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Scan QR or tap your digital SmartPass near the gate to board directly. Cash & UPI are accepted on-board.",
                color = Color.Gray,
                fontSize = 11.sp,
                lineHeight = 15.sp
            )
        }
    }
}

@Composable
fun ReviewsSection(routeNumber: String) {
    val reviews = remember(routeNumber) {
        when (routeNumber) {
            "500D" -> listOf(
                ReviewItem("Srinivas M.", 5, "Extremely clean and arrived on time at Silk Board stop."),
                ReviewItem("Anusha G.", 4, "Slightly crowded but the Volvo AC was strong. Very comfortable ride.")
            )
            "335E" -> listOf(
                ReviewItem("Preeti", 5, "Amazing consistency! The live tracking ETA was accurate to the second."),
                ReviewItem("Vijay K.", 3, "Too many people standing near ITPL. Commute is fast but prepare to stand.")
            )
            else -> listOf(
                ReviewItem("Aravind", 4, "A clean alternative route. App tracking is extremely helpful!"),
                ReviewItem("Rohan P.", 5, "Fast transit, comfortable and safe. Trust score checks out!")
            )
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            DetailHeader(icon = Icons.Default.RateReview, title = "Passenger Feedbacks", tint = Color(0xFF00E5FF))
            Spacer(modifier = Modifier.height(14.dp))

            reviews.forEachIndexed { index, review ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0F172A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = review.userName.take(2).uppercase(),
                            color = Color(0xFF39FF14),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = review.userName, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Row {
                                repeat(review.rating) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Color(0xFFFFB300), modifier = Modifier.size(10.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(text = review.text, color = Color.LightGray, fontSize = 12.sp, lineHeight = 16.sp)
                    }
                }
                if (index < reviews.lastIndex) {
                    HorizontalDivider(color = Color(0xFF0F172A), modifier = Modifier.padding(vertical = 12.dp))
                }
            }
        }
    }
}

data class ReviewItem(val userName: String, val rating: Int, val text: String)

@Composable
fun DetailHeader(icon: ImageVector, title: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}
