package com.example.krono.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.krono.data.ScheduleMode
import com.example.krono.state.KronoUiState
import com.example.krono.state.KronoViewModel
import com.example.krono.ui.components.ObsidianCard
import com.example.krono.ui.components.TickMarkSlider
import com.example.krono.ui.theme.KronoColors
import java.time.LocalDate
import kotlin.math.max

@Composable
fun ProfileScreen(state: KronoUiState, vm: KronoViewModel) {
    val m = vm.computeMetrics(state)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = 18.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(KronoColors.Card)
                        .border(2.dp, KronoColors.Gold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${m.level}", fontSize = 22.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = KronoColors.GoldPale)
                }
                Column {
                    Text(state.profileName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("${m.rankTitle} · ${m.xp} XP", fontSize = 12.sp, color = KronoColors.TextSecondary)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(KronoColors.Card)
                    .border(1.dp, KronoColors.Border, RoundedCornerShape(12.dp))
                    .clickable { vm.resetData() }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Text("Reset", fontSize = 11.sp, color = KronoColors.TextSecondary, fontWeight = FontWeight.SemiBold)
            }
        }

        // 5-Tile Summary Strip
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            StatTile("${m.currentStreak}d", "STREAK", KronoColors.Sage, Modifier.weight(1f))
            StatTile("${state.bestStreak}d", "BEST", KronoColors.GoldPale, Modifier.weight(1f))
            StatTile("%.1fh".format(state.totalMinutes / 60f), "HOURS", KronoColors.TextPrimary, Modifier.weight(1f))
            StatTile("${state.totalSessions}", "RUNS", KronoColors.TextPrimary, Modifier.weight(1f))
            StatTile("${m.protectedRestUsed}", "SHIELDS", KronoColors.Sage, Modifier.weight(1f))
        }

        // 14-Day Focus History Graph
        ObsidianCard {
            val today = LocalDate.now()
            val vals = (13 downTo 0).map { state.history[today.minusDays(it.toLong())]?.minutes ?: 0 }
            val peak = max(60, vals.maxOrNull() ?: 60)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("14-DAY FOCUS HISTORY", fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary)
                Text("Peak ${vals.maxOrNull() ?: 0}m", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = KronoColors.Gold)
            }
            Spacer(Modifier.height(12.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
                val path = Path()
                vals.forEachIndexed { idx, v ->
                    val x = (idx.toFloat() / (vals.size - 1)) * size.width
                    val y = size.height - ((v.toFloat() / peak) * (size.height - 12f)) - 6f
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    drawCircle(KronoColors.GoldLight, radius = 3.dp.toPx(), center = Offset(x, y))
                }
                drawPath(path, color = KronoColors.Gold, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        // Streak-Safe Day Scheduling
        ObsidianCard {
            Text("STREAK PROTECTION", fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary)
            Text("Day Scheduling", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            ScheduleMode.entries.forEach { sm ->
                val active = state.scheduleMode == sm
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) KronoColors.Sage.copy(alpha = 0.12f) else KronoColors.Surface900)
                        .border(1.dp, if (active) KronoColors.Sage else KronoColors.BorderSoft, RoundedCornerShape(14.dp))
                        .clickable { vm.setScheduleMode(sm) }
                        .padding(12.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(sm.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) KronoColors.Sage else KronoColors.TextPrimary)
                        Text(sm.tag, fontSize = 10.sp, color = if (active) KronoColors.Sage else KronoColors.TextSecondary)
                    }
                    Text(sm.description, fontSize = 11.sp, color = KronoColors.TextSecondary)
                }
            }
            if (state.scheduleMode == ScheduleMode.QUOTA) {
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Weekly Quota", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.GoldPale)
                    Text("${state.quotaDays} / 7 days", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = KronoColors.Gold)
                }
                TickMarkSlider(
                    value = state.quotaDays.toFloat(),
                    valueRange = 1f..7f,
                    onValueChange = { vm.setQuotaDays(it.toInt()) },
                    tickCount = 7
                )
            }
        }

        // End Chime Toggle
        ObsidianCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("End-of-Session Chime", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Synthesized gentle bell when timer ends", fontSize = 11.sp, color = KronoColors.TextSecondary)
                }
                Switch(
                    checked = state.chimeEnabled,
                    onCheckedChange = { vm.toggleChime() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = KronoColors.GoldLight,
                        checkedTrackColor = KronoColors.GoldSoft
                    )
                )
            }
        }
    }
}

@Composable
private fun StatTile(value: String, label: String, color: Color, modifier: Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(KronoColors.Card)
            .border(1.dp, KronoColors.BorderSoft, RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 14.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = color)
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 8.sp, letterSpacing = 0.8.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary)
    }
}
