package com.ml.mobilepos

import android.app.Application
import com.ml.mobilepos.data.database.DatabaseSeeder
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class MobilePosApplication : Application() {
    
    @Inject
    lateinit var databaseSeeder: DatabaseSeeder
    
    override fun onCreate() {
        super.onCreate()
        
        // Seed database with initial data
        CoroutineScope(Dispatchers.IO).launch {
            databaseSeeder.seedDatabase()
        }
    }
}