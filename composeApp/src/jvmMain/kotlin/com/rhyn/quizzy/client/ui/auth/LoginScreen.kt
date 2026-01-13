package com.rhyn.quizzy.client.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.rhyn.quizzy.client.ui.nav.Navigator
import com.rhyn.quizzy.client.viewmodel.AdminViewModel
import com.rhyn.quizzy.theme.QuizzyTheme

// --- YOUR THEME CONSTANTS ---
private val JetBlack = Color(0xFF1A1A1A)
private val PureWhite = Color(0xFFFFFFFF)
private val SoftGrey = Color(0xFFE0E0E0)
private val TextGrey = Color(0xFF666666)

@Composable
fun LoginScreen(viewModel: AdminViewModel, navigator: Navigator) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val error by viewModel.error.collectAsState()

    // --- KEY HANDLER STATE ---
    val usernameFocusRequester = remember { FocusRequester() } // 1. Create requester for username
    val passwordFocusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    // 2. Request focus when the screen launches
    LaunchedEffect(Unit) {
        usernameFocusRequester.requestFocus()
    }

    QuizzyTheme {
        Box(modifier = Modifier.fillMaxSize()) {

            // --- LAYER 1: Background Image ---
            Image(
                painter = painterResource("drawable/background.jpg"),
                contentDescription = "Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // --- LAYER 2: Scrim ---
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
            )

            // --- LAYER 3: Minimal Login Card ---
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(400.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PureWhite,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Header
                        Text(
                            text = "Admin Portal",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = JetBlack
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Sign in to manage Quizzy",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextGrey
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        // Username Input
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it },
                            label = { Text("Username") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Person, null, tint = TextGrey)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(usernameFocusRequester), // 3. Attach requester here
                            shape = RoundedCornerShape(4.dp),
                            singleLine = true,
                            // --- KEY HANDLER 1: NEXT ---
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(
                                onNext = { passwordFocusRequester.requestFocus() }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = JetBlack,
                                unfocusedTextColor = JetBlack,
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedBorderColor = JetBlack,
                                unfocusedBorderColor = SoftGrey,
                                focusedLabelColor = JetBlack,
                                unfocusedLabelColor = TextGrey,
                                cursorColor = JetBlack
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Password Input
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Lock, null, tint = TextGrey)
                            },
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(passwordFocusRequester), // Bind FocusRequester
                            shape = RoundedCornerShape(4.dp),
                            singleLine = true,
                            // --- KEY HANDLER 2: DONE/LOGIN ---
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    focusManager.clearFocus() // Hide keyboard/clear focus
                                    viewModel.login(username, password)
                                }
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = JetBlack,
                                unfocusedTextColor = JetBlack,
                                focusedContainerColor = PureWhite,
                                unfocusedContainerColor = PureWhite,
                                focusedBorderColor = JetBlack,
                                unfocusedBorderColor = SoftGrey,
                                focusedLabelColor = JetBlack,
                                unfocusedLabelColor = TextGrey,
                                cursorColor = JetBlack
                            )
                        )

                        // Error Handling
                        if (!error.isNullOrEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = error!!,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(24.dp))
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Login Button
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                viewModel.login(username, password)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = JetBlack,
                                contentColor = PureWhite
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp)
                        ) {
                            Text(
                                "SIGN IN",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Footer
            Text(
                text = "© 2025 RHYN Devs",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 24.dp)
            )
        }

    }
}