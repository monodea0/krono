package com.example.krono.data

import java.time.LocalDate

enum class KronoTab { FOCUS, SOUNDS, PROFILE }

enum class ClockMode(val label: String) {
    PRESETS("Presets"),
    FLOW("Flow"),
    TIMEBOX("Timebox")
}

enum class TimerPhase(val label: String) {
    WORK("Focus"),
    BREAK("Break")
}

enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    DONE("Done")
}

enum class TaskStatus { PENDING, DONE, TIME_UP }

data class TimedPreset(
    val id: String,
    val shortLabel: String,
    val name: String,
    val workMin: Int,
    val breakMin: Int,
    val badge: String,
    val description: String
)

enum class ScheduleMode(val id: String, val title: String, val tag: String, val description: String) {
    FIVE_TWO("5-2", "The 5/2 Standard", "Weekday Hustle", "Mon–Fri active. Sat & Sun auto-protected rest days."),
    ONE_ONE("1-1", "1-On / 1-Off", "Alternate-Day", "Work one day, rest the next. Ideal for heavy mental lifting."),
    THREE_ONE("3-1", "3-1-3-1 Split", "Rolling Cycle", "Three focus days, one rest day, repeating continuously."),
    FOUR_DAY("4-day", "4-Day Workweek", "Sprint Week", "Four focus days (Mon–Thu) + three-day protected weekend."),
    QUOTA("quota", "Custom \"Quota\" Mode", "Flexible", "Hit X active days per week; remaining days auto-shield your streak.")
}

data class DayActivity(
    val minutes: Int = 0,
    val sessions: Int = 0
)

data class SessionLog(
    val id: String,
    val label: String,
    val minutes: Int,
    val date: LocalDate,
    val tag: String
)

data class TimeboxTask(
    val id: String,
    val title: String,
    val durationMin: Int,
    val tag: String,
    val status: TaskStatus = TaskStatus.PENDING
)

data class SoundChannel(
    val id: String,
    val name: String,
    val description: String
)

data class SoundPreset(
    val id: String,
    val name: String,
    val volumes: Map<String, Float>
)

data class Achievement(
    val id: String,
    val name: String,
    val description: String,
    val unlocked: Boolean
)

data class KronoMetrics(
    val currentStreak: Int,
    val protectedRestUsed: Int,
    val weekMinutes: Int,
    val weekActiveDays: Int,
    val xp: Int,
    val level: Int,
    val rankTitle: String
)

object KronoCatalog {
    val timedPresets = listOf(
        TimedPreset("52-17", "52/17", "52/17 Rule", 52, 17, "Top Performers",
            "Intense 52m focus followed by a complete, screen-free 17m recharge."),
        TimedPreset("90-20", "90/20", "90/20 Ultradian", 90, 20, "Brain Cycle",
            "Aligns with natural 90m ultradian focus cycles, plus 20–30m rest."),
        TimedPreset("50-10", "50/10", "50/10 Method", 50, 10, "Deep Work",
            "Slightly longer than classic Pomodoro so you reach deep work smoothly."),
        TimedPreset("animedoro", "Anime", "Animedoro", 45, 20, "1 Episode",
            "Work 40–60m, then take a 20m break timed for one anime/TV episode."),
        TimedPreset("25-5", "25/5", "Classic 25/5", 25, 5, "Quick Start",
            "Traditional Pomodoro cadence for low-friction momentum.")
    )

    val soundChannels = listOf(
        SoundChannel("rain", "Soft Rain", "Warm rain pattering on glass"),
        SoundChannel("heavyRain", "Heavy Rain", "Deep muffled storm on a roof"),
        SoundChannel("thunder", "Distant Thunder", "Slow rolling sub-bass thunder"),
        SoundChannel("ocean", "Ocean Surf", "Slow 9-second coastal wave cycle"),
        SoundChannel("wind", "Night Breeze", "Gentle low sweeping pine wind"),
        SoundChannel("fire", "Campfire", "Cozy hearth glow & soft wood pops"),
        SoundChannel("brown", "Brown Noise", "Deep velvety low-end blanket"),
        SoundChannel("pink", "Pink Noise", "Balanced smooth distraction mask"),
        SoundChannel("fan", "Box Fan", "Warm steady bedroom fan hum"),
        SoundChannel("train", "Night Train", "Muffled rail cadence & cabin rumble"),
        SoundChannel("drone", "Warm Drone", "Peaceful breathing A-fifth ambient pad"),
        SoundChannel("binaural", "Theta Sleep", "Soft 110/114Hz (4Hz) relaxation beat")
    )

    val soundPresets = listOf(
        SoundPreset("midnight", "Midnight Rain", mapOf("rain" to 0.65f, "thunder" to 0.35f, "brown" to 0.25f)),
        SoundPreset("cabin", "Cozy Cabin", mapOf("fire" to 0.60f, "heavyRain" to 0.35f, "wind" to 0.22f)),
        SoundPreset("nightTrain", "Night Train", mapOf("train" to 0.65f, "rain" to 0.35f, "brown" to 0.20f)),
        SoundPreset("bedroomFan", "Bedroom Fan", mapOf("fan" to 0.65f, "pink" to 0.30f)),
        SoundPreset("deepSleep", "Deep Sleep", mapOf("brown" to 0.55f, "ocean" to 0.40f, "binaural" to 0.22f)),
        SoundPreset("warmHorizon", "Warm Horizon", mapOf("drone" to 0.55f, "wind" to 0.25f, "ocean" to 0.30f))
    )

    val taskTags = listOf("Deep Work", "Coding", "Study", "Writing", "Admin")
    val quickDurations = listOf(15, 25, 45, 60, 90)
}
