package com.ml.mobilepos.presentation.qrscanner

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ml.mobilepos.util.QrScanResult

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerScreen(
    onNavigateBack: () -> Unit,
    onQrCodeScanned: (String) -> Unit,
    viewModel: QrScannerViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scanResult by viewModel.scanResult.collectAsStateWithLifecycle()
    
    var previewView: PreviewView? by remember { mutableStateOf(null) }
    
    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.onPermissionResult(isGranted)
    }

    // Handle scan results
    LaunchedEffect(scanResult) {
        when (val result = scanResult) {
            is QrScanResult.Success -> {
                onQrCodeScanned(result.qrCodeData)
                viewModel.clearScanResult()
            }
            is QrScanResult.Error -> {
                // Error is handled in UI state
            }
            null -> {
                // No result yet
            }
        }
    }

    // Request permission and start scanning when permission is granted
    LaunchedEffect(uiState.hasPermission) {
        if (uiState.hasPermission && previewView != null) {
            viewModel.startScanning(lifecycleOwner, previewView!!.surfaceProvider)
        }
    }

    // Request permission on first launch
    LaunchedEffect(Unit) {
        if (!uiState.hasPermission && !uiState.permissionRequested) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            viewModel.onPermissionRequested()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Scan QR Code") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Manual entry button
                    IconButton(
                        onClick = { viewModel.showManualEntryDialog() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Manual entry"
                        )
                    }
                    
                    if (uiState.hasPermission && uiState.isScanning) {
                        IconButton(
                            onClick = { viewModel.toggleFlash() }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = if (uiState.isFlashOn) "Turn off flash" else "Turn on flash",
                                tint = if (uiState.isFlashOn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                !uiState.hasPermission -> {
                    PermissionDeniedContent(
                        onRequestPermission = {
                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    )
                }
                uiState.isLoading -> {
                    LoadingContent()
                }
                uiState.errorMessage != null -> {
                    ErrorContent(
                        errorMessage = uiState.errorMessage!!,
                        onRetry = {
                            viewModel.clearError()
                            previewView?.let { preview ->
                                viewModel.startScanning(lifecycleOwner, preview.surfaceProvider)
                            }
                        }
                    )
                }
                else -> {
                    CameraPreviewContent(
                        onPreviewViewCreated = { preview ->
                            previewView = preview
                            if (uiState.hasPermission) {
                                viewModel.startScanning(lifecycleOwner, preview.surfaceProvider)
                            }
                        }
                    )
                }
            }

            // Scanning overlay
            if (uiState.isScanning) {
                ScanningOverlay()
            }
        }
        
        // Manual entry dialog
        if (uiState.showManualEntryDialog) {
            ManualEntryDialog(
                onDismiss = { viewModel.hideManualEntryDialog() },
                onConfirm = { qrCode ->
                    viewModel.hideManualEntryDialog()
                    onQrCodeScanned(qrCode)
                }
            )
        }
    }

    // Handle lifecycle
    DisposableEffect(lifecycleOwner) {
        onDispose {
            viewModel.stopScanning()
        }
    }
}

@Composable
private fun CameraPreviewContent(
    onPreviewViewCreated: (PreviewView) -> Unit
) {
    AndroidView(
        factory = { context ->
            PreviewView(context).apply {
                onPreviewViewCreated(this)
            }
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun ScanningOverlay() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Semi-transparent background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
        )
        
        // Scanning frame
        Box(
            modifier = Modifier
                .size(250.dp)
                .background(Color.Transparent)
        ) {
            // Corner indicators
            val cornerSize = 20.dp
            val cornerThickness = 4.dp
            
            // Top-left corner
            Box(
                modifier = Modifier
                    .size(cornerSize)
                    .align(Alignment.TopStart)
            ) {
                Box(
                    modifier = Modifier
                        .width(cornerSize)
                        .height(cornerThickness)
                        .background(Color.White)
                )
                Box(
                    modifier = Modifier
                        .width(cornerThickness)
                        .height(cornerSize)
                        .background(Color.White)
                )
            }
            
            // Top-right corner
            Box(
                modifier = Modifier
                    .size(cornerSize)
                    .align(Alignment.TopEnd)
            ) {
                Box(
                    modifier = Modifier
                        .width(cornerSize)
                        .height(cornerThickness)
                        .background(Color.White)
                        .align(Alignment.TopEnd)
                )
                Box(
                    modifier = Modifier
                        .width(cornerThickness)
                        .height(cornerSize)
                        .background(Color.White)
                        .align(Alignment.TopEnd)
                )
            }
            
            // Bottom-left corner
            Box(
                modifier = Modifier
                    .size(cornerSize)
                    .align(Alignment.BottomStart)
            ) {
                Box(
                    modifier = Modifier
                        .width(cornerSize)
                        .height(cornerThickness)
                        .background(Color.White)
                        .align(Alignment.BottomStart)
                )
                Box(
                    modifier = Modifier
                        .width(cornerThickness)
                        .height(cornerSize)
                        .background(Color.White)
                        .align(Alignment.BottomStart)
                )
            }
            
            // Bottom-right corner
            Box(
                modifier = Modifier
                    .size(cornerSize)
                    .align(Alignment.BottomEnd)
            ) {
                Box(
                    modifier = Modifier
                        .width(cornerSize)
                        .height(cornerThickness)
                        .background(Color.White)
                        .align(Alignment.BottomEnd)
                )
                Box(
                    modifier = Modifier
                        .width(cornerThickness)
                        .height(cornerSize)
                        .background(Color.White)
                        .align(Alignment.BottomEnd)
                )
            }
        }
        
        // Instructions text
        Text(
            text = "Position QR code within the frame",
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 100.dp)
                .background(
                    Color.Black.copy(alpha = 0.7f),
                    RoundedCornerShape(8.dp)
                )
                .padding(16.dp)
        )
    }
}

@Composable
private fun PermissionDeniedContent(
    onRequestPermission: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Camera Permission Required",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "To scan QR codes, please grant camera permission.",
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onRequestPermission,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Grant Permission")
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Starting camera...",
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

@Composable
private fun ErrorContent(
    errorMessage: String,
    onRetry: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Camera Error",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.error
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Retry")
        }
    }
}

@Composable
private fun ManualEntryDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var qrCodeText by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Manual QR Code Entry",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                
                Text(
                    text = "Enter the QR code data manually if scanning is not working:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                OutlinedTextField(
                    value = qrCodeText,
                    onValueChange = { 
                        qrCodeText = it
                        isError = false
                    },
                    label = { Text("QR Code Data") },
                    placeholder = { Text("Enter QR code content") },
                    isError = isError,
                    supportingText = if (isError) {
                        { Text("Please enter a valid QR code") }
                    } else null,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (qrCodeText.isNotBlank()) {
                                onConfirm(qrCodeText.trim())
                            } else {
                                isError = true
                            }
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    
                    Button(
                        onClick = {
                            if (qrCodeText.isNotBlank()) {
                                onConfirm(qrCodeText.trim())
                            } else {
                                isError = true
                            }
                        }
                    ) {
                        Text("Confirm")
                    }
                }
            }
        }
    }
}