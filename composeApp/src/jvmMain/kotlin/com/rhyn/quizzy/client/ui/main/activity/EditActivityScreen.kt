package com.rhyn.quizzy.client.ui.main.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.model.ActivityResult
import com.rhyn.quizzy.client.viewmodel.ActivityStudentViewModel
import com.rhyn.quizzy.client.viewmodel.ActivityViewModel
import com.rhyn.quizzy.client.viewmodel.QuestionsViewModel
import com.rhyn.quizzy.client.viewmodel.StudentViewModel
import com.rhyn.quizzy.theme.QuizzyTheme

@Composable
fun EditActivityListScreen(
    viewModel: ActivityViewModel,
    onActivityClick: (Long) -> Unit
) {
    // Reusing the styled list screen with a FILTER
    ListActivityScreen(
        viewModel = viewModel,
        // LOGIC: Only show pending activities
        filter = { activity ->
            activity.status.equals("pending", ignoreCase = true)
        },
        onActivityClick = onActivityClick
    )
}

@Composable
fun EditActivityScreen(
    viewModel: ActivityViewModel,
    questionsViewModel: QuestionsViewModel,
    activityStudentViewModel: ActivityStudentViewModel,
    studentViewModel: StudentViewModel,
    activityId: Long,
    onUpdated: () -> Unit,
    onCancel: () -> Unit,
    onAddQuestion: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var timeduration by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    // Fetch Data
    LaunchedEffect(activityId) {
        viewModel.fetchActivityById(activityId)
        questionsViewModel.loadQuestionsByActivityId(activityId)
        studentViewModel.fetchStudents()
        activityStudentViewModel.getStudentsByActivity(activityId)
    }

    val activityDetail by viewModel.activityDetail.collectAsState()
    val questions by questionsViewModel.questions.collectAsState()
    val allStudents by studentViewModel.students.collectAsState()
    val assignedStudents by activityStudentViewModel.studentsByActivity.collectAsState()
    val assignmentMessage by activityStudentViewModel.message.collectAsState()

    // Initialize fields when data loads
    LaunchedEffect(activityDetail) {
        if (activityDetail is ActivityResult.Success) {
            val data = (activityDetail as ActivityResult.Success).data
            title = data.title
            timeduration = data.timeduration
        }
    }

    QuizzyTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {

            // Loading State
            if (activityDetail is ActivityResult.Loading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
                return@Surface
            }

            // Error State
            if (activityDetail is ActivityResult.Error) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${(activityDetail as ActivityResult.Error).message}", color = MaterialTheme.colorScheme.error)
                }
                return@Surface
            }

            // Success/Edit State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {

                // --- TOP SECTION: EDIT DETAILS CARD ---
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Edit Activity Details", style = MaterialTheme.typography.headlineSmall)

                            // Action Buttons
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onCancel,
                                    shape = MaterialTheme.shapes.small
                                ) { Text("CANCEL") }

                                Button(
                                    onClick = {
                                        if (activityDetail is ActivityResult.Success) {
                                            val current = (activityDetail as ActivityResult.Success).data
                                            viewModel.updateActivity(current.copy(title = title, timeduration = timeduration))
                                            message = "Saved Successfully"
                                            onUpdated()
                                        }
                                    },
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Icon(Icons.Default.Save, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("SAVE CHANGES")
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            OutlinedTextField(
                                value = title, onValueChange = { title = it },
                                label = { Text("Title") },
                                modifier = Modifier.weight(2f),
                                shape = MaterialTheme.shapes.small
                            )
                            OutlinedTextField(
                                value = timeduration, onValueChange = { timeduration = it },
                                label = { Text("Duration (min)") },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.small
                            )
                        }
                    }
                }

                // --- BOTTOM SECTION: SPLIT VIEW (QUESTIONS | STUDENTS) ---
                Row(
                    modifier = Modifier.weight(1f), // Fill remaining height
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {

                    // --- LEFT PANEL: QUESTIONS ---
                    Card(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.QuestionAnswer, null, tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Questions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }

                                // Add Question Button
                                Button(
                                    onClick = onAddQuestion,
                                    shape = MaterialTheme.shapes.small,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                ) {
                                    Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("ADD")
                                }
                            }

                            Divider(Modifier.padding(vertical = 16.dp))

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                itemsIndexed(questions) { index, question ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.extraSmall)
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${index + 1}. ${question.questionText}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                            modifier = Modifier.weight(1f).padding(end = 8.dp)
                                        )

                                        IconButton(
                                            onClick = {
                                                questionsViewModel.deleteQuestion(question.id) {
                                                    questionsViewModel.loadQuestionsByActivityId(activityId)
                                                }
                                            },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // --- RIGHT PANEL: STUDENTS ---
                    Card(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("Manage Assignments", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            Divider(Modifier.padding(vertical = 16.dp))

                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(allStudents) { student ->
                                    val isAssigned = assignedStudents.any { it.id == student.id }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if(isAssigned) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
                                                else MaterialTheme.colorScheme.surfaceVariant,
                                                MaterialTheme.shapes.extraSmall
                                            )
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "${student.firstName} ${student.lastName}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if(isAssigned) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }

                                        if (isAssigned) {
                                            OutlinedButton(
                                                onClick = {
                                                    activityStudentViewModel.removeStudentFromActivity(activityId, student.id) {
                                                        activityStudentViewModel.getStudentsByActivity(activityId)
                                                    }
                                                },
                                                shape = MaterialTheme.shapes.small,
                                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                                border = null,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) { Text("REMOVE") }
                                        } else {
                                            Button(
                                                onClick = {
                                                    activityStudentViewModel.addStudentToActivity(activityId, student.id) {
                                                        activityStudentViewModel.getStudentsByActivity(activityId)
                                                    }
                                                },
                                                shape = MaterialTheme.shapes.small,
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) { Text("ASSIGN") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}