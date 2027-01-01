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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.krono.data.*
import com.example.krono.state.KronoUiState
import com.example.krono.state.KronoViewModel
import com.example.krono.state.formatClock
import com.example.krono.ui.components.*
import com.example.krono.ui.theme.KronoColors

@Composable
fun FocusScreen(state: KronoUiState, vm: KronoViewModel) {
    val metrics = vm.computeMetrics(state)
    val preset = vm.activePreset(state)
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskDuration by remember { mutableStateOf("45") }
    var newTaskTag by remember { mutableStateOf("Deep Work") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = 18.dp, bottom = 128.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column {
                Text("Focus", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = KronoColors.TextPrimary)
                Text(
                    "${preset.name} · ${state.scheduleMode.title.removePrefix("The ")}",
                    fontSize = 13.sp,
                    color = KronoColors.TextSecondary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(KronoColors.Card)
                        .border(1.dp, KronoColors.Border, CircleShape)
                        .clickable { vm.selectTab(KronoTab.PROFILE) }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = KronoColors.Gold, modifier = Modifier.size(14.dp))
                    Text("${metrics.currentStreak}d", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, color = KronoColors.GoldPale)
                }
            }
        }

        // Compact Left-Aligned Segmented Pills
        CompactSegmentedPills(
            items = ClockMode.entries,
            selected = state.clockMode,
            label = { it.label },
            onSelect = { vm.selectClockMode(it) }
        )

        // Weekly Goal Tick-Mark Slider
        ObsidianCard {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Weekly focus goal", fontSize = 13.sp, color = KronoColors.TextPrimary)
                Text("${state.weeklyGoalHours}h / wk", fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = KronoColors.Gold)
            }
            TickMarkSlider(
                value = state.weeklyGoalHours.toFloat(),
                valueRange = 2f..40f,
                onValueChange = { vm.setWeeklyGoal(it.toInt()) }
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                val hrs = metrics.weekMinutes / 60f
                val pct = ((metrics.weekMinutes / (state.weeklyGoalHours * 60f)) * 100).toInt().coerceIn(0, 100)
                Text("%.1fh logged this week".format(hrs), fontSize = 11.sp, color = KronoColors.TextSecondary)
                Text("$pct% complete", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = KronoColors.TextSecondary)
            }
        }

        // Split Hub: Tightly Stacked Tall Preset Pills + Interactive Mini Clock Card
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(0.36f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    if (state.clockMode == ClockMode.PRESETS) "PRESET" else state.clockMode.label.uppercase(),
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = KronoColors.TextSecondary,
                    modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                )
                if (state.clockMode == ClockMode.PRESETS) {
                    KronoCatalog.timedPresets.forEach { p ->
                        val active = state.selectedPresetId == p.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) KronoColors.GoldSoft else KronoColors.Card)
                                .border(1.dp, if (active) KronoColors.Gold else KronoColors.Border, RoundedCornerShape(16.dp))
                                .clickable { vm.selectPreset(p.id) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                p.shortLabel,
                                fontSize = 13.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = if (active) KronoColors.GoldPale else KronoColors.TextPrimary
                            )
                        }
                    }
                } else if (state.clockMode == ClockMode.FLOW) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(KronoColors.Card)
                            .border(1.dp, KronoColors.Gold.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("∞", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = KronoColors.GoldPale)
                            Text("Work ÷ 5", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.Sage)
                        }
                    }
                } else {
                    state.tasks.filter { it.status != TaskStatus.DONE }.take(4).forEach { t ->
                        val active = state.activeTaskId == t.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (active) KronoColors.Terra.copy(alpha = 0.16f) else KronoColors.Card)
                                .border(1.dp, if (active) KronoColors.Terra else KronoColors.Border, RoundedCornerShape(16.dp))
                                .clickable { vm.launchTask(t.id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${t.durationMin}m", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Column(modifier = Modifier.weight(0.64f).fillMaxHeight()) {
                Text("READY TO FOCUS", fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary, modifier = Modifier.padding(start = 4.dp, bottom = 6.dp))
                ObsidianCard(modifier = Modifier.fillMaxHeight().clickable { vm.openClockStage(false) }) {
                    val timeTxt = if (state.clockMode == ClockMode.FLOW && state.timerPhase == TimerPhase.WORK) {
                        formatClock(state.flowElapsedSeconds)
                    } else formatClock(state.timerSecondsLeft)
                    val progress = if (state.timerTotalSeconds > 0 && state.clockMode != ClockMode.FLOW) {
                        1f - (state.timerSecondsLeft.toFloat() / state.timerTotalSeconds.toFloat())
                    } else 0f

                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(modifier = Modifier.size(138.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(KronoColors.Border, 0f, 360f, false, style = Stroke(6.dp.toPx()))
                                drawArc(KronoColors.Gold, -90f, progress * 360f, false, style = Stroke(6.dp.toPx(), cap = StrokeCap.Round))
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(timeTxt, fontSize = 30.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                Text(preset.name.uppercase(), fontSize = 9.sp, letterSpacing = 1.sp, color = KronoColors.Gold, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Tap clock to launch full view", fontSize = 11.sp, color = KronoColors.TextSecondary)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(KronoColors.GoldSoft)
                                .border(1.dp, KronoColors.Gold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable { vm.openClockStage(autoStart = !state.timerRunning) }
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = KronoColors.GoldPale, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (state.timerRunning) "Open" else "Start", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.GoldPale)
                        }
                    }
                }
            }
        }

        // Expandable Circular Activity Calendar
        ExpandableCircularCalendar(
            history = state.history,
            expanded = state.calendarExpanded,
            selectedDay = state.selectedDay,
            isProtectedRest = { vm.isProtectedRestDay(it, state) },
            onToggleExpand = { vm.toggleCalendarExpanded() },
            onSelectDay = { vm.selectDay(it) }
        )

        // Merged Timeboxing Task Queue
        ObsidianCard {
            val remaining = state.tasks.filter { it.status != TaskStatus.DONE }.sumOf { it.durationMin }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("TIMEBOX TASKS", fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary)
                    Text("Strict Task Queue", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text("${remaining}m left", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = KronoColors.GoldPale)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = newTaskTitle,
                onValueChange = { newTaskTitle = it },
                placeholder = { Text("Add a strict timeboxed task...", fontSize = 13.sp, color = KronoColors.TextSecondary) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KronoColors.Gold,
                    unfocusedBorderColor = KronoColors.Border,
                    focusedContainerColor = KronoColors.Bg,
                    unfocusedContainerColor = KronoColors.Bg,
                    focusedTextColor = KronoColors.TextPrimary,
                    unfocusedTextColor = KronoColors.TextPrimary
                )
            )
            Spacer(Modifier.height(8.dp))
            // Single-row Duration + Tag + Add Box
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newTaskDuration,
                    onValueChange = { newTaskDuration = it.filter(Char::isDigit).take(3) },
                    singleLine = true,
                    suffix = { Text("m", fontSize = 11.sp, color = KronoColors.TextSecondary) },
                    modifier = Modifier.width(82.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KronoColors.Gold,
                        unfocusedBorderColor = KronoColors.Border,
                        focusedContainerColor = KronoColors.Bg,
                        unfocusedContainerColor = KronoColors.Bg
                    )
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(KronoColors.Bg)
                        .border(1.dp, KronoColors.Border, RoundedCornerShape(12.dp))
                        .clickable {
                            val idx = KronoCatalog.taskTags.indexOf(newTaskTag)
                            newTaskTag = KronoCatalog.taskTags[(idx + 1) % KronoCatalog.taskTags.size]
                        }
                        .padding(horizontal = 12.dp, vertical = 14.dp)
                ) {
                    Text(newTaskTag, fontSize = 12.sp, color = KronoColors.TextPrimary)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(KronoColors.Gold)
                        .clickable {
                            vm.addTask(newTaskTitle, newTaskDuration.toIntOrNull() ?: 30, newTaskTag)
                            newTaskTitle = ""
                        }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Text("Add Box", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = KronoColors.Bg)
                }
            }
            Spacer(Modifier.height(10.dp))
            CompactSegmentedPills(
                items = TaskFilter.entries,
                selected = state.taskFilter,
                label = { it.label },
                onSelect = { vm.setTaskFilter(it) }
            )
            Spacer(Modifier.height(10.dp))
            val filtered = state.tasks.filter {
                when (state.taskFilter) {
                    TaskFilter.ALL -> true
                    TaskFilter.PENDING -> it.status != TaskStatus.DONE
                    TaskFilter.DONE -> it.status == TaskStatus.DONE
                }
            }
            filtered.forEach { task ->
                val done = task.status == TaskStatus.DONE
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(KronoColors.Surface900)
                        .border(1.dp, KronoColors.BorderSoft, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (done) KronoColors.Sage else Color.Transparent)
                            .border(1.dp, if (done) KronoColors.Sage else KronoColors.Border, RoundedCornerShape(6.dp))
                            .clickable { vm.toggleTaskDone(task.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (done) Icon(Icons.Rounded.Check, null, tint = KronoColors.Bg, modifier = Modifier.size(14.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            task.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (done) KronoColors.TextSecondary else KronoColors.TextPrimary
                        )
                        Text("${task.tag} · ${task.durationMin}m box", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = KronoColors.Terra)
                    }
                    if (!done) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(KronoColors.GoldSoft)
                                .clickable { vm.launchTask(task.id) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("Go", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = KronoColors.GoldPale)
                        }
                    }
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = KronoColors.TextSecondary,
                        modifier = Modifier.size(18.dp).clickable { vm.deleteTask(task.id) }
                    )
                }
            }
        }

        // Recent Sessions
        Text("RECENT SESSIONS", fontSize = 10.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold, color = KronoColors.TextSecondary)
        state.recentLog.take(4).forEach { log ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(KronoColors.Card)
                    .border(1.dp, KronoColors.BorderSoft, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(log.label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("${log.date} · ${log.tag}", fontSize = 11.sp, color = KronoColors.TextSecondary)
                }
                Text("${log.minutes}m", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = KronoColors.GoldPale)
            }
        }
    }
}
