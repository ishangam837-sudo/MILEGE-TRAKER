package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TripMode(val wireValue: String, val displayName: String) {
    WALK("WALK", "Walk"),
    VEHICLE("VEHICLE", "Vehicle");

    companion object {
        fun fromWire(raw: String?): TripMode =
            entries.firstOrNull { it.wireValue.equals(raw, ignoreCase = true) } ?: WALK
    }
}

enum class DistanceUnit(
    val shortLabel: String,
    val speedLabel: String,
    val metersPerUnit: Double
) {
    KM("km", "km/h", 1000.0),
    MILES("mi", "mph", 1609.344);

    fun formatDistance(meters: Double, decimals: Int = 1): String {
        val value = (meters / metersPerUnit).coerceAtLeast(0.0)
        return "%.${decimals}f".format(value)
    }

    fun formatSpeed(metersPerSecond: Double): String {
        val speed = when (this) {
            KM -> metersPerSecond * 3.6
            MILES -> metersPerSecond * 2.236936
        }.coerceAtLeast(0.0)
        return "%.1f %s".format(speed, speedLabel)
    }
}

@Keep
@IgnoreExtraProperties
data class RoutePoint(
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

@Keep
@IgnoreExtraProperties
data class Trip(
    @DocumentId val id: String = "",
    val userId: String = "",
    val mode: String = TripMode.WALK.wireValue,
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L,
    val avgSpeedMps: Double = 0.0,
    val startTimeMillis: Long = 0L,
    val endTimeMillis: Long = 0L,
    val manualEntry: Boolean = false,
    val routePoints: List<RoutePoint> = emptyList(),
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun safeMode(): TripMode = TripMode.fromWire(mode)
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
