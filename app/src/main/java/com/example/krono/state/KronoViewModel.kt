package com.example.krono.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.krono.audio.AmbientAudioEngine
import com.example.krono.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

data class KronoUiState(
    val activeTab: KronoTab = KronoTab.FOCUS,
    val profileName: String = "Dea",
    val clockMode: ClockMode = ClockMode.PRESETS,
    val selectedPresetId: String = "52-17",
    val animedoroWorkMin: Int = 45,
    val ultradianBreakMin: Int = 20,
    val weeklyGoalHours: Int = 12,
    val scheduleMode: ScheduleMode = ScheduleMode.FIVE_TWO,
    val quotaDays: Int = 4,
    val chimeEnabled: Boolean = true,

    // Timer state
    val timerRunning: Boolean = false,
    val timerPhase: TimerPhase = TimerPhase.WORK,
    val timerSecondsLeft: Int = 52 * 60,
    val timerTotalSeconds: Int = 52 * 60,
    val flowElapsedSeconds: Int = 0,
    val clockStageOpen: Boolean = false,
    val activeTaskId: String? = null,
    val burstTrigger: Int = 0,

    // Calendar & history
    val calendarExpanded: Boolean = false,
    val selectedDay: LocalDate? = null,
    val history: Map<LocalDate, DayActivity> = emptyMap(),
    val recentLog: List<SessionLog> = emptyList(),
    val totalMinutes: Int = 0,
    val totalSessions: Int = 0,
    val bestStreak: Int = 12,
    val modeMinutes: Map<String, Int> = emptyMap(),

    // Tasks (merged into Focus)
    val tasks: List<TimeboxTask> = emptyList(),
    val taskFilter: TaskFilter = TaskFilter.ALL,

    // Ambient Sounds
    val masterVolume: Float = 0.75f,
    val mixerVolumes: Map<String, Float> = mapOf("rain" to 0.65f, "thunder" to 0.30f, "brown" to 0.25f),
    val activeMixName: String = "Midnight Rain",
    val audioPlaying: Boolean = false,
    val sleepMinutesSelected: Int = 0,
    val sleepSecondsLeft: Int = 0,

    // Transient UI message
    val toastMessage: String? = null
)

class KronoViewModel : ViewModel() {
    private val audioEngine = AmbientAudioEngine()
    private var timerJob: Job? = null
    private var sleepJob: Job? = null

    private val _state = MutableStateFlow(buildDemoState())
    val state: StateFlow<KronoUiState> = _state.asStateFlow()

    private fun buildDemoState(): KronoUiState {
        val today = LocalDate.now()
        val samples = listOf(104, 52, 0, 145, 95, 50, 0, 120, 185, 90, 0, 105, 52, 45, 0, 155, 110, 80, 0, 195, 92)
        val map = mutableMapOf<LocalDate, DayActivity>()
        var totMin = 0
        var totSes = 0
        samples.forEachIndexed { i, raw ->
            val d = today.minusDays((i + 1).toLong())
            val mins = if (d.dayOfWeek == DayOfWeek.SATURDAY || d.dayOfWeek == DayOfWeek.SUNDAY) {
                if (i % 5 == 0) 45 else 0
            } else raw
            if (mins > 0) {
                val s = max(1, (mins / 50.0).roundToInt())
                map[d] = DayActivity(mins, s)
                totMin += mins
                totSes += s
            }
        }
        map[today] = DayActivity(52, 1)
        totMin += 52
        totSes += 1

        return KronoUiState(
            history = map,
            totalMinutes = totMin,
            totalSessions = totSes,
            modeMinutes = mapOf("52-17" to 520, "90-20" to 360, "50-10" to 250, "animedoro" to 270, "flow" to 310, "timebox" to 210),
            recentLog = listOf(
                SessionLog("r1", "52/17 Rule", 52, today, "Focus"),
                SessionLog("r2", "Flowmodoro", 65, today.minusDays(1), "13m break"),
                SessionLog("r3", "Animedoro", 45, today.minusDays(2), "1 episode")
            ),
            tasks = listOf(
                TimeboxTask("t1", "Kotlin Compose clock morph animation", 45, "Coding"),
                TimeboxTask("t2", "Design streak-safe calendar logic", 30, "Deep Work"),
                TimeboxTask("t3", "Review Ultradian study notes", 50, "Study", TaskStatus.DONE)
            )
        )
    }

    fun selectTab(tab: KronoTab) = _state.update { it.copy(activeTab = tab) }

    fun selectClockMode(mode: ClockMode) {
        stopTimer()
        _state.update { it.copy(clockMode = mode, timerPhase = TimerPhase.WORK, flowElapsedSeconds = 0) }
        syncTimerToMode()
    }

    fun selectPreset(presetId: String) {
        stopTimer()
        _state.update { it.copy(selectedPresetId = presetId, clockMode = ClockMode.PRESETS, timerPhase = TimerPhase.WORK) }
        syncTimerToMode()
    }

    fun setWeeklyGoal(hours: Int) = _state.update { it.copy(weeklyGoalHours = hours.coerceIn(2, 40)) }
    fun setScheduleMode(mode: ScheduleMode) = _state.update { it.copy(scheduleMode = mode, toastMessage = "Schedule updated") }
    fun setQuotaDays(days: Int) = _state.update { it.copy(quotaDays = days.coerceIn(1, 7)) }
    fun toggleChime() = _state.update { it.copy(chimeEnabled = !it.chimeEnabled) }
    fun updateProfileName(name: String) = _state.update { it.copy(profileName = name.ifBlank { it.profileName }) }
    fun toggleCalendarExpanded() = _state.update { it.copy(calendarExpanded = !it.calendarExpanded) }
    fun selectDay(date: LocalDate?) = _state.update { it.copy(selectedDay = if (it.selectedDay == date) null else date) }
    fun setTaskFilter(filter: TaskFilter) = _state.update { it.copy(taskFilter = filter) }
    fun clearToast() = _state.update { it.copy(toastMessage = null) }

    fun activePreset(s: KronoUiState = _state.value): TimedPreset {
        val base = KronoCatalog.timedPresets.firstOrNull { it.id == s.selectedPresetId } ?: KronoCatalog.timedPresets.first()
        return when (base.id) {
            "animedoro" -> base.copy(workMin = s.animedoroWorkMin)
            "90-20" -> base.copy(breakMin = s.ultradianBreakMin)
            else -> base
        }
    }

    private fun syncTimerToMode() {
        _state.update { s ->
            when (s.clockMode) {
                ClockMode.PRESETS -> {
                    val p = activePreset(s)
                    val secs = (if (s.timerPhase == TimerPhase.WORK) p.workMin else p.breakMin) * 60
                    s.copy(timerTotalSeconds = secs, timerSecondsLeft = secs, timerRunning = false)
                }
                ClockMode.FLOW -> s.copy(timerTotalSeconds = 3600, timerSecondsLeft = 0, flowElapsedSeconds = 0, timerRunning = false)
                ClockMode.TIMEBOX -> {
                    val task = s.tasks.firstOrNull { it.id == s.activeTaskId }
                    val secs = (task?.durationMin ?: 45) * 60
                    s.copy(timerTotalSeconds = secs, timerSecondsLeft = secs, timerRunning = false)
                }
            }
        }
    }

    fun openClockStage(autoStart: Boolean = false) {
        _state.update { it.copy(clockStageOpen = true) }
        if (autoStart && !_state.value.timerRunning) toggleTimerRun()
    }

    fun closeClockStage() = _state.update { it.copy(clockStageOpen = false) }

    fun resetTimer() {
        stopTimer()
        syncTimerToMode()
    }

    fun toggleTimerRun() {
        if (_state.value.timerRunning) {
            stopTimer()
            return
        }
        _state.update { it.copy(timerRunning = true) }
        timerJob = viewModelScope.launch {
            while (_state.value.timerRunning) {
                delay(1000)
                val s = _state.value
                if (s.clockMode == ClockMode.FLOW && s.timerPhase == TimerPhase.WORK) {
                    _state.update { it.copy(flowElapsedSeconds = it.flowElapsedSeconds + 1) }
                } else {
                    val next = s.timerSecondsLeft - 1
                    if (next <= 0) handleTimerComplete()
                    else _state.update { it.copy(timerSecondsLeft = next) }
                }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        _state.update { it.copy(timerRunning = false) }
    }

    fun handleSkipOrCoffee() {
        val s = _state.value
        if (s.clockMode == ClockMode.FLOW && s.timerPhase == TimerPhase.WORK) {
            if (s.flowElapsedSeconds < 5) {
                _state.update { it.copy(toastMessage = "Start Flow first (Work ÷ 5 = break)") }
                return
            }
            stopTimer()
            val earnedBreakSec = max(60, (s.flowElapsedSeconds / 5.0).roundToInt())
            val focusedMin = max(1, (s.flowElapsedSeconds / 60.0).roundToInt())
            logSession(focusedMin, "flow", "Flowmodoro", "${earnedBreakSec / 60}m break")
            if (s.chimeEnabled) audioEngine.playChime(viewModelScope, false)
            _state.update {
                it.copy(
                    timerPhase = TimerPhase.BREAK,
                    timerTotalSeconds = earnedBreakSec,
                    timerSecondsLeft = earnedBreakSec,
                    burstTrigger = it.burstTrigger + 1,
                    toastMessage = "Logged ${focusedMin}m Flow · ${earnedBreakSec / 60}m break earned"
                )
            }
        } else {
            handleTimerComplete()
        }
    }

    private fun handleTimerComplete() {
        stopTimer()
        val s = _state.value
        if (s.chimeEnabled) audioEngine.playChime(viewModelScope, s.clockMode == ClockMode.TIMEBOX)
        when (s.clockMode) {
            ClockMode.PRESETS -> {
                val p = activePreset(s)
                if (s.timerPhase == TimerPhase.WORK) {
                    logSession(p.workMin, p.id, p.name, "Focus")
                    _state.update {
                        it.copy(
                            timerPhase = TimerPhase.BREAK,
                            timerTotalSeconds = p.breakMin * 60,
                            timerSecondsLeft = p.breakMin * 60,
                            burstTrigger = it.burstTrigger + 1,
                            toastMessage = "Logged ${p.workMin}m · enjoy ${p.breakMin}m break"
                        )
                    }
                } else {
                    _state.update {
                        it.copy(
                            timerPhase = TimerPhase.WORK,
                            timerTotalSeconds = p.workMin * 60,
                            timerSecondsLeft = p.workMin * 60,
                            burstTrigger = it.burstTrigger + 1,
                            toastMessage = "Break complete"
                        )
                    }
                }
            }
            ClockMode.FLOW -> {
                _state.update {
                    it.copy(
                        timerPhase = TimerPhase.WORK,
                        flowElapsedSeconds = 0,
                        timerSecondsLeft = 0,
                        burstTrigger = it.burstTrigger + 1,
                        toastMessage = "Earned break finished"
                    )
                }
            }
            ClockMode.TIMEBOX -> {
                val task = s.tasks.firstOrNull { it.id == s.activeTaskId }
                val mins = task?.durationMin ?: (s.timerTotalSeconds / 60)
                logSession(mins, "timebox", task?.title ?: "Timebox", "Strict box")
                _state.update {
                    it.copy(
                        timerSecondsLeft = it.timerTotalSeconds,
                        burstTrigger = it.burstTrigger + 1,
                        toastMessage = "Time's up! Stop strict ${mins}m box"
                    )
                }
            }
        }
    }

    private fun logSession(minutes: Int, modeKey: String, label: String, tag: String) {
        val today = LocalDate.now()
        _state.update { s ->
            val prev = s.history[today] ?: DayActivity()
            val newHist = s.history.toMutableMap().apply { put(today, DayActivity(prev.minutes + minutes, prev.sessions + 1)) }
            val newModes = s.modeMinutes.toMutableMap().apply { put(modeKey, (get(modeKey) ?: 0) + minutes) }
            val newLog = listOf(SessionLog("r_${System.currentTimeMillis()}", label, minutes, today, tag)) + s.recentLog.take(9)
            s.copy(
                history = newHist,
                modeMinutes = newModes,
                recentLog = newLog,
                totalMinutes = s.totalMinutes + minutes,
                totalSessions = s.totalSessions + 1
            )
        }
    }

    // Task actions
    fun addTask(title: String, durationMin: Int, tag: String) {
        if (title.isBlank()) return
        val t = TimeboxTask("t_${System.currentTimeMillis()}", title.trim(), durationMin.coerceIn(1, 240), tag)
        _state.update { it.copy(tasks = listOf(t) + it.tasks, toastMessage = "Added ${t.durationMin}m box") }
    }

    fun toggleTaskDone(id: String) = _state.update { s ->
        s.copy(tasks = s.tasks.map { if (it.id == id) it.copy(status = if (it.status == TaskStatus.DONE) TaskStatus.PENDING else TaskStatus.DONE) else it })
    }

    fun deleteTask(id: String) = _state.update { s ->
        s.copy(tasks = s.tasks.filterNot { it.id == id }, activeTaskId = if (s.activeTaskId == id) null else s.activeTaskId)
    }

    fun launchTask(id: String) {
        stopTimer()
        _state.update { it.copy(activeTaskId = id, clockMode = ClockMode.TIMEBOX, timerPhase = TimerPhase.WORK) }
        syncTimerToMode()
        openClockStage(autoStart = false)
    }

    // Audio mixer actions
    fun toggleAmbientAudio() {
        val s = _state.value
        if (s.audioPlaying) {
            audioEngine.stop()
            sleepJob?.cancel()
            _state.update { it.copy(audioPlaying = false, sleepSecondsLeft = 0, sleepMinutesSelected = 0) }
        } else {
            val vols = if (s.mixerVolumes.values.sum() <= 0.01f) mapOf("rain" to 0.6f, "brown" to 0.25f) else s.mixerVolumes
            audioEngine.updateVolumes(s.masterVolume, vols, 1f)
            audioEngine.start(viewModelScope)
            _state.update { it.copy(mixerVolumes = vols, audioPlaying = true) }
        }
    }

    fun setChannelVolume(id: String, value: Float) {
        _state.update { s ->
            val updated = s.mixerVolumes.toMutableMap().apply { put(id, value.coerceIn(0f, 1f)) }
            audioEngine.updateVolumes(s.masterVolume, updated)
            s.copy(mixerVolumes = updated, activeMixName = "Custom Mix")
        }
    }

    fun setMasterVolume(value: Float) {
        _state.update { s ->
            audioEngine.updateVolumes(value, s.mixerVolumes)
            s.copy(masterVolume = value.coerceIn(0f, 1f))
        }
    }

    fun applySoundPreset(preset: SoundPreset) {
        val s = _state.value
        audioEngine.updateVolumes(s.masterVolume, preset.volumes, 1f)
        _state.update { it.copy(mixerVolumes = preset.volumes, activeMixName = preset.name) }
        if (!s.audioPlaying) {
            audioEngine.start(viewModelScope)
            _state.update { it.copy(audioPlaying = true) }
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepMinutesSelected = 0, sleepSecondsLeft = 0) }
            return
        }
        if (!_state.value.audioPlaying) toggleAmbientAudio()
        _state.update { it.copy(sleepMinutesSelected = minutes, sleepSecondsLeft = minutes * 60) }
        sleepJob = viewModelScope.launch {
            while (_state.value.sleepSecondsLeft > 0) {
                delay(1000)
                val left = _state.value.sleepSecondsLeft - 1
                if (left <= 15 && left > 0) {
                    audioEngine.updateVolumes(_state.value.masterVolume, _state.value.mixerVolumes, left / 15f)
                }
                _state.update { it.copy(sleepSecondsLeft = left) }
            }
            audioEngine.stop()
            _state.update { it.copy(audioPlaying = false, sleepMinutesSelected = 0, toastMessage = "Sleep timer finished") }
        }
    }

    // Streak & protection
    fun isProtectedRestDay(date: LocalDate, s: KronoUiState = _state.value): Boolean {
        if ((s.history[date]?.minutes ?: 0) > 0) return false
        return when (s.scheduleMode) {
            ScheduleMode.FIVE_TWO -> date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
            ScheduleMode.FOUR_DAY -> date.dayOfWeek in listOf(DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)
            ScheduleMode.ONE_ONE -> abs(date.toEpochDay()) % 2L == 1L
            ScheduleMode.THREE_ONE -> abs(date.toEpochDay()) % 4L == 3L
            ScheduleMode.QUOTA -> {
                val mon = date.with(DayOfWeek.MONDAY)
                val activeDays = (0L..6L).count { (s.history[mon.plusDays(it)]?.minutes ?: 0) > 0 }
                activeDays >= s.quotaDays
            }
        }
    }

    fun computeMetrics(s: KronoUiState = _state.value): KronoMetrics {
        val today = LocalDate.now()
        var streak = 0
        var shields = 0
        for (i in 0..180) {
            val d = today.minusDays(i.toLong())
            if ((s.history[d]?.minutes ?: 0) > 0) streak++
            else if (isProtectedRestDay(d, s)) { streak++; shields++ }
            else if (i == 0) continue
            else break
        }
        val mon = today.with(DayOfWeek.MONDAY)
        var weekMin = 0
        var weekDays = 0
        for (i in 0L..6L) {
            val m = s.history[mon.plusDays(i)]?.minutes ?: 0
            weekMin += m
            if (m > 0) weekDays++
        }
        val xp = s.totalMinutes * 10 + s.totalSessions * 20
        val (lvl, title) = when {
            xp >= 12000 -> 6 to "Focus Sage"
            xp >= 7000 -> 5 to "Ultradian Master"
            xp >= 3500 -> 4 to "Flow Architect"
            xp >= 1500 -> 3 to "Deep Worker"
            xp >= 500 -> 2 to "Time Apprentice"
            else -> 1 to "Focus Novice"
        }
        return KronoMetrics(streak, shields, weekMin, weekDays, xp, lvl, title)
    }

    fun resetData() {
        stopTimer()
        _state.value = buildDemoState()
        _state.update { it.copy(toastMessage = "Demo activity restored") }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stop()
        timerJob?.cancel()
        sleepJob?.cancel()
    }
}

fun formatClock(totalSeconds: Int): String {
    val s = max(0, totalSeconds)
    val h = s / 3600
    val m = (s % 3600) / 60
    val sec = s % 60
    return if (h > 0) "%02d:%02d:%02d".format(h, m, sec) else "%02d:%02d".format(m, sec)
}
