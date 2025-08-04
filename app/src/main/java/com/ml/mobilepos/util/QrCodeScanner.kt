package com.ml.mobilepos.util

import android.content.Context
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

/**
 * QR Code scanner using CameraX and ZXing for QR code detection and decoding
 */
@Singleton
class QrCodeScanner @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val multiFormatReader = MultiFormatReader()
    
    private val _scanResult = MutableStateFlow<QrScanResult?>(null)
    val scanResult: StateFlow<QrScanResult?> = _scanResult.asStateFlow()
    
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    
    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null

    init {
        setupMultiFormatReader()
    }

    /**
     * Sets up the MultiFormatReader with QR code specific hints
     */
    private fun setupMultiFormatReader() {
        val hints = hashMapOf<DecodeHintType, Any>().apply {
            put(DecodeHintType.POSSIBLE_FORMATS, listOf(BarcodeFormat.QR_CODE))
            put(DecodeHintType.CHARACTER_SET, "UTF-8")
            put(DecodeHintType.TRY_HARDER, true)
        }
        multiFormatReader.setHints(hints)
    }

    /**
     * Starts the camera and QR code scanning
     * @param lifecycleOwner The lifecycle owner for camera binding
     * @param surfaceProvider The surface provider for camera preview
     * @param onResult Callback for scan results
     */
    suspend fun startScanning(
        lifecycleOwner: LifecycleOwner,
        surfaceProvider: Preview.SurfaceProvider,
        onResult: (QrScanResult) -> Unit = {}
    ) {
        try {
            _isScanning.value = true
            
            val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
            cameraProvider = cameraProviderFuture.get()
            
            // Build the preview use case
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(surfaceProvider)
                }

            // Build the image analysis use case
            val imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .also {
                    it.setAnalyzer(cameraExecutor, QrCodeAnalyzer { result ->
                        _scanResult.value = result
                        onResult(result)
                    })
                }

            // Select back camera as a default
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

            // Unbind use cases before rebinding
            cameraProvider?.unbindAll()

            // Bind use cases to camera
            camera = cameraProvider?.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                imageAnalyzer
            )

        } catch (exc: Exception) {
            _isScanning.value = false
            _scanResult.value = QrScanResult.Error("Failed to start camera: ${exc.message}")
        }
    }

    /**
     * Stops the camera and QR code scanning
     */
    fun stopScanning() {
        _isScanning.value = false
        cameraProvider?.unbindAll()
        camera = null
    }

    /**
     * Clears the current scan result
     */
    fun clearScanResult() {
        _scanResult.value = null
    }

    /**
     * Enables or disables the camera flash
     * @param enabled True to enable flash, false to disable
     */
    fun setFlashEnabled(enabled: Boolean) {
        camera?.cameraControl?.enableTorch(enabled)
    }

    /**
     * Releases resources
     */
    fun release() {
        stopScanning()
        cameraExecutor.shutdown()
    }

    /**
     * Image analyzer for QR code detection
     */
    private inner class QrCodeAnalyzer(
        private val onQrCodeDetected: (QrScanResult) -> Unit
    ) : ImageAnalysis.Analyzer {

        override fun analyze(image: ImageProxy) {
            val buffer = image.planes[0].buffer
            val data = ByteArray(buffer.remaining())
            buffer.get(data)

            val source = PlanarYUVLuminanceSource(
                data,
                image.width,
                image.height,
                0,
                0,
                image.width,
                image.height,
                false
            )

            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))

            try {
                val result = multiFormatReader.decode(binaryBitmap)
                val qrCodeData = result.text
                
                if (qrCodeData.isNotEmpty()) {
                    onQrCodeDetected(QrScanResult.Success(qrCodeData))
                }
            } catch (e: Exception) {
                // No QR code found in this frame, continue scanning
            } finally {
                image.close()
            }
        }
    }
}

/**
 * Sealed class representing QR scan results
 */
sealed class QrScanResult {
    data class Success(val qrCodeData: String) : QrScanResult()
    data class Error(val message: String) : QrScanResult()
}

/**
 * Exception thrown when QR code scanning fails
 */
class QrScanningException(
    message: String,
    cause: Throwable? = null
) : Exception(message, cause)