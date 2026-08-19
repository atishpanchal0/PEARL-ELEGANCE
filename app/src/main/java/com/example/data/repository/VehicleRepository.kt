package com.example.data.repository

import com.example.data.local.VehicleDao
import com.example.data.model.VehicleEntity
import kotlinx.coroutines.flow.Flow

class VehicleRepository(private val vehicleDao: VehicleDao) {

    val allVehicles: Flow<List<VehicleEntity>> = vehicleDao.getAllVehicles()

    fun searchVehicles(query: String): Flow<List<VehicleEntity>> {
        return if (query.isBlank()) {
            vehicleDao.getAllVehicles()
        } else {
            vehicleDao.searchVehicles(query.trim())
        }
    }

    suspend fun getVehicleById(id: Long): VehicleEntity? {
        return vehicleDao.getVehicleById(id)
    }

    /**
     * Smart insertion: If vehicle with same registration exists, updates it without creating duplicates.
     */
    suspend fun insertVehicle(vehicle: VehicleEntity): Long {
        val cleanReg = vehicle.registrationNumber.trim().uppercase()
        val existing = vehicleDao.getVehicleByRegistration(cleanReg)
        return if (existing != null) {
            val updated = vehicle.copy(
                id = existing.id,
                registrationNumber = cleanReg,
                flatNumber = vehicle.flatNumber.trim().uppercase()
            )
            vehicleDao.updateVehicle(updated)
            existing.id
        } else {
            vehicleDao.insertVehicle(
                vehicle.copy(
                    id = 0L,
                    registrationNumber = cleanReg,
                    flatNumber = vehicle.flatNumber.trim().uppercase()
                )
            )
        }
    }

    suspend fun updateVehicle(vehicle: VehicleEntity) {
        val cleanReg = vehicle.registrationNumber.trim().uppercase()
        vehicleDao.updateVehicle(
            vehicle.copy(
                registrationNumber = cleanReg,
                flatNumber = vehicle.flatNumber.trim().uppercase()
            )
        )
    }

    suspend fun deleteVehicle(vehicle: VehicleEntity) {
        vehicleDao.deleteVehicle(vehicle)
    }

    suspend fun deleteVehicleById(id: Long) {
        vehicleDao.deleteVehicleById(id)
    }

    /**
     * Deduplicated restore:
     * - If replaceAll is true: clears table, then inserts unique records.
     * - If replaceAll is false (Merge): updates matching registration numbers and inserts only new ones, preventing duplicates.
     */
    suspend fun restoreVehicles(vehicles: List<VehicleEntity>, replaceAll: Boolean) {
        val distinctIncoming = vehicles
            .filter { it.registrationNumber.isNotBlank() && it.flatNumber.isNotBlank() }
            .distinctBy { it.registrationNumber.trim().uppercase() }

        if (replaceAll) {
            vehicleDao.clearAll()
            val prepared = distinctIncoming.map {
                it.copy(
                    id = 0L,
                    registrationNumber = it.registrationNumber.trim().uppercase(),
                    flatNumber = it.flatNumber.trim().uppercase()
                )
            }
            vehicleDao.insertVehicles(prepared)
        } else {
            val existingList = vehicleDao.getAllVehiclesList()
            val existingMap = existingList.associateBy { it.registrationNumber.trim().uppercase() }

            val toInsert = mutableListOf<VehicleEntity>()
            for (incoming in distinctIncoming) {
                val key = incoming.registrationNumber.trim().uppercase()
                val cleanFlat = incoming.flatNumber.trim().uppercase()
                val existing = existingMap[key]
                if (existing != null) {
                    // Update existing record in place
                    val updated = incoming.copy(
                        id = existing.id,
                        registrationNumber = key,
                        flatNumber = cleanFlat
                    )
                    vehicleDao.updateVehicle(updated)
                } else {
                    toInsert.add(
                        incoming.copy(
                            id = 0L,
                            registrationNumber = key,
                            flatNumber = cleanFlat
                        )
                    )
                }
            }
            if (toInsert.isNotEmpty()) {
                vehicleDao.insertVehicles(toInsert)
            }
        }
    }

    /**
     * Cleans up any existing duplicate entries in the database based on registrationNumber.
     * Keeps the latest record and removes older duplicate rows.
     */
    suspend fun deduplicateExistingVehicles(): Int {
        val all = vehicleDao.getAllVehiclesList()
        val seen = mutableSetOf<String>()
        val idsToDelete = mutableListOf<Long>()

        for (v in all) {
            val key = v.registrationNumber.trim().uppercase()
            if (key in seen) {
                idsToDelete.add(v.id)
            } else {
                seen.add(key)
            }
        }

        if (idsToDelete.isNotEmpty()) {
            vehicleDao.deleteVehiclesByIds(idsToDelete)
        }
        return idsToDelete.size
    }

    suspend fun clearAllVehicles() {
        vehicleDao.clearAll()
    }

    suspend fun seedInitialDataIfNeeded() {
        // Starts clean, automatically runs deduplication if needed
        deduplicateExistingVehicles()
    }
}
