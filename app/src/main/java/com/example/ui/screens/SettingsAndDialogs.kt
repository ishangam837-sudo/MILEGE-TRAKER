package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.DistanceUnit
import com.example.data.model.Trip
import com.example.data.model.TripMode
import com.example.data.preferences.UserPreferences
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightSurface
import com.example.ui.theme.NightSurfaceVariant
import com.example.ui.theme.RoseStop
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VehicleSkyAccent
import com.example.ui.theme.WalkBorderGlow
import com.example.ui.theme.WalkPurpleAccent

@Composable
fun SettingsDialog(
    preferences: UserPreferences,
    userEmail: String?,
    onSelectUnit: (DistanceUnit) -> Unit,
    onToggleHighAccuracy: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Settings", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Distance Units", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        DistanceUnit.entries.forEach { unit ->
                            val selected = preferences.distanceUnit == unit
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectUnit(unit) },
                                label = {
                                    Text(if (unit == DistanceUnit.KM) "Kilometers (km)" else "Miles (mi)")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = WalkPurpleAccent.copy(alpha = 0.35f),
                                    selectedLabelColor = TextPrimary,
                                    containerColor = NightSurfaceVariant,
                                    labelColor = TextMuted
                                ),
                                modifier = Modifier.testTag("unit_${unit.name.lowercase()}")
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "High Accuracy GPS",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "Best precision for routes & speed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = preferences.highAccuracyGps,
                        onCheckedChange = onToggleHighAccuracy,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = TextPrimary,
                            checkedTrackColor = VehicleSkyAccent
                        ),
                        modifier = Modifier.testTag("high_accuracy_switch")
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Account", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text(
                        text = userEmail ?: "Signed in with Google",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMuted
                    )
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onSignOut()
                        },
                        border = BorderStroke(1.dp, RoseStop.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RoseStop),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_sign_out_button")
                    ) {
                        Text("Sign Out")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = WalkPurpleAccent),
                modifier = Modifier.testTag("settings_done_button")
            ) {
                Text("Done")
            }
        }
    )
}

@Composable
fun ManualTripDialog(
    unit: DistanceUnit,
    onSave: (TripMode, Double, Long, String?) -> Unit,
    onDismiss: () -> Unit
) {
    var mode by remember { mutableStateOf(TripMode.WALK) }
    var distanceText by remember { mutableStateOf("") }
    var durationText by remember { mutableStateOf("20") }
    var noteText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Log Manual Trip", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TripMode.entries.forEach { option ->
                        val selected = mode == option
                        FilterChip(
                            selected = selected,
                            onClick = { mode = option },
                            label = { Text(option.displayName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WalkPurpleAccent.copy(alpha = 0.35f),
                                selectedLabelColor = TextPrimary,
                                containerColor = NightSurfaceVariant,
                                labelColor = TextMuted
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = NightBorder,
                                selectedBorderColor = WalkBorderGlow
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = distanceText,
                    onValueChange = {
                        distanceText = it
                        validationError = null
                    },
                    label = { Text("Distance (${unit.shortLabel})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_distance_input")
                )

                OutlinedTextField(
                    value = durationText,
                    onValueChange = {
                        durationText = it
                        validationError = null
                    },
                    label = { Text("Duration (minutes)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_duration_input")
                )

                OutlinedTextField(
                    value = noteText,
                    onValueChange = { if (it.length <= 200) noteText = it },
                    label = { Text("Note (optional)") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_note_input")
                )

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = RoseStop
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val dist = distanceText.toDoubleOrNull()
                    val mins = durationText.toLongOrNull()
                    when {
                        dist == null || dist <= 0.0 || dist > 10000.0 -> {
                            validationError = "Enter a valid positive distance."
                        }
                        mins == null || mins <= 0L || mins > 14400L -> {
                            validationError = "Enter a duration between 1 and 14,400 minutes."
                        }
                        else -> {
                            onSave(mode, dist, mins, noteText.takeIf { it.isNotBlank() })
                            onDismiss()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = WalkPurpleAccent),
                modifier = Modifier.testTag("manual_save_button")
            ) {
                Text("Save Trip")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}

@Composable
fun EditNoteDialog(
    trip: Trip,
    onSaveNote: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    var noteText by remember(trip.id) { mutableStateOf(trip.note.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Trip Note", style = MaterialTheme.typography.titleLarge) },
        text = {
            OutlinedTextField(
                value = noteText,
                onValueChange = { if (it.length <= 200) noteText = it },
                label = { Text("Note (max 200 characters)") },
                maxLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_note_input")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    onSaveNote(noteText.trim().takeIf { it.isNotEmpty() })
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = WalkPurpleAccent),
                modifier = Modifier.testTag("edit_note_save_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextMuted)
            }
        }
    )
}
