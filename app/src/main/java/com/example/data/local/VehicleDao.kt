package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.VehicleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM society_vehicles ORDER BY id DESC")
    fun getAllVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM society_vehicles ORDER BY id DESC")
    suspend fun getAllVehiclesList(): List<VehicleEntity>

    @Query("""
        SELECT * FROM society_vehicles 
        WHERE registrationNumber LIKE '%' || :query || '%' 
           OR flatNumber LIKE '%' || :query || '%'
           OR ownerName LIKE '%' || :query || '%'
           OR contactNumber LIKE '%' || :query || '%'
           OR alternateContactNumber LIKE '%' || :query || '%'
           OR parkingSlot LIKE '%' || :query || '%'
           OR makeModel LIKE '%' || :query || '%'
        ORDER BY id DESC
    """)
    fun searchVehicles(query: String): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM society_vehicles WHERE id = :id")
    suspend fun getVehicleById(id: Long): VehicleEntity?

    @Query("SELECT * FROM society_vehicles WHERE UPPER(TRIM(registrationNumber)) = UPPER(TRIM(:reg)) LIMIT 1")
    suspend fun getVehicleByRegistration(reg: String): VehicleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicles(vehicles: List<VehicleEntity>)

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity)

    @Delete
    suspend fun deleteVehicle(vehicle: VehicleEntity)

    @Query("DELETE FROM society_vehicles WHERE id = :id")
    suspend fun deleteVehicleById(id: Long)

    @Query("DELETE FROM society_vehicles WHERE id IN (:ids)")
    suspend fun deleteVehiclesByIds(ids: List<Long>)

    @Query("SELECT COUNT(*) FROM society_vehicles")
    fun getVehicleCount(): Flow<Int>

    @Query("DELETE FROM society_vehicles")
    suspend fun clearAll()
}
