// file: src/jvmMain/kotlin/com/rhyn/quizzy/client/ui/main/ManageAdminsScreen.kt

package com.rhyn.quizzy.client.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.model.Admin
import com.rhyn.quizzy.client.viewmodel.AdminViewModel
import com.rhyn.quizzy.theme.QuizzyTheme

@Composable
fun ManageAdminsScreen(viewModel: AdminViewModel) {
    val admins by viewModel.admins.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var adminToEdit by remember { mutableStateOf<Admin?>(null) }

    // Refresh list on entry
    LaunchedEffect(Unit) {
        viewModel.fetchAdmins()
    }

    QuizzyTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(end = 32.dp)
            ) {
                // --- Header ---
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Admin Management",
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Manage system administrators and their access.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }

                    Button(
                        onClick = {
                            adminToEdit = null // Null means "Create Mode"
                            showDialog = true
                        },
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("ADD ADMIN")
                    }
                }

                // --- Admin List ---
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(admins) { admin ->
                        AdminRow(
                            admin = admin,
                            onEdit = {
                                adminToEdit = admin
                                showDialog = true
                            },
                            onDelete = {
                                if (admin.id != null) viewModel.deleteAdmin(admin.id)
                            }
                        )
                    }
                }
            }

            // --- Dialog for Add/Edit ---
            if (showDialog) {
                AdminDialog(
                    adminToEdit = adminToEdit,
                    onDismiss = { showDialog = false },
                    onConfirm = { adminInput ->
                        if (adminToEdit == null) {
                            // Create
                            viewModel.createAdmin(adminInput) { showDialog = false }
                        } else {
                            // Update
                            // Preserve ID from adminToEdit
                            val updated = adminInput.copy(id = adminToEdit!!.id)
                            viewModel.updateAdmin(updated) { showDialog = false }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun AdminRow(
    admin: Admin,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar Placeholder
                Surface(
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }

                Spacer(Modifier.width(16.dp))

                Column {
                    Text(
                        text = admin.fullName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "@${admin.username}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
            }

            Row {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, "Edit", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun AdminDialog(
    adminToEdit: Admin?,
    onDismiss: () -> Unit,
    onConfirm: (Admin) -> Unit
) {
    var fullName by remember { mutableStateOf(adminToEdit?.fullName ?: "") }
    var username by remember { mutableStateOf(adminToEdit?.username ?: "") }
    var password by remember { mutableStateOf("") }

    val isEdit = adminToEdit != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Edit Admin" else "New Admin") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text(if(isEdit) "Password (leave blank to keep)" else "Password") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val admin = Admin(
                        id = null, // ID handled by repo/logic
                        username = username,
                        fullName = fullName,
                        password = password.ifBlank { null }
                    )
                    onConfirm(admin)
                },
                shape = MaterialTheme.shapes.small
            ) {
                Text("SAVE")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = MaterialTheme.shapes.medium
    )
}