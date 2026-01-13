package com.rhyn.quizzy.ui

import android.Manifest
import android.content.pm.PackageManager
import android.util.Size
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.rhyn.quizzy.theme.QuizzyTheme
import java.util.concurrent.Executors

// --- THEME COLORS ---
private val OverlayColor = Color(0x99000000)
private val DirtyWhite = Color(0xFFF2F2F0)
private val JetBlack = Color(0xFF1A1A1A)

private enum class StudentScreenState {
    HOME, SCANNING
}

@Composable
fun StudentMainScreen(
    onActivityFound: (String) -> Unit,
    connectionString: String,
    onConnectionStringChange: (String) -> Unit
) {
    var screenState by remember { mutableStateOf(StudentScreenState.HOME) }
    val context = LocalContext.current

    // Permission Launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                screenState = StudentScreenState.SCANNING
            }
        }
    )

    QuizzyTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (screenState) {
                StudentScreenState.HOME -> {
                    StudentHomeContent(
                        onStartScanClick = {
                            // Check permission before scanning
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                                screenState = StudentScreenState.SCANNING
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        connectionString = connectionString,
                        onConnectionStringChange = onConnectionStringChange
                    )
                }
                StudentScreenState.SCANNING -> {
                    StudentScanScreenContent(
                        onBackClick = { screenState = StudentScreenState.HOME },
                        onScanSuccess = { result ->
                            screenState = StudentScreenState.HOME
                            onActivityFound(result)
                        }
                    )
                }
            }
        }
    }
}

// ==========================================
// 1. HOME SCREEN (With Settings)
// ==========================================
@Composable
private fun StudentHomeContent(
    onStartScanClick: () -> Unit,
    connectionString: String,
    onConnectionStringChange: (String) -> Unit
) {
    var showSettingsDialog by remember { mutableStateOf(false) }

    // --- SETTINGS DIALOG ---
    if (showSettingsDialog) {
        var tempString by remember { mutableStateOf(connectionString) }

        AlertDialog(
            onDismissRequest = { showSettingsDialog = false },
            title = { Text("Connection Settings") },
            text = {
                Column {
                    Text(
                        "Server Address (IP:Port)",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = tempString,
                        onValueChange = { tempString = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        // Allow full keyboard for IP and Port characters
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                        placeholder = { Text("e.g. 192.168.1.5:8080") }
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Important Message
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                            Text(
                                "⚠️",
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                "Ensure your device is connected to the SAME Wi-Fi network as the teacher's laptop to work.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onConnectionStringChange(tempString)
                    showSettingsDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettingsDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Main Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .systemBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Icon(
                imageVector = Icons.Default.QrCode,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Generic Greeting
            Text(
                text = "Hello, Student",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Get ready to join. Scan the QR code provided by your instructor to begin.",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onStartScanClick,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Icon(Icons.Default.QrCode, contentDescription = null)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = "SCAN QR CODE",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // --- SETTINGS ICON (TOP RIGHT) ---
        IconButton(
            onClick = { showSettingsDialog = true },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 48.dp, end = 16.dp) // Adjust for status bar overlap if needed
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )
        }
    }
}
// ==========================================
// 2. CAMERA & SCANNER UI
// ==========================================
@Composable
private fun StudentScanScreenContent(
    onBackClick: () -> Unit,
    onScanSuccess: (String) -> Unit
) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {

        // --- REAL CAMERA IMPLEMENTATION ---
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            onScanResult = onScanSuccess
        )

        // --- UI OVERLAY ---
        ScannerOverlayDrawing()

        // --- CONTROLS ---
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .padding(16.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = JetBlack.copy(alpha = 0.5f),
                    contentColor = DirtyWhite
                )
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    color = JetBlack.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text(
                        text = "Align QR code within the frame",
                        style = MaterialTheme.typography.labelMedium,
                        color = DirtyWhite,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}

// ==========================================
// 3. CAMERAX IMPLEMENTATION
// ==========================================
@OptIn(ExperimentalGetImage::class)
@Composable
fun CameraPreview(
    modifier: Modifier = Modifier,
    onScanResult: (String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    // CameraX Preview View
    val previewView = remember { PreviewView(context) }

    // Callback Control (avoid multiple triggers)
    val currentOnScanResult by rememberUpdatedState(onScanResult)
    var hasScanned by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            // 1. Preview Use Case
            val preview = Preview.Builder().build()
            preview.surfaceProvider = previewView.surfaceProvider

            // 2. Image Analysis Use Case (QR Detection)
            val imageAnalysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setTargetResolution(Size(1280, 720))
                .build()

            imageAnalysis.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                processImageProxy(imageProxy) { result ->
                    if (!hasScanned) {
                        hasScanned = true
                        currentOnScanResult(result)
                    }
                }
            }

            // 3. Bind Lifecycle
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageAnalysis
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(context))
    }

    AndroidView(
        factory = { previewView },
        modifier = modifier
    )
}

// ==========================================
// 4. ML KIT ANALYZER LOGIC
// ==========================================
@OptIn(ExperimentalGetImage::class)
private fun processImageProxy(
    imageProxy: ImageProxy,
    onSuccess: (String) -> Unit
) {
    val mediaImage = imageProxy.image
    if (mediaImage != null) {
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        // Configure for QR Codes only
        val options = BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()

        val scanner = BarcodeScanning.getClient(options)

        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                for (barcode in barcodes) {
                    barcode.rawValue?.let { value ->
                        onSuccess(value)
                    }
                }
            }
            .addOnCompleteListener {
                imageProxy.close() // Important: Close proxy to allow next frame
            }
    } else {
        imageProxy.close()
    }
}

// ==========================================
// 5. OVERLAY DRAWING
// ==========================================
@Composable
private fun ScannerOverlayDrawing() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val scanSize = 280.dp.toPx()
        val left = (size.width - scanSize) / 2
        val top = (size.height - scanSize) / 2
        val right = left + scanSize
        val bottom = top + scanSize

        drawRect(OverlayColor, topLeft = Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(size.width, top))
        drawRect(OverlayColor, topLeft = Offset(0f, bottom), size = androidx.compose.ui.geometry.Size(size.width, size.height - bottom))
        drawRect(OverlayColor, topLeft = Offset(0f, top), size = androidx.compose.ui.geometry.Size(left, scanSize))
        drawRect(OverlayColor, topLeft = Offset(right, top), size = androidx.compose.ui.geometry.Size(size.width - right, scanSize))

        val cornerLength = 30.dp.toPx()
        val strokeWidth = 4.dp.toPx()
        val cornerColor = DirtyWhite

        drawLine(cornerColor, Offset(left, top), Offset(left + cornerLength, top), strokeWidth)
        drawLine(cornerColor, Offset(left, top), Offset(left, top + cornerLength), strokeWidth)
        drawLine(cornerColor, Offset(right, top), Offset(right - cornerLength, top), strokeWidth)
        drawLine(cornerColor, Offset(right, top), Offset(right, top + cornerLength), strokeWidth)
        drawLine(cornerColor, Offset(left, bottom), Offset(left + cornerLength, bottom), strokeWidth)
        drawLine(cornerColor, Offset(left, bottom), Offset(left, bottom - cornerLength), strokeWidth)
        drawLine(cornerColor, Offset(right, bottom), Offset(right - cornerLength, bottom), strokeWidth)
        drawLine(cornerColor, Offset(right, bottom), Offset(right, bottom - cornerLength), strokeWidth)
    }
}