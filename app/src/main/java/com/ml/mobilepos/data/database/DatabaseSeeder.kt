package com.ml.mobilepos.data.database

import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.data.database.entities.Service
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DatabaseSeeder @Inject constructor(
    private val database: AppDatabase
) {
    
    suspend fun seedDatabase() {
        withContext(Dispatchers.IO) {
            // Check if database is already seeded
            val itemCount = database.itemDao().getItemCount()
            val serviceCount = database.serviceDao().getServiceCount()
            
            if (itemCount == 0) {
                seedItems()
            }
            
            if (serviceCount == 0) {
                seedServices()
            }
        }
    }
    
    private suspend fun seedItems() {
        val sampleItems = listOf(
            Item(
                name = "Engine Oil 5W-30",
                category = "Lubricants",
                price = 25.99,
                quantity = 50,
                qrCode = "ENG_OIL_5W30_001"
            ),
            Item(
                name = "Brake Pads - Front",
                category = "Brake System",
                price = 89.99,
                quantity = 20,
                qrCode = "BRAKE_PADS_FRONT_001"
            ),
            Item(
                name = "Air Filter",
                category = "Filters",
                price = 15.99,
                quantity = 30,
                qrCode = "AIR_FILTER_001"
            ),
            Item(
                name = "Spark Plugs Set",
                category = "Ignition",
                price = 45.99,
                quantity = 25,
                qrCode = "SPARK_PLUGS_SET_001"
            ),
            Item(
                name = "Battery 12V",
                category = "Electrical",
                price = 129.99,
                quantity = 15,
                qrCode = "BATTERY_12V_001"
            ),
            Item(
                name = "Transmission Fluid",
                category = "Lubricants",
                price = 19.99,
                quantity = 40,
                qrCode = "TRANS_FLUID_001"
            ),
            Item(
                name = "Brake Fluid DOT 4",
                category = "Brake System",
                price = 12.99,
                quantity = 35,
                qrCode = "BRAKE_FLUID_DOT4_001"
            ),
            Item(
                name = "Fuel Filter",
                category = "Filters",
                price = 22.99,
                quantity = 18,
                qrCode = "FUEL_FILTER_001"
            ),
            Item(
                name = "Radiator Coolant",
                category = "Cooling System",
                price = 16.99,
                quantity = 28,
                qrCode = "RADIATOR_COOLANT_001"
            ),
            Item(
                name = "Windshield Wipers",
                category = "Accessories",
                price = 24.99,
                quantity = 22,
                qrCode = "WINDSHIELD_WIPERS_001"
            )
        )
        
        database.itemDao().insertItems(sampleItems)
    }
    
    private suspend fun seedServices() {
        val sampleServices = listOf(
            Service(
                name = "Oil Change",
                description = "Complete engine oil and filter change service",
                estimatedDuration = 30,
                price = 49.99
            ),
            Service(
                name = "Brake Inspection",
                description = "Comprehensive brake system inspection and maintenance",
                estimatedDuration = 45,
                price = 75.00
            ),
            Service(
                name = "Tire Rotation",
                description = "Professional tire rotation and pressure check",
                estimatedDuration = 25,
                price = 35.00
            ),
            Service(
                name = "Battery Test",
                description = "Battery performance test and terminal cleaning",
                estimatedDuration = 20,
                price = 25.00
            ),
            Service(
                name = "Engine Diagnostic",
                description = "Computer diagnostic scan for engine issues",
                estimatedDuration = 60,
                price = 89.99
            ),
            Service(
                name = "Transmission Service",
                description = "Transmission fluid change and inspection",
                estimatedDuration = 90,
                price = 149.99
            ),
            Service(
                name = "Air Filter Replacement",
                description = "Engine and cabin air filter replacement",
                estimatedDuration = 15,
                price = 29.99
            ),
            Service(
                name = "Coolant Flush",
                description = "Complete cooling system flush and refill",
                estimatedDuration = 75,
                price = 99.99
            ),
            Service(
                name = "Spark Plug Replacement",
                description = "Replace spark plugs and ignition system check",
                estimatedDuration = 40,
                price = 79.99
            ),
            Service(
                name = "General Inspection",
                description = "Comprehensive vehicle safety and performance inspection",
                estimatedDuration = 120,
                price = 125.00
            )
        )
        
        database.serviceDao().insertServices(sampleServices)
    }
}