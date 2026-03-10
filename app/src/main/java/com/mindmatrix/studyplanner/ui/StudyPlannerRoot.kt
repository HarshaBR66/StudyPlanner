package com.mindmatrix.studyplanner.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mindmatrix.studyplanner.data.StudyPlannerRepository
import com.mindmatrix.studyplanner.data.FocusFeedbackManager
import com.mindmatrix.studyplanner.model.AnalyticsPoint
import com.mindmatrix.studyplanner.model.Assignment
import com.mindmatrix.studyplanner.model.FocusRitual
import com.mindmatrix.studyplanner.model.Habit
import com.mindmatrix.studyplanner.model.Priority
import com.mindmatrix.studyplanner.model.Reminder
import com.mindmatrix.studyplanner.model.Subject
import com.mindmatrix.studyplanner.model.TimetableEntry
import com.mindmatrix.studyplanner.model.UiEvent
import com.mindmatrix.studyplanner.navigation.AppDestination
import kotlinx.coroutines.flow.collect

@Composable
fun StudyPlannerRoot(viewModel: StudyPlannerViewModel = viewModel()) {
    val navController = rememberNavController()
    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route ?: AppDestination.Onboarding.route
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.Snackbar -> snackbarHostState.showSnackbar(event.message)
                is UiEvent.FocusCompleted -> {
                    FocusFeedbackManager.playCompletionSound()
                    FocusFeedbackManager.showFocusCompleteNotification(context, event.title, event.message)
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    LaunchedEffect(viewModel.onboardingCompleted) {
        if (
            viewModel.onboardingCompleted &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
                        )
                    )
                )
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    AnimatedVisibility(visible = viewModel.onboardingCompleted) {
                        PlannerBottomBar(
                            currentRoute = currentRoute,
                            onNavigate = { route ->
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = AppDestination.Onboarding.route,
                    modifier = Modifier.padding(innerPadding)
                ) {
                    composable(AppDestination.Onboarding.route) {
                        OnboardingScreen(
                            onContinue = {
                                viewModel.completeOnboarding()
                                navController.navigate(AppDestination.Dashboard.route) {
                                    popUpTo(AppDestination.Onboarding.route) { inclusive = true }
                                }
                            }
                        )
                    }
                    composable(AppDestination.Dashboard.route) {
                        DashboardScreen(viewModel)
                    }
                    composable(AppDestination.Planner.route) {
                        PlannerScreen(viewModel)
                    }
                    composable(AppDestination.Focus.route) {
                        FocusScreen(viewModel)
                    }
                    composable(AppDestination.Insights.route) {
                        InsightsScreen(viewModel)
                    }
                    composable(AppDestination.Profile.route) {
                        ProfileScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun PlannerBottomBar(currentRoute: String, onNavigate: (String) -> Unit) {
    val items = listOf(
        AppDestination.Dashboard to Icons.Rounded.MenuBook,
        AppDestination.Planner to Icons.Rounded.CalendarMonth,
        AppDestination.Focus to Icons.Rounded.Timer,
        AppDestination.Insights to Icons.Rounded.AutoGraph,
        AppDestination.Profile to Icons.Rounded.Person
    )
    NavigationBar(
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(28.dp)),
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        tonalElevation = 8.dp
    ) {
        items.forEach { (destination, icon) ->
            NavigationBarItem(
                selected = currentRoute == destination.route,
                onClick = { onNavigate(destination.route) },
                icon = { Icon(icon, contentDescription = destination.title) },
                label = { Text(destination.title) }
            )
        }
    }
}

@Composable
private fun OnboardingScreen(onContinue: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF7A59).copy(alpha = 0.18f),
                        Color(0xFF4B7BFF).copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "PulsePlan",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black
                )
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Your academic cockpit for assignments, attendance and deep focus.",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Designed for student-only workflows with a premium dashboard, timetable planning, focus rituals and progress storytelling.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("What you unlock on day one", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        OnboardingFeatureRow("Plan every class block and self-study sprint")
                        OnboardingFeatureRow("Track assignments, habits and attendance together")
                        OnboardingFeatureRow("Run focused sessions with progress feedback")
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("Assignments", "Attendance", "Focus Timer", "Analytics", "Reminders").forEach {
                        Pill(text = it)
                    }
                }
                Button(
                    onClick = onContinue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text("Launch Workspace")
                }
            }
        }
    }
}

@Composable
private fun OnboardingFeatureRow(text: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(Color(0xFFFF7A59))
        )
        Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardScreen(viewModel: StudyPlannerViewModel) {
    var editingAssignment by remember { mutableStateOf<Assignment?>(null) }

    PlannerScaffold(title = "Dashboard", subtitle = "Everything important, before the day gets noisy.") {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                ThemeToggleCard(
                    darkModeEnabled = viewModel.darkModeEnabled,
                    onToggle = viewModel::toggleTheme
                )
            }
            item {
                HeroCard(
                    title = "Today’s momentum",
                    subtitle = "2 assignments due • 92% attendance health",
                    value = "04h 30m",
                    caption = "Projected productive time"
                )
            }
            item {
                SectionTitle("Core subjects")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    StudyPlannerRepository.subjects.forEach { subject ->
                        SubjectCard(subject = subject)
                    }
                }
            }
            item {
                SectionTitle("Priority assignments")
                Spacer(Modifier.height(12.dp))
            }
            item {
                AddTaskCard(onAddTask = viewModel::addAssignment)
            }
            items(viewModel.pendingAssignments, key = { "assignment_${it.id}" }) { assignment ->
                AssignmentCard(
                    assignment = assignment,
                    onToggle = { viewModel.toggleAssignment(assignment.id) },
                    onEdit = { editingAssignment = assignment },
                    onDelete = { viewModel.deleteAssignment(assignment.id) }
                )
            }
            item {
                SectionTitle("Completed")
                Spacer(Modifier.height(12.dp))
            }
            if (viewModel.completedAssignments.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No completed tasks yet",
                        description = "Finish an assignment and it will move here automatically."
                    )
                }
            } else {
                items(viewModel.completedAssignments, key = { "completed_assignment_${it.id}" }) { assignment ->
                    AssignmentCard(
                        assignment = assignment,
                        onToggle = { viewModel.toggleAssignment(assignment.id) },
                        onEdit = { editingAssignment = assignment },
                        onDelete = { viewModel.deleteAssignment(assignment.id) }
                    )
                }
            }
            item {
                SectionTitle("Quick reminders")
                Spacer(Modifier.height(12.dp))
            }
            items(viewModel.reminders, key = { "reminder_${it.id}" }) { reminder ->
                ReminderCard(reminder = reminder, onToggle = { viewModel.toggleReminder(reminder.id) })
            }
        }
    }

    editingAssignment?.let { assignment ->
        TaskEditorDialog(
            title = "Edit task",
            initialAssignment = assignment,
            onDismiss = { editingAssignment = null },
            onConfirm = { title, subject, dueLabel, durationMinutes, priority ->
                viewModel.updateAssignment(
                    id = assignment.id,
                    title = title,
                    subject = subject,
                    dueLabel = dueLabel,
                    durationMinutes = durationMinutes,
                    priority = priority
                )
                editingAssignment = null
            }
        )
    }
}

@Composable
private fun PlannerScreen(viewModel: StudyPlannerViewModel) {
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val days = listOf("Today", "Wed", "Thu", "Fri", "Sat")

    PlannerScaffold(title = "Planner", subtitle = "Timetable, habits and attendance in one flow.") {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                SectionTitle("Day selector")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    days.forEach { day ->
                        FilterChip(
                            selected = day == selectedDay,
                            onClick = { viewModel.setSelectedDay(day) },
                            label = { Text(day) }
                        )
                    }
                }
            }
            item {
                HeroCard(
                    title = "Timetable lane",
                    subtitle = "$selectedDay overview",
                    value = "${viewModel.plannerActivities.size} Blocks",
                    caption = "Academic and focus sessions lined up"
                )
            }
            item {
                AddPlannerActivityCard(onAdd = viewModel::addPlannerActivity)
            }
            items(viewModel.plannerActivities, key = { "timetable_${it.id}" }) { entry ->
                TimetableCard(entry)
            }
            item {
                SectionTitle("Habit and focus rituals")
                Spacer(Modifier.height(12.dp))
            }
            items(viewModel.habits, key = { "habit_${it.id}" }) { habit ->
                HabitCard(habit = habit, onToggle = { viewModel.toggleHabit(habit.id) })
            }
            item {
                RitualSummaryCard(doneCount = viewModel.focusRituals.count { it.done }, totalCount = viewModel.focusRituals.size)
            }
            items(viewModel.focusRituals, key = { "ritual_${it.id}" }) { ritual ->
                FocusRitualCard(ritual = ritual, onToggle = { viewModel.toggleFocusRitual(ritual.id) })
            }
        }
    }
}

@Composable
private fun FocusScreen(viewModel: StudyPlannerViewModel) {
    PlannerScaffold(title = "Focus Timer", subtitle = "Build deliberate study blocks with zero friction.") {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                FocusTimerCard(
                    focusMinutes = viewModel.focusMinutes,
                    remainingSeconds = viewModel.focusRemainingSeconds,
                    running = viewModel.focusRunning,
                    onAdjust = viewModel::adjustFocusMinutes,
                    onToggle = viewModel::toggleFocusRunning,
                    onReset = viewModel::resetFocusSession
                )
            }
            item {
                SectionTitle("Session presets")
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf("Sprint 25", "Deep Work 45", "Revision 60").forEachIndexed { index, label ->
                        key(label) {
                            Surface(
                                modifier = Modifier.clickable {
                                    val preset = listOf(25, 45, 60)[index]
                                    viewModel.applyFocusPreset(preset, label)
                                },
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surface,
                                tonalElevation = 4.dp
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                }
            }
            item {
                HeroCard(
                    title = "Environment",
                    subtitle = "Library Mode",
                    value = if (viewModel.focusRunning) "Running" else "Ready",
                    caption = "Structured sessions, cleaner routines and better focus control"
                )
            }
        }
    }
}

@Composable
private fun InsightsScreen(viewModel: StudyPlannerViewModel) {
    PlannerScaffold(title = "Insights", subtitle = "Visual proof of consistency and academic control.") {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                HeroCard(
                    title = "Weekly score",
                    subtitle = "Your productivity pulse",
                    value = "86%",
                    caption = "Attendance, assignments and focus combined"
                )
            }
            item {
                SectionTitle("Focus consistency")
                Spacer(Modifier.height(12.dp))
                AnalyticsCard(points = StudyPlannerRepository.weeklyFocus)
            }
            item {
                SectionTitle("Attendance snapshot")
                Spacer(Modifier.height(12.dp))
                AttendanceSummary(subjects = StudyPlannerRepository.subjects)
            }
            item {
                SectionTitle("Completion rhythm")
                Spacer(Modifier.height(12.dp))
                MetricsRow(
                    completedAssignments = viewModel.assignments.count { it.completed },
                    totalAssignments = viewModel.assignments.size,
                    completedHabits = viewModel.habits.count { it.completedToday }
                )
            }
        }
    }
}

@Composable
private fun ProfileScreen() {
    PlannerScaffold(title = "Profile", subtitle = "Presentation-ready identity and settings surface.") {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, top = 20.dp, end = 20.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF4B7BFF), Color(0xFFFF7A59))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("HB", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        }
                        Text("Harsha B", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text("Android development student • Premium productivity mode", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            item {
                HeroCard(
                    title = "Academic profile",
                    subtitle = "A focused system for coursework, attendance and growth",
                    value = "On Track",
                    caption = "Structured planning, steady progress and high-clarity routines"
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlannerScaffold(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        CenterAlignedTopAppBar(
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(title, fontWeight = FontWeight.Bold)
                    Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            navigationIcon = {
                IconButton(onClick = {}) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                }
            },
            actions = {
                IconButton(onClick = {}) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null)
                }
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = Color.Transparent
            )
        )
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTaskCard(onAddTask: (String, String, String, Int, Priority) -> Unit) {
    var title by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("") }
    var dueLabel by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("45") }
    var expanded by remember { mutableStateOf(false) }
    var priority by remember { mutableStateOf(Priority.High) }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Create task", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Task title") },
                singleLine = true
            )
            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Subject") },
                singleLine = true
            )
            OutlinedTextField(
                value = dueLabel,
                onValueChange = { dueLabel = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Due time") },
                placeholder = { Text("Today, 8:00 PM") },
                singleLine = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it.filter(Char::isDigit).take(3) },
                    modifier = Modifier.weight(1f),
                    label = { Text("Minutes") },
                    singleLine = true
                )
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = priority.name,
                        onValueChange = {},
                        readOnly = true,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        label = { Text("Priority") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                    )
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        Priority.entries.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item.name) },
                                onClick = {
                                    priority = item
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
            Button(
                onClick = {
                    if (title.isBlank() || subject.isBlank() || dueLabel.isBlank()) return@Button
                    onAddTask(
                        title,
                        subject,
                        dueLabel,
                        duration.toIntOrNull() ?: 45,
                        priority
                    )
                    title = ""
                    subject = ""
                    dueLabel = ""
                    duration = "45"
                    priority = Priority.High
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Add Task")
            }
        }
    }
}

@Composable
private fun AddPlannerActivityCard(onAdd: (String, String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var timeRange by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AddTask, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                }
                Column {
                    Text("Create planner activity", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Shape the day before it shapes you.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Activity title") },
                singleLine = true
            )
            OutlinedTextField(
                value = timeRange,
                onValueChange = { timeRange = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Time range") },
                placeholder = { Text("04:00 - 05:00 PM") },
                singleLine = true
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Location") },
                placeholder = { Text("Library Wing B") },
                singleLine = true
            )
            Button(
                onClick = {
                    if (title.isBlank() || timeRange.isBlank() || location.isBlank()) return@Button
                    onAdd(title, timeRange, location)
                    title = ""
                    timeRange = ""
                    location = ""
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp)
            ) {
                Text("Add Activity")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorDialog(
    title: String,
    initialAssignment: Assignment,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Int, Priority) -> Unit
) {
    var taskTitle by remember(initialAssignment.id) { mutableStateOf(initialAssignment.title) }
    var subject by remember(initialAssignment.id) { mutableStateOf(initialAssignment.subject) }
    var dueLabel by remember(initialAssignment.id) { mutableStateOf(initialAssignment.dueLabel) }
    var duration by remember(initialAssignment.id) { mutableStateOf(initialAssignment.durationMinutes.toString()) }
    var expanded by remember(initialAssignment.id) { mutableStateOf(false) }
    var priority by remember(initialAssignment.id) { mutableStateOf(initialAssignment.priority) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Task title") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Subject") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = dueLabel,
                    onValueChange = { dueLabel = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Due time") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it.filter(Char::isDigit).take(3) },
                        modifier = Modifier.weight(1f),
                        label = { Text("Minutes") },
                        singleLine = true
                    )
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = priority.name,
                            onValueChange = {},
                            readOnly = true,
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth(),
                            label = { Text("Priority") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) }
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            Priority.entries.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item.name) },
                                    onClick = {
                                        priority = item
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (taskTitle.isBlank() || subject.isBlank() || dueLabel.isBlank()) return@Button
                    onConfirm(
                        taskTitle,
                        subject,
                        dueLabel,
                        duration.toIntOrNull() ?: initialAssignment.durationMinutes,
                        priority
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ThemeToggleCard(darkModeEnabled: Boolean, onToggle: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (darkModeEnabled) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        if (darkModeEnabled) "Dark mode enabled" else "Light mode enabled",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Switch(checked = darkModeEnabled, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun HeroCard(title: String, subtitle: String, value: String, caption: String) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        shadowElevation = 16.dp,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF141C33), Color(0xFF2847A1), Color(0xFFFF7A59))
                    ),
                    shape = RoundedCornerShape(30.dp)
                )
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, color = Color.White.copy(alpha = 0.88f), style = MaterialTheme.typography.labelLarge)
                Text(value, color = Color.White, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
                Text(subtitle, color = Color.White, style = MaterialTheme.typography.titleMedium)
                Text(caption, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun SubjectCard(subject: Subject) {
    Card(
        modifier = Modifier.width(220.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(subject.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(subject.accent)
                )
            }
            Text(subject.mentor, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ProgressStrip(progress = subject.progress, color = subject.accent)
            Text("Attendance ${subject.attendance}%", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun AssignmentCard(
    assignment: Assignment,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val priorityColor = when (assignment.priority) {
        Priority.High -> Color(0xFFFF7A59)
        Priority.Medium -> Color(0xFFFFB545)
        Priority.Low -> Color(0xFF22B07D)
    }
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(priorityColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = priorityColor)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(assignment.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("${assignment.subject} • ${assignment.dueLabel}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${assignment.durationMinutes} min estimated", style = MaterialTheme.typography.labelLarge)
                }
                Switch(checked = assignment.completed, onCheckedChange = { onToggle() })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!assignment.completed) {
                    TaskActionButton(
                        icon = Icons.Rounded.Edit,
                        label = "Edit",
                        onClick = onEdit
                    )
                }
                TaskActionButton(
                    icon = Icons.Rounded.Delete,
                    label = if (assignment.completed) "Delete task" else "Delete",
                    onClick = onDelete,
                    destructive = assignment.completed
                )
            }
        }
    }
}

@Composable
private fun TaskActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    destructive: Boolean = false
) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (destructive) {
            Color(0xFFFF7A59).copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = label,
                modifier = Modifier.size(16.dp),
                tint = if (destructive) Color(0xFFFF7A59) else MaterialTheme.colorScheme.onSurface
            )
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                color = if (destructive) Color(0xFFFF7A59) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ReminderCard(reminder: Reminder, onToggle: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(reminder.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(reminder.time, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = reminder.active, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun TimetableCard(entry: TimetableEntry) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(width = 10.dp, height = 70.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(entry.accent)
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(entry.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(entry.timeRange, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(entry.location, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun HabitCard(habit: Habit, onToggle: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(habit.accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text("${habit.streak}", color = habit.accent, fontWeight = FontWeight.Bold)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(habit.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("${habit.streak} day streak", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = habit.completedToday, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun FocusRitualCard(ritual: FocusRitual, onToggle: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (ritual.done) Color(0xFF22B07D).copy(alpha = 0.16f)
                        else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (ritual.done) Color(0xFF22B07D) else MaterialTheme.colorScheme.primary
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(ritual.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(ritual.note, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = ritual.done, onCheckedChange = { onToggle() })
        }
    }
}

@Composable
private fun RitualSummaryCard(doneCount: Int, totalCount: Int) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Focus rituals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Complete the pre-session setup to enter flow faster.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("$doneCount/$totalCount", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun FocusTimerCard(
    focusMinutes: Int,
    remainingSeconds: Int,
    running: Boolean,
    onAdjust: (Int) -> Unit,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    val progress = (remainingSeconds / (focusMinutes * 60f)).coerceIn(0f, 1f)
    val timeLabel = "%02d:%02d".format(remainingSeconds / 60, remainingSeconds % 60)
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier.size(250.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawArc(
                        color = Color(0xFF4B7BFF).copy(alpha = 0.16f),
                        startAngle = 140f,
                        sweepAngle = 260f,
                        useCenter = false,
                        style = Stroke(width = 28f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        brush = Brush.sweepGradient(listOf(Color(0xFF4B7BFF), Color(0xFFFF7A59), Color(0xFF4B7BFF))),
                        startAngle = 140f,
                        sweepAngle = 260f * progress,
                        useCenter = false,
                        style = Stroke(width = 28f, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AnimatedContent(targetState = timeLabel, label = "focus-remaining") { target ->
                        Text(target, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Black)
                    }
                    Text(
                        if (running) "remaining" else "$focusMinutes minute session",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FocusActionChip(label = "-5") { onAdjust(-5) }
                FocusActionChip(label = "+5") { onAdjust(5) }
                FocusActionChip(label = "+15") { onAdjust(15) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FocusActionChip(label = "Reset") { onReset() }
                FocusActionChip(label = if (running) "Pause" else "Start") { onToggle() }
            }
            Button(onClick = onToggle, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(
                    imageVector = if (running) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(if (running) "Session Running" else "Start Focus Session")
            }
        }
    }
}

@Composable
private fun FocusActionChip(label: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
private fun AnalyticsCard(points: List<AnalyticsPoint>) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            points.forEach { point ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.Bottom)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height((160.dp * point.value.coerceIn(0.1f, 1f)) + 24.dp)
                                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFFFF7A59), Color(0xFF4B7BFF))
                                    )
                                )
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(point.label, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun AttendanceSummary(subjects: List<Subject>) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        subjects.forEach { subject ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(subject.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("${subject.attendance}% attendance", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ProgressStrip(progress = subject.attendance / 100f, color = subject.accent, modifier = Modifier.width(120.dp))
                }
            }
        }
    }
}

@Composable
private fun MetricsRow(completedAssignments: Int, totalAssignments: Int, completedHabits: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricCard(
            title = "Assignments",
            value = "$completedAssignments/$totalAssignments",
            modifier = Modifier.weight(1f)
        )
        MetricCard(
            title = "Habits",
            value = "$completedHabits today",
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun EmptyStateCard(title: String, description: String) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ProgressStrip(progress: Float, color: Color, modifier: Modifier = Modifier.fillMaxWidth()) {
    Box(
        modifier = modifier
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
}

@Composable
private fun Pill(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(999.dp))
            .padding(horizontal = 16.dp, vertical = 10.dp),
        textAlign = TextAlign.Center
    )
}
