package com.rhyn.quizzy.client.ui.main.student

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.dataset.msuTctoColleges
import com.rhyn.quizzy.client.model.College
import com.rhyn.quizzy.client.model.Course
import com.rhyn.quizzy.client.model.Student
import com.rhyn.quizzy.client.viewmodel.StudentViewModel
import com.rhyn.quizzy.theme.QuizzyTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Assuming your data list is available here or imported
// import com.rhyn.quizzy.client.data.msuTctoColleges

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentForm(viewModel: StudentViewModel) {
    QuizzyTheme {
        val coroutineScope = rememberCoroutineScope()

        // --- Text Field State ---
        var firstName by remember { mutableStateOf("") }
        var lastName by remember { mutableStateOf("") }
        var yearLevel by remember { mutableStateOf("") }

        // --- Dropdown State ---
        var selectedCollege by remember { mutableStateOf<College?>(null) }
        var selectedCourse by remember { mutableStateOf<Course?>(null) }

        // --- Date State ---
        var birthdate by remember { mutableStateOf("") }
        var showDatePicker by remember { mutableStateOf(false) }
        var dateDialogError by remember { mutableStateOf<String?>(null) }
        val datePickerState = rememberDatePickerState()

        // --- Validation State ---
        var feedback by remember { mutableStateOf<String?>(null) }
        var isError by remember { mutableStateOf(false) }

        // --- Helper: Date Formatter ---
        fun convertMillisToDate(millis: Long?): String {
            if (millis == null) return ""
            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return formatter.format(Date(millis))
        }

        // --- DATE PICKER DIALOG ---
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false; dateDialogError = null },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val selectedDate = datePickerState.selectedDateMillis
                            val currentDate = System.currentTimeMillis()

                            if (selectedDate == null) {
                                dateDialogError = "Please select a date."
                            } else if (selectedDate > currentDate) {
                                dateDialogError = "Invalid Date: Cannot be in the future."
                            } else {
                                birthdate = convertMillisToDate(selectedDate)
                                dateDialogError = null
                                showDatePicker = false
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) { Text("OK") }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false; dateDialogError = null }) { Text("Cancel") }
                }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (dateDialogError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(dateDialogError!!, color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    DatePicker(state = datePickerState)
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize().padding(end = 48.dp)) {

            // --- HEADER ---
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                Text("Add New Student", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                Text(
                    "All fields are required.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            // --- FORM GRID (2 Columns) ---
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {

                // LEFT COLUMN
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    MinimalInput(firstName, { firstName = it }, "First Name", isError = isError && firstName.isBlank())
                    MinimalInput(yearLevel, { yearLevel = it }, "Year Level", isNumber = true, isError = isError && yearLevel.isBlank())

                    // DEPARTMENT DROPDOWN
                    MinimalDropdown(
                        label = "Department / College",
                        options = msuTctoColleges, // Using the list from your separate file
                        selectedOption = selectedCollege,
                        onOptionSelected = { college ->
                            selectedCollege = college
                            selectedCourse = null // RESET COURSE when Dept changes
                        },
                        displayLabel = { it.name },
                        isError = isError && selectedCollege == null
                    )
                }

                // RIGHT COLUMN
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    MinimalInput(lastName, { lastName = it }, "Last Name", isError = isError && lastName.isBlank())

                    // BIRTHDATE INPUT
                    OutlinedTextField(
                        value = birthdate,
                        onValueChange = {},
                        label = { Text("Birthdate") },
                        readOnly = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.small,
                        isError = isError && birthdate.isBlank(),
                        trailingIcon = {
                            Icon(Icons.Default.DateRange, "Select Date", modifier = Modifier.clickable { dateDialogError = null; showDatePicker = true })
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                            focusedLabelColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    // COURSE DROPDOWN (Dependent)
                    MinimalDropdown(
                        label = "Course",
                        options = selectedCollege?.courses ?: emptyList(), // Filter based on selection
                        selectedOption = selectedCourse,
                        onOptionSelected = { course -> selectedCourse = course },
                        displayLabel = { it.name },
                        enabled = selectedCollege != null, // Disable if no college selected
                        isError = isError && selectedCourse == null
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // --- FOOTER ---
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Feedback Message
                Box(modifier = Modifier.weight(1f).padding(end = 16.dp)) {
                    feedback?.let { message ->
                        Surface(
                            color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = message,
                                color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                // Save Button
                Button(
                    onClick = {
                        // VALIDATION
                        if (firstName.isBlank() || lastName.isBlank() || yearLevel.isBlank() ||
                            selectedCollege == null || selectedCourse == null || birthdate.isBlank()) {
                            isError = true
                            feedback = "Unable to save. Please fill in all required fields."
                            return@Button
                        }

                        // SAVE
                        coroutineScope.launch {
                            try {
                                val student = Student(
                                    id = 0L,
                                    firstName = firstName,
                                    lastName = lastName,
                                    yearlevel = yearLevel,
                                    department = selectedCollege!!.name, // Extract String Name
                                    course = selectedCourse!!.name,       // Extract String Name
                                    birthdate = birthdate
                                )
                                viewModel.createStudent(student)
                                feedback = "Student record created successfully."
                                isError = false

                                // Reset Form
                                firstName = ""
                                lastName = ""
                                yearLevel = ""
                                selectedCollege = null
                                selectedCourse = null
                                birthdate = ""
                            } catch (e: Exception) {
                                feedback = "Error: ${e.message}"
                                isError = true
                            }
                        }
                    },
                    shape = MaterialTheme.shapes.small,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.height(48.dp).width(160.dp)
                ) {
                    Text("Save Record", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

// --- HELPER COMPOSABLES ---

@Composable
fun MinimalInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isNumber: Boolean = false,
    isError: Boolean = false
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        isError = isError,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.small,
        keyboardOptions = if (isNumber) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> MinimalDropdown(
    label: String,
    options: List<T>,
    selectedOption: T?,
    onOptionSelected: (T) -> Unit,
    displayLabel: (T) -> String,
    enabled: Boolean = true,
    isError: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { if (enabled) expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = if (selectedOption != null) displayLabel(selectedOption) else "",
            onValueChange = {},
            readOnly = true,
            enabled = enabled,
            label = { Text(label) },
            isError = isError,
            trailingIcon = {
                Icon(
                    if (expanded) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
                    null
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
            ),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(displayLabel(option), style = MaterialTheme.typography.bodyMedium) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
            if (options.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No options available", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline) },
                    onClick = { expanded = false }
                )
            }
        }
    }
}