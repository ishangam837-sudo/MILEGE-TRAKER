package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddRoad
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.DistanceUnit
import com.example.data.model.TripMode
import com.example.ui.components.VehicleTrackerCard
import com.example.ui.components.WalkTrackerCard
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightSurface
import com.example.ui.theme.RoseStop
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VehicleSkyAccent
import com.example.viewmodel.ActiveTrackingState
import com.example.viewmodel.DashboardSummary

@Composable
fun HomeScreen(
    summary: DashboardSummary,
    activeTracking: ActiveTrackingState,
    unit: DistanceUnit,
    isSaving: Boolean,
    onStartTracking: (TripMode) -> Unit,
    onStopAndSaveTracking: () -> Unit,
    onTogglePause: () -> Unit,
    onDiscardTracking: () -> Unit,
    onOpenManualTrip: () -> Unit,
    onPermissionDenied: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var pendingMode by remember { mutableStateOf<TripMode?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        val modeToStart = pendingMode
        pendingMode = null
        if (fineGranted || coarseGranted) {
            if (modeToStart != null) {
                onStartTracking(modeToStart)
            }
        } else {
            onPermissionDenied("Location permission is required for live GPS tracking. You can still log trips manually.")
        }
    }

    fun requestOrStart(mode: TripMode) {
        if (activeTracking.isTracking && activeTracking.mode == mode) {
            onStopAndSaveTracking()
            return
        }
        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            onStartTracking(mode)
        } else {
            pendingMode = mode
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val isWalkActive = activeTracking.isTracking && activeTracking.mode == TripMode.WALK
    val isVehicleActive = activeTracking.isTracking && activeTracking.mode == TripMode.VEHICLE

    val walkDisplayMeters = if (isWalkActive) activeTracking.distanceMeters else summary.todayWalkMeters
    val vehicleDisplayMeters = if (isVehicleActive) activeTracking.distanceMeters else summary.todayVehicleMeters

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 720.dp

        Column(
            modifier = Modifier
                .widthIn(max = if (isWide) 980.dp else 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AnimatedVisibility(visible = activeTracking.isTracking) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = NightSurface,
                    border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GpsFixed,
                                contentDescription = null,
                                tint = EmeraldLive,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "${activeTracking.mode?.displayName ?: "Trip"} live • ${activeTracking.routePoints.size} GPS pts",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                        }
                        TextButton(
                            onClick = onDiscardTracking,
                            modifier = Modifier.testTag("discard_active_trip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = null,
                                tint = RoseStop,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.action_discard),
                                color = RoseStop
                            )
                        }
                    }
                }
            }

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WalkTrackerCard(
                        displayMeters = walkDisplayMeters,
                        todayMeters = summary.todayWalkMeters + if (isWalkActive) activeTracking.distanceMeters else 0.0,
                        totalMeters = summary.totalWalkMeters + if (isWalkActive) activeTracking.distanceMeters else 0.0,
                        unit = unit,
                        isActive = isWalkActive,
                        isPaused = activeTracking.isPaused,
                        elapsedSeconds = activeTracking.elapsedSeconds,
                        currentSpeedMps = activeTracking.currentSpeedMps,
                        gpsStatus = activeTracking.gpsStatus,
                        otherModeActive = isVehicleActive,
                        onStartOrStopClick = { requestOrStart(TripMode.WALK) },
                        onTogglePauseClick = onTogglePause,
                        modifier = Modifier.weight(1f)
                    )
                    VehicleTrackerCard(
                        displayMeters = vehicleDisplayMeters,
                        todayMeters = summary.todayVehicleMeters + if (isVehicleActive) activeTracking.distanceMeters else 0.0,
                        totalMeters = summary.totalVehicleMeters + if (isVehicleActive) activeTracking.distanceMeters else 0.0,
                        unit = unit,
                        isActive = isVehicleActive,
                        isPaused = activeTracking.isPaused,
                        elapsedSeconds = activeTracking.elapsedSeconds,
                        currentSpeedMps = activeTracking.currentSpeedMps,
                        gpsStatus = activeTracking.gpsStatus,
                        otherModeActive = isWalkActive,
                        onStartOrStopClick = { requestOrStart(TripMode.VEHICLE) },
                        onTogglePauseClick = onTogglePause,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                WalkTrackerCard(
                    displayMeters = walkDisplayMeters,
                    todayMeters = summary.todayWalkMeters + if (isWalkActive) activeTracking.distanceMeters else 0.0,
                    totalMeters = summary.totalWalkMeters + if (isWalkActive) activeTracking.distanceMeters else 0.0,
                    unit = unit,
                    isActive = isWalkActive,
                    isPaused = activeTracking.isPaused,
                    elapsedSeconds = activeTracking.elapsedSeconds,
                    currentSpeedMps = activeTracking.currentSpeedMps,
                    gpsStatus = activeTracking.gpsStatus,
                    otherModeActive = isVehicleActive,
                    onStartOrStopClick = { requestOrStart(TripMode.WALK) },
                    onTogglePauseClick = onTogglePause
                )

                VehicleTrackerCard(
                    displayMeters = vehicleDisplayMeters,
                    todayMeters = summary.todayVehicleMeters + if (isVehicleActive) activeTracking.distanceMeters else 0.0,
                    totalMeters = summary.totalVehicleMeters + if (isVehicleActive) activeTracking.distanceMeters else 0.0,
                    unit = unit,
                    isActive = isVehicleActive,
                    isPaused = activeTracking.isPaused,
                    elapsedSeconds = activeTracking.elapsedSeconds,
                    currentSpeedMps = activeTracking.currentSpeedMps,
                    gpsStatus = activeTracking.gpsStatus,
                    otherModeActive = isWalkActive,
                    onStartOrStopClick = { requestOrStart(TripMode.VEHICLE) },
                    onTogglePauseClick = onTogglePause
                )
            }

            // Secondary row: quick manual entry & trip counter
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${summary.totalTripsCount} recorded trips synced",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted
                )

                OutlinedButton(
                    onClick = onOpenManualTrip,
                    enabled = !isSaving,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, NightBorder),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_manual_trip_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.AddRoad,
                        contentDescription = null,
                        tint = VehicleSkyAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_log_manual),
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
