package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DistanceUnit
import com.example.ui.theme.AmberPause
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NightBg
import com.example.ui.theme.NightBorder
import com.example.ui.theme.NightSurface
import com.example.ui.theme.NightSurfaceVariant
import com.example.ui.theme.RoseStop
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VehicleBlueMid
import com.example.ui.theme.VehicleBorderGlow
import com.example.ui.theme.VehicleCyanGlow
import com.example.ui.theme.VehicleNavyDeep
import com.example.ui.theme.VehicleSkyAccent
import com.example.ui.theme.WalkBorderGlow
import com.example.ui.theme.WalkMagentaGlow
import com.example.ui.theme.WalkPurpleAccent
import com.example.ui.theme.WalkVioletDeep
import com.example.ui.theme.WalkVioletMid
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun MileageTopBar(
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .border(
                    width = 1.5.dp,
                    brush = Brush.linearGradient(
                        listOf(WalkBorderGlow, WalkPurpleAccent)
                    ),
                    shape = RoundedCornerShape(14.dp)
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_art),
                contentDescription = stringResource(R.string.cd_app_icon),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextPrimary)) {
                        append(stringResource(R.string.app_title_prefix))
                        append(" ")
                    }
                    withStyle(SpanStyle(color = WalkMagentaGlow)) {
                        append(stringResource(R.string.app_title_accent))
                    }
                },
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.app_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontStyle = FontStyle.Italic,
                    color = TextSecondary
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Surface(
            modifier = Modifier
                .size(48.dp)
                .testTag("settings_button"),
            shape = RoundedCornerShape(14.dp),
            color = NightSurfaceVariant,
            border = BorderStroke(1.dp, NightBorder),
            onClick = onSettingsClick
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = TextPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun WalkTrackerCard(
    displayMeters: Double,
    todayMeters: Double,
    totalMeters: Double,
    unit: DistanceUnit,
    isActive: Boolean,
    isPaused: Boolean,
    elapsedSeconds: Long,
    currentSpeedMps: Double,
    gpsStatus: String,
    otherModeActive: Boolean,
    onStartOrStopClick: () -> Unit,
    onTogglePauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "walkPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "walkPulseAlpha"
    )

    val cardShape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        WalkVioletMid,
                        WalkVioletDeep,
                        Color(0xFF310B6B)
                    )
                )
            )
            .border(
                width = if (isActive) 2.2.dp else 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        WalkBorderGlow.copy(alpha = if (isActive) pulse else 0.85f),
                        WalkPurpleAccent,
                        WalkMagentaGlow
                    )
                ),
                shape = cardShape
            )
    ) {
        // Pine forest silhouette & neon foot platform drawn cleanly in Canvas
        Canvas(modifier = Modifier.matchParentSize()) {
            drawForestSilhouette(
                color = Color(0xFF17053A).copy(alpha = 0.55f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Glowing walking silhouette & ground ring
            Box(
                modifier = Modifier
                    .width(90.dp)
                    .height(132.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width * 0.5f
                    val ringY = size.height * 0.84f
                    // Outer neon floor halo
                    drawOval(
                        color = WalkMagentaGlow.copy(alpha = if (isActive) 0.55f * pulse else 0.38f),
                        topLeft = Offset(cx - 38.dp.toPx(), ringY - 12.dp.toPx()),
                        size = Size(76.dp.toPx(), 24.dp.toPx())
                    )
                    drawOval(
                        color = WalkBorderGlow,
                        topLeft = Offset(cx - 34.dp.toPx(), ringY - 9.dp.toPx()),
                        size = Size(68.dp.toPx(), 18.dp.toPx()),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                    drawOval(
                        color = Color(0xFF280659),
                        topLeft = Offset(cx - 24.dp.toPx(), ringY - 5.dp.toPx()),
                        size = Size(48.dp.toPx(), 10.dp.toPx())
                    )
                    // Speed trail dashes behind walker
                    drawLine(
                        color = WalkBorderGlow.copy(alpha = 0.85f),
                        start = Offset(4.dp.toPx(), size.height * 0.52f),
                        end = Offset(18.dp.toPx(), size.height * 0.52f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = WalkMagentaGlow.copy(alpha = 0.7f),
                        start = Offset(8.dp.toPx(), size.height * 0.62f),
                        end = Offset(20.dp.toPx(), size.height * 0.62f),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                    contentDescription = stringResource(R.string.cd_walk_illustration),
                    tint = Color.White,
                    modifier = Modifier
                        .size(82.dp)
                        .offset(y = (-8).dp)
                )
            }

            // Subtle vertical divider matching mockup
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(112.dp)
                    .background(Color.White.copy(alpha = 0.14f))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Middle: Badge, subtitle, big distance readout, Today | Total
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = WalkPurpleAccent.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.DirectionsWalk,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.walk_title),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = if (isActive) gpsStatus else stringResource(R.string.walk_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isActive) EmeraldLive else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = unit.formatDistance(displayMeters, decimals = if (isActive) 2 else 1),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = if (isActive) 34.sp else 40.sp,
                            lineHeight = 42.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = unit.shortLabel,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = WalkMagentaGlow,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                if (isActive) {
                    Text(
                        text = "${formatDuration(elapsedSeconds)} • ${unit.formatSpeed(currentSpeedMps)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WalkBorderGlow
                    )
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.16f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Today: ${unit.formatDistance(todayMeters)} ${unit.shortLabel} | Total: ${unit.formatDistance(totalMeters)} ${unit.shortLabel}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right: Start / Stop button + helper text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.width(96.dp)
            ) {
                Button(
                    onClick = onStartOrStopClick,
                    enabled = !otherModeActive,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) RoseStop else WalkPurpleAccent,
                        disabledContainerColor = NightSurfaceVariant.copy(alpha = 0.6f)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("walk_start_stop_button")
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(if (isActive) R.string.action_stop else R.string.action_start),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                if (isActive) {
                    Surface(
                        onClick = onTogglePauseClick,
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPaused) EmeraldLive.copy(alpha = 0.22f) else AmberPause.copy(alpha = 0.2f),
                        border = BorderStroke(
                            1.dp,
                            if (isPaused) EmeraldLive else AmberPause
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("walk_pause_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = null,
                                tint = if (isPaused) EmeraldLive else AmberPause,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(if (isPaused) R.string.action_resume else R.string.action_pause),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPaused) EmeraldLive else AmberPause
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.walk_helper_idle),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
fun VehicleTrackerCard(
    displayMeters: Double,
    todayMeters: Double,
    totalMeters: Double,
    unit: DistanceUnit,
    isActive: Boolean,
    isPaused: Boolean,
    elapsedSeconds: Long,
    currentSpeedMps: Double,
    gpsStatus: String,
    otherModeActive: Boolean,
    onStartOrStopClick: () -> Unit,
    onTogglePauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "vehiclePulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vehiclePulseAlpha"
    )

    val cardShape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        VehicleBlueMid,
                        VehicleNavyDeep,
                        Color(0xFF042654)
                    )
                )
            )
            .border(
                width = if (isActive) 2.2.dp else 1.6.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        VehicleBorderGlow.copy(alpha = if (isActive) pulse else 0.85f),
                        VehicleSkyAccent,
                        VehicleCyanGlow
                    )
                ),
                shape = cardShape
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawForestSilhouette(
                color = Color(0xFF031434).copy(alpha = 0.55f)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Speedometer arc + generated sedan artwork
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(132.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .align(Alignment.TopCenter)
                ) {
                    drawSpeedometerArc(
                        sweepFraction = if (isActive) {
                            ((currentSpeedMps * 3.6f) / 140f).toFloat().coerceIn(0.15f, 1f)
                        } else {
                            0.62f
                        },
                        activeColor = VehicleBorderGlow
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 92.dp, height = 68.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vehicle_car),
                        contentDescription = stringResource(R.string.cd_vehicle_illustration),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    // Soft radial/vertical vignette so the car blends naturally into card backdrop
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        VehicleNavyDeep.copy(alpha = 0.35f),
                                        Color.Transparent,
                                        VehicleNavyDeep.copy(alpha = 0.45f)
                                    )
                                )
                            )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(112.dp)
                    .background(Color.White.copy(alpha = 0.14f))
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Middle: Badge, subtitle, distance readout, Today | Total
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = VehicleCyanGlow.copy(alpha = 0.85f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = stringResource(R.string.vehicle_title),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = Color.White
                        )
                    }
                }

                Text(
                    text = if (isActive) gpsStatus else stringResource(R.string.vehicle_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isActive) EmeraldLive else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = unit.formatDistance(displayMeters, decimals = if (isActive) 2 else 1),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = if (isActive) 34.sp else 40.sp,
                            lineHeight = 42.sp
                        ),
                        color = Color.White,
                        maxLines = 1
                    )
                    Text(
                        text = unit.shortLabel,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = VehicleSkyAccent,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                if (isActive) {
                    Text(
                        text = "${formatDuration(elapsedSeconds)} • ${unit.formatSpeed(currentSpeedMps)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = VehicleBorderGlow
                    )
                }

                HorizontalDivider(
                    color = Color.White.copy(alpha = 0.16f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 2.dp)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Today: ${unit.formatDistance(todayMeters)} ${unit.shortLabel} | Total: ${unit.formatDistance(totalMeters)} ${unit.shortLabel}",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.width(96.dp)
            ) {
                Button(
                    onClick = onStartOrStopClick,
                    enabled = !otherModeActive,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isActive) RoseStop else VehicleSkyAccent,
                        disabledContainerColor = NightSurfaceVariant.copy(alpha = 0.6f)
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("vehicle_start_stop_button")
                ) {
                    Icon(
                        imageVector = if (isActive) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(if (isActive) R.string.action_stop else R.string.action_start),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }

                if (isActive) {
                    Surface(
                        onClick = onTogglePauseClick,
                        shape = RoundedCornerShape(10.dp),
                        color = if (isPaused) EmeraldLive.copy(alpha = 0.22f) else AmberPause.copy(alpha = 0.2f),
                        border = BorderStroke(
                            1.dp,
                            if (isPaused) EmeraldLive else AmberPause
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("vehicle_pause_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = null,
                                tint = if (isPaused) EmeraldLive else AmberPause,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = stringResource(if (isPaused) R.string.action_resume else R.string.action_pause),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isPaused) EmeraldLive else AmberPause
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(R.string.vehicle_helper_idle),
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                }
            }
        }
    }
}

enum class MileageNavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home_tab"),
    HISTORY("history", R.string.nav_history, Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_history_tab"),
    MAP("map", R.string.nav_map, Icons.Filled.LocationOn, Icons.Outlined.LocationOn, "nav_map_tab"),
    ABOUT("about", R.string.nav_about, Icons.Filled.Info, Icons.Outlined.Info, "nav_about_tab")
}

@Composable
fun MileageBottomBar(
    currentRoute: String,
    onSelectTab: (MileageNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color(0xFF0B0A18),
        tonalElevation = 8.dp
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = NightBorder, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MileageNavTab.entries.forEachIndexed { index, tab ->
                    val isSelected = currentRoute == tab.route
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) WalkMagentaGlow else TextMuted,
                        label = "navTint"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .minimumInteractiveComponentSize()
                            .clickable { onSelectTab(tab) }
                            .testTag(tab.testTag),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth(0.7f)
                                    .height(3.dp)
                                    .background(
                                        brush = Brush.horizontalGradient(
                                            listOf(WalkPurpleAccent, WalkMagentaGlow, WalkPurpleAccent)
                                        ),
                                        shape = RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp)
                                    )
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = stringResource(tab.labelRes),
                                tint = tint,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = stringResource(tab.labelRes),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = tint
                            )
                        }
                    }

                    if (index < MileageNavTab.entries.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(32.dp)
                                .background(NightBorder.copy(alpha = 0.7f))
                        )
                    }
                }
            }
        }
    }
}

fun formatDuration(seconds: Long): String {
    val hrs = seconds / 3600
    val mins = (seconds % 3600) / 60
    val secs = seconds % 60
    return if (hrs > 0) {
        "%d:%02d:%02d".format(hrs, mins, secs)
    } else {
        "%02d:%02d".format(mins, secs)
    }
}

private fun DrawScope.drawForestSilhouette(color: Color) {
    val path = Path()
    val w = size.width
    val h = size.height
    path.moveTo(0f, h)
    val treeCount = 14
    val step = w / treeCount
    for (i in 0 until treeCount) {
        val xCenter = i * step + step * 0.5f
        val peakHeight = h * (0.28f + ((i * 37) % 5) * 0.06f)
        val peakY = h - peakHeight
        path.lineTo(i * step, h * 0.88f)
        path.lineTo(xCenter, peakY)
        path.lineTo((i + 1) * step, h * 0.88f)
    }
    path.lineTo(w, h)
    path.close()
    drawPath(path = path, color = color)
}

private fun DrawScope.drawSpeedometerArc(
    sweepFraction: Float,
    activeColor: Color
) {
    val center = Offset(size.width / 2f, size.height * 0.72f)
    val radius = size.minDimension * 0.44f
    val segments = 12
    val startAngle = 195f
    val totalSweep = 150f
    val segmentGap = 4f
    val segmentSweep = (totalSweep - segmentGap * (segments - 1)) / segments
    val activeSegments = (segments * sweepFraction).toInt().coerceIn(1, segments)

    for (i in 0 until segments) {
        val angle = startAngle + i * (segmentSweep + segmentGap)
        val segColor = if (i < activeSegments) {
            activeColor.copy(alpha = 0.85f)
        } else {
            Color.White.copy(alpha = 0.16f)
        }
        drawArc(
            color = segColor,
            startAngle = angle,
            sweepAngle = segmentSweep,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Butt)
        )
    }

    // Needle pointing at current speed fraction
    val needleAngleDeg = startAngle + totalSweep * sweepFraction
    val needleRad = Math.toRadians(needleAngleDeg.toDouble())
    val needleEnd = Offset(
        x = center.x + (radius * 0.78f * cos(needleRad)).toFloat(),
        y = center.y + (radius * 0.78f * sin(needleRad)).toFloat()
    )
    drawLine(
        color = Color.White,
        start = center,
        end = needleEnd,
        strokeWidth = 2.5.dp.toPx(),
        cap = StrokeCap.Round
    )
    drawCircle(
        color = activeColor,
        radius = 4.dp.toPx(),
        center = center
    )
}
