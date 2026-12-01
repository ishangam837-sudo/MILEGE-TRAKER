package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AddRoad
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DistanceUnit
import com.example.data.model.Trip
import com.example.data.model.TripMode
import com.example.data.model.UiState
import com.example.ui.components.formatDuration
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightSurface
import com.example.ui.theme.NightSurfaceVariant
import com.example.ui.theme.RoseStop
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VehicleBorderGlow
import com.example.ui.theme.VehicleCyanGlow
import com.example.ui.theme.VehicleSkyAccent
import com.example.ui.theme.WalkBorderGlow
import com.example.ui.theme.WalkMagentaGlow
import com.example.ui.theme.WalkPurpleAccent
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

enum class HistoryFilter(val label: String) {
    ALL("All"),
    WALK("Walk"),
    VEHICLE("Vehicle")
}

@Composable
fun HistoryScreen(
    tripsState: UiState<List<Trip>>,
    unit: DistanceUnit,
    onDeleteTrip: (String) -> Unit,
    onEditNote: (Trip) -> Unit,
    onViewTripOnMap: (String) -> Unit,
    onOpenManualTrip: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedFilter by remember { mutableStateOf(HistoryFilter.ALL) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        when (tripsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = WalkMagentaGlow)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .widthIn(max = 560.dp)
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = RoseStop.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, RoseStop.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Could not load trip history",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = tripsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
            is UiState.Success -> {
                val allTrips = tripsState.data
                val filteredTrips = remember(allTrips, selectedFilter) {
                    when (selectedFilter) {
                        HistoryFilter.ALL -> allTrips
                        HistoryFilter.WALK -> allTrips.filter { it.safeMode() == TripMode.WALK }
                        HistoryFilter.VEHICLE -> allTrips.filter { it.safeMode() == TripMode.VEHICLE }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 680.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        WeeklyMileageChartCard(trips = allTrips, unit = unit)
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                HistoryFilter.entries.forEach { filter ->
                                    val selected = selectedFilter == filter
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedFilter = filter },
                                        label = {
                                            Text(
                                                text = filter.label,
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = WalkPurpleAccent.copy(alpha = 0.35f),
                                            selectedLabelColor = TextPrimary,
                                            containerColor = NightSurface,
                                            labelColor = TextMuted
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = NightBorder,
                                            selectedBorderColor = WalkBorderGlow
                                        ),
                                        modifier = Modifier.testTag("history_filter_${filter.name.lowercase()}")
                                    )
                                }
                            }

                            Text(
                                text = "${filteredTrips.size} trips",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextMuted
                            )
                        }
                    }

                    if (filteredTrips.isEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = NightSurface,
                                border = BorderStroke(1.dp, NightBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(WalkPurpleAccent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Route,
                                            contentDescription = null,
                                            tint = WalkBorderGlow,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Text(
                                        text = "No trips recorded yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "Start a Walk or Vehicle session from Home, or log a past distance entry manually.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextMuted
                                    )
                                    Button(
                                        onClick = onOpenManualTrip,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = WalkPurpleAccent),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("empty_history_log_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AddRoad,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(stringResource(R.string.action_log_manual))
                                    }
                                }
                            }
                        }
                    } else {
                        items(filteredTrips, key = { it.id }) { trip ->
                            TripHistoryCard(
                                trip = trip,
                                unit = unit,
                                onDelete = { onDeleteTrip(trip.id) },
                                onEditNote = { onEditNote(trip) },
                                onViewOnMap = { onViewTripOnMap(trip.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WeeklyMileageChartCard(
    trips: List<Trip>,
    unit: DistanceUnit
) {
    val dailyStats = remember(trips) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dayFmt = SimpleDateFormat("EEE", Locale.getDefault())
        val buckets = (6 downTo 0).map { daysAgo ->
            val c = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val start = c.timeInMillis
            val end = start + 86_400_000L
            var walk = 0.0
            var vehicle = 0.0
            for (t in trips) {
                if (t.startTimeMillis in start until end) {
                    if (t.safeMode() == TripMode.WALK) walk += t.distanceMeters
                    else vehicle += t.distanceMeters
                }
            }
            Triple(dayFmt.format(Date(start)), walk, vehicle)
        }
        buckets
    }

    val maxMeters = remember(dailyStats) {
        max(1000.0, dailyStats.maxOfOrNull { it.second + it.third } ?: 1000.0)
    }
    val weekTotalWalk = dailyStats.sumOf { it.second }
    val weekTotalVehicle = dailyStats.sumOf { it.third }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = NightSurface,
        border = BorderStroke(1.dp, NightBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Last 7 Days",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Walk ${unit.formatDistance(weekTotalWalk)} ${unit.shortLabel} • Vehicle ${unit.formatDistance(weekTotalVehicle)} ${unit.shortLabel}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot(color = WalkMagentaGlow, label = "Walk")
                    LegendDot(color = VehicleSkyAccent, label = "Vehicle")
                }
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
            ) {
                val barGroupWidth = size.width / dailyStats.size
                val barWidth = (barGroupWidth * 0.28f).coerceAtMost(18.dp.toPx())
                val chartHeight = size.height - 8.dp.toPx()

                dailyStats.forEachIndexed { idx, (_, walkM, vehicleM) ->
                    val centerX = idx * barGroupWidth + barGroupWidth / 2f
                    val walkH = ((walkM / maxMeters) * chartHeight).toFloat().coerceAtLeast(
                        if (walkM > 0) 6.dp.toPx() else 3.dp.toPx()
                    )
                    val vehH = ((vehicleM / maxMeters) * chartHeight).toFloat().coerceAtLeast(
                        if (vehicleM > 0) 6.dp.toPx() else 3.dp.toPx()
                    )

                    drawRoundRect(
                        color = if (walkM > 0) WalkMagentaGlow else NightSurfaceVariant,
                        topLeft = Offset(centerX - barWidth - 2.dp.toPx(), chartHeight - walkH),
                        size = Size(barWidth, walkH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                    drawRoundRect(
                        color = if (vehicleM > 0) VehicleSkyAccent else NightSurfaceVariant,
                        topLeft = Offset(centerX + 2.dp.toPx(), chartHeight - vehH),
                        size = Size(barWidth, vehH),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                dailyStats.forEach { (dayLabel, _, _) ->
                    Text(
                        text = dayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary
        )
    }
}

@Composable
private fun TripHistoryCard(
    trip: Trip,
    unit: DistanceUnit,
    onDelete: () -> Unit,
    onEditNote: () -> Unit,
    onViewOnMap: () -> Unit
) {
    val mode = trip.safeMode()
    val isWalk = mode == TripMode.WALK
    val accent = if (isWalk) WalkBorderGlow else VehicleBorderGlow
    val badgeBg = if (isWalk) WalkPurpleAccent.copy(alpha = 0.2f) else VehicleCyanGlow.copy(alpha = 0.2f)
    val dateFmt = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("trip_card_${trip.id}"),
        shape = RoundedCornerShape(20.dp),
        color = NightSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isWalk) Icons.AutoMirrored.Filled.DirectionsWalk else Icons.Filled.DirectionsCar,
                        contentDescription = mode.displayName,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = mode.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        if (trip.manualEntry) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = NightSurfaceVariant
                            ) {
                                Text(
                                    text = "Manual",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = dateFmt.format(Date(trip.startTimeMillis)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = "${unit.formatDistance(trip.distanceMeters, 2)} ${unit.shortLabel}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }

            if (!trip.note.isNullOrBlank()) {
                Text(
                    text = trip.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Time: ${formatDuration(trip.durationSeconds)} • Avg: ${unit.formatSpeed(trip.avgSpeedMps)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (trip.routePoints.isNotEmpty()) {
                        IconButton(
                            onClick = onViewOnMap,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Map,
                                contentDescription = "View route on map",
                                tint = VehicleSkyAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onEditNote,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = "Edit trip note",
                            tint = TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete trip",
                            tint = RoseStop,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
