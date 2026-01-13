package com.rhyn.quizzy.client.ui.main.student

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.model.Student
import com.rhyn.quizzy.client.viewmodel.StudentViewModel
import com.rhyn.quizzy.theme.QuizzyTheme
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeParseException

@Composable
fun ListStudents(
    viewModel: StudentViewModel,
    enableSelection: Boolean = false,
    onSelect: ((Student) -> Unit)? = null
) {
    QuizzyTheme {
        LaunchedEffect(Unit) {
            viewModel.fetchStudents()
        }

        val students by viewModel.students.collectAsState()
        val errorMessage by viewModel.error.collectAsState()

        var searchQuery by remember { mutableStateOf("") }
        var selectedStudent by remember { mutableStateOf<Student?>(null) }

        val filteredStudents = remember(students, searchQuery) {
            if (searchQuery.isBlank()) students
            else students.filter {
                val fullName = "${it.firstName} ${it.lastName}".lowercase()
                searchQuery.lowercase() in fullName
            }
        }

        // --- HELPER: AGE CALCULATION ---
        fun calculateAge(birthdateStr: String): String {
            return try {
                // Assumes format "yyyy-MM-dd" which is standard for LocalDate.parse
                val birthDate = LocalDate.parse(birthdateStr)
                val currentDate = LocalDate.now()
                val age = Period.between(birthDate, currentDate).years
                "$age years old"
            } catch (e: DateTimeParseException) {
                "N/A" // Fallback if date is invalid or empty
            }
        }

        if (selectedStudent != null) {
            // --- DETAIL VIEW ---
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier.width(500.dp),
                    shape = MaterialTheme.shapes.medium, // 6.dp sharp corners
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(32.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { selectedStudent = null }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                "Student Details",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 24.dp),
                            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                        )

                        // Reusing the DetailRow helper logic
                        DetailRow("Full Name", "${selectedStudent!!.firstName} ${selectedStudent!!.lastName}")
                        DetailRow("Year Level", selectedStudent!!.yearlevel)
                        DetailRow("Department", selectedStudent!!.department)
                        DetailRow("Course", selectedStudent!!.course)

                        // --- UPDATED BIRTHDATE & AGE ---
                        DetailRow("Birthdate", selectedStudent!!.birthdate)
                        DetailRow("Age", calculateAge(selectedStudent!!.birthdate))

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { selectedStudent = null },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = MaterialTheme.shapes.small, // 4.dp sharp corners
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary, // Black
                                contentColor = MaterialTheme.colorScheme.onPrimary  // White
                            )
                        ) {
                            Text("Back to List", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        } else {
            // --- LIST VIEW ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 32.dp)
            ) {
                // Header
                Column(modifier = Modifier.padding(bottom = 24.dp)) {
                    Text(
                        text = "Student Directory",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "View and manage registered student records.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                // Minimal Search Bar
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search by name...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small, // Sharp corners
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        cursorColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Error Display
                errorMessage?.let {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = "Error: $it",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                // List Content
                if (filteredStudents.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = if (searchQuery.isEmpty()) "No students found." else "No matches for '$searchQuery'",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.Gray
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredStudents) { student ->
                            StudentListCard(
                                student = student,
                                onClick = {
                                    if (enableSelection && onSelect != null) {
                                        onSelect(student)
                                    } else {
                                        selectedStudent = student
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun StudentListCard(student: Student, onClick: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.medium, // 6.dp corners
        color = MaterialTheme.colorScheme.surface, // Pure White
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar Placeholder (Minimal Square)
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.small),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = student.firstName.take(1),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${student.firstName} ${student.lastName}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${student.course} • Year ${student.yearlevel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            // Department Tag
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = student.department,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}