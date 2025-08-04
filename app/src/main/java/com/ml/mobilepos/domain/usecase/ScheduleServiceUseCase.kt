package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.data.database.entities.AppointmentStatus
import com.ml.mobilepos.data.database.entities.ServiceAppointment
import com.ml.mobilepos.domain.repository.ServiceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.*
import javax.inject.Inject

class ScheduleServiceUseCase @Inject constructor(
    private val serviceRepository: ServiceRepository
) {
    
    data class AppointmentRequest(
        val serviceId: String,
        val customerName: String,
        val contactNumber: String,
        val vehicleType: String,
        val scheduledDate: Long,
        val scheduledTime: String,
        val mechanicName: String? = null
    )
    
    sealed class Result {
        data class Success(val appointment: ServiceAppointment) : Result()
        data class ValidationError(val field: String, val message: String) : Result()
        data class ServiceNotFound(val serviceId: String) : Result()
        data class Error(val message: String) : Result()
    }
    
    suspend operator fun invoke(request: AppointmentRequest): Result = withContext(Dispatchers.IO) {
        try {
            // Validate input data
            val validationResult = validateAppointmentRequest(request)
            if (validationResult != null) {
                return@withContext validationResult
            }
            
            // Verify service exists
            val service = serviceRepository.getServiceById(request.serviceId)
            if (service == null) {
                return@withContext Result.ServiceNotFound(request.serviceId)
            }
            
            // Create appointment
            val appointment = ServiceAppointment(
                id = UUID.randomUUID().toString(),
                serviceId = request.serviceId,
                customerName = request.customerName.trim(),
                contactNumber = request.contactNumber.trim(),
                vehicleType = request.vehicleType.trim(),
                scheduledDate = request.scheduledDate,
                scheduledTime = request.scheduledTime.trim(),
                mechanicName = request.mechanicName?.trim(),
                status = AppointmentStatus.SCHEDULED,
                createdAt = System.currentTimeMillis()
            )
            
            // Schedule the appointment
            serviceRepository.scheduleAppointment(appointment)
            
            Result.Success(appointment)
            
        } catch (e: Exception) {
            Result.Error("Failed to schedule appointment: ${e.message}")
        }
    }
    
    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Result {
        return try {
            val success = serviceRepository.updateAppointmentStatus(appointmentId, status)
            if (success) {
                val appointment = serviceRepository.getAppointmentById(appointmentId)
                if (appointment != null) {
                    Result.Success(appointment)
                } else {
                    Result.Error("Appointment not found after status update")
                }
            } else {
                Result.Error("Failed to update appointment status")
            }
        } catch (e: Exception) {
            Result.Error("Failed to update appointment status: ${e.message}")
        }
    }
    
    private fun validateAppointmentRequest(request: AppointmentRequest): Result.ValidationError? {
        if (request.serviceId.isBlank()) {
            return Result.ValidationError("serviceId", "Service ID is required")
        }
        
        if (request.customerName.isBlank()) {
            return Result.ValidationError("customerName", "Customer name is required")
        }
        
        if (request.contactNumber.isBlank()) {
            return Result.ValidationError("contactNumber", "Contact number is required")
        }
        
        if (request.vehicleType.isBlank()) {
            return Result.ValidationError("vehicleType", "Vehicle type is required")
        }
        
        if (request.scheduledDate <= 0) {
            return Result.ValidationError("scheduledDate", "Valid scheduled date is required")
        }
        
        if (request.scheduledTime.isBlank()) {
            return Result.ValidationError("scheduledTime", "Scheduled time is required")
        }
        
        // Validate contact number format (basic validation)
        if (!isValidContactNumber(request.contactNumber)) {
            return Result.ValidationError("contactNumber", "Invalid contact number format")
        }
        
        return null
    }
    
    private fun isValidContactNumber(contactNumber: String): Boolean {
        val cleanNumber = contactNumber.trim().replace(Regex("[^\\d+]"), "")
        return cleanNumber.length >= 10 && cleanNumber.matches(Regex("^[+]?[0-9]{10,15}$"))
    }
}