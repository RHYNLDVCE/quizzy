package com.rhyn.quizzy.client.ui.main.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.model.Activity
import com.rhyn.quizzy.client.model.Question
import com.rhyn.quizzy.client.viewmodel.ActivityStudentViewModel
import com.rhyn.quizzy.client.viewmodel.ActivityViewModel
import com.rhyn.quizzy.client.viewmodel.QuestionsViewModel
import com.rhyn.quizzy.client.viewmodel.StudentViewModel
import com.rhyn.quizzy.theme.QuizzyTheme

// --- 1. ADD ACTIVITY SCREEN ---
@Composable
fun AddActivityScreen(
    viewModel: ActivityViewModel,
    existingActivityId: Long? = null,
    onAddQuestion: (Long) -> Unit,
    onAssignStudent: (Long) -> Unit,
    onDone: (Long) -> Unit
) {
    QuizzyTheme {
        var title by remember { mutableStateOf("") }
        var timeduration by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }

        // Initialize state based on the passed ID.
        var createdActivityId by remember(existingActivityId) { mutableStateOf(existingActivityId) }
        var showOptions by remember(existingActivityId) { mutableStateOf(existingActivityId != null) }

        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.TopCenter) {

                Card(
                    modifier = Modifier.widthIn(max = 700.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            text = if (showOptions) "Activity Created" else "Create New Activity",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (!showOptions) {
                            OutlinedTextField(
                                value = title, onValueChange = { title = it },
                                label = { Text("Title") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = MaterialTheme.shapes.small
                            )

                            OutlinedTextField(
                                value = timeduration,
                                onValueChange = { input ->
                                    // LOGIC: Only allow digits (0-9)
                                    if (input.all { it.isDigit() }) {
                                        timeduration = input
                                    }
                                },
                                label = { Text("Duration (minutes)") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                shape = MaterialTheme.shapes.small
                            )
                        }

                        if (message.isNotEmpty()) {
                            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }

                        if (!showOptions) {
                            // Validation Check
                            val isFormValid = title.isNotBlank() && timeduration.isNotBlank()

                            Button(
                                onClick = {
                                    val newActivity = Activity(0L, title, timeduration, "pending", "", "")
                                    viewModel.createActivity(newActivity) { id ->
                                        createdActivityId = id
                                        message = "Activity created with ID $id"
                                        showOptions = true
                                    }
                                },
                                modifier = Modifier.align(Alignment.End),
                                shape = MaterialTheme.shapes.small,
                                enabled = isFormValid // <--- DISABLED IF FIELDS EMPTY
                            ) {
                                Text("ADD ACTIVITY")
                            }
                        } else if (createdActivityId != null) {
                            Text("What next for Activity #$createdActivityId?", style = MaterialTheme.typography.titleSmall)

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = { onAddQuestion(createdActivityId!!) },
                                    modifier = Modifier.weight(1f),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text("ADD QUESTIONS")
                                }

                                Button(
                                    onClick = { onAssignStudent(createdActivityId!!) },
                                    modifier = Modifier.weight(1f),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text("ASSIGN STUDENTS")
                                }

                                OutlinedButton(
                                    onClick = { onDone(createdActivityId!!) },
                                    modifier = Modifier.weight(0.7f),
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text("DONE")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- 2. ADD QUESTION SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddQuestionScreen(
    questionsViewModel: QuestionsViewModel,
    activityId: Long,
    onBack: () -> Unit
) {
    QuizzyTheme {
        var text by remember { mutableStateOf("") }
        var choiceA by remember { mutableStateOf("") }
        var choiceB by remember { mutableStateOf("") }
        var choiceC by remember { mutableStateOf("") }
        var choiceD by remember { mutableStateOf("") }
        var correctAnswer by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }

        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.TopCenter) {
                Card(
                    modifier = Modifier.widthIn(max = 800.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack) {
                                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Add Question (Activity #$activityId)", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                        }

                        OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Question Text") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small)

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(value = choiceA, onValueChange = { choiceA = it }, label = { Text("Choice A") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small)
                                OutlinedTextField(value = choiceB, onValueChange = { choiceB = it }, label = { Text("Choice B") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small)
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(value = choiceC, onValueChange = { choiceC = it }, label = { Text("Choice C") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small)
                                OutlinedTextField(value = choiceD, onValueChange = { choiceD = it }, label = { Text("Choice D") }, modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.small)
                            }
                        }

                        var expanded by remember { mutableStateOf(false) }
                        val options = listOf("A", "B", "C", "D")
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                            OutlinedTextField(
                                value = correctAnswer, onValueChange = {}, readOnly = true, label = { Text("Correct Answer") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                                modifier = Modifier.menuAnchor().fillMaxWidth(), shape = MaterialTheme.shapes.small
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, modifier = Modifier.background(MaterialTheme.colorScheme.surface)) {
                                options.forEach { selection -> DropdownMenuItem(text = { Text(selection) }, onClick = { correctAnswer = selection; expanded = false }) }
                            }
                        }

                        // Validation Check: Ensure ALL fields are filled
                        val isFormValid = text.isNotBlank() &&
                                choiceA.isNotBlank() &&
                                choiceB.isNotBlank() &&
                                choiceC.isNotBlank() &&
                                choiceD.isNotBlank() &&
                                correctAnswer.isNotBlank()

                        Button(
                            onClick = {
                                val q = Question(0L, activityId, text, choiceA, choiceB, choiceC, choiceD, correctAnswer)
                                questionsViewModel.createQuestion(q) { id ->
                                    message = "Question #$id saved."
                                    // Clear fields after save
                                    text = ""; choiceA = ""; choiceB = ""; choiceC = ""; choiceD = ""; correctAnswer = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.small,
                            enabled = isFormValid // <--- DISABLED IF ANY FIELD EMPTY
                        ) { Text("SAVE QUESTION") }

                        if (message.isNotEmpty()) Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

// --- 3. ASSIGN STUDENTS ---
@Composable
fun StudentAssignmentScreen(
    activityId: Long,
    activityStudentViewModel: ActivityStudentViewModel,
    studentViewModel: StudentViewModel,
    onDone: () -> Unit,
    onAddNewStudent: () -> Unit,
    onBack: () -> Unit
) {
    QuizzyTheme {
        val allStudents by studentViewModel.students.collectAsState()
        val assignedStudents by activityStudentViewModel.studentsByActivity.collectAsState()
        val message by activityStudentViewModel.message.collectAsState()

        LaunchedEffect(Unit) {
            studentViewModel.fetchStudents()
            activityStudentViewModel.getStudentsByActivity(activityId)
        }

        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.TopCenter) {
                Card(
                    modifier = Modifier.widthIn(max = 700.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(32.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onBack) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.onSurface)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Assign Students", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurface)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = onAddNewStudent, shape = MaterialTheme.shapes.small) { Text("CREATE NEW STUDENT") }
                                OutlinedButton(onClick = onDone, shape = MaterialTheme.shapes.small) { Text("DONE") }
                            }
                        }

                        Divider(color = MaterialTheme.colorScheme.outline)

                        LazyColumn(modifier = Modifier.height(400.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(allStudents) { student ->
                                val isAssigned = assignedStudents.any { it.id == student.id }
                                Row(
                                    modifier = Modifier.fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small)
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(student.firstName, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (!isAssigned) {
                                        Button(onClick = { activityStudentViewModel.addStudentToActivity(activityId, student.id) { activityStudentViewModel.getStudentsByActivity(activityId) } }, shape = MaterialTheme.shapes.small) { Text("ADD") }
                                    } else {
                                        OutlinedButton(onClick = { activityStudentViewModel.removeStudentFromActivity(activityId, student.id) { activityStudentViewModel.getStudentsByActivity(activityId) } }, shape = MaterialTheme.shapes.small, colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error), border = null) { Text("REMOVE") }
                                    }
                                }
                            }
                        }
                        if (!message.isNullOrEmpty()) Text(message ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}