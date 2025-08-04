package com.ml.mobilepos.data.database.dao

import androidx.room.*
import com.ml.mobilepos.data.database.entities.AppointmentStatus
import com.ml.mobilepos.data.database.entities.ServiceAppointment
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceAppointmentDao {
    
    @Query("SELECT * FROM service_appointments ORDER BY scheduledDate ASC, scheduledTime ASC")
    fun getAllAppointments(): Flow<List<ServiceAppointment>>
    
    @Query("SELECT * FROM service_appointments WHERE id = :id")
    suspend fun getAppointmentById(id: String): ServiceAppointment?
    
    @Query("SELECT * FROM service_appointments WHERE scheduledDate = :date ORDER BY scheduledTime ASC")
    fun getAppointmentsByDate(date: Long): Flow<List<ServiceAppointment>>
    
    @Query("SELECT * FROM service_appointments WHERE scheduledDate = :todayDate ORDER BY scheduledTime ASC")
    fun getTodaysAppointments(todayDate: Long): Flow<List<ServiceAppointment>>
    
    @Query("SELECT * FROM service_appointments WHERE scheduledDate > :currentDate ORDER BY scheduledDate ASC, scheduledTime ASC")
    fun getUpcomingAppointments(currentDate: Long): Flow<List<ServiceAppointment>>
    
    @Query("SELECT * FROM service_appointments WHERE status = :status ORDER BY scheduledDate ASC, scheduledTime ASC")
    fun getAppointmentsByStatus(status: AppointmentStatus): Flow<List<ServiceAppointment>>
    
    @Query("SELECT * FROM service_appointments WHERE mechanicName = :mechanicName ORDER BY scheduledDate ASC, scheduledTime ASC")
    fun getAppointmentsByMechanic(mechanicName: String): Flow<List<ServiceAppointment>>
    
    @Query("SELECT * FROM service_appointments WHERE customerName LIKE '%' || :searchQuery || '%' OR contactNumber LIKE '%' || :searchQuery || '%' OR vehicleType LIKE '%' || :searchQuery || '%' ORDER BY scheduledDate ASC")
    fun searchAppointments(searchQuery: String): Flow<List<ServiceAppointment>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: ServiceAppointment)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointments(appointments: List<ServiceAppointment>)
    
    @Update
    suspend fun updateAppointment(appointment: ServiceAppointment)
    
    @Query("UPDATE service_appointments SET status = :status WHERE id = :appointmentId")
    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus)
    
    @Delete
    suspend fun deleteAppointment(appointment: ServiceAppointment)
    
    @Query("DELETE FROM service_appointments WHERE id = :id")
    suspend fun deleteAppointmentById(id: String)
    
    @Query("SELECT COUNT(*) FROM service_appointments")
    suspend fun getAppointmentCount(): Int
    
    @Query("SELECT COUNT(*) FROM service_appointments WHERE status = :status")
    suspend fun getAppointmentCountByStatus(status: AppointmentStatus): Int
    
    @Query("SELECT DISTINCT mechanicName FROM service_appointments WHERE mechanicName IS NOT NULL ORDER BY mechanicName ASC")
    fun getAllMechanics(): Flow<List<String>>
}