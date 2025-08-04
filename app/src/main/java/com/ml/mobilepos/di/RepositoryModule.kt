package com.ml.mobilepos.di

import com.ml.mobilepos.data.repository.ItemRepositoryImpl
import com.ml.mobilepos.data.repository.ServiceRepositoryImpl
import com.ml.mobilepos.data.repository.TransactionRepositoryImpl
import com.ml.mobilepos.domain.repository.ItemRepository
import com.ml.mobilepos.domain.repository.ServiceRepository
import com.ml.mobilepos.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    
    @Binds
    @Singleton
    abstract fun bindItemRepository(
        itemRepositoryImpl: ItemRepositoryImpl
    ): ItemRepository
    
    @Binds
    @Singleton
    abstract fun bindServiceRepository(
        serviceRepositoryImpl: ServiceRepositoryImpl
    ): ServiceRepository
    
    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        transactionRepositoryImpl: TransactionRepositoryImpl
    ): TransactionRepository
}