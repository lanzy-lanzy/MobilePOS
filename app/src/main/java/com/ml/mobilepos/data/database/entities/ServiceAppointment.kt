package com.ml.mobilepos.data.database.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.ml.mobilepos.data.database.converters.AppointmentStatusConverter
import java.util.UUID

@Entity(
    tableName = "service_appointments",
    foreignKeys = [
        ForeignKey(
            entity = Service::class,
            parentColumns = ["id"],
            childColumns = ["serviceId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["serviceId"])
    ]
)
@TypeConverters(AppointmentStatusConverter::class)
data class ServiceAppointment(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val serviceId: String,
    val customerName: String,
    val contactNumber: String,
    val vehicleType: String,
    val scheduledDate: Long,
    val scheduledTime: String,
    val mechanicName: String?,
    val status: AppointmentStatus,
    val createdAt: Long = System.currentTimeMillis()
)