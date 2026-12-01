package com.example.viewmodel

import android.location.Location
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.location.LocationTracker
import com.example.data.model.DistanceUnit
import com.example.data.model.RoutePoint
import com.example.data.model.Trip
import com.example.data.model.TripMode
import com.example.data.model.UiState
import com.example.data.preferences.UserPreferences
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.TripRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardSummary(
    val todayWalkMeters: Double = 0.0,
    val totalWalkMeters: Double = 0.0,
    val todayVehicleMeters: Double = 0.0,
    val totalVehicleMeters: Double = 0.0,
    val totalTripsCount: Int = 0
)

data class ActiveTrackingState(
    val mode: TripMode? = null,
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val distanceMeters: Double = 0.0,
    val currentSpeedMps: Double = 0.0,
    val startTimeMillis: Long = 0L,
    val routePoints: List<RoutePoint> = emptyList(),
    val gpsStatus: String = "Ready"
)

class MileageViewModel(
    private val repository: TripRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val locationTracker: LocationTracker,
    private val currentUserId: String
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserPreferences()
        )

    val tripsState: StateFlow<UiState<List<Trip>>> = repository.observeTrips(currentUserId)
        .map<List<Trip>, UiState<List<Trip>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing trips", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to load trips"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val summary: StateFlow<DashboardSummary> = tripsState
        .map { state ->
            when (state) {
                is UiState.Success -> computeSummary(state.data)
                else -> DashboardSummary()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = DashboardSummary()
        )

    private val _activeTracking = MutableStateFlow(ActiveTrackingState())
    val activeTracking: StateFlow<ActiveTrackingState> = _activeTracking.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private var timerJob: Job? = null
    private var locationJob: Job? = null
    private var lastAcceptedLocation: Location? = null

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun postMessage(message: String) {
        _statusMessage.value = message
    }

    fun setDistanceUnit(unit: DistanceUnit) {
        viewModelScope.launch {
            preferencesRepository.setDistanceUnit(unit)
        }
    }

    fun setHighAccuracyGps(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setHighAccuracyGps(enabled)
        }
    }

    fun startTracking(mode: TripMode) {
        if (_activeTracking.value.isTracking) {
            if (_activeTracking.value.mode == mode) {
                stopAndSaveTracking()
            } else {
                _statusMessage.value = "Stop your active ${_activeTracking.value.mode?.displayName} trip first."
            }
            return
        }

        timerJob?.cancel()
        locationJob?.cancel()
        lastAcceptedLocation = null

        val now = System.currentTimeMillis()
        _activeTracking.value = ActiveTrackingState(
            mode = mode,
            isTracking = true,
            isPaused = false,
            elapsedSeconds = 0L,
            distanceMeters = 0.0,
            currentSpeedMps = 0.0,
            startTimeMillis = now,
            routePoints = emptyList(),
            gpsStatus = "Acquiring GPS signal..."
        )

        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _activeTracking.update { state ->
                    if (state.isTracking && !state.isPaused) {
                        state.copy(elapsedSeconds = state.elapsedSeconds + 1L)
                    } else {
                        state
                    }
                }
            }
        }

        val highAccuracy = preferences.value.highAccuracyGps
        locationJob = viewModelScope.launch {
            locationTracker.observeLocationUpdates(highAccuracy = highAccuracy)
                .catch { error ->
                    if (error is CancellationException) throw error
                    Log.w(TAG, "Location stream error", error)
                    _activeTracking.update {
                        it.copy(gpsStatus = "GPS unavailable — check location settings")
                    }
                }
                .collect { location ->
                    handleLocationSample(location)
                }
        }
    }

    private fun handleLocationSample(location: Location) {
        val state = _activeTracking.value
        if (!state.isTracking) return

        val accuracyLabel = if (location.hasAccuracy()) {
            "GPS ±${location.accuracy.toInt()}m"
        } else {
            "GPS active"
        }

        if (state.isPaused) {
            _activeTracking.update { it.copy(gpsStatus = "Paused ($accuracyLabel)") }
            return
        }

        // Ignore poor fixes once we already have an anchor
        if (lastAcceptedLocation != null && location.hasAccuracy() && location.accuracy > 50f) {
            _activeTracking.update { it.copy(gpsStatus = "Weak GPS (±${location.accuracy.toInt()}m)") }
            return
        }

        val prev = lastAcceptedLocation
        var addedMeters = 0.0
        if (prev != null) {
            val delta = prev.distanceTo(location).toDouble()
            val dtSec = ((location.time - prev.time).coerceAtLeast(500L)) / 1000.0
            val impliedSpeed = delta / dtSec
            // Filter micro-jitter (< 2m) and impossible teleports (> 90 m/s = 324 km/h)
            if (delta >= 2.0 && impliedSpeed <= 90.0) {
                addedMeters = delta
                lastAcceptedLocation = location
            }
        } else {
            lastAcceptedLocation = location
        }

        val speedMps = if (location.hasSpeed()) {
            location.speed.toDouble().coerceAtLeast(0.0)
        } else {
            0.0
        }

        val shouldAppendPoint = state.routePoints.isEmpty() || addedMeters > 0.0
        val updatedPoints = if (shouldAppendPoint) {
            state.routePoints + RoutePoint(location.latitude, location.longitude)
        } else {
            state.routePoints
        }

        _activeTracking.update {
            it.copy(
                distanceMeters = it.distanceMeters + addedMeters,
                currentSpeedMps = speedMps,
                routePoints = updatedPoints,
                gpsStatus = accuracyLabel
            )
        }
    }

    fun togglePause() {
        val state = _activeTracking.value
        if (!state.isTracking) return
        val nextPaused = !state.isPaused
        if (!nextPaused) {
            // Reset anchor so paused drift isn't counted
            lastAcceptedLocation = null
        }
        _activeTracking.update {
            it.copy(
                isPaused = nextPaused,
                gpsStatus = if (nextPaused) "Paused" else "Resuming GPS..."
            )
        }
    }

    fun discardActiveTracking() {
        timerJob?.cancel()
        locationJob?.cancel()
        lastAcceptedLocation = null
        _activeTracking.value = ActiveTrackingState()
        _statusMessage.value = "Active trip discarded"
    }

    fun stopAndSaveTracking(note: String? = null) {
        val state = _activeTracking.value
        if (!state.isTracking || state.mode == null) return

        timerJob?.cancel()
        locationJob?.cancel()
        lastAcceptedLocation = null
        _activeTracking.value = ActiveTrackingState()

        val endMillis = System.currentTimeMillis().coerceAtLeast(state.startTimeMillis)
        val durationSec = state.elapsedSeconds.coerceAtLeast(1L)

        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveTrip(
                userId = currentUserId,
                mode = state.mode,
                distanceMeters = state.distanceMeters,
                durationSeconds = durationSec,
                startTimeMillis = state.startTimeMillis,
                endTimeMillis = endMillis,
                manualEntry = false,
                routePoints = state.routePoints,
                note = note
            )
            _isSaving.value = false
            _statusMessage.value = result.fold(
                onSuccess = {
                    val unit = preferences.value.distanceUnit
                    "${state.mode.displayName} trip saved (${unit.formatDistance(state.distanceMeters, 2)} ${unit.shortLabel})"
                },
                onFailure = { err ->
                    "Could not save trip: ${err.localizedMessage ?: "Unknown error"}"
                }
            )
        }
    }

    fun saveManualTrip(
        mode: TripMode,
        distanceInSelectedUnit: Double,
        durationMinutes: Long,
        note: String?
    ) {
        val unit = preferences.value.distanceUnit
        val distanceMeters = (distanceInSelectedUnit * unit.metersPerUnit).coerceAtLeast(0.0)
        val durationSeconds = (durationMinutes.coerceAtLeast(1L)) * 60L
        val endMillis = System.currentTimeMillis()
        val startMillis = (endMillis - durationSeconds * 1000L).coerceAtLeast(1L)

        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveTrip(
                userId = currentUserId,
                mode = mode,
                distanceMeters = distanceMeters,
                durationSeconds = durationSeconds,
                startTimeMillis = startMillis,
                endTimeMillis = endMillis,
                manualEntry = true,
                routePoints = emptyList(),
                note = note
            )
            _isSaving.value = false
            _statusMessage.value = result.fold(
                onSuccess = { "${mode.displayName} entry logged" },
                onFailure = { err -> "Failed to log trip: ${err.localizedMessage ?: "Unknown error"}" }
            )
        }
    }

    fun updateTripNote(tripId: String, note: String?) {
        viewModelScope.launch {
            val result = repository.updateTripNote(currentUserId, tripId, note)
            result.onFailure { err ->
                _statusMessage.value = "Failed to update note: ${err.localizedMessage ?: "Error"}"
            }
        }
    }

    fun deleteTrip(tripId: String) {
        viewModelScope.launch {
            val result = repository.deleteTrip(currentUserId, tripId)
            _statusMessage.value = result.fold(
                onSuccess = { "Trip removed" },
                onFailure = { err -> "Failed to delete trip: ${err.localizedMessage ?: "Error"}" }
            )
        }
    }

    private fun computeSummary(trips: List<Trip>): DashboardSummary {
        val startOfDayMillis = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        var todayWalk = 0.0
        var totalWalk = 0.0
        var todayVehicle = 0.0
        var totalVehicle = 0.0

        for (trip in trips) {
            val isToday = trip.startTimeMillis >= startOfDayMillis
            when (trip.safeMode()) {
                TripMode.WALK -> {
                    totalWalk += trip.distanceMeters
                    if (isToday) todayWalk += trip.distanceMeters
                }
                TripMode.VEHICLE -> {
                    totalVehicle += trip.distanceMeters
                    if (isToday) todayVehicle += trip.distanceMeters
                }
            }
        }

        return DashboardSummary(
            todayWalkMeters = todayWalk,
            totalWalkMeters = totalWalk,
            todayVehicleMeters = todayVehicle,
            totalVehicleMeters = totalVehicle,
            totalTripsCount = trips.size
        )
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        locationJob?.cancel()
    }

    private companion object {
        const val TAG = "MileageVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
