package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query
import com.laforest.projecttracker.entity.Devices
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {
    @Query("INSERT INTO Devices(DeviceSerialNo, Name, IP) " +
            "VALUES (:deviceSerialNo, :name, :ip)")
    suspend fun insertDevice(deviceSerialNo: String, name: String,
                             ip: String)

    @Query("UPDATE Devices SET DeviceSerialNo = :deviceSerialNo, IP = :ip WHERE id = :deviceId")
    suspend fun updateDevice(deviceId: Int, deviceSerialNo: String, ip: String)

    @Query("SELECT EXISTS(SELECT 1 FROM Devices WHERE id = :deviceId)")
    suspend fun deviceExist(deviceId: Int): Boolean

    @Query("SELECT * FROM Devices ORDER BY id DESC")
    suspend fun selectDevice(): List<Devices>

    @Query("SELECT * FROM Devices WHERE DeviceSerialNo = :serial LIMIT 1")
    suspend  fun getDevice(serial: String): Devices?

    @Query("SELECT EXISTS(SELECT 1 FROM Devices WHERE DeviceSerialNo = :serial)")
    suspend fun deviceSerialExist(serial: String): Boolean

    //for fuzzy matching search
    @Query("SELECT * FROM Devices WHERE LOWER(Name) LIKE '%' || LOWER(:name) || '%' AND id != :id")
    suspend fun getSimilarDeviceNames(name: String, id: Int): List<Devices>

    @Query("SELECT * FROM Devices WHERE id != :id")
    suspend fun getAllOtherDevices(id: Int): List<Devices>

    @Query("SELECT * FROM Devices")
    suspend fun getAllDevices(): List<Devices>

    @Query("SELECT * FROM Devices WHERE LOWER(Name) LIKE '%' || LOWER(:name) || '%'")
    suspend fun getSimilarDeviceNames(name: String): List<Devices>

}