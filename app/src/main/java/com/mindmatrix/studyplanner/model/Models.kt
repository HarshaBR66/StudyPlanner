package com.mindmatrix.studyplanner.model

import androidx.compose.ui.graphics.Color

data class Subject(
    val id: Int,
    val name: String,
    val mentor: String,
    val progress: Float,
    val attendance: Int,
    val accent: Color
)

data class Assignment(
    val id: Int,
    val title: String,
    val subject: String,
    val dueLabel: String,
    val durationMinutes: Int,
    val priority: Priority,
    val completed: Boolean = false
)

data class TimetableEntry(
    val id: Int,
    val title: String,
    val timeRange: String,
    val location: String,
    val accent: Color
)

data class FocusRitual(
    val id: Int,
    val title: String,
    val note: String,
    val done: Boolean
)

data class Habit(
    val id: Int,
    val title: String,
    val streak: Int,
    val completedToday: Boolean,
    val accent: Color
)

data class Reminder(
    val id: Int,
    val title: String,
    val time: String,
    val active: Boolean
)

data class AnalyticsPoint(
    val label: String,
    val value: Float
)

enum class Priority {
    High, Medium, Low
}
