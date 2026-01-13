package com.rhyn.quizzy.ui

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rhyn.quizzy.db.model.Question
import com.rhyn.quizzy.theme.QuizzyTheme
import com.rhyn.quizzy.viewmodel.QuizState
import com.rhyn.quizzy.viewmodel.StudentQuizViewModel

@Composable
fun QuizScreen(
    qrResult: String,
    onBack: () -> Unit,
    viewModel: StudentQuizViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsState()

    // Trigger join logic only once when the screen loads
    LaunchedEffect(qrResult) {
        viewModel.joinQuiz(qrResult)
    }

    QuizzyTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (val s = state) {
                is QuizState.Idle, is QuizState.Connecting -> {
                    PulsingWaitingScreen("Connecting to Activity...")
                }
                is QuizState.WaitingForHost -> {
                    PulsingWaitingScreen("You're In!\nWaiting for host to start...")
                }
                is QuizState.Paused -> {
                    PulsingWaitingScreen("Quiz Paused\nPlease wait for the host to resume.")
                }
                is QuizState.InProgress -> {
                    if (s.questions.isNotEmpty() && s.currentIndex < s.questions.size) {
                        val currentQuestion = s.questions[s.currentIndex]

                        // Key ensures the view resets when the question ID changes
                        key(currentQuestion.id) {
                            QuestionView(
                                question = currentQuestion,
                                index = s.currentIndex,
                                total = s.questions.size,
                                onAnswer = { answer ->
                                    viewModel.submitAnswer(currentQuestion, answer)
                                }
                            )
                        }
                    }
                }
                is QuizState.Completed -> {
                    CongratulationsView(onExit = onBack)
                }
                is QuizState.Error -> {
                    ErrorView(s.message, onBack)
                }
            }
        }
    }
}

// --- 1. NEW CUSTOM ANIMATION SCREEN ---

@Composable
fun PulsingWaitingScreen(message: String) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(32.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            // Custom Pulse Animation
            Box(contentAlignment = Alignment.Center) {
                val infiniteTransition = rememberInfiniteTransition()

                // Ring 1 Animation
                val scale1 by infiniteTransition.animateFloat(
                    initialValue = 0.5f,
                    targetValue = 1.5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000),
                        repeatMode = RepeatMode.Restart
                    )
                )
                val alpha1 by infiniteTransition.animateFloat(
                    initialValue = 0.5f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000),
                        repeatMode = RepeatMode.Restart
                    )
                )

                // Ring 2 Animation (Delayed)
                val scale2 by infiniteTransition.animateFloat(
                    initialValue = 0.5f,
                    targetValue = 1.5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, delayMillis = 1000),
                        repeatMode = RepeatMode.Restart
                    )
                )
                val alpha2 by infiniteTransition.animateFloat(
                    initialValue = 0.5f,
                    targetValue = 0f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(2000, delayMillis = 1000),
                        repeatMode = RepeatMode.Restart
                    )
                )

                // Draw Rings
                Canvas(modifier = Modifier.size(100.dp)) {
                    drawCircle(
                        color = Color.Black.copy(alpha = alpha1),
                        radius = size.minDimension / 2 * scale1
                    )
                    drawCircle(
                        color = Color.Black.copy(alpha = alpha2),
                        radius = size.minDimension / 2 * scale2
                    )
                }

                // Center Static Dot
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
            }

            Spacer(Modifier.height(48.dp))

            Text(
                message,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// --- 2. NEW CONGRATULATIONS VIEW ---

@Composable
fun CongratulationsView(onExit: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Card(
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                // Animated Scale for the Icon
                val infiniteTransition = rememberInfiniteTransition()
                val scale by infiniteTransition.animateFloat(
                    initialValue = 1.0f,
                    targetValue = 1.2f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(800, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    )
                )

                Box(
                    modifier = Modifier.scale(scale)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color(0xFFFFD700), // Gold Color
                        modifier = Modifier.size(80.dp)
                    )
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    "Congratulations!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    "You have successfully completed the quiz.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = onExit,
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Return to Home")
                }
            }
        }
    }
}

// --- 3. QUESTION VIEW (UPDATED) ---

@Composable
fun QuestionView(
    question: Question,
    index: Int,
    total: Int,
    onAnswer: (String) -> Unit
) {
    // Local state to track selection and prevent double-clicks
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var isSubmitting by remember { mutableStateOf(false) } // Prevent double submission
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.Top
    ) {
        // Progress Indicator
        LinearProgressIndicator(
            progress = { (index + 1) / total.toFloat() },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )

        Spacer(Modifier.height(16.dp))

        Text(
            "Question ${index + 1} of $total",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(16.dp))

        // Question Text
        Text(
            question.questionText,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(Modifier.height(32.dp))

        // Options List
        val options = listOf(
            "A" to question.optionA,
            "B" to question.optionB,
            "C" to question.optionC,
            "D" to question.optionD
        )

        options.forEach { (label, text) ->
            val isSelected = selectedOption == label
            // Enable changes unless we are currently submitting
            val isEnabled = !isSubmitting

            OptionCard(
                label = label,
                text = text,
                isSelected = isSelected,
                isEnabled = isEnabled,
                onClick = {
                    if (isEnabled) {
                        selectedOption = label
                        // Removed auto-onAnswer call
                    }
                }
            )
            Spacer(Modifier.height(12.dp))
        }

        Spacer(Modifier.height(24.dp))

        // --- NEW NEXT BUTTON ---
        Button(
            onClick = {
                if (selectedOption != null && !isSubmitting) {
                    isSubmitting = true
                    onAnswer(selectedOption!!)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = selectedOption != null && !isSubmitting,
            shape = MaterialTheme.shapes.medium,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
            )
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = if (index < total - 1) "Next Question" else "Finish Quiz",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun OptionCard(
    label: String,
    text: String,
    isSelected: Boolean,
    isEnabled: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = MaterialTheme.shapes.medium
            )
            .clickable(enabled = isEnabled) { onClick() },
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Label Circle (A, B, C...)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = if(isSelected) contentColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.width(16.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
    }
}

@Composable
fun ErrorView(message: String, onBack: () -> Unit) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(32.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Something went wrong", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(message, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Go Back") }
        }
    }
}