package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DistanceUnit
import com.example.data.model.RoutePoint
import com.example.data.model.Trip
import com.example.data.model.TripMode
import com.example.data.model.UiState
import com.example.ui.components.formatDuration
import com.example.ui.theme.AmberPause
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NightBg
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightSurface
import com.example.ui.theme.NightSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VehicleBorderGlow
import com.example.ui.theme.VehicleCyanGlow
import com.example.ui.theme.WalkBorderGlow
import com.example.ui.theme.WalkMagentaGlow
import com.example.ui.theme.WalkPurpleAccent
import com.example.viewmodel.ActiveTrackingState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.max

@Composable
fun MapScreen(
    tripsState: UiState<List<Trip>>,
    activeTracking: ActiveTrackingState,
    selectedTripId: String?,
    unit: DistanceUnit,
    onSelectTripId: (String?) -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gpsTrips = remember(tripsState) {
        when (tripsState) {
            is UiState.Success -> tripsState.data.filter { it.routePoints.isNotEmpty() }
            else -> emptyList()
        }
    }

    LaunchedEffect(gpsTrips, selectedTripId, activeTracking.isTracking) {
        if (selectedTripId == null && !activeTracking.isTracking && gpsTrips.isNotEmpty()) {
            onSelectTripId(gpsTrips.first().id)
        }
    }

    val showLive = activeTracking.isTracking && (selectedTripId == null || selectedTripId == LIVE_ID)
    val selectedTrip = remember(gpsTrips, selectedTripId) {
        gpsTrips.firstOrNull { it.id == selectedTripId } ?: gpsTrips.firstOrNull()
    }

    val points: List<RoutePoint> = if (showLive) {
        activeTracking.routePoints
    } else {
        selectedTrip?.routePoints.orEmpty()
    }
    val mode: TripMode = if (showLive) {
        activeTracking.mode ?: TripMode.WALK
    } else {
        selectedTrip?.safeMode() ?: TripMode.WALK
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Route selector row
            if (activeTracking.isTracking || gpsTrips.isNotEmpty()) {
                val dateFmt = remember { SimpleDateFormat("MMM d HH:mm", Locale.getDefault()) }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (activeTracking.isTracking) {
                        val isLiveSel = showLive
                        FilterChip(
                            selected = isLiveSel,
                            onClick = {
                                scale = 1f
                                panOffset = Offset.Zero
                                onSelectTripId(LIVE_ID)
                            },
                            label = { Text("Live (${activeTracking.mode?.displayName})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldLive.copy(alpha = 0.25f),
                                selectedLabelColor = EmeraldLive,
                                containerColor = NightSurface,
                                labelColor = TextSecondary
                            )
                        )
                    }
                    gpsTrips.take(10).forEach { trip ->
                        val selected = !showLive && selectedTrip?.id == trip.id
                        FilterChip(
                            selected = selected,
                            onClick = {
                                scale = 1f
                                panOffset = Offset.Zero
                                onSelectTripId(trip.id)
                            },
                            label = {
                                Text("${trip.safeMode().displayName} • ${dateFmt.format(Date(trip.startTimeMillis))}")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WalkPurpleAccent.copy(alpha = 0.35f),
                                selectedLabelColor = TextPrimary,
                                containerColor = NightSurface,
                                labelColor = TextMuted
                            )
                        )
                    }
                }
            }

            // Interactive Vector Route Canvas
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF0A0E1F),
                border = BorderStroke(
                    1.dp,
                    if (mode == TripMode.WALK) WalkBorderGlow.copy(alpha = 0.45f)
                    else VehicleBorderGlow.copy(alpha = 0.45f)
                )
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    if (points.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(VehicleCyanGlow.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = VehicleBorderGlow,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = if (activeTracking.isTracking) "Waiting for GPS coordinates..." else "No GPS routes recorded yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Start a live Walk or Vehicle trip from Home to record your GPS path and inspect it here.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextMuted
                            )
                            if (!activeTracking.isTracking) {
                                Button(
                                    onClick = onGoHome,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = WalkPurpleAccent),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("map_go_home_button")
                                ) {
                                    Text("Go to Home")
                                }
                            }
                        }
                    } else {
                        val pathColor = if (mode == TripMode.WALK) WalkMagentaGlow else VehicleBorderGlow
                        val glowColor = if (mode == TripMode.WALK) WalkPurpleAccent else VehicleCyanGlow

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scale = (scale * zoom).coerceIn(0.8f, 6f)
                                        panOffset += pan
                                    }
                                }
                        ) {
                            // Subtle tactical dark grid
                            val gridStep = 40.dp.toPx()
                            val gridColor = Color(0xFF1A2242)
                            var gx = 0f
                            while (gx <= size.width) {
                                drawLine(gridColor, Offset(gx, 0f), Offset(gx, size.height), strokeWidth = 1f)
                                gx += gridStep
                            }
                            var gy = 0f
                            while (gy <= size.height) {
                                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                                gy += gridStep
                            }

                            val minLat = points.minOf { it.lat }
                            val maxLat = points.maxOf { it.lat }
                            val minLng = points.minOf { it.lng }
                            val maxLng = points.maxOf { it.lng }

                            val midLatRad = Math.toRadians((minLat + maxLat) / 2.0)
                            val lngScale = cos(midLatRad).coerceAtLeast(0.2)

                            val spanLat = max(1e-5, maxLat - minLat)
                            val spanLng = max(1e-5, (maxLng - minLng) * lngScale)

                            val pad = 48.dp.toPx()
                            val availW = (size.width - pad * 2).coerceAtLeast(1f)
                            val availH = (size.height - pad * 2).coerceAtLeast(1f)
                            val fitScale = minOf(availW / spanLng.toFloat(), availH / spanLat.toFloat())

                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val midLat = (minLat + maxLat) / 2.0
                            val midLng = (minLng + maxLng) / 2.0

                            fun toScreen(pt: RoutePoint): Offset {
                                val dx = ((pt.lng - midLng) * lngScale).toFloat() * fitScale * scale
                                val dy = -((pt.lat - midLat)).toFloat() * fitScale * scale
                                return Offset(centerX + dx + panOffset.x, centerY + dy + panOffset.y)
                            }

                            val screenPts = points.map(::toScreen)
                            if (screenPts.size >= 2) {
                                val path = Path().apply {
                                    moveTo(screenPts.first().x, screenPts.first().y)
                                    for (i in 1 until screenPts.size) {
                                        lineTo(screenPts[i].x, screenPts[i].y)
                                    }
                                }
                                drawPath(
                                    path = path,
                                    color = glowColor.copy(alpha = 0.28f),
                                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                                drawPath(
                                    path = path,
                                    color = pathColor,
                                    style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }

                            // Start marker
                            val startScreen = screenPts.first()
                            drawCircle(
                                color = EmeraldLive.copy(alpha = 0.28f),
                                radius = 14.dp.toPx(),
                                center = startScreen
                            )
                            drawCircle(
                                color = EmeraldLive,
                                radius = 6.dp.toPx(),
                                center = startScreen
                            )

                            // End / Current marker
                            val endScreen = screenPts.last()
                            drawCircle(
                                color = AmberPause.copy(alpha = 0.30f),
                                radius = 15.dp.toPx(),
                                center = endScreen
                            )
                            drawCircle(
                                color = AmberPause,
                                radius = 6.5.dp.toPx(),
                                center = endScreen
                            )
                        }

                        // Compass & Reset Zoom controls
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NightBg.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, NightBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Explore,
                                        contentDescription = null,
                                        tint = VehicleBorderGlow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("N", style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NightBg.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, NightBorder)
                            ) {
                                IconButton(
                                    onClick = {
                                        scale = 1f
                                        panOffset = Offset.Zero
                                    },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CenterFocusStrong,
                                        contentDescription = "Recenter route",
                                        tint = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom telemetry bar for selected / live route
            val displayDistance = if (showLive) activeTracking.distanceMeters else selectedTrip?.distanceMeters ?: 0.0
            val displayDuration = if (showLive) activeTracking.elapsedSeconds else selectedTrip?.durationSeconds ?: 0L
            val displaySpeed = if (showLive) activeTracking.currentSpeedMps else selectedTrip?.avgSpeedMps ?: 0.0

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = NightSurface,
                border = BorderStroke(1.dp, NightBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RouteStatItem(
                        label = "Distance",
                        value = "${unit.formatDistance(displayDistance, 2)} ${unit.shortLabel}"
                    )
                    RouteStatItem(
                        label = "Duration",
                        value = formatDuration(displayDuration)
                    )
                    RouteStatItem(
                        label = if (showLive) "Live Speed" else "Avg Speed",
                        value = unit.formatSpeed(displaySpeed)
                    )
                    RouteStatItem(
                        label = "GPS Points",
                        value = "${points.size}"
                    )
                }
            }
        }
    }
}

@Composable
private fun RouteStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
    }
}

private const val LIVE_ID = "__live__"
