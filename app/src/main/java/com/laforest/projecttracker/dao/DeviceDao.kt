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
}