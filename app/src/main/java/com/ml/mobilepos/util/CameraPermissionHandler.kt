package com.ml.mobilepos.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for handling camera permissions
 */
@Singleton
class CameraPermissionHandler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    companion object {
        const val CAMERA_PERMISSION = Manifest.permission.CAMERA
    }

    /**
     * Checks if camera permission is granted
     * @return true if permission is granted, false otherwise
     */
    fun isCameraPermissionGranted(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            CAMERA_PERMISSION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Requests camera permission using the provided launcher
     * @param permissionLauncher The permission launcher from activity result API
     */
    fun requestCameraPermission(
        permissionLauncher: ManagedActivityResultLauncher<String, Boolean>
    ) {
        permissionLauncher.launch(CAMERA_PERMISSION)
    }

    /**
     * Checks if the user should be shown a rationale for camera permission
     * @param activity The activity context
     * @return true if rationale should be shown, false otherwise
     */
    fun shouldShowCameraPermissionRationale(activity: androidx.activity.ComponentActivity): Boolean {
        return activity.shouldShowRequestPermissionRationale(CAMERA_PERMISSION)
    }
}

/**
 * Data class representing camera permission state
 */
data class CameraPermissionState(
    val isGranted: Boolean = false,
    val shouldShowRationale: Boolean = false,
    val isPermanentlyDenied: Boolean = false
)