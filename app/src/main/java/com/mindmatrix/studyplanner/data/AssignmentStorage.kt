package com.mindmatrix.studyplanner.data

import android.content.Context
import com.mindmatrix.studyplanner.model.Assignment
import com.mindmatrix.studyplanner.model.Priority
import org.json.JSONArray
import org.json.JSONObject

class AssignmentStorage(context: Context) {
    private val preferences = context.getSharedPreferences("pulseplan_storage", Context.MODE_PRIVATE)

    fun loadAssignments(): List<Assignment> {
        val raw = preferences.getString(KEY_ASSIGNMENTS, null) ?: return StudyPlannerRepository.assignments
        val array = JSONArray(raw)
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                add(
                    Assignment(
                        id = item.getInt("id"),
                        title = item.getString("title"),
                        subject = item.getString("subject"),
                        dueLabel = item.getString("dueLabel"),
                        durationMinutes = item.getInt("durationMinutes"),
                        priority = Priority.valueOf(item.getString("priority")),
                        completed = item.optBoolean("completed", false)
                    )
                )
            }
        }
    }

    fun saveAssignments(assignments: List<Assignment>) {
        val array = JSONArray()
        assignments.forEach { assignment ->
            array.put(
                JSONObject()
                    .put("id", assignment.id)
                    .put("title", assignment.title)
                    .put("subject", assignment.subject)
                    .put("dueLabel", assignment.dueLabel)
                    .put("durationMinutes", assignment.durationMinutes)
                    .put("priority", assignment.priority.name)
                    .put("completed", assignment.completed)
            )
        }
        preferences.edit().putString(KEY_ASSIGNMENTS, array.toString()).apply()
    }

    private companion object {
        const val KEY_ASSIGNMENTS = "assignments"
    }
}
