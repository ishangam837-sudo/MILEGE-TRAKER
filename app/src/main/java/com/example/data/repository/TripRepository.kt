package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.RoutePoint
import com.example.data.model.Trip
import com.example.data.model.TripMode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.math.ceil

class TripRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeTrips(userId: String): Flow<List<Trip>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch; refusing cross-user query." }
        val path = "users/$uid/trips"
        emitAll(
            db.collection("users").document(uid).collection("trips")
                .orderBy("startTimeMillis", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Trip::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveTrip(
        userId: String,
        mode: TripMode,
        distanceMeters: Double,
        durationSeconds: Long,
        startTimeMillis: Long,
        endTimeMillis: Long,
        manualEntry: Boolean,
        routePoints: List<RoutePoint>,
        note: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trips"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }

            val safeDistance = distanceMeters.coerceIn(0.0, MAX_DISTANCE_METERS)
            val safeDuration = durationSeconds.coerceIn(0L, MAX_DURATION_SECONDS)
            val safeStart = startTimeMillis.coerceAtLeast(1L)
            val safeEnd = endTimeMillis.coerceAtLeast(safeStart)
            val rawAvgSpeed = if (safeDuration > 0L) safeDistance / safeDuration.toDouble() else 0.0
            val safeAvgSpeed = rawAvgSpeed.coerceIn(0.0, MAX_SPEED_MPS)
            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(MAX_NOTE_LENGTH)
            val sampledPoints = downsampleRoutePoints(routePoints, MAX_ROUTE_POINTS)
                .map { point ->
                    mapOf(
                        "lat" to point.lat.coerceIn(-90.0, 90.0),
                        "lng" to point.lng.coerceIn(-180.0, 180.0)
                    )
                }

            val docRef = db.collection("users").document(uid).collection("trips").document()
            docPath = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "mode" to mode.wireValue,
                "distanceMeters" to safeDistance,
                "durationSeconds" to safeDuration,
                "avgSpeedMps" to safeAvgSpeed,
                "startTimeMillis" to safeStart,
                "endTimeMillis" to safeEnd,
                "manualEntry" to manualEntry,
                "routePoints" to sampledPoints,
                "note" to cleanNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTripNote(userId: String, tripId: String, note: String?): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trips/$tripId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(tripId.isNotBlank()) { "Trip ID must not be blank for update" }

            val docRef = db.collection("users").document(uid).collection("trips").document(tripId)
            docPath = docRef.path
            val cleanNote = note?.trim()?.takeIf { it.isNotEmpty() }?.take(MAX_NOTE_LENGTH)
            docRef.update(
                mapOf(
                    "note" to (cleanNote ?: FieldValue.delete()),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTrip(userId: String, tripId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trips/$tripId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(tripId.isNotBlank()) { "Trip ID must not be blank for delete" }

            val docRef = db.collection("users").document(uid).collection("trips").document(tripId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun downsampleRoutePoints(points: List<RoutePoint>, maxPoints: Int): List<RoutePoint> {
        if (points.size <= maxPoints) return points
        val step = ceil(points.size.toDouble() / (maxPoints - 1)).toInt().coerceAtLeast(1)
        val result = ArrayList<RoutePoint>(maxPoints)
        var i = 0
        while (i < points.size && result.size < maxPoints - 1) {
            result.add(points[i])
            i += step
        }
        if (result.lastOrNull() != points.last()) {
            result.add(points.last())
        }
        return result
    }

    companion object {
        private const val MAX_DISTANCE_METERS = 50_000_000.0
        private const val MAX_DURATION_SECONDS = 8_640_000L
        private const val MAX_SPEED_MPS = 200.0
        private const val MAX_NOTE_LENGTH = 200
        private const val MAX_ROUTE_POINTS = 200
    }
}
