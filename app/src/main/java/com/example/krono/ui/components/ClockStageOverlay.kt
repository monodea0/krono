package com.example.krono.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.krono.data.ClockMode
import com.example.krono.data.TimerPhase
import com.example.krono.state.KronoUiState
import com.example.krono.state.formatClock
import com.example.krono.ui.theme.KronoColors

@Composable
fun ClockStageOverlay(
    state: KronoUiState,
    presetTitle: String,
    presetMeta: String,
    onClose: () -> Unit,
    onToggleRun: () -> Unit,
    onReset: () -> Unit,
    onSkipOrCoffee: () -> Unit,
    onToggleAmbient: () -> Unit
) {
    AnimatedVisibility(
        visible = state.clockStageOpen,
        enter = fadeIn(tween(240)) + scaleIn(
            initialScale = 0.58f,
            transformOrigin = TransformOrigin(0.55f, 0.45f),
            animationSpec = spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        ),
        exit = fadeOut(tween(190)) + scaleOut(
            targetScale = 0.68f,
            transformOrigin = TransformOrigin(0.55f, 0.45f),
            animationSpec = tween(190)
        )
    ) {
        val infinite = rememberInfiniteTransition(label = "orbit")
        val orbitAngle by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing)),
            label = "orbitAngle"
        )
        val haloAlpha by infinite.animateFloat(
            initialValue = 0.16f,
            targetValue = 0.36f,
            animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "haloAlpha"
        )

        // Subtle inner dial pop on open
        var popped by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { popped = true }
        val dialScale by animateFloatAsState(
            targetValue = if (popped) 1f else 0.82f,
            animationSpec = spring(dampingRatio = 0.66f, stiffness = Spring.StiffnessMedium),
            label = "dialScale"
        )

        val ringColor = when {
            state.clockMode == ClockMode.TIMEBOX -> KronoColors.Terra
            state.timerPhase == TimerPhase.BREAK -> KronoColors.Sage
            state.clockMode == ClockMode.FLOW -> KronoColors.Sage
            else -> KronoColors.Gold
        }

        val progress = when {
            state.clockMode == ClockMode.FLOW && state.timerPhase == TimerPhase.WORK -> (state.flowElapsedSeconds % 3600) / 3600f
            state.timerTotalSeconds > 0 -> 1f - (state.timerSecondsLeft.toFloat() / state.timerTotalSeconds.toFloat())
            else -> 0f
        }
        val displayTime = if (state.clockMode == ClockMode.FLOW && state.timerPhase == TimerPhase.WORK) {
            formatClock(state.flowElapsedSeconds)
        } else {
            formatClock(state.timerSecondsLeft)
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(ringColor.copy(alpha = if (state.timerRunning) haloAlpha else 0.12f), KronoColors.Bg),
                        radius = 880f
                    )
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(KronoColors.Card)
                                .border(1.dp, KronoColors.Border, CircleShape)
                                .clickable { onClose() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Home, contentDescription = "Home", tint = KronoColors.TextPrimary, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(presetTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = KronoColors.TextPrimary)
                            Text(if (state.timerRunning) "In session" else "Ready when you are", fontSize = 11.sp, color = KronoColors.TextSecondary)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (state.audioPlaying) KronoColors.Sage.copy(alpha = 0.18f) else KronoColors.Card)
                            .border(1.dp, if (state.audioPlaying) KronoColors.Sage else KronoColors.Border, CircleShape)
                            .clickable { onToggleAmbient() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.CloudQueue,
                            contentDescription = "Ambient Sounds",
                            tint = if (state.audioPlaying) KronoColors.Sage else KronoColors.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Animated Expanding Hero Clock Gauge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .graphicsLayer { scaleX = dialScale; scaleY = dialScale },
                    contentAlignment = Alignment.Center
                ) {
                    Box(modifier = Modifier.size(296.dp), contentAlignment = Alignment.Center) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .rotate(if (state.timerRunning) orbitAngle else 0f)
                        ) {
                            drawCircle(
                                color = ringColor.copy(alpha = 0.28f),
                                radius = size.minDimension / 2f,
                                style = Stroke(
                                    width = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 22f))
                                )
                            )
                        }
                        Canvas(modifier = Modifier.size(258.dp)) {
                            drawArc(
                                color = KronoColors.CardElevated,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 11.dp.toPx())
                            )
                            drawArc(
                                color = ringColor,
                                startAngle = -90f,
                                sweepAngle = (progress.coerceIn(0f, 1f)) * 360f,
                                useCenter = false,
                                style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(ringColor.copy(alpha = 0.16f))
                                    .border(1.dp, ringColor.copy(alpha = 0.38f), CircleShape)
                                    .padding(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (state.clockMode == ClockMode.FLOW && state.timerPhase == TimerPhase.WORK) "FLOW STOPWATCH" else state.timerPhase.label.uppercase(),
                                    fontSize = 10.sp,
                                    letterSpacing = 1.4.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ringColor
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = displayTime,
                                fontSize = 58.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = KronoColors.TextPrimary
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(presetMeta, fontSize = 12.sp, color = KronoColors.TextSecondary)
                            if (state.clockMode == ClockMode.FLOW && state.timerPhase == TimerPhase.WORK) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "Earned break: ${formatClock(state.flowElapsedSeconds / 5)}",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.SemiBold,
                                    color = KronoColors.Sage
                                )
                            }
                        }
                    }
                }

                // Bottom Controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(KronoColors.Card)
                        .border(1.dp, KronoColors.Border, RoundedCornerShape(20.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KronoColors.CardElevated)
                            .border(1.dp, KronoColors.Border, RoundedCornerShape(14.dp))
                            .clickable { onReset() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = KronoColors.TextSecondary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KronoColors.Gold)
                            .clickable { onToggleRun() },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (state.timerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = KronoColors.Bg
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (state.timerRunning) "Pause" else "Start Focus",
                            color = KronoColors.Bg,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(KronoColors.CardElevated)
                            .border(1.dp, KronoColors.Border, RoundedCornerShape(14.dp))
                            .clickable { onSkipOrCoffee() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            if (state.clockMode == ClockMode.FLOW && state.timerPhase == TimerPhase.WORK) Icons.Rounded.LocalCafe else Icons.Rounded.SkipNext,
                            contentDescription = "Skip",
                            tint = KronoColors.GoldPale
                        )
                    }
                }
            }
        }
    }
}
