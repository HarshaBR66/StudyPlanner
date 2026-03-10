package com.mindmatrix.studyplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mindmatrix.studyplanner.data.FocusFeedbackManager
import com.mindmatrix.studyplanner.ui.StudyPlannerRoot
import com.mindmatrix.studyplanner.ui.StudyPlannerViewModel
import com.mindmatrix.studyplanner.ui.theme.StudyPlannerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        FocusFeedbackManager.ensureNotificationChannel(this)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            val viewModel: StudyPlannerViewModel = viewModel()
            StudyPlannerTheme(useDarkTheme = viewModel.darkModeEnabled) {
                StudyPlannerRoot(viewModel = viewModel)
            }
        }
    }
}
