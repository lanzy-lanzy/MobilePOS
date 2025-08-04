package com.ml.mobilepos.di

import android.content.Context
import androidx.room.Room
import com.ml.mobilepos.data.database.AppDatabase
import com.ml.mobilepos.data.database.dao.ItemDao
import com.ml.mobilepos.data.database.dao.ServiceAppointmentDao
import com.ml.mobilepos.data.database.dao.ServiceDao
import com.ml.mobilepos.data.database.dao.TransactionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    @Provides
    fun provideItemDao(database: AppDatabase): ItemDao {
        return database.itemDao()
    }
    
    @Provides
    fun provideServiceDao(database: AppDatabase): ServiceDao {
        return database.serviceDao()
    }
    
    @Provides
    fun provideServiceAppointmentDao(database: AppDatabase): ServiceAppointmentDao {
        return database.serviceAppointmentDao()
    }
    
    @Provides
    fun provideTransactionDao(database: AppDatabase): TransactionDao {
        return database.transactionDao()
    }
}