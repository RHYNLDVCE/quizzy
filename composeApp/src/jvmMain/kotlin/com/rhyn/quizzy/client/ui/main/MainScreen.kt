// file: src/jvmMain/kotlin/com/rhyn/quizzy/client/ui/main/MainScreen.kt

package com.rhyn.quizzy.client.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.ui.main.activity.ManageActivityScreen
import com.rhyn.quizzy.client.ui.main.student.ListStudents
import com.rhyn.quizzy.client.ui.main.student.ManageStudentsScreen
import com.rhyn.quizzy.client.ui.nav.Navigator
import com.rhyn.quizzy.client.ui.nav.Screen
import com.rhyn.quizzy.client.viewmodel.*
import com.rhyn.quizzy.theme.QuizzyTheme

@Composable
fun MainScreen(
    navigator: Navigator,
    studentViewModel: StudentViewModel,
    activityViewModel: ActivityViewModel,
    questionsViewModel: QuestionsViewModel,
    activityStudentViewModel: ActivityStudentViewModel,
    adminViewModel: AdminViewModel
) {
    // Apply the Theme
    QuizzyTheme {
        var studentMenuExpanded by remember { mutableStateOf(false) }
        var activityMenuExpanded by remember { mutableStateOf(false) }
        var settingsMenuExpanded by remember { mutableStateOf(false) }
        var selectedContent by remember { mutableStateOf("Dashboard") }

        // --- STATE: Logout Confirmation ---
        var showLogoutDialog by remember { mutableStateOf(false) }

        // --- LOGOUT DIALOG ---
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("Confirm Logout") },
                text = { Text("Are you sure you want to log out of the admin portal?") },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            navigator.navigateTo(Screen.Login) // Proceed to Login
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text("Logout")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("Cancel")
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = MaterialTheme.shapes.medium
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background) // Uses DirtyWhite
        ) {
            // --- LEFT SIDEBAR ---
            NavigationDrawer(
                selectedContent = selectedContent,
                studentMenuExpanded = studentMenuExpanded,
                activityMenuExpanded = activityMenuExpanded,
                settingsMenuExpanded = settingsMenuExpanded,
                onToggleStudentMenu = { studentMenuExpanded = !studentMenuExpanded },
                onToggleActivityMenu = { activityMenuExpanded = !activityMenuExpanded },
                onToggleSettingsMenu = { settingsMenuExpanded = !settingsMenuExpanded },
                onSelect = { id ->
                    if (id == "Logout") {
                        // INTERCEPT: Show dialog instead of navigating immediately
                        showLogoutDialog = true
                    } else {
                        selectedContent = id
                        if (id == "Dashboard") navigator.navigateTo(Screen.Dashboard)
                        // Other navigations are handled by switching 'selectedContent' below
                    }
                }
            )

            // --- CONTENT AREA ---
            // Minimal border instead of heavy shadow, sharp corners (8.dp)
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(top = 16.dp, bottom = 16.dp, end = 16.dp),
                shape = MaterialTheme.shapes.large, // Uses the 8.dp shape from theme
                color = MaterialTheme.colorScheme.surface, // Pure White
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Box(modifier = Modifier.padding(32.dp)) {
                    // Title for context
                    Column {
                        when (selectedContent) {
                            "Dashboard" -> DashboardScreen(
                                navigator = navigator,
                                activityViewModel = activityViewModel,
                                studentViewModel = studentViewModel
                            )

                            // Students
                            "AddStudent" -> ManageStudentsScreen(studentViewModel, "Add")
                            "ListStudents" -> ListStudents(studentViewModel)
                            "UpdateStudent" -> ManageStudentsScreen(studentViewModel, "Update")
                            "DeleteStudent" -> ManageStudentsScreen(studentViewModel, "Delete")

                            // Activities
                            "AddActivity" -> ManageActivityScreen(activityViewModel, questionsViewModel, activityStudentViewModel, studentViewModel, "Add")
                            "ListActivity" -> ManageActivityScreen(activityViewModel, questionsViewModel, activityStudentViewModel, studentViewModel, "List")
                            "EditActivity" -> ManageActivityScreen(activityViewModel, questionsViewModel, activityStudentViewModel, studentViewModel, "Edit")
                            "DeleteActivity" -> ManageActivityScreen(activityViewModel, questionsViewModel, activityStudentViewModel, studentViewModel, "Delete")

                            // Settings
                            "GeneralSettings" -> SettingsScreen()
                            "ManageAdmins" -> ManageAdminsScreen(adminViewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NavigationDrawer(
    selectedContent: String,
    studentMenuExpanded: Boolean,
    activityMenuExpanded: Boolean,
    settingsMenuExpanded: Boolean,
    onToggleStudentMenu: () -> Unit,
    onToggleActivityMenu: () -> Unit,
    onToggleSettingsMenu: () -> Unit,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .width(260.dp)
            .fillMaxHeight()
            .padding(16.dp)
    ) {
        // App Title (Minimal Black & White)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 12.dp, top = 12.dp, bottom = 32.dp)
        ) {
            // Sharp Black Box Logo
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(MaterialTheme.colorScheme.primary, shape = MaterialTheme.shapes.extraSmall), // 4.dp corners
                contentAlignment = Alignment.Center
            ) {
                Text("Q", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text("Quizzy", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold))
        }

        // --- Items ---
        DrawerItem("Dashboard", Icons.Default.Dashboard, selectedContent == "Dashboard") { onSelect("Dashboard") }

        Spacer(modifier = Modifier.height(24.dp))
        Text("MANAGEMENT", style = MaterialTheme.typography.labelSmall, color = Color.Gray, modifier = Modifier.padding(start = 12.dp, bottom = 8.dp))

        DrawerGroup("Students", Icons.Default.People, studentMenuExpanded, onToggleStudentMenu) {
            DrawerSubItem("Add Student", selectedContent == "AddStudent") { onSelect("AddStudent") }
            DrawerSubItem("List Students", selectedContent == "ListStudents") { onSelect("ListStudents") }
            DrawerSubItem("Update Student", selectedContent == "UpdateStudent") { onSelect("UpdateStudent") }
            DrawerSubItem("Delete Student", selectedContent == "DeleteStudent") { onSelect("DeleteStudent") }
        }

        DrawerGroup("Activities",
            Icons.AutoMirrored.Filled.Assignment, activityMenuExpanded, onToggleActivityMenu) {
            DrawerSubItem("Add Activity", selectedContent == "AddActivity") { onSelect("AddActivity") }
            DrawerSubItem("List Activities", selectedContent == "ListActivity") { onSelect("ListActivity") }
            DrawerSubItem("Edit Activity", selectedContent == "EditActivity") { onSelect("EditActivity") }
            DrawerSubItem("Delete Activity", selectedContent == "DeleteActivity") { onSelect("DeleteActivity") }
        }

        Spacer(modifier = Modifier.weight(1f))

        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
        Spacer(modifier = Modifier.height(16.dp))

        DrawerGroup("Settings", Icons.Default.Settings, settingsMenuExpanded, onToggleSettingsMenu) {
            DrawerSubItem("General", selectedContent == "GeneralSettings") { onSelect("GeneralSettings") }
            DrawerSubItem("Manage Admins", selectedContent == "ManageAdmins") { onSelect("ManageAdmins") }
            DrawerSubItem("Logout", false, isDestructive = true) { onSelect("Logout") }
        }
    }
}

// --- Minimal Helper Composables ---

@Composable
fun DrawerItem(label: String, icon: ImageVector, isSelected: Boolean, onClick: () -> Unit) {
    val bg = if (isSelected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent
    val contentColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium) // 6.dp corners
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = contentColor, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium, color = contentColor, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium)
    }
}

@Composable
fun DrawerGroup(label: String, icon: ImageVector, isExpanded: Boolean, onClick: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable { onClick() }
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
            Icon(if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown, null, modifier = Modifier.size(16.dp), tint = Color.Gray)
        }
        if (isExpanded) {
            Column(modifier = Modifier.padding(start = 12.dp)) { content() }
        }
    }
}

@Composable
fun DrawerSubItem(label: String, isSelected: Boolean, isDestructive: Boolean = false, onClick: () -> Unit) {
    val color = when {
        isDestructive -> Color(0xFFB00020) // Deep minimal red
        isSelected -> MaterialTheme.colorScheme.primary // Black
        else -> Color.Gray
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small) // 4.dp corners
            .clickable { onClick() }
            .padding(start = 32.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Minimal vertical line indicator instead of a dot
        if (isSelected) {
            Box(modifier = Modifier.size(width = 2.dp, height = 14.dp).background(color))
            Spacer(modifier = Modifier.width(8.dp))
        } else {
            Spacer(modifier = Modifier.width(10.dp))
        }

        Text(label, style = MaterialTheme.typography.bodySmall, color = color, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
    }
}