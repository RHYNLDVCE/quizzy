package com.rhyn.quizzy.client.ui.main.student

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import com.rhyn.quizzy.client.model.Student
import com.rhyn.quizzy.client.viewmodel.StudentViewModel

@Composable
fun ManageStudentsScreen(viewModel: StudentViewModel, action: String) {
    var selectedStudent by remember { mutableStateOf<Student?>(null) }
    LaunchedEffect(Unit){
        viewModel.fetchStudents()
    }
    when (action) {
        "Add" -> AddStudentForm(viewModel)
        "Update" -> {
            UpdateStudentScreen(viewModel = viewModel)
        }
        "Delete" -> DeleteStudentScreen(viewModel = viewModel)
        "List" -> ListStudents(viewModel)
    }
}
