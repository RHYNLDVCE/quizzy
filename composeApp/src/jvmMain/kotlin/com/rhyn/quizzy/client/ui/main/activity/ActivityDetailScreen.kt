package com.rhyn.quizzy.client.ui.main.activity

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.rhyn.quizzy.client.model.ActivityResult
import com.rhyn.quizzy.client.model.Student
import com.rhyn.quizzy.client.viewmodel.ActivityStudentViewModel
import com.rhyn.quizzy.client.viewmodel.ActivityViewModel
import com.rhyn.quizzy.client.viewmodel.QuestionsViewModel
import com.rhyn.quizzy.theme.QuizzyTheme

@Composable
fun ActivityDetailScreen(
    viewModel: ActivityViewModel,
    questionsViewModel: QuestionsViewModel,
    activityStudentViewModel: ActivityStudentViewModel,
    activityId: Long,
    onBack: () -> Unit
) {
    val activityState by viewModel.activityDetail.collectAsState()
    val questions by questionsViewModel.questions.collectAsState()
    val students by activityStudentViewModel.studentsByActivity.collectAsState()
    val remainingTimes by viewModel.remainingTimes.collectAsState()
    val studentResults by activityStudentViewModel.studentResults.collectAsState()
    val studentAnswers by activityStudentViewModel.currentStudentAnswers.collectAsState()

    // --- STATE FOR QR DIALOG ---
    var showQrDialog by remember { mutableStateOf(false) }
    var qrContent by remember { mutableStateOf("") }
    var qrStudentName by remember { mutableStateOf("") }

    // --- STATE FOR RESULT DETAIL DIALOG ---
    var showResultDialog by remember { mutableStateOf(false) }
    var selectedStudentForResult by remember { mutableStateOf<Student?>(null) }

    LaunchedEffect(activityId) {
        viewModel.fetchActivityById(activityId)
        questionsViewModel.loadQuestionsByActivityId(activityId)
        activityStudentViewModel.getStudentsByActivity(activityId)
        activityStudentViewModel.loadResultsForActivity(activityId)
    }

    // --- NEW: RELOAD RESULTS WHEN ACTIVITY IS COMPLETED ---
    // This ensures that when the Admin clicks "FINISH", the results are re-fetched.
    LaunchedEffect(activityState) {
        if (activityState is ActivityResult.Success) {
            val activity = (activityState as ActivityResult.Success).data
            if (activity.status.equals("completed", ignoreCase = true)) {
                activityStudentViewModel.loadResultsForActivity(activityId)
            }
        }
    }

    // --- QR CODE DIALOG UI ---
    if (showQrDialog) {
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            containerColor = Color.White,
            title = { Text("QR Code: $qrStudentName", fontWeight = FontWeight.Bold, color = Color.Black) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.size(250.dp).padding(8.dp), contentAlignment = Alignment.Center) {
                        QrCodeView(content = qrContent, modifier = Modifier.fillMaxSize())
                    }
                    Text("Scan to join activity", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            },
            confirmButton = {
                Button(onClick = { showQrDialog = false }, shape = RoundedCornerShape(4.dp)) { Text("DONE") }
            }
        )
    }

    // --- RESULT DETAIL DIALOG ---
    if (showResultDialog && selectedStudentForResult != null) {
        Dialog(onDismissRequest = {
            showResultDialog = false
            activityStudentViewModel.clearAnswers()
        }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 600.dp)
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Header
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showResultDialog = false }) {
                            Icon(Icons.Default.Close, null)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                "${selectedStudentForResult?.firstName}'s Results",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            val score = studentResults[selectedStudentForResult?.id]?.score ?: 0
                            Text("Score: $score / ${questions.size}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Divider(Modifier.padding(vertical = 16.dp))

                    // Answers List
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        itemsIndexed(questions) { index, question ->
                            val userAnswer = studentAnswers.find { it.questionId == question.id }
                            val isCorrect = userAnswer?.selectedOption == question.correctOption
                            val hasAnswered = userAnswer != null

                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isCorrect) Color(0xFFE8F5E9) else if (hasAnswered) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surfaceVariant
                                ),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Q${index + 1}: ${question.questionText}", fontWeight = FontWeight.Medium)
                                    Spacer(Modifier.height(8.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Column {
                                            Text("Correct", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(question.correctOption, fontWeight = FontWeight.Bold)
                                        }
                                        Column {
                                            Text("Student Answer", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                            Text(
                                                userAnswer?.selectedOption ?: "-",
                                                fontWeight = FontWeight.Bold,
                                                color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                                            )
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

    QuizzyTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            when (activityState) {
                is ActivityResult.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                is ActivityResult.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Error") }
                is ActivityResult.Success -> {
                    val activity = (activityState as ActivityResult.Success).data
                    val isCompleted = activity.status.equals("completed", ignoreCase = true)

                    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                        // Header
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(activity.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    DetailChip(Icons.Default.AccessTime, "${activity.timeduration} mins")
                                    Spacer(Modifier.width(12.dp))
                                    StatusBadge(activity.status)

                                    val remainingSeconds = remainingTimes[activity.id] ?: 0
                                    val isOngoing = activity.status.equals("ongoing", ignoreCase = true)

                                    if (isOngoing && remainingSeconds > 0) {
                                        val minutes = remainingSeconds / 60
                                        val seconds = remainingSeconds % 60
                                        // Simple formatting for MM:SS
                                        val timeString = "${if (minutes < 10) "0" else ""}$minutes:${if (seconds < 10) "0" else ""}$seconds"

                                        Spacer(Modifier.width(12.dp))

                                        Surface(
                                            color = MaterialTheme.colorScheme.primary,
                                            shape = MaterialTheme.shapes.extraSmall // Matches StatusBadge style
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Default.Timer,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onPrimary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = timeString,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.weight(1f))

                            // --- NEW: Add Refresh Button in Header ---
                            // Useful if data is still syncing
                            IconButton(onClick = {
                                activityStudentViewModel.loadResultsForActivity(activityId)
                                viewModel.fetchActivityById(activityId)
                            }) {
                                Icon(Icons.Default.Refresh, "Refresh")
                            }

                            Spacer(Modifier.width(8.dp))

                            // Controls (Only show if NOT completed)
                            if (!isCompleted) {
                                ActivityControls(activity, viewModel)
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 24.dp))

                        if (isCompleted) {
                            Text("Student Performance", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(16.dp))

                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(students) { _, student ->
                                    val result = studentResults[student.id]
                                    val score = result?.score ?: 0
                                    val hasSubmitted = result != null

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (hasSubmitted) {
                                                    selectedStudentForResult = student
                                                    activityStudentViewModel.loadStudentAnswers(result!!.id)
                                                    showResultDialog = true
                                                }
                                            },
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        elevation = CardDefaults.cardElevation(2.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(16.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary)
                                                Spacer(Modifier.width(16.dp))
                                                Column {
                                                    Text("${student.firstName} ${student.lastName}", fontWeight = FontWeight.Bold)
                                                    Text(student.department, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                                }
                                            }

                                            if (hasSubmitted) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.primaryContainer,
                                                    shape = MaterialTheme.shapes.small
                                                ) {
                                                    Text(
                                                        "Score: $score / ${questions.size}",
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                                    )
                                                }
                                            } else {
                                                Text("Did not participate", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                            }
                                        }
                                    }
                                }
                            }

                        } else {
                            // Active View
                            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                // Questions Column
                                Column(modifier = Modifier.weight(1f)) {
                                    SectionHeader("Questions", questions.size, Icons.Default.QuestionAnswer)
                                    Spacer(Modifier.height(16.dp))
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        itemsIndexed(questions) { i, q ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                                elevation = CardDefaults.cardElevation(2.dp)
                                            ) {
                                                Row(Modifier.padding(16.dp)) {
                                                    Text("${i + 1}.", fontWeight = FontWeight.Bold, modifier = Modifier.width(24.dp))
                                                    Text(q.questionText)
                                                }
                                            }
                                        }
                                    }
                                }
                                VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                                // Students Column with QR
                                Column(modifier = Modifier.weight(1f)) {
                                    SectionHeader("Assigned Students", students.size, Icons.Default.Person)
                                    Spacer(Modifier.height(16.dp))
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        itemsIndexed(students) { _, student ->
                                            Card(
                                                modifier = Modifier.fillMaxWidth(),
                                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text("${student.firstName} ${student.lastName}", fontWeight = FontWeight.Medium)
                                                    IconButton(onClick = {
                                                        viewModel.generateStudentToken(activityId, student.id) { token ->
                                                            if (token != null) {
                                                                qrContent = """{"token": "$token", "activity_id": $activityId, "student_id": ${student.id}}"""
                                                                qrStudentName = "${student.firstName} ${student.lastName}"
                                                                showQrDialog = true
                                                            }
                                                        }
                                                    }) {
                                                        Icon(Icons.Default.QrCode, null, tint = MaterialTheme.colorScheme.primary)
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
        }
    }
}

// ... (Keep the rest of your helper functions: ActivityControls, QrCodeView, etc.) ...

@Composable
fun ActivityControls(activity: com.rhyn.quizzy.client.model.Activity, viewModel: ActivityViewModel) {
    val isOngoing = activity.status.equals("ongoing", ignoreCase = true)
    val isPaused = activity.status.equals("paused", ignoreCase = true)
    val isPending = activity.status.equals("pending", ignoreCase = true)

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (isPending) {
            Button(onClick = {
                val duration = activity.timeduration.toIntOrNull() ?: 0
                if (duration > 0) viewModel.startActivity(activity.id, duration)
            }, shape = MaterialTheme.shapes.small) {
                Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                Text("START")
            }
        } else if (isOngoing || isPaused) {
            if (isPaused) {
                Button(onClick = { viewModel.resumeActivity(activity.id) }, shape = MaterialTheme.shapes.small) {
                    Icon(Icons.Default.PlayArrow, null, Modifier.size(18.dp))
                    Text("RESUME")
                }
            } else {
                Button(onClick = { viewModel.pauseActivity(activity.id) }, shape = MaterialTheme.shapes.small, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFA000))) {
                    Icon(Icons.Default.Pause, null, Modifier.size(18.dp))
                    Text("PAUSE")
                }
            }
            Button(onClick = { viewModel.completeActivity(activity.id) }, shape = MaterialTheme.shapes.small, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Icon(Icons.Default.Stop, null, Modifier.size(18.dp))
                Text("FINISH")
            }
        }
    }
}

@Composable
fun QrCodeView(
    content: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Black
) {
    val matrix = remember(content) {
        try {
            if (content.isEmpty()) null
            else MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, 1, 1)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    if (matrix != null) {
        Canvas(modifier = modifier) {
            val qrWidth = matrix.width
            val qrHeight = matrix.height
            val moduleWidth = size.width / qrWidth
            val moduleHeight = size.height / qrHeight
            for (x in 0 until qrWidth) {
                for (y in 0 until qrHeight) {
                    if (matrix[x, y]) {
                        drawRect(
                            color = color,
                            topLeft = Offset(x * moduleWidth, y * moduleHeight),
                            size = Size(moduleWidth + 1f, moduleHeight + 1f)
                        )
                    }
                }
            }
        }
    } else {
        Box(modifier = modifier.background(Color.LightGray))
    }
}

@Composable
private fun SectionHeader(title: String, count: Int, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text("$title ($count)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DetailChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}