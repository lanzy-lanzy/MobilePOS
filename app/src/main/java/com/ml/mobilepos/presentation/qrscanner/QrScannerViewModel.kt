package com.ml.mobilepos.presentation.qrscanner

import androidx.camera.core.Preview
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ml.mobilepos.util.CameraPermissionHandler
import com.ml.mobilepos.util.QrCodeScanner
import com.ml.mobilepos.util.QrScanResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class QrScannerViewModel @Inject constructor(
    private val qrCodeScanner: QrCodeScanner,
    private val cameraPermissionHandler: CameraPermissionHandler
) : ViewModel() {

    private val _uiState = MutableStateFlow(QrScannerUiState())
    val uiState: StateFlow<QrScannerUiState> = _uiState.asStateFlow()

    val scanResult: StateFlow<QrScanResult?> = qrCodeScanner.scanResult
    private val isScanning: StateFlow<Boolean> = qrCodeScanner.isScanning

    init {
        // Check initial permission state
        _uiState.value = _uiState.value.copy(
            hasPermission = cameraPermissionHandler.isCameraPermissionGranted()
        )

        // Observe scanning state
        viewModelScope.launch {
            isScanning.collect { scanning ->
                _uiState.value = _uiState.value.copy(
                    isScanning = scanning,
                    isLoading = false
                )
            }
        }

        // Observe scan results for error handling
        viewModelScope.launch {
            scanResult.collect { result ->
                when (result) {
                    is QrScanResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.message,
                            isLoading = false
                        )
                    }
                    is QrScanResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = null,
                            isLoading = false
                        )
                    }
                    null -> {
                        // No result yet
                    }
                }
            }
        }
    }

    /**
     * Handles the result of camera permission request
     */
    fun onPermissionResult(isGranted: Boolean) {
        _uiState.value = _uiState.value.copy(
            hasPermission = isGranted,
            permissionRequested = true,
            errorMessage = if (!isGranted) "Camera permission is required to scan QR codes" else null
        )
    }

    /**
     * Marks that permission has been requested
     */
    fun onPermissionRequested() {
        _uiState.value = _uiState.value.copy(permissionRequested = true)
    }

    /**
     * Starts QR code scanning
     */
    fun startScanning(lifecycleOwner: LifecycleOwner, surfaceProvider: Preview.SurfaceProvider) {
        if (!_uiState.value.hasPermission) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Camera permission is required"
            )
            return
        }

        _uiState.value = _uiState.value.copy(
            isLoading = true,
            errorMessage = null
        )

        viewModelScope.launch {
            try {
                qrCodeScanner.startScanning(lifecycleOwner, surfaceProvider)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to start camera: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    /**
     * Stops QR code scanning
     */
    fun stopScanning() {
        qrCodeScanner.stopScanning()
        _uiState.value = _uiState.value.copy(
            isScanning = false,
            isLoading = false
        )
    }

    /**
     * Clears the current scan result
     */
    fun clearScanResult() {
        qrCodeScanner.clearScanResult()
    }

    /**
     * Toggles the camera flash
     */
    fun toggleFlash() {
        val newFlashState = !_uiState.value.isFlashOn
        qrCodeScanner.setFlashEnabled(newFlashState)
        _uiState.value = _uiState.value.copy(isFlashOn = newFlashState)
    }

    /**
     * Clears the current error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }

    /**
     * Shows the manual entry dialog
     */
    fun showManualEntryDialog() {
        _uiState.value = _uiState.value.copy(showManualEntryDialog = true)
    }

    /**
     * Hides the manual entry dialog
     */
    fun hideManualEntryDialog() {
        _uiState.value = _uiState.value.copy(showManualEntryDialog = false)
    }

    override fun onCleared() {
        super.onCleared()
        qrCodeScanner.release()
    }
}

/**
 * UI state for QR Scanner screen
 */
data class QrScannerUiState(
    val hasPermission: Boolean = false,
    val permissionRequested: Boolean = false,
    val isScanning: Boolean = false,
    val isLoading: Boolean = false,
    val isFlashOn: Boolean = false,
    val errorMessage: String? = null,
    val showManualEntryDialog: Boolean = false
)