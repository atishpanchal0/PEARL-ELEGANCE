package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class VehicleType(val label: String, val wheels: Int) {
    FOUR_WHEELER("4 Wheeler (Car/SUV)", 4),
    TWO_WHEELER("2 Wheeler (Bike/Scooter)", 2),
    OTHER("Other Vehicle", 0);

    companion object {
        fun fromString(type: String): VehicleType {
            return entries.find { it.name.equals(type, ignoreCase = true) } ?: FOUR_WHEELER
        }
    }
}

enum class ResidentType(val label: String) {
    OWNER("Flat Owner"),
    TENANT("Tenant / Rented"),
    VISITOR("Guest / Visitor"),
    STAFF("Society Staff / Vendor");

    companion object {
        fun fromString(type: String): ResidentType {
            return entries.find { it.name.equals(type, ignoreCase = true) } ?: OWNER
        }
    }
}

@Entity(
    tableName = "society_vehicles"
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val vehicleType: String = VehicleType.FOUR_WHEELER.name,
    val registrationNumber: String,
    val flatNumber: String,
    val ownerName: String,
    val contactNumber: String,
    val alternateContactNumber: String = "",
    val parkingSlot: String = "",
    val makeModel: String = "",
    val color: String = "",
    val stickerNumber: String = "",
    val residentType: String = ResidentType.OWNER.name,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
