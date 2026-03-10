package com.mindmatrix.studyplanner.data

import androidx.compose.ui.graphics.Color
import com.mindmatrix.studyplanner.model.AnalyticsPoint
import com.mindmatrix.studyplanner.model.Assignment
import com.mindmatrix.studyplanner.model.FocusRitual
import com.mindmatrix.studyplanner.model.Habit
import com.mindmatrix.studyplanner.model.Priority
import com.mindmatrix.studyplanner.model.Reminder
import com.mindmatrix.studyplanner.model.Subject
import com.mindmatrix.studyplanner.model.TimetableEntry

object StudyPlannerRepository {
    val subjects = listOf(
        Subject(1, "Android Studio", "MindMatrix Lab", 0.72f, 91, Color(0xFF4B7BFF)),
        Subject(2, "Data Structures", "Prof. Vivek", 0.54f, 88, Color(0xFFFF7A59)),
        Subject(3, "UI Systems", "Priya Nair", 0.84f, 95, Color(0xFF22B07D))
    )

    val assignments = listOf(
        Assignment(1, "Compose Navigation Flow", "Android Studio", "Today, 6:00 PM", 90, Priority.High),
        Assignment(2, "Stacks Revision Sheet", "Data Structures", "Tomorrow, 11:00 AM", 45, Priority.Medium),
        Assignment(3, "Design Critique Board", "UI Systems", "Thu, 3:30 PM", 30, Priority.Low)
    )

    val timetable = listOf(
        TimetableEntry(1, "Lecture Sprint", "08:30 - 10:00", "Lab 3", Color(0xFF4B7BFF)),
        TimetableEntry(2, "Attendance Review", "11:15 - 12:00", "Mentor Desk", Color(0xFFFF7A59)),
        TimetableEntry(3, "Focus Block", "05:00 - 06:30", "Library Zone", Color(0xFF22B07D))
    )

    val focusRituals = listOf(
        FocusRitual(1, "Desk reset", "Keep only the tools needed for this session in view.", false),
        FocusRitual(2, "Silence distractions", "Mute notifications and keep the phone face-down.", false),
        FocusRitual(3, "Define one target", "Write the exact outcome you want before starting.", true)
    )

    val habits = listOf(
        Habit(1, "Morning Revision", 12, true, Color(0xFFFFB545)),
        Habit(2, "No Phone During Focus", 7, false, Color(0xFF8E6CFF)),
        Habit(3, "Attendance Check-in", 19, true, Color(0xFF22B07D))
    )

    val reminders = listOf(
        Reminder(1, "Submit DSA worksheet", "05:30 PM", true),
        Reminder(2, "Start focus session", "07:00 PM", true),
        Reminder(3, "Mark attendance log", "08:30 PM", false)
    )

    val weeklyFocus = listOf(
        AnalyticsPoint("Mon", 0.55f),
        AnalyticsPoint("Tue", 0.82f),
        AnalyticsPoint("Wed", 0.61f),
        AnalyticsPoint("Thu", 0.94f),
        AnalyticsPoint("Fri", 0.73f),
        AnalyticsPoint("Sat", 0.48f),
        AnalyticsPoint("Sun", 0.67f)
    )
}
