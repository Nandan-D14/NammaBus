package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.data.AppState
import com.example.data.BusRoute
import com.example.data.CommunitySignal
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(onNavigateToAssistant: () -> Unit, onNavigateToReports: () -> Unit) {
    val haptic = LocalHapticFeedback.current
    val trustScore by AppState.trustScore.collectAsState()
    val searchQuery by AppState.searchQuery.collectAsState()
    val allRoutes by AppState.allRoutes.collectAsState()
    val signals by AppState.signals.collectAsState()

    var activeTrackedRoute by remember { mutableStateOf<BusRoute?>(null) }
    var showVoiceDialog by remember { mutableStateOf(false) }
    var selectedRouteForDetail by remember { mutableStateOf<BusRoute?>(null) }

    // Filter routes based on search destination input
    val filteredRoutes = remember(searchQuery, allRoutes) {
        if (searchQuery.isBlank()) {
            allRoutes
        } else {
            allRoutes.filter {
                it.source.contains(searchQuery, ignoreCase = true) ||
                it.destination.contains(searchQuery, ignoreCase = true) ||
                it.routeNumber.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Subtle Scrolling Notification Ticker
        NotificationTicker()

        // Responsive container: Center content and constrain max width for tablets/larger devices
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                item {
                    InteractiveMapHeader(
                        activeTrackedRoute = activeTrackedRoute,
                        onClearTrack = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeTrackedRoute = null
                        },
                        onSelectRoute = { routeNumber ->
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            val match = allRoutes.find { it.routeNumber == routeNumber }
                            if (match != null) {
                                activeTrackedRoute = if (activeTrackedRoute?.routeNumber == match.routeNumber) null else match
                            }
                        }
                    )
                }
                item {
                    GlassmorphicSearchBar(
                        query = searchQuery,
                        onQueryChange = { AppState.updateSearchQuery(it) }
                    )
                }
                item {
                    SectionTitle("AI Smart Track")
                }
                if (filteredRoutes.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    "No bus routes found for \"$searchQuery\"",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    "Try another source, destination, or check your spelling.",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(filteredRoutes) { route ->
                        BusRouteCard(
                            route = route,
                            isCurrentlyTracked = activeTrackedRoute?.routeNumber == route.routeNumber,
                            onTrackClick = {
                                activeTrackedRoute = if (activeTrackedRoute?.routeNumber == route.routeNumber) {
                                    null
                                } else {
                                    route
                                }
                            },
                            onCardClick = {
                                selectedRouteForDetail = route
                            },
                            onNavigateToReports = onNavigateToReports
                        )
                    }
                }
                item {
                    SectionTitle("Community Pulse")
                }
                items(signals) { signal ->
                    CommunitySignalCard(signal)
                }
                item {
                    TrustScoreWidget(score = trustScore)
                }
            }

            // Pulsing voice FAB, beautifully aligned inside the responsive area
            FloatingVoiceButton(
                onClick = { showVoiceDialog = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp)
            )
        }
    }

    if (showVoiceDialog) {
        VoiceInteractionModal(
            onDismiss = { showVoiceDialog = false },
            onVoiceTranscribed = { text ->
                showVoiceDialog = false
                AppState.triggerVoiceQuery(text)
                onNavigateToAssistant()
            }
        )
    }

    if (selectedRouteForDetail != null) {
        RouteDetailModal(
            route = selectedRouteForDetail!!,
            onDismiss = { selectedRouteForDetail = null }
        )
    }
}

@Composable
fun NotificationTicker() {
    val alerts = listOf(
        "⚠️ Alert: Silk Board Junction Outer Ring Road heavily waterlogged. Delay expected.",
        "🌦️ Weather: Light rain showers forecast across Indiranagar & Whitefield for the next 1 hour.",
        "🚨 Bus Alert: Route 335E lines running near 98% occupancy. AI alternative route G-3 recommended.",
        "💚 Pulse Info: Commuters successfully verified 54 bus routes today. Excellent trust score activity!"
    )
    val tickerText = alerts.joinToString("      •      ")
    val scrollState = rememberScrollState()

    LaunchedEffect(key1 = scrollState.maxValue) {
        if (scrollState.maxValue > 0) {
            while (true) {
                scrollState.scrollTo(0)
                scrollState.animateScrollTo(
                    value = scrollState.maxValue,
                    animationSpec = infiniteRepeatable(
                        animation = tween(
                            durationMillis = 40000,
                            easing = LinearEasing
                        ),
                        repeatMode = RepeatMode.Restart
                    )
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState, enabled = false),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = tickerText,
                color = MaterialTheme.colorScheme.tertiary, // Neon highlight
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun InteractiveMapHeader(
    activeTrackedRoute: BusRoute?,
    onClearTrack: () -> Unit,
    onSelectRoute: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var canvasSize by remember { mutableStateOf(androidx.compose.ui.unit.IntSize.Zero) }

    val infiniteTransition = rememberInfiniteTransition(label = "map_animation")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    // Three distinct animated offsets for living bus simulations
    val markerOffset1 by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "marker_1"
    )

    val markerOffset2 by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "marker_2"
    )

    val markerOffset3 by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "marker_3"
    )

    val roadColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    val trackedRoadColor = MaterialTheme.colorScheme.secondary
    val route500DColor = MaterialTheme.colorScheme.secondary
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary
    val route335EColor = MaterialTheme.colorScheme.tertiary // Emerald Green
    val routeG3Color = Color(0xFFEC4899) // Pink
    val userAnchorColor = MaterialTheme.colorScheme.tertiary
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasSize = it }
                .pointerInput(canvasSize, markerOffset1, markerOffset2, markerOffset3) {
                    detectTapGestures { tapOffset ->
                        val w = canvasSize.width.toFloat()
                        val h = canvasSize.height.toFloat()
                        if (w > 0 && h > 0) {
                            val t1 = markerOffset1
                            val x1 = (1-t1)*(1-t1)*0f + 2*(1-t1)*t1*w*0.5f + t1*t1*w
                            val y1 = (1-t1)*(1-t1)*h*0.35f + 2*(1-t1)*t1*h*0.15f + t1*t1*h*0.45f
                            val pos1 = Offset(x1, y1)

                            val t2 = markerOffset2
                            val x2 = (1-t2)*(1-t2)*w*0.15f + 2*(1-t2)*t2*w*0.4f + t2*t2*w*0.85f
                            val y2 = (1-t2)*(1-t2)*h + 2*(1-t2)*t2*h*0.45f + t2*t2*0f
                            val pos2 = Offset(x2, y2)

                            val t3 = markerOffset3
                            val x3 = (1-t3)*(1-t3)*0f + 2*(1-t3)*t3*w*0.5f + t3*t3*w
                            val y3 = (1-t3)*(1-t3)*h*0.75f + 2*(1-t3)*t3*h*0.9f + t3*t3*h*0.65f
                            val pos3 = Offset(x3, y3)

                            val d1 = (tapOffset - pos1).getDistance()
                            val d2 = (tapOffset - pos2).getDistance()
                            val d3 = (tapOffset - pos3).getDistance()

                            val threshold = 120f // Allow generous touch tolerance around markers
                            when {
                                d1 < threshold && d1 < d2 && d1 < d3 -> {
                                    onSelectRoute("500D")
                                }
                                d2 < threshold && d2 < d1 && d2 < d3 -> {
                                    onSelectRoute("335E")
                                }
                                d3 < threshold && d3 < d1 && d3 < d2 -> {
                                    onSelectRoute("G-3")
                                }
                            }
                        }
                    }
                }
        ) {
            // ROAD 1 Curve
            val path1 = Path().apply {
                moveTo(0f, size.height * 0.35f)
                quadraticTo(
                    size.width * 0.5f, size.height * 0.15f,
                    size.width, size.height * 0.45f
                )
            }
            drawPath(
                path = path1,
                color = if (activeTrackedRoute?.routeNumber == "500D") trackedRoadColor else roadColor,
                style = Stroke(
                    width = if (activeTrackedRoute?.routeNumber == "500D") 8.dp.toPx() else 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            // ROAD 2 Diagonal Curve
            val path2 = Path().apply {
                moveTo(size.width * 0.15f, size.height)
                quadraticTo(
                    size.width * 0.4f, size.height * 0.45f,
                    size.width * 0.85f, 0f
                )
            }
            drawPath(
                path = path2,
                color = if (activeTrackedRoute?.routeNumber == "335E") trackedRoadColor else roadColor,
                style = Stroke(
                    width = if (activeTrackedRoute?.routeNumber == "335E") 8.dp.toPx() else 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            // ROAD 3 Horizontal Arch
            val path3 = Path().apply {
                moveTo(0f, size.height * 0.75f)
                quadraticTo(
                    size.width * 0.5f, size.height * 0.9f,
                    size.width, size.height * 0.65f
                )
            }
            drawPath(
                path = path3,
                color = if (activeTrackedRoute?.routeNumber == "G-3") trackedRoadColor else roadColor,
                style = Stroke(
                    width = if (activeTrackedRoute?.routeNumber == "G-3") 8.dp.toPx() else 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            )

            // Calculate animated bus coordinates
            // Bus 1 (500D)
            val t1 = markerOffset1
            val x1 = (1-t1)*(1-t1)*0f + 2*(1-t1)*t1*size.width*0.5f + t1*t1*size.width
            val y1 = (1-t1)*(1-t1)*size.height*0.35f + 2*(1-t1)*t1*size.height*0.15f + t1*t1*size.height*0.45f
            val busPos1 = Offset(x1, y1)

            // Bus 2 (335E)
            val t2 = markerOffset2
            val x2 = (1-t2)*(1-t2)*size.width*0.15f + 2*(1-t2)*t2*size.width*0.4f + t2*t2*size.width*0.85f
            val y2 = (1-t2)*(1-t2)*size.height + 2*(1-t2)*t2*size.height*0.45f + t2*t2*0f
            val busPos2 = Offset(x2, y2)

            // Bus 3 (G-3)
            val t3 = markerOffset3
            val x3 = (1-t3)*(1-t3)*0f + 2*(1-t3)*t3*size.width*0.5f + t3*t3*size.width
            val y3 = (1-t3)*(1-t3)*size.height*0.75f + 2*(1-t3)*t3*size.height*0.9f + t3*t3*size.height*0.65f
            val busPos3 = Offset(x3, y3)

            // Draw glowing custom bus markers
            // Bus 1: Route 500D Blue
            drawCircle(
                color = route500DColor.copy(alpha = if (activeTrackedRoute?.routeNumber == "500D") pulseAlpha else 0.3f),
                radius = if (activeTrackedRoute?.routeNumber == "500D") 24.dp.toPx() else 14.dp.toPx(),
                center = busPos1
            )
            drawCircle(color = onPrimaryColor, radius = 6.dp.toPx(), center = busPos1)
            drawCircle(color = route500DColor, radius = 4.dp.toPx(), center = busPos1)

            // Bus 2: Route 335E Emerald Green
            drawCircle(
                color = route335EColor.copy(alpha = if (activeTrackedRoute?.routeNumber == "335E") pulseAlpha else 0.3f),
                radius = if (activeTrackedRoute?.routeNumber == "335E") 24.dp.toPx() else 14.dp.toPx(),
                center = busPos2
            )
            drawCircle(color = onPrimaryColor, radius = 6.dp.toPx(), center = busPos2)
            drawCircle(color = route335EColor, radius = 4.dp.toPx(), center = busPos2)

            // Bus 3: Route G-3 Magenta/Pink
            drawCircle(
                color = routeG3Color.copy(alpha = if (activeTrackedRoute?.routeNumber == "G-3") pulseAlpha else 0.3f),
                radius = if (activeTrackedRoute?.routeNumber == "G-3") 24.dp.toPx() else 14.dp.toPx(),
                center = busPos3
            )
            drawCircle(color = onPrimaryColor, radius = 6.dp.toPx(), center = busPos3)
            drawCircle(color = routeG3Color, radius = 4.dp.toPx(), center = busPos3)

            // Draw User Base Station Anchor
            val stationPos = Offset(size.width * 0.45f, size.height * 0.55f)
            drawCircle(color = onPrimaryColor.copy(alpha = 0.2f), radius = 18.dp.toPx(), center = stationPos)
            drawCircle(color = userAnchorColor, radius = 6.dp.toPx(), center = stationPos)

            // Active Track Target Overlay
            if (activeTrackedRoute != null) {
                val targetBusPos = when (activeTrackedRoute.routeNumber) {
                    "500D" -> busPos1
                    "335E" -> busPos2
                    else -> busPos3
                }
                // Connect bus tracking vector
                drawLine(
                    color = userAnchorColor,
                    start = stationPos,
                    end = targetBusPos,
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        floatArrayOf(10f, 10f), 0f
                    )
                )
            }
        }

        // Dark-to-translucent background visual wash
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.95f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.tertiary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "LIVE COMMUTER INTELLIGENCE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (activeTrackedRoute != null) "Tracking Active: Route ${activeTrackedRoute.routeNumber}" else "Bengaluru Transport Network",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (activeTrackedRoute != null) {
                Text(
                    text = "Connecting to live community telemetry...",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.clickable { onClearTrack() }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlassmorphicSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    if (it != query) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onQueryChange(it)
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search routes, source, or destination...", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onQueryChange("")
                        }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive Suggestion Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Silk Board", "Whitefield", "Indiranagar").forEach { chipLabel ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (query.equals(chipLabel, ignoreCase = true)) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color(0xFFE0E0E0)
                                }
                            )
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (query.equals(chipLabel, ignoreCase = true)) {
                                    onQueryChange("")
                                } else {
                                    onQueryChange(chipLabel)
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = chipLabel,
                            color = if (query.equals(chipLabel, ignoreCase = true)) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FloatingVoiceButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val infiniteTransition = rememberInfiniteTransition(label = "voice_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "voice_pulse_anim"
    )

    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp * pulseScale)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
        )
        FloatingActionButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                onClick()
            },
            containerColor = MaterialTheme.colorScheme.primary,
            shape = RoundedCornerShape(50),
            modifier = Modifier.size(56.dp)
        ) {
            Icon(Icons.Default.Mic, contentDescription = "Voice Assistant", tint = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

@Composable
fun VoiceInteractionModal(
    onDismiss: () -> Unit,
    onVoiceTranscribed: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var displayStatus by remember { mutableStateOf("Listening...") }
    var detectedWords by remember { mutableStateOf("") }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse_radar")
    val radarScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar"
    )
    val radarAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_alpha"
    )

    LaunchedEffect(Unit) {
        delay(1200)
        displayStatus = "Transcribing speech..."
        detectedWords = "\"Is Route 500D crowded right now?\""
        delay(1800)
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        onVoiceTranscribed(detectedWords.replace("\"", ""))
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "AI CO-PILOT ASSISTANT",
                    color = MaterialTheme.colorScheme.tertiary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier.size(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Outer radar ring
                    Box(
                        modifier = Modifier
                            .size(60.dp * radarScale)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = radarAlpha))
                    )
                    // Core mic fab
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.primary)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Mic, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = displayStatus,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (detectedWords.isNotBlank()) detectedWords else "Say your travel queries...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center,
                    fontStyle = if (detectedWords.isNotBlank()) androidx.compose.ui.text.font.FontStyle.Italic else androidx.compose.ui.text.font.FontStyle.Normal
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Simulating speech input automatically...",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
fun OccupancyIndicator(level: String) {
    val (color, label) = when (level.lowercase()) {
        "empty", "light" -> MaterialTheme.colorScheme.tertiary to "Light"
        "moderate" -> Color(0xFFFFC107) to "Moderate"
        "full", "crowded" -> Color.Red to "Full"
        else -> MaterialTheme.colorScheme.onSurfaceVariant to "Unknown"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .shadow(6.dp, RoundedCornerShape(50), spotColor = color, ambientColor = color)
                .background(color, RoundedCornerShape(50))
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun SectionTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title.uppercase(),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.2.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (title == "Community Pulse") {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("LIVE FEED", color = MaterialTheme.colorScheme.onPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            }
        }
    }
}

@Composable
fun BusRouteCard(
    route: BusRoute,
    isCurrentlyTracked: Boolean,
    onTrackClick: () -> Unit,
    onCardClick: () -> Unit,
    onNavigateToReports: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCardClick()
            },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentlyTracked) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            width = if (isCurrentlyTracked) 2.dp else 1.dp,
            color = if (isCurrentlyTracked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "AI",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isCurrentlyTracked) "CURRENTLY MONITORING" else "AI SMART TRACK",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = route.routeNumber,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 32.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${route.source} → ${route.destination}",
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.onPrimary)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${route.confidence}% Trust",
                        color = Color(0xFF15803D),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = route.eta.replace(" min", ""),
                            fontWeight = FontWeight.Light,
                            fontSize = 48.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            lineHeight = 48.sp
                        )
                        Text(
                            text = "mins",
                            fontWeight = FontWeight.Medium,
                            fontSize = 20.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                        )
                    }
                    Text(
                        text = "Arriving at closest anchor station",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    OccupancyIndicator(level = route.crowdLevel)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onTrackClick()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCurrentlyTracked) Color.Red else MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (isCurrentlyTracked) "Stop tracking" else "Track Live",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Are you inside this bus?",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium
                )
                OutlinedButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onNavigateToReports()
                    },
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Report Status", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun TrustScoreWidget(score: Int) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFFF7ED)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Star, contentDescription = "Trust Score", tint = Color(0xFFFF9800), modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text("Your Trust Score: $score", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                Text("Keep reporting to help the community!", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFDCFCE7))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("Excellent", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF166534))
            }
        }
    }
}

@Composable
fun CommunitySignalCard(signal: CommunitySignal) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (signal.type == "alert") Color(0xFFFFF7ED) else Color(0xFFF0F7F7)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (signal.type == "alert") Icons.Default.Star else Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = if (signal.type == "alert") Color(0xFFFF9800) else MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(signal.title, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground, fontSize = 14.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Reported by ${signal.user} · ${signal.time}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (signal.isVerified) {
                        Spacer(modifier = Modifier.width(6.dp))
                        VerifiedBadge()
                    }
                }
            }
        }
    }
}

@Composable
fun VerifiedBadge() {
    Box(
        modifier = Modifier
            .shadow(4.dp, RoundedCornerShape(50), spotColor = MaterialTheme.colorScheme.tertiary, ambientColor = MaterialTheme.colorScheme.tertiary)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(MaterialTheme.colorScheme.tertiary, Color(0xFF06B6D4))
                ),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "VERIFIED",
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.5.sp
        )
    }
}
