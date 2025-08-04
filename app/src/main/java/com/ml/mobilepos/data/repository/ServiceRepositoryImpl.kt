package com.ml.mobilepos.data.repository

import com.ml.mobilepos.data.database.dao.ServiceAppointmentDao
import com.ml.mobilepos.data.database.dao.ServiceDao
import com.ml.mobilepos.data.database.entities.AppointmentStatus
import com.ml.mobilepos.data.database.entities.Service
import com.ml.mobilepos.data.database.entities.ServiceAppointment
import com.ml.mobilepos.domain.repository.ServiceRepository
import kotlinx.coroutines.flow.Flow
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ServiceRepositoryImpl @Inject constructor(
    private val serviceDao: ServiceDao,
    private val serviceAppointmentDao: ServiceAppointmentDao
) : ServiceRepository {

    // Service operations
    override fun getAllServices(): Flow<List<Service>> {
        return serviceDao.getAllServices()
    }

    override suspend fun getServiceById(id: String): Service? {
        return try {
            serviceDao.getServiceById(id)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun insertService(service: Service) {
        try {
            serviceDao.insertService(service)
        } catch (e: Exception) {
            throw Exception("Failed to insert service: ${e.message}")
        }
    }

    override suspend fun updateService(service: Service) {
        try {
            serviceDao.updateService(service)
        } catch (e: Exception) {
            throw Exception("Failed to update service: ${e.message}")
        }
    }

    override suspend fun deleteService(service: Service) {
        try {
            serviceDao.deleteService(service)
        } catch (e: Exception) {
            throw Exception("Failed to delete service: ${e.message}")
        }
    }

    // Appointment operations
    override fun getAllAppointments(): Flow<List<ServiceAppointment>> {
        return serviceAppointmentDao.getAllAppointments()
    }

    override fun getTodaysAppointments(): Flow<List<ServiceAppointment>> {
        val todayStart = getTodayStartTimestamp()
        return serviceAppointmentDao.getTodaysAppointments(todayStart)
    }

    override fun getUpcomingAppointments(): Flow<List<ServiceAppointment>> {
        val currentTime = System.currentTimeMillis()
        return serviceAppointmentDao.getUpcomingAppointments(currentTime)
    }

    override fun getCompletedAppointments(): Flow<List<ServiceAppointment>> {
        return serviceAppointmentDao.getAppointmentsByStatus(AppointmentStatus.COMPLETED)
    }

    override suspend fun getAppointmentById(id: String): ServiceAppointment? {
        return try {
            serviceAppointmentDao.getAppointmentById(id)
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun scheduleAppointment(appointment: ServiceAppointment) {
        try {
            val appointmentWithTimestamp = appointment.copy(
                createdAt = System.currentTimeMillis()
            )
            serviceAppointmentDao.insertAppointment(appointmentWithTimestamp)
        } catch (e: Exception) {
            throw Exception("Failed to schedule appointment: ${e.message}")
        }
    }

    override suspend fun updateAppointment(appointment: ServiceAppointment) {
        try {
            serviceAppointmentDao.updateAppointment(appointment)
        } catch (e: Exception) {
            throw Exception("Failed to update appointment: ${e.message}")
        }
    }

    override suspend fun updateAppointmentStatus(id: String, status: AppointmentStatus): Boolean {
        return try {
            serviceAppointmentDao.updateAppointmentStatus(id, status)
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun deleteAppointment(appointment: ServiceAppointment) {
        try {
            serviceAppointmentDao.deleteAppointment(appointment)
        } catch (e: Exception) {
            throw Exception("Failed to delete appointment: ${e.message}")
        }
    }

    override fun getAppointmentsByMechanic(mechanicName: String): Flow<List<ServiceAppointment>> {
        return serviceAppointmentDao.getAppointmentsByMechanic(mechanicName)
    }

    private fun getTodayStartTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}