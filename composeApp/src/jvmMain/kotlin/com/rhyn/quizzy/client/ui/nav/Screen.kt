package com.rhyn.quizzy.client.ui.nav

sealed class Screen {
    object Login : Screen()
    object Dashboard : Screen()
    object ManageStudents : Screen()
    object ManageActivities : Screen()
    object ManageAdmins : Screen()
    object Settings : Screen()
}
