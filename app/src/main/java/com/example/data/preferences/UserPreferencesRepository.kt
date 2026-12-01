package com.example.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.DistanceUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "mileage_tracker_prefs")

data class UserPreferences(
    val distanceUnit: DistanceUnit = DistanceUnit.KM,
    val highAccuracyGps: Boolean = true
)

class UserPreferencesRepository(context: Context) {
    private val appContext = context.applicationContext

    val preferencesFlow: Flow<UserPreferences> = appContext.dataStore.data.map { prefs ->
        val unitName = prefs[KEY_DISTANCE_UNIT] ?: DistanceUnit.KM.name
        val unit = DistanceUnit.entries.firstOrNull { it.name == unitName } ?: DistanceUnit.KM
        val highAccuracy = prefs[KEY_HIGH_ACCURACY_GPS] ?: true
        UserPreferences(distanceUnit = unit, highAccuracyGps = highAccuracy)
    }

    suspend fun setDistanceUnit(unit: DistanceUnit) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_DISTANCE_UNIT] = unit.name
        }
    }

    suspend fun setHighAccuracyGps(enabled: Boolean) {
        appContext.dataStore.edit { prefs ->
            prefs[KEY_HIGH_ACCURACY_GPS] = enabled
        }
    }

    private companion object {
        val KEY_DISTANCE_UNIT = stringPreferencesKey("distance_unit")
        val KEY_HIGH_ACCURACY_GPS = booleanPreferencesKey("high_accuracy_gps")
    }
}
