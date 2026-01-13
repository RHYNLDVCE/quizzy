package com.rhyn.quizzy.client.ui.main.activity

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.model.Activity
import com.rhyn.quizzy.client.model.ActivityResult
import com.rhyn.quizzy.client.viewmodel.ActivityViewModel
import com.rhyn.quizzy.theme.QuizzyTheme

@Composable
fun DeleteActivityListScreen(
    viewModel: ActivityViewModel,
    onActivityClick: (Long) -> Unit
) {
    // This just delegates to the list, which we assume is already themed.
    ListActivityScreen(
        viewModel = viewModel,
        onActivityClick = onActivityClick
    )
}

@Composable
fun DeleteActivityScreen(
    viewModel: ActivityViewModel,
    activityId: Long,
    onDeleted: () -> Unit,
    onCancel: () -> Unit
) {
    LaunchedEffect(activityId) {
        viewModel.fetchActivityById(activityId)
    }

    val activityDetail by viewModel.activityDetail.collectAsState()

    QuizzyTheme {
        // 1. Background Surface (Dirty White)
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center // Center the dialog on Desktop
            ) {

                when (activityDetail) {
                    is ActivityResult.Loading -> {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary // JetBlack
                        )
                    }

                    is ActivityResult.Error -> {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("Activity not found.", color = MaterialTheme.colorScheme.error)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = onCancel,
                                    shape = MaterialTheme.shapes.small
                                ) {
                                    Text("GO BACK")
                                }
                            }
                        }
                    }

                    is ActivityResult.Success -> {
                        val activity = (activityDetail as ActivityResult.Success<Activity>).data

                        // 2. Content Card (Pure White)
                        Card(
                            modifier = Modifier.widthIn(max = 500.dp, min = 400.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                            shape = MaterialTheme.shapes.medium // 6.dp or 8.dp per your theme
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Warning Icon
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Warning",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(48.dp)
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Delete Activity?",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "This action cannot be undone. You are about to permanently delete:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant // Grey text
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                // Minimal Details Box
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), MaterialTheme.shapes.small)
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    DetailRow(label = "Title", value = activity.title)
                                    DetailRow(label = "Duration", value = "${activity.timeduration} mins")
                                    DetailRow(label = "Status", value = activity.status.uppercase())
                                }

                                Spacer(modifier = Modifier.height(32.dp))

                                // Action Buttons
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onCancel,
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.small,
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    ) {
                                        Text("CANCEL")
                                    }

                                    Button(
                                        onClick = {
                                            viewModel.deleteActivity(activityId)
                                            onDeleted()
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.small,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.error, // Use Theme Error Red
                                            contentColor = MaterialTheme.colorScheme.onError
                                        )
                                    ) {
                                        Text("CONFIRM DELETE")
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

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant // Grey
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface // Black
        )
    }
}