package com.ml.mobilepos.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ml.mobilepos.presentation.screen.DashboardScreen
import com.ml.mobilepos.presentation.screen.PosScreen
import com.ml.mobilepos.presentation.screen.ReceiptScreen
import com.ml.mobilepos.presentation.qrscanner.QrScannerScreen
import com.ml.mobilepos.presentation.viewmodel.PosViewModel

@Composable
fun MobilePosNavigation(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = NavigationDestinations.Dashboard.route
    ) {
        composable(NavigationDestinations.Dashboard.route) {
            DashboardScreen(
                onNavigateToPOS = {
                    navController.navigate("pos")
                },
                onNavigateToInventory = {
                    navController.navigate(NavigationDestinations.Inventory.route)
                },
                onNavigateToServices = {
                    navController.navigate(NavigationDestinations.Services.route)
                },
                onNavigateToQRScanner = {
                    navController.navigate(NavigationDestinations.QRScanner.route)
                }
            )
        }
        
        composable("pos") {
            PosScreen(
                onNavigateToQrScanner = {
                    navController.navigate("qr_scanner/pos")
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToReceipt = { transactionId ->
                    navController.navigate("receipt/$transactionId")
                }
            )
        }
        
        composable("pos?qrCode={qrCode}") { backStackEntry ->
            val qrCode = backStackEntry.arguments?.getString("qrCode")
            
            PosScreen(
                onNavigateToQrScanner = {
                    navController.navigate("qr_scanner/pos")
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToReceipt = { transactionId ->
                    navController.navigate("receipt/$transactionId")
                },
                scannedQrCode = qrCode
            )
        }
        
        composable(NavigationDestinations.Inventory.route) {
            // InventoryScreen will be implemented in subtask 6.3
            DashboardScreen(
                onNavigateToPOS = {},
                onNavigateToInventory = {},
                onNavigateToServices = {},
                onNavigateToQRScanner = {}
            )
        }
        
        composable(NavigationDestinations.Services.route) {
            // ServiceScreen will be implemented in subtask 6.4
            DashboardScreen(
                onNavigateToPOS = {},
                onNavigateToInventory = {},
                onNavigateToServices = {},
                onNavigateToQRScanner = {}
            )
        }
        
        composable(NavigationDestinations.QRScanner.route) {
            QrScannerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onQrCodeScanned = { qrCodeData ->
                    // Handle QR code scan result - for now just go back
                    // This will be properly integrated in later tasks
                    navController.popBackStack()
                }
            )
        }
        
        composable("qr_scanner/{source}") { backStackEntry ->
            val source = backStackEntry.arguments?.getString("source") ?: "dashboard"
            
            QrScannerScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onQrCodeScanned = { qrCodeData ->
                    // Handle QR code scan result based on source
                    when (source) {
                        "pos" -> {
                            // Navigate back to POS with QR code data
                            navController.navigate("pos?qrCode=$qrCodeData") {
                                popUpTo("pos") { inclusive = true }
                            }
                        }
                        else -> {
                            // Default behavior - just go back
                            navController.popBackStack()
                        }
                    }
                }
            )
        }
        
        composable("receipt/{transactionId}") { backStackEntry ->
            val transactionId = backStackEntry.arguments?.getString("transactionId") ?: ""
            
            ReceiptScreen(
                transactionId = transactionId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}