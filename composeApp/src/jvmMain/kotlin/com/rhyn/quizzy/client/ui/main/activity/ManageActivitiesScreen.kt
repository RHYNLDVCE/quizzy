package com.rhyn.quizzy.client.ui.main.activity

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.viewmodel.*
import com.rhyn.quizzy.client.ui.main.student.AddStudentForm

@Composable
fun ManageActivityScreen(
    activityViewModel: ActivityViewModel,
    questionsViewModel: QuestionsViewModel,
    activityStudentViewModel: ActivityStudentViewModel,
    studentViewModel: StudentViewModel,
    action: String = "Add"
) {
    // We track the ID here to pass it between screens (Add -> AddQuestion, etc.)
    var createdActivityId by remember { mutableStateOf<Long?>(null) }
    var selectedActivityId by remember { mutableStateOf<Long?>(null) }
    var currentScreen by remember { mutableStateOf(action) }
    var resetKey by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (currentScreen) {

            "Add" -> {
                key(resetKey) {
                    AddActivityScreen(
                        viewModel = activityViewModel,
                        existingActivityId = createdActivityId,
                        onAddQuestion = { id ->
                            createdActivityId = id
                            currentScreen = "AddQuestion"
                        },
                        onAssignStudent = { id ->
                            createdActivityId = id
                            currentScreen = "AssignStudents"
                        },
                        onDone = { id ->
                            // 1. Clear the ID so if we navigate back later, it's clean
                            createdActivityId = null

                            // 2. Increment this key to FORCE the screen to reset
                            // This clears the form but stays on "Add"
                            resetKey++
                        }
                    )
                }
            }

            "AddQuestion" -> {
                createdActivityId?.let { id ->
                    AddQuestionScreen(
                        questionsViewModel = questionsViewModel,
                        activityId = id,
                        onBack = {
                            // Go back to the options screen (Add)
                            currentScreen = "Add"
                        }
                    )
                }
            }

            // ---------------- Assign Students ----------------
            "AssignStudents" -> createdActivityId?.let { id ->
                StudentAssignmentScreen(
                    activityId = id,
                    activityStudentViewModel = activityStudentViewModel,
                    studentViewModel = studentViewModel,
                    onDone = {
                        // Go back to the options screen (Add)
                        currentScreen = "Add"
                    },
                    onAddNewStudent = { currentScreen = "AddStudent" },
                    onBack = {
                        currentScreen = "Add"
                    }
                )
            }

            // ---------------- New Student Form ----------------
            "AddStudent" -> {
                // Ensure your AddStudentForm calls back to AssignStudents when finished
                AddStudentForm(
                    viewModel = studentViewModel
                )
            }

            // ---------------- Activity List ----------------
            "List" -> ListActivityScreen(
                viewModel = activityViewModel,
                onActivityClick = { id ->
                    selectedActivityId = id
                    currentScreen = "Detail"
                }
            )

            // ---------------- Activity Detail ----------------
            "Detail" -> selectedActivityId?.let { id ->
                ActivityDetailScreen(
                    viewModel = activityViewModel,
                    questionsViewModel = questionsViewModel,
                    activityStudentViewModel = activityStudentViewModel,
                    activityId = id,
                    onBack = { currentScreen = "List" }
                )
            }

            // ---------------- Edit Activity ----------------
            "Edit" -> {
                if (selectedActivityId == null) {
                    EditActivityListScreen(
                        viewModel = activityViewModel,
                        onActivityClick = { id ->
                            selectedActivityId = id
                            currentScreen = "EditForm"
                        }
                    )
                } else {
                    // Logic to reset if needed
                    currentScreen = "EditForm"
                }
            }

            "EditForm" -> selectedActivityId?.let { id ->
                EditActivityScreen(
                    viewModel = activityViewModel,
                    questionsViewModel = questionsViewModel,
                    activityStudentViewModel = activityStudentViewModel,
                    studentViewModel = studentViewModel,
                    activityId = id,
                    onUpdated = {
                        selectedActivityId = null
                        currentScreen = "Edit"
                    },
                    onCancel = {
                        selectedActivityId = null
                        currentScreen = "Edit"
                    },
                    onAddQuestion = {
                        currentScreen = "AddQuestionInEdit"
                    }
                )
            }

            "AddQuestionInEdit" -> selectedActivityId?.let { id ->
                Column {
                    AddQuestionScreen(
                        questionsViewModel = questionsViewModel,
                        activityId = id,
                        onBack = {
                            currentScreen = "EditForm"
                        }
                    )
                }
            }

            // ---------------- Delete Activity ----------------
            "Delete" -> {
                if (selectedActivityId == null) {
                    DeleteActivityListScreen(
                        viewModel = activityViewModel,
                        onActivityClick = { id ->
                            selectedActivityId = id
                            currentScreen = "DeleteConfirm"
                        }
                    )
                }
            }

            "DeleteConfirm" -> selectedActivityId?.let { id ->
                DeleteActivityScreen(
                    viewModel = activityViewModel,
                    activityId = id,
                    onDeleted = {
                        selectedActivityId = null
                        currentScreen = "Delete"
                    },
                    onCancel = {
                        selectedActivityId = null
                        currentScreen = "Delete"
                    }
                )
            }
        }
    }
}