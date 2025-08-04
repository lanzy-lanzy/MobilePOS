package com.ml.mobilepos.data.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import android.content.Context
import com.ml.mobilepos.data.database.converters.AppointmentStatusConverter
import com.ml.mobilepos.data.database.converters.TransactionItemConverter
import com.ml.mobilepos.data.database.dao.ItemDao
import com.ml.mobilepos.data.database.dao.ServiceAppointmentDao
import com.ml.mobilepos.data.database.dao.ServiceDao
import com.ml.mobilepos.data.database.dao.TransactionDao
import com.ml.mobilepos.data.database.entities.Item
import com.ml.mobilepos.data.database.entities.Service
import com.ml.mobilepos.data.database.entities.ServiceAppointment
import com.ml.mobilepos.data.database.entities.Transaction

@Database(
    entities = [
        Item::class,
        Service::class,
        ServiceAppointment::class,
        Transaction::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    AppointmentStatusConverter::class,
    TransactionItemConverter::class
)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun itemDao(): ItemDao
    abstract fun serviceDao(): ServiceDao
    abstract fun serviceAppointmentDao(): ServiceAppointmentDao
    abstract fun transactionDao(): TransactionDao
    
    companion object {
        const val DATABASE_NAME = "jetzl_pos_database"
        
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DATABASE_NAME
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}