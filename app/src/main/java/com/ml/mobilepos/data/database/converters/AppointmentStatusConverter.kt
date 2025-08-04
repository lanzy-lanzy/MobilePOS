package com.ml.mobilepos.data.database.converters

import androidx.room.TypeConverter
import com.ml.mobilepos.data.database.entities.AppointmentStatus

class AppointmentStatusConverter {
    
    @TypeConverter
    fun fromAppointmentStatus(status: AppointmentStatus): String {
        return status.name
    }
    
    @TypeConverter
    fun toAppointmentStatus(statusString: String): AppointmentStatus {
        return AppointmentStatus.valueOf(statusString)
    }
}