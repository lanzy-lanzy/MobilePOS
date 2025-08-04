package com.ml.mobilepos.domain.usecase

import com.ml.mobilepos.data.database.entities.AppointmentStatus
import com.ml.mobilepos.data.database.entities.Service
import com.ml.mobilepos.data.database.entities.ServiceAppointment
import com.ml.mobilepos.domain.repository.ServiceRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class ScheduleServiceUseCaseTest {
    
    private lateinit var serviceRepository: ServiceRepository
    private lateinit var scheduleServiceUseCase: ScheduleServiceUseCase
    
    @Before
    fun setup() {
        serviceRepository = mockk()
        scheduleServiceUseCase = ScheduleServiceUseCase(serviceRepository)
    }
    
    @Test
    fun `invoke with valid request schedules appointment successfully`() = runTest {
        // Given
        val request = ScheduleServiceUseCase.AppointmentRequest(
            serviceId = "service1",
            customerName = "John Doe",
            contactNumber = "1234567890",
            vehicleType = "Car",
            scheduledDate = System.currentTimeMillis(),
            scheduledTime = "10:00 AM",
            mechanicName = "Mike"
        )
        
        val service = Service(
            id = "service1",
            name = "Oil Change",
            description = "Regular oil change service",
            estimatedDuration = 30,
            price = 50.0
        )
        
        coEvery { serviceRepository.getServiceById("service1") } returns service
        coEvery { serviceRepository.scheduleAppointment(any()) } just Runs
        
        // When
        val result = scheduleServiceUseCase(request)
        
        // Then
        assertTrue(result is ScheduleServiceUseCase.Result.Success)
        val appointment = (result as ScheduleServiceUseCase.Result.Success).appointment
        assertEquals("service1", appointment.serviceId)
        assertEquals("John Doe", appointment.customerName)
        assertEquals("1234567890", appointment.contactNumber)
        assertEquals("Car", appointment.vehicleType)
        assertEquals("10:00 AM", appointment.scheduledTime)
        assertEquals("Mike", appointment.mechanicName)
        assertEquals(AppointmentStatus.SCHEDULED, appointment.status)
        
        coVerify { serviceRepository.scheduleAppointment(any()) }
    }
    
    @Test
    fun `invoke with non-existent service returns ServiceNotFound`() = runTest {
        // Given
        val request = ScheduleServiceUseCase.AppointmentRequest(
            serviceId = "nonexistent",
            customerName = "John Doe",
            contactNumber = "1234567890",
            vehicleType = "Car",
            scheduledDate = System.currentTimeMillis(),
            scheduledTime = "10:00 AM"
        )
        
        coEvery { serviceRepository.getServiceById("nonexistent") } returns null
        
        // When
        val result = scheduleServiceUseCase(request)
        
        // Then
        assertTrue(result is ScheduleServiceUseCase.Result.ServiceNotFound)
        assertEquals("nonexistent", (result as ScheduleServiceUseCase.Result.ServiceNotFound).serviceId)
    }
    
    @Test
    fun `invoke with blank customer name returns ValidationError`() = runTest {
        // Given
        val request = ScheduleServiceUseCase.AppointmentRequest(
            serviceId = "service1",
            customerName = "",
            contactNumber = "1234567890",
            vehicleType = "Car",
            scheduledDate = System.currentTimeMillis(),
            scheduledTime = "10:00 AM"
        )
        
        // When
        val result = scheduleServiceUseCase(request)
        
        // Then
        assertTrue(result is ScheduleServiceUseCase.Result.ValidationError)
        val error = result as ScheduleServiceUseCase.Result.ValidationError
        assertEquals("customerName", error.field)
        assertEquals("Customer name is required", error.message)
    }
    
    @Test
    fun `invoke with invalid contact number returns ValidationError`() = runTest {
        // Given
        val request = ScheduleServiceUseCase.AppointmentRequest(
            serviceId = "service1",
            customerName = "John Doe",
            contactNumber = "123", // Too short
            vehicleType = "Car",
            scheduledDate = System.currentTimeMillis(),
            scheduledTime = "10:00 AM"
        )
        
        // When
        val result = scheduleServiceUseCase(request)
        
        // Then
        assertTrue(result is ScheduleServiceUseCase.Result.ValidationError)
        val error = result as ScheduleServiceUseCase.Result.ValidationError
        assertEquals("contactNumber", error.field)
        assertEquals("Invalid contact number format", error.message)
    }
    
    @Test
    fun `invoke with blank vehicle type returns ValidationError`() = runTest {
        // Given
        val request = ScheduleServiceUseCase.AppointmentRequest(
            serviceId = "service1",
            customerName = "John Doe",
            contactNumber = "1234567890",
            vehicleType = "   ",
            scheduledDate = System.currentTimeMillis(),
            scheduledTime = "10:00 AM"
        )
        
        // When
        val result = scheduleServiceUseCase(request)
        
        // Then
        assertTrue(result is ScheduleServiceUseCase.Result.ValidationError)
        val error = result as ScheduleServiceUseCase.Result.ValidationError
        assertEquals("vehicleType", error.field)
        assertEquals("Vehicle type is required", error.message)
    }
    
    @Test
    fun `updateAppointmentStatus updates status successfully`() = runTest {
        // Given
        val appointmentId = "appointment1"
        val newStatus = AppointmentStatus.COMPLETED
        val updatedAppointment = ServiceAppointment(
            id = appointmentId,
            serviceId = "service1",
            customerName = "John Doe",
            contactNumber = "1234567890",
            vehicleType = "Car",
            scheduledDate = System.currentTimeMillis(),
            scheduledTime = "10:00 AM",
            mechanicName = "Mike",
            status = newStatus,
            createdAt = System.currentTimeMillis()
        )
        
        coEvery { serviceRepository.updateAppointmentStatus(appointmentId, newStatus) } returns true
        coEvery { serviceRepository.getAppointmentById(appointmentId) } returns updatedAppointment
        
        // When
        val result = scheduleServiceUseCase.updateAppointmentStatus(appointmentId, newStatus)
        
        // Then
        assertTrue(result is ScheduleServiceUseCase.Result.Success)
        val appointment = (result as ScheduleServiceUseCase.Result.Success).appointment
        assertEquals(newStatus, appointment.status)
        
        coVerify { serviceRepository.updateAppointmentStatus(appointmentId, newStatus) }
    }
    
    @Test
    fun `updateAppointmentStatus with failed update returns Error`() = runTest {
        // Given
        val appointmentId = "appointment1"
        val newStatus = AppointmentStatus.COMPLETED
        
        coEvery { serviceRepository.updateAppointmentStatus(appointmentId, newStatus) } returns false
        
        // When
        val result = scheduleServiceUseCase.updateAppointmentStatus(appointmentId, newStatus)
        
        // Then
        assertTrue(result is ScheduleServiceUseCase.Result.Error)
        assertEquals("Failed to update appointment status", (result as ScheduleServiceUseCase.Result.Error).message)
    }
}