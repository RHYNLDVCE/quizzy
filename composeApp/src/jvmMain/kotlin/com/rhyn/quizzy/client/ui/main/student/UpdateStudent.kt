package com.rhyn.quizzy.client.ui.main.student

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.dataset.msuTctoColleges
import com.rhyn.quizzy.client.model.Student
import com.rhyn.quizzy.client.viewmodel.StudentViewModel
import com.rhyn.quizzy.theme.QuizzyTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun UpdateStudentScreen(viewModel: StudentViewModel) {
    QuizzyTheme {
        // --- State ---
        var searchQuery by remember { mutableStateOf("") }
        var selectedStudent by remember { mutableStateOf<Student?>(null) }

        // --- Snackbar State (For Success Message) ---
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope() // Needed to launch the snackbar

        val students by viewModel.students.collectAsState()
        val filtered = students.filter {
            "${it.firstName} ${it.lastName}".contains(searchQuery, ignoreCase = true)
        }

        // We use Scaffold to properly host the Snackbar overlay
        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    // Customizing the Snackbar to match the Black/White theme
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.primary, // Black background
                        contentColor = MaterialTheme.colorScheme.onPrimary, // White text
                        shape = MaterialTheme.shapes.small
                    )
                }
            },
            containerColor = Color.Transparent // Let the background pass through
        ) { paddingValues ->

            // --- SPLIT VIEW LAYOUT ---
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues) // Respect Scaffold padding
            ) {

                // LEFT SIDE: List
                val listWeight = if (selectedStudent != null) 0.4f else 1f

                Column(
                    modifier = Modifier
                        .weight(listWeight)
                        .fillMaxHeight()
                        .padding(end = if(selectedStudent != null) 16.dp else 32.dp)
                ) {
                    // Header
                    Column(modifier = Modifier.padding(bottom = 24.dp)) {
                        Text(
                            text = "Update Records",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Search and edit existing student information.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search by name...") },
                        leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            focusedLabelColor = MaterialTheme.colorScheme.primary,
                            cursorColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(filtered) { student ->
                            StudentEditRow(
                                student = student,
                                isActive = selectedStudent?.id == student.id,
                                onClick = { selectedStudent = student }
                            )
                        }
                    }
                }

                // RIGHT SIDE: Edit Form
                if (selectedStudent != null) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                    )

                    Column(
                        modifier = Modifier
                            .weight(0.6f)
                            .fillMaxHeight()
                            .padding(start = 24.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        UpdateStudentForm(
                            student = selectedStudent!!,
                            viewModel = viewModel,
                            onSave = { updated ->
                                viewModel.updateStudent(updated) { ok ->
                                    if (ok) {
                                        // 1. Refresh Data
                                        viewModel.fetchStudents()

                                        // 2. Show Success Message
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Student record updated successfully.")
                                        }

                                        // 3. Clear Selection (Close Form)
                                        selectedStudent = null
                                    }
                                }
                            },
                            onCancel = { selectedStudent = null }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateStudentForm(
    student: Student,
    viewModel: StudentViewModel,
    onSave: (Student) -> Unit,
    onCancel: () -> Unit
) {
    // --- State Initialization ---
    var firstName by remember(student) { mutableStateOf(student.firstName) }
    var lastName by remember(student) { mutableStateOf(student.lastName) }
    var yearLevel by remember(student) { mutableStateOf(student.yearlevel) }
    var birthdate by remember(student) { mutableStateOf(student.birthdate) }

    // Dropdown Initialization
    val initialCollege = msuTctoColleges.find { it.name == student.department }
    val initialCourse = initialCollege?.courses?.find { it.name == student.course }

    var selectedCollege by remember(student) { mutableStateOf(initialCollege) }
    var selectedCourse by remember(student) { mutableStateOf(initialCourse) }

    // Date Picker State
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    fun convertMillisToDate(millis: Long?): String {
        if (millis == null) return ""
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return formatter.format(Date(millis))
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedDate = datePickerState.selectedDateMillis ?: 0L
                        if (selectedDate <= System.currentTimeMillis()) {
                            birthdate = convertMillisToDate(selectedDate)
                            showDatePicker = false
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    Column(modifier = Modifier.fillMaxWidth()) {

        // Form Header
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
            IconButton(onClick = onCancel, modifier = Modifier.size(24.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text("Edit Student Details", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        }

        // Inputs
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            MinimalInput(firstName, { firstName = it }, "First Name")
            MinimalInput(lastName, { lastName = it }, "Last Name")
            MinimalInput(yearLevel, { yearLevel = it }, "Year Level", isNumber = true)

            MinimalDropdown(
                label = "Department",
                options = msuTctoColleges,
                selectedOption = selectedCollege,
                onOptionSelected = {
                    selectedCollege = it
                    selectedCourse = null
                },
                displayLabel = { it.name }
            )

            MinimalDropdown(
                label = "Course",
                options = selectedCollege?.courses ?: emptyList(),
                selectedOption = selectedCourse,
                onOptionSelected = { selectedCourse = it },
                displayLabel = { it.name },
                enabled = selectedCollege != null
            )

            OutlinedTextField(
                value = birthdate,
                onValueChange = {},
                readOnly = true,
                label = { Text("Birthdate") },
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                trailingIcon = {
                    Icon(Icons.Default.DateRange, null, modifier = Modifier.clickable { showDatePicker = true })
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    focusedLabelColor = MaterialTheme.colorScheme.primary
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Actions
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(48.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface)
            ) {
                Text("Cancel")
            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = {
                    val updated = student.copy(
                        firstName = firstName,
                        lastName = lastName,
                        yearlevel = yearLevel,
                        department = selectedCollege?.name ?: student.department,
                        course = selectedCourse?.name ?: student.course,
                        birthdate = birthdate
                    )
                    onSave(updated)
                },
                modifier = Modifier.weight(1f).height(48.dp),
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Save Changes")
            }
        }
    }
}

// Reusing helper composables (assuming they are in the same file or imported)
@Composable
fun StudentEditRow(student: Student, isActive: Boolean, onClick: () -> Unit) {
    val borderColor = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
    val borderWidth = if (isActive) 2.dp else 1.dp

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(borderWidth, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "${student.firstName} ${student.lastName}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${student.department} • Year ${student.yearlevel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
            Icon(Icons.Default.Edit, null, tint = if(isActive) MaterialTheme.colorScheme.primary else Color.Gray)
        }
    }
}