package com.mindmatrix.studyplanner.model

sealed interface UiEvent {
    data class Snackbar(val message: String) : UiEvent
    data class FocusCompleted(val title: String, val message: String) : UiEvent
}
