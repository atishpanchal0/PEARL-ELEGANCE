package com.example

import com.example.data.backup.BackupRestoreManager
import com.example.data.model.ResidentType
import com.example.data.model.VehicleEntity
import com.example.data.model.VehicleType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun `test backup json creation and restoration cycle`() {
        val testVehicles = listOf(
            VehicleEntity(
                id = 1L,
                vehicleType = VehicleType.FOUR_WHEELER.name,
                registrationNumber = "MH 12 AB 1234",
                flatNumber = "A-101",
                ownerName = "Rajesh Sharma",
                contactNumber = "+91 98765 43210",
                alternateContactNumber = "+91 98765 11111",
                parkingSlot = "P-101",
                makeModel = "Honda City",
                color = "White",
                stickerNumber = "PE-101",
                residentType = ResidentType.OWNER.name,
                notes = "Primary car"
            ),
            VehicleEntity(
                id = 2L,
                vehicleType = VehicleType.TWO_WHEELER.name,
                registrationNumber = "MH 12 CD 5678",
                flatNumber = "B-202",
                ownerName = "Pooja Patel",
                contactNumber = "+91 98765 22222",
                alternateContactNumber = "",
                parkingSlot = "B-04",
                makeModel = "Activa 6G",
                color = "Black",
                stickerNumber = "PE-B202",
                residentType = ResidentType.TENANT.name,
                notes = ""
            )
        )

        // 1. Export to JSON
        val jsonString = BackupRestoreManager.createBackupJson(testVehicles)
        assertTrue(jsonString.contains("Pearl Elegance"))
        assertTrue(jsonString.contains("MH 12 AB 1234"))
        assertTrue(jsonString.contains("+91 98765 11111"))

        // 2. Parse from JSON
        val parseResult = BackupRestoreManager.parseBackupJson(jsonString)
        assertTrue(parseResult.isSuccess)
        val restoredVehicles = parseResult.getOrThrow()

        assertEquals(2, restoredVehicles.size)
        assertEquals("MH 12 AB 1234", restoredVehicles[0].registrationNumber)
        assertEquals("A-101", restoredVehicles[0].flatNumber)
        assertEquals("+91 98765 11111", restoredVehicles[0].alternateContactNumber)
        assertEquals("MH 12 CD 5678", restoredVehicles[1].registrationNumber)
        assertEquals("B-202", restoredVehicles[1].flatNumber)
    }
}
