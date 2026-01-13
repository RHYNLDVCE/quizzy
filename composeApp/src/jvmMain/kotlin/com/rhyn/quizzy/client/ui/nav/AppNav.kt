package com.rhyn.quizzy.client.ui.nav

import androidx.compose.runtime.*
import com.rhyn.quizzy.client.ui.auth.LoginScreen
import com.rhyn.quizzy.client.ui.main.MainScreen
import com.rhyn.quizzy.client.viewmodel.ActivityStudentViewModel
import com.rhyn.quizzy.client.viewmodel.ActivityViewModel
import com.rhyn.quizzy.client.viewmodel.AdminViewModel
import com.rhyn.quizzy.client.viewmodel.StudentViewModel
import com.rhyn.quizzy.client.viewmodel.QuestionsViewModel
import io.ktor.client.*

@Composable
fun AppNav(
    adminViewModel: AdminViewModel,
    httpClient: HttpClient,
    baseUrl: String
) {
    val navigator = remember { Navigator() }

    // StudentViewModel
    val studentViewModel = remember {
        StudentViewModel(
            client = httpClient,
            baseUrl = baseUrl,
            getToken = { adminViewModel.loginResult.value ?: "" }
        )
    }

    // ActivityViewModel
    val activityViewModel = remember {
        ActivityViewModel(
            client = httpClient,
            baseUrl = baseUrl,
            getToken = { adminViewModel.loginResult.value ?: "" }
        )
    }

    // QuestionsViewModel → Required for adding/editing questions
    val questionsViewModel = remember {
        QuestionsViewModel(
            httpClient = httpClient,
            baseUrl = baseUrl,
            getToken = { adminViewModel.loginResult.value ?: "" },
        )
    }

    val activityStudentViewModel = remember {
        ActivityStudentViewModel(
            httpClient = httpClient,
            baseUrl = baseUrl,
            getToken = { adminViewModel.loginResult.value ?: ""}
            )
    }

    val loginToken by adminViewModel.loginResult.collectAsState()

    LaunchedEffect(loginToken) {
        if (!loginToken.isNullOrEmpty()) {
            navigator.navigateTo(Screen.Dashboard)
        }
    }

    when (navigator.currentScreen) {
        Screen.Login -> LoginScreen(adminViewModel, navigator)

        else -> MainScreen(
            navigator = navigator,
            studentViewModel = studentViewModel,
            activityViewModel = activityViewModel,
            questionsViewModel = questionsViewModel,
            activityStudentViewModel = activityStudentViewModel,
            adminViewModel = adminViewModel
        )
    }
}
