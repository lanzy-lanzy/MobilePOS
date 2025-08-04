package com.ml.mobilepos.presentation.navigation

sealed class NavigationDestinations(val route: String) {
    object Dashboard : NavigationDestinations("dashboard")
    object POS : NavigationDestinations("pos")
    object Inventory : NavigationDestinations("inventory")
    object Services : NavigationDestinations("services")
    object QRScanner : NavigationDestinations("qr_scanner")
    
    // QR Scanner with source parameter
    object QRScannerWithSource : NavigationDestinations("qr_scanner/{source}") {
        fun createRoute(source: String) = "qr_scanner/$source"
    }
    
    // Receipt screen
    object Receipt : NavigationDestinations("receipt/{transactionId}") {
        fun createRoute(transactionId: String) = "receipt/$transactionId"
    }
}