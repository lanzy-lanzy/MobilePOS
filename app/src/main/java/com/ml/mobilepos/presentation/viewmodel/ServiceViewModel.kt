package com.ml.mobilepos.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ml.mobilepos.data.database.entities.AppointmentStatus
import com.ml.mobilepos.data.database.entities.Service
import com.ml.mobilepos.data.database.entities.ServiceAppointment
import com.ml.mobilepos.domain.repository.ServiceRepository
import com.ml.mobilepos.domain.usecase.ScheduleServiceUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ServiceViewModel @Inject constructor(
    private val serviceRepository: ServiceRepository,
    private val scheduleServiceUseCase: ScheduleServiceUseCase
) : ViewModel() {

    // Services data
    private val _availableServices = MutableStateFlow<List<Service>>(emptyList())
    val availableServices: StateFlow<List<Service>> = _availableServices.asStateFlow()

    // Appointment scheduling state management
    private val _allAppointments = MutableStateFlow<List<ServiceAppointment>>(emptyList())
    private val _todaysAppointments = MutableStateFlow<List<ServiceAppointment>>(emptyList())
    private val _upcomingAppointments = MutableStateFlow<List<ServiceAppointment>>(emptyList())
    private val _completedAppointments = MutableStateFlow<List<ServiceAppointment>>(emptyList())

    val allAppointments: StateFlow<List<ServiceAppointment>> = _allAppointments.asStateFlow()
    val todaysAppointments: StateFlow<List<ServiceAppointment>> = _todaysAppointments.asStateFlow()
    val upcomingAppointments: StateFlow<List<ServiceAppointment>> = _upcomingAppointments.asStateFlow()
    val completedAppointments: StateFlow<List<ServiceAppointment>> = _completedAppointments.asStateFlow()

    // Filtering for today's, upcoming, and completed services
    private val _selectedAppointmentFilter = MutableStateFlow(AppointmentFilter.TODAY)
    val selectedAppointmentFilter: StateFlow<AppointmentFilter> = _selectedAppointmentFilter.asStateFlow()

    // Filtered appointments based on selected filter
    val filteredAppointments: StateFlow<List<ServiceAppointment>> = combine(
        _selectedAppointmentFilter,
        _todaysAppointments,
        _upcomingAppointments,
        _completedAppointments
    ) { filter, today, upcoming, completed ->
        when (filter) {
            AppointmentFilter.TODAY -> today
            AppointmentFilter.UPCOMING -> upcoming
            AppointmentFilter.COMPLETED -> completed
            AppointmentFilter.ALL -> _allAppointments.value
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Mechanic assignment logic
    private val _availableMechanics = MutableStateFlow<List<String>>(emptyList())
    val availableMechanics: StateFlow<List<String>> = _availableMechanics

    private val _selectedMechanic = MutableStateFlow<String?>(null)
    val selectedMechanic: StateFlow<String?> = _selectedMechanic

    // UI state management
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    // Appointment operations state
    private val _isSchedulingAppointment = MutableStateFlow(false)
    val isSchedulingAppointment: StateFlow<Boolean> = _isSchedulingAppointment.asStateFlow()

    private val _isUpdatingStatus = MutableStateFlow(false)
    val isUpdatingStatus: StateFlow<Boolean> = _isUpdatingStatus.asStateFlow()

    // Selected appointment for operations
    private val _selectedAppointment = MutableStateFlow<ServiceAppointment?>(null)
    val selectedAppointment: StateFlow<ServiceAppointment?> = _selectedAppointment.asStateFlow()

    // Date formatter for display
    private val dateFormatter = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    enum class AppointmentFilter {
        TODAY, UPCOMING, COMPLETED, ALL
    }

    init {
        loadServices()
        loadAppointments()
        loadMechanics()
    }

    /**
     * Load available services
     */
    private fun loadServices() {
        viewModelScope.launch {
            serviceRepository.getAllServices().collect { services ->
                _availableServices.value = services
            }
        }
    }

    /**
     * Load appointments with filtering
     * Requirements: 2.2
     */
    private fun loadAppointments() {
        viewModelScope.launch {
            // Load all appointments
            serviceRepository.getAllAppointments().collect { appointments ->
                _allAppointments.value = appointments
            }
        }

        viewModelScope.launch {
            // Load today's appointments
            serviceRepository.getTodaysAppointments().collect { appointments ->
                _todaysAppointments.value = appointments.sortedBy { it.scheduledTime }
            }
        }

        viewModelScope.launch {
            // Load upcoming appointments
            serviceRepository.getUpcomingAppointments().collect { appointments ->
                _upcomingAppointments.value = appointments.sortedWith(
                    compareBy<ServiceAppointment> { it.scheduledDate }.thenBy { it.scheduledTime }
                )
            }
        }

        viewModelScope.launch {
            // Load completed appointments
            serviceRepository.getCompletedAppointments().collect { appointments ->
                _completedAppointments.value = appointments.sortedByDescending { it.scheduledDate }
            }
        }
    }

    /**
     * Load available mechanics (hardcoded for now, can be extended to database)
     * Requirements: 2.4
     */
    private fun loadMechanics() {
        // For now, using hardcoded mechanics. This can be extended to load from database
        _availableMechanics.value = listOf(
            "John Smith",
            "Mike Johnson",
            "Sarah Wilson",
            "David Brown",
            "Lisa Davis"
        )
    }

    /**
     * Schedule new service appointment
     * Requirements: 2.1, 2.4
     */
    fun scheduleAppointment(
        serviceId: String,
        customerName: String,
        contactNumber: String,
        vehicleType: String,
        scheduledDate: Long,
        scheduledTime: String,
        mechanicName: String? = null
    ) {
        if (_isSchedulingAppointment.value) return

        viewModelScope.launch {
            _isSchedulingAppointment.value = true
            _isLoading.value = true
            clearMessages()

            try {
                val request = ScheduleServiceUseCase.AppointmentRequest(
                    serviceId = serviceId,
                    customerName = customerName,
                    contactNumber = contactNumber,
                    vehicleType = vehicleType,
                    scheduledDate = scheduledDate,
                    scheduledTime = scheduledTime,
                    mechanicName = mechanicName
                )

                when (val result = scheduleServiceUseCase(request)) {
                    is ScheduleServiceUseCase.Result.Success -> {
                        _successMessage.value = "Service appointment scheduled successfully for ${result.appointment.customerName}"
                        clearSelectedAppointment()
                    }
                    is ScheduleServiceUseCase.Result.ValidationError -> {
                        _errorMessage.value = "${result.field}: ${result.message}"
                    }
                    is ScheduleServiceUseCase.Result.ServiceNotFound -> {
                        _errorMessage.value = "Selected service not found"
                    }
                    is ScheduleServiceUseCase.Result.Error -> {
                        _errorMessage.value = result.message
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to schedule appointment: ${e.message}"
            } finally {
                _isLoading.value = false
                _isSchedulingAppointment.value = false
            }
        }
    }

    /**
     * Update appointment status
     * Requirements: 2.3
     */
    fun updateAppointmentStatus(appointmentId: String, newStatus: AppointmentStatus) {
        if (_isUpdatingStatus.value) return

        viewModelScope.launch {
            _isUpdatingStatus.value = true
            _isLoading.value = true
            clearMessages()

            try {
                when (val result = scheduleServiceUseCase.updateAppointmentStatus(appointmentId, newStatus)) {
                    is ScheduleServiceUseCase.Result.Success -> {
                        val statusText = when (newStatus) {
                            AppointmentStatus.SCHEDULED -> "scheduled"
                            AppointmentStatus.IN_PROGRESS -> "started"
                            AppointmentStatus.COMPLETED -> "completed"
                            AppointmentStatus.CANCELLED -> "cancelled"
                        }
                        _successMessage.value = "Appointment ${statusText} successfully"
                        clearSelectedAppointment()
                    }
                    is ScheduleServiceUseCase.Result.Error -> {
                        _errorMessage.value = result.message
                    }
                    else -> {
                        _errorMessage.value = "Failed to update appointment status"
                    }
                }
            } catch (e: Exception) {
                _errorMessage.value = "Failed to update status: ${e.message}"
            } finally {
                _isLoading.value = false
                _isUpdatingStatus.value = false
            }
        }
    }

    /**
     * Mark appointment as completed
     * Requirements: 2.3
     */
    fun completeAppointment(appointmentId: String) {
        updateAppointmentStatus(appointmentId, AppointmentStatus.COMPLETED)
    }

    /**
     * Mark appointment as in progress
     * Requirements: 2.3
     */
    fun startAppointment(appointmentId: String) {
        updateAppointmentStatus(appointmentId, AppointmentStatus.IN_PROGRESS)
    }

    /**
     * Cancel appointment
     * Requirements: 2.3
     */
    fun cancelAppointment(appointmentId: String) {
        updateAppointmentStatus(appointmentId, AppointmentStatus.CANCELLED)
    }

    /**
     * Set appointment filter
     * Requirements: 2.2
     */
    fun setAppointmentFilter(filter: AppointmentFilter) {
        _selectedAppointmentFilter.value = filter
    }

    /**
     * Select appointment for operations
     */
    fun selectAppointment(appointment: ServiceAppointment) {
        _selectedAppointment.value = appointment
    }

    /**
     * Clear selected appointment
     */
    fun clearSelectedAppointment() {
        _selectedAppointment.value = null
    }

    /**
     * Set selected mechanic
     * Requirements: 2.4
     */
    fun setSelectedMechanic(mechanicName: String?) {
        _selectedMechanic.value = mechanicName
    }

    /**
     * Get service by ID
     */
    suspend fun getServiceById(serviceId: String): Service? {
        return serviceRepository.getServiceById(serviceId)
    }

    /**
     * Get appointment by ID
     */
    suspend fun getAppointmentById(appointmentId: String): ServiceAppointment? {
        return serviceRepository.getAppointmentById(appointmentId)
    }

    /**
     * Get appointments by mechanic
     * Requirements: 2.4
     */
    fun getAppointmentsByMechanic(mechanicName: String) {
        viewModelScope.launch {
            serviceRepository.getAppointmentsByMechanic(mechanicName).collect { appointments ->
                // This could be used for mechanic-specific views
                // For now, we'll just update the filtered appointments if needed
            }
        }
    }

    /**
     * Get appointment count by status
     */
    fun getAppointmentCountByStatus(status: AppointmentStatus): Int {
        return _allAppointments.value.count { it.status == status }
    }

    /**
     * Get today's appointment count
     */
    fun getTodaysAppointmentCount(): Int {
        return _todaysAppointments.value.size
    }

    /**
     * Get upcoming appointment count
     */
    fun getUpcomingAppointmentCount(): Int {
        return _upcomingAppointments.value.size
    }

    /**
     * Get completed appointment count
     */
    fun getCompletedAppointmentCount(): Int {
        return _completedAppointments.value.size
    }

    /**
     * Format appointment date for display
     */
    fun formatAppointmentDate(timestamp: Long): String {
        return dateFormatter.format(Date(timestamp))
    }

    /**
     * Format appointment time for display
     */
    fun formatAppointmentTime(timeString: String): String {
        return try {
            // Assuming timeString is in HH:mm format
            timeString
        } catch (e: Exception) {
            timeString
        }
    }

    /**
     * Get status color for appointment
     */
    fun getStatusDisplayText(status: AppointmentStatus): String {
        return when (status) {
            AppointmentStatus.SCHEDULED -> "Scheduled"
            AppointmentStatus.IN_PROGRESS -> "In Progress"
            AppointmentStatus.COMPLETED -> "Completed"
            AppointmentStatus.CANCELLED -> "Cancelled"
        }
    }

    /**
     * Check if appointment can be started
     */
    fun canStartAppointment(appointment: ServiceAppointment): Boolean {
        return appointment.status == AppointmentStatus.SCHEDULED
    }

    /**
     * Check if appointment can be completed
     */
    fun canCompleteAppointment(appointment: ServiceAppointment): Boolean {
        return appointment.status == AppointmentStatus.IN_PROGRESS ||
               appointment.status == AppointmentStatus.SCHEDULED
    }

    /**
     * Check if appointment can be cancelled
     */
    fun canCancelAppointment(appointment: ServiceAppointment): Boolean {
        return appointment.status == AppointmentStatus.SCHEDULED ||
               appointment.status == AppointmentStatus.IN_PROGRESS
    }

    /**
     * Validate appointment input data
     */
    fun validateAppointmentInput(
        serviceId: String,
        customerName: String,
        contactNumber: String,
        vehicleType: String,
        scheduledDate: Long,
        scheduledTime: String
    ): String? {
        if (serviceId.isBlank()) {
            return "Please select a service"
        }

        if (customerName.isBlank()) {
            return "Customer name is required"
        }

        if (contactNumber.isBlank()) {
            return "Contact number is required"
        }

        if (vehicleType.isBlank()) {
            return "Vehicle type is required"
        }

        if (scheduledDate <= 0) {
            return "Please select a valid date"
        }

        if (scheduledTime.isBlank()) {
            return "Please select a time"
        }

        // Validate contact number format
        if (!isValidContactNumber(contactNumber)) {
            return "Invalid contact number format"
        }

        // Check if date is not in the past (allow today)
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        if (scheduledDate < today) {
            return "Cannot schedule appointment in the past"
        }

        return null // No validation errors
    }

    /**
     * Validate contact number format
     */
    private fun isValidContactNumber(contactNumber: String): Boolean {
        val cleanNumber = contactNumber.trim().replace(Regex("[^\\d+]"), "")
        return cleanNumber.length >= 10 && cleanNumber.matches(Regex("^[+]?[0-9]{10,15}$"))
    }

    /**
     * Clear error message
     */
    fun clearErrorMessage() {
        _errorMessage.value = null
    }

    /**
     * Clear success message
     */
    fun clearSuccessMessage() {
        _successMessage.value = null
    }

    /**
     * Clear all messages
     */
    private fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    /**
     * Refresh appointments data
     */
    fun refreshAppointments() {
        loadAppointments()
    }

    /**
     * Refresh services data
     */
    fun refreshServices() {
        loadServices()
    }

    /**
     * Get next available time slot (helper function)
     */
    fun getNextAvailableTimeSlot(): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.HOUR_OF_DAY, 1)
        calendar.set(Calendar.MINUTE, 0)
        return String.format("%02d:%02d", calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE))
    }
}