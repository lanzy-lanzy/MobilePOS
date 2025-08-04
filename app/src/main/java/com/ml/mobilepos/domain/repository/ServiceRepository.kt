package com.ml.mobilepos.domain.repository

import com.ml.mobilepos.data.database.entities.AppointmentStatus
import com.ml.mobilepos.data.database.entities.Service
import com.ml.mobilepos.data.database.entities.ServiceAppointment
import kotlinx.coroutines.flow.Flow

interface ServiceRepository {
    fun getAllServices(): Flow<List<Service>>
    suspend fun getServiceById(id: String): Service?
    suspend fun insertService(service: Service)
    suspend fun updateService(service: Service)
    suspend fun deleteService(service: Service)
    
    fun getAllAppointments(): Flow<List<ServiceAppointment>>
    fun getTodaysAppointments(): Flow<List<ServiceAppointment>>
    fun getUpcomingAppointments(): Flow<List<ServiceAppointment>>
    fun getCompletedAppointments(): Flow<List<ServiceAppointment>>
    suspend fun getAppointmentById(id: String): ServiceAppointment?
    suspend fun scheduleAppointment(appointment: ServiceAppointment)
    suspend fun updateAppointment(appointment: ServiceAppointment)
    suspend fun updateAppointmentStatus(id: String, status: AppointmentStatus): Boolean
    suspend fun deleteAppointment(appointment: ServiceAppointment)
    fun getAppointmentsByMechanic(mechanicName: String): Flow<List<ServiceAppointment>>
}