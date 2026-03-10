package com.mindmatrix.studyplanner.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.studyplanner.data.AssignmentStorage
import com.mindmatrix.studyplanner.data.StudyPlannerRepository
import com.mindmatrix.studyplanner.model.Assignment
import com.mindmatrix.studyplanner.model.FocusRitual
import com.mindmatrix.studyplanner.model.Habit
import com.mindmatrix.studyplanner.model.Priority
import com.mindmatrix.studyplanner.model.Reminder
import com.mindmatrix.studyplanner.model.TimetableEntry
import com.mindmatrix.studyplanner.model.UiEvent
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StudyPlannerViewModel(application: Application) : AndroidViewModel(application) {
    private val assignmentStorage = AssignmentStorage(application)
    private val _assignments = mutableStateListOf<Assignment>().apply {
        addAll(assignmentStorage.loadAssignments())
    }
    private val _habits = mutableStateListOf<Habit>().apply {
        addAll(StudyPlannerRepository.habits)
    }
    private val _reminders = mutableStateListOf<Reminder>().apply {
        addAll(StudyPlannerRepository.reminders)
    }
    private val _plannerActivities = mutableStateListOf<TimetableEntry>().apply {
        addAll(StudyPlannerRepository.timetable)
    }
    private val _focusRituals = mutableStateListOf<FocusRitual>().apply {
        addAll(StudyPlannerRepository.focusRituals)
    }
    private val _events = MutableSharedFlow<UiEvent>()
    private val accentPalette = listOf(
        Color(0xFF4B7BFF),
        Color(0xFFFF7A59),
        Color(0xFF22B07D),
        Color(0xFF8E6CFF)
    )
    private var focusJob: Job? = null

    var onboardingCompleted by mutableStateOf(false)
        private set

    var focusMinutes by mutableIntStateOf(25)
        private set

    var focusRunning by mutableStateOf(false)
        private set

    var focusRemainingSeconds by mutableIntStateOf(25 * 60)
        private set

    var darkModeEnabled by mutableStateOf(false)
        private set

    private val _selectedDay = MutableStateFlow("Today")
    val selectedDay = _selectedDay.asStateFlow()

    val assignments: List<Assignment> get() = _assignments
    val habits: List<Habit> get() = _habits
    val reminders: List<Reminder> get() = _reminders
    val plannerActivities: List<TimetableEntry> get() = _plannerActivities
    val focusRituals: List<FocusRitual> get() = _focusRituals
    val pendingAssignments: List<Assignment> get() = _assignments.filterNot { it.completed }
    val completedAssignments: List<Assignment> get() = _assignments.filter { it.completed }
    val events = _events.asSharedFlow()

    fun completeOnboarding() {
        onboardingCompleted = true
    }

    fun toggleAssignment(id: Int) {
        val index = _assignments.indexOfFirst { it.id == id }
        if (index >= 0) {
            val completed = !_assignments[index].completed
            _assignments[index] = _assignments[index].copy(completed = completed)
            persistAssignments()
            emitSnackbar(if (completed) "Task completed. Momentum logged." else "Task moved back to active work.")
        }
    }

    fun toggleHabit(id: Int) {
        val index = _habits.indexOfFirst { it.id == id }
        if (index >= 0) {
            val habit = _habits[index]
            _habits[index] = habit.copy(completedToday = !habit.completedToday)
            emitSnackbar(if (_habits[index].completedToday) "${habit.title} completed." else "${habit.title} reopened.")
        }
    }

    fun toggleReminder(id: Int) {
        val index = _reminders.indexOfFirst { it.id == id }
        if (index >= 0) {
            val reminder = _reminders[index]
            _reminders[index] = reminder.copy(active = !reminder.active)
        }
    }

    fun setSelectedDay(day: String) {
        _selectedDay.value = day
    }

    fun adjustFocusMinutes(delta: Int) {
        focusMinutes = (focusMinutes + delta).coerceIn(15, 90)
        if (!focusRunning) {
            focusRemainingSeconds = focusMinutes * 60
        }
    }

    fun toggleFocusRunning() {
        if (focusRunning) {
            focusJob?.cancel()
            focusRunning = false
            emitSnackbar("Focus session paused at ${focusTimeLabel()}.")
            return
        }
        if (focusRemainingSeconds <= 0) {
            focusRemainingSeconds = focusMinutes * 60
        }
        focusRunning = true
        emitSnackbar("Focus session started for $focusMinutes minutes.")
        focusJob = viewModelScope.launch {
            while (focusRemainingSeconds > 0) {
                delay(1_000)
                focusRemainingSeconds -= 1
            }
            focusRunning = false
            _events.emit(
                UiEvent.FocusCompleted(
                    title = "Focus block complete",
                    message = "You finished $focusMinutes minutes of focused study."
                )
            )
            focusRemainingSeconds = focusMinutes * 60
        }
    }

    fun resetFocusSession() {
        focusJob?.cancel()
        focusRunning = false
        focusRemainingSeconds = focusMinutes * 60
        emitSnackbar("Focus session reset.")
    }

    fun applyFocusPreset(minutes: Int, label: String) {
        focusMinutes = minutes.coerceIn(15, 90)
        if (!focusRunning) {
            focusRemainingSeconds = focusMinutes * 60
        }
    }

    fun toggleTheme() {
        darkModeEnabled = !darkModeEnabled
        emitSnackbar(if (darkModeEnabled) "Dark mode enabled." else "Light mode enabled.")
    }

    fun addAssignment(
        title: String,
        subject: String,
        dueLabel: String,
        durationMinutes: Int,
        priority: Priority
    ) {
        val nextId = (_assignments.maxOfOrNull { it.id } ?: 0) + 1
        _assignments.add(
            0,
            Assignment(
                id = nextId,
                title = title.trim(),
                subject = subject.trim(),
                dueLabel = dueLabel.trim(),
                durationMinutes = durationMinutes.coerceIn(15, 240),
                priority = priority
            )
        )
        persistAssignments()
        emitSnackbar("New task added: ${title.trim()}.")
    }

    fun updateAssignment(
        id: Int,
        title: String,
        subject: String,
        dueLabel: String,
        durationMinutes: Int,
        priority: Priority
    ) {
        val index = _assignments.indexOfFirst { it.id == id }
        if (index < 0) return
        val existing = _assignments[index]
        _assignments[index] = existing.copy(
            title = title.trim(),
            subject = subject.trim(),
            dueLabel = dueLabel.trim(),
            durationMinutes = durationMinutes.coerceIn(15, 240),
            priority = priority
        )
        persistAssignments()
        emitSnackbar("Task updated: ${title.trim()}.")
    }

    fun deleteAssignment(id: Int) {
        val index = _assignments.indexOfFirst { it.id == id }
        if (index < 0) return
        val title = _assignments[index].title
        _assignments.removeAt(index)
        persistAssignments()
        emitSnackbar("Deleted task: $title.")
    }

    fun addPlannerActivity(title: String, timeRange: String, location: String) {
        val nextId = (_plannerActivities.maxOfOrNull { it.id } ?: 0) + 1
        _plannerActivities.add(
            0,
            TimetableEntry(
                id = nextId,
                title = title.trim(),
                timeRange = timeRange.trim(),
                location = location.trim(),
                accent = accentPalette[nextId % accentPalette.size]
            )
        )
        emitSnackbar("Activity added to planner: ${title.trim()}.")
    }

    fun toggleFocusRitual(id: Int) {
        val index = _focusRituals.indexOfFirst { it.id == id }
        if (index < 0) return
        val ritual = _focusRituals[index]
        _focusRituals[index] = ritual.copy(done = !ritual.done)
        emitSnackbar(if (_focusRituals[index].done) "${ritual.title} locked in." else "${ritual.title} unchecked.")
    }

    private fun persistAssignments() {
        assignmentStorage.saveAssignments(_assignments)
    }

    private fun emitSnackbar(message: String) {
        viewModelScope.launch {
            _events.emit(UiEvent.Snackbar(message))
        }
    }

    private fun focusTimeLabel(): String {
        val minutes = focusRemainingSeconds / 60
        val seconds = focusRemainingSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }
}
