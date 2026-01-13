package com.rhyn.quizzy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rhyn.quizzy.ui.StudentMainScreen
import com.rhyn.quizzy.ui.QuizScreen
import com.rhyn.quizzy.viewmodel.StudentQuizViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var qrCodeResult by remember { mutableStateOf<String?>(null) }
            val viewModel: StudentQuizViewModel = viewModel()

            // Collect the Connection String (IP:Port)
            val connectionString by viewModel.connectionString.collectAsState()

            if (qrCodeResult == null) {
                StudentMainScreen(
                    onActivityFound = { result ->
                        qrCodeResult = result
                    },
                    connectionString = connectionString,
                    onConnectionStringChange = { newString ->
                        viewModel.connectionString.value = newString
                    }
                )
            } else {
                QuizScreen(
                    qrResult = qrCodeResult!!,
                    viewModel = viewModel,
                    onBack = {
                        viewModel.resetState()
                        qrCodeResult = null
                    }
                )
            }
        }
    }
}