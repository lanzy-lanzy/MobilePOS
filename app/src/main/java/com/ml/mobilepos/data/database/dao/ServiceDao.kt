package com.ml.mobilepos.data.database.dao

import androidx.room.*
import com.ml.mobilepos.data.database.entities.Service
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceDao {
    
    @Query("SELECT * FROM services ORDER BY name ASC")
    fun getAllServices(): Flow<List<Service>>
    
    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun getServiceById(id: String): Service?
    
    @Query("SELECT * FROM services WHERE name LIKE '%' || :searchQuery || '%' OR description LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    fun searchServices(searchQuery: String): Flow<List<Service>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: Service)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServices(services: List<Service>)
    
    @Update
    suspend fun updateService(service: Service)
    
    @Delete
    suspend fun deleteService(service: Service)
    
    @Query("DELETE FROM services WHERE id = :id")
    suspend fun deleteServiceById(id: String)
    
    @Query("SELECT COUNT(*) FROM services")
    suspend fun getServiceCount(): Int
}