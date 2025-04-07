package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.laforest.projecttracker.adapters.ScanDetails
import com.laforest.projecttracker.entity.ScanWithEmployee
import com.laforest.projecttracker.entity.Scans

@Dao
interface ScanDao {
    @Query("INSERT INTO Scans(EmplNo, CardNo, JobNo, DashNo, StageNo, Status, RecDateTime, DeviceID, SyncStatus, InCharge) " +
            "VALUES (:emplNo, :cardNo, :jobNo, :dashNo, :stageNo, :status, :recDateTime, :deviceID, :syncStatus, :inCharge)")
    suspend fun insertScans(emplNo :Int, cardNo :Int, jobNo :Int, dashNo :Int, stageNo :Int, status :String, recDateTime :String,
                            deviceID: Int, syncStatus: Int, inCharge: Int)

    @Query("UPDATE Scans SET SyncStatus = :syncStatus  WHERE id = :scanId")
    suspend fun updateScan(scanId: Long, syncStatus: Int)

    @Insert
    suspend fun addNewScan(scan: Scans): Long

    @Query("SELECT * FROM Scans WHERE id = :scanId LIMIT 1")
    suspend fun getScanById(scanId: Long): Scans?

    @Query("SELECT EXISTS(SELECT 1 FROM Scans WHERE CardNo = :cardNo AND JobNo = :jobID " +
            "AND DashNo = :dashId AND StageNo = :stageId AND Status = :status)")
    suspend fun scanExistForUser(cardNo: Int, jobID: Int, dashId: Int, stageId: Int, status: String): Boolean

    @Query("SELECT EXISTS(SELECT 1 FROM Scans WHERE CardNo = :cardNo AND JobNo = :jobID " +
            "AND DashNo = :dashId AND StageNo = :stageId AND InCharge = 1)")
    suspend fun userIsInCharge(cardNo: Int, jobID: Int, dashId: Int, stageId: Int): Boolean

    @Query("""
    SELECT COUNT(*) FROM Scans 
    WHERE JobNo = :jobID 
    AND DashNo = :dashId 
    AND StageNo = :stageId 
    AND Status = :status 
    AND date(RecDateTime) = date('now') 
    AND time(RecDateTime) BETWEEN '07:00:00' AND '20:00:00'
""")
    suspend fun getTodayScansCount(jobID: Int, dashId: Int, stageId: Int, status: String): Int
    suspend fun hasTodayScans(jobID: Int, dashId: Int, stageId: Int, status: String): Boolean {
        return getTodayScansCount(jobID, dashId, stageId, status) > 1
    }

    @Query("SELECT * FROM Scans WHERE JobNo = :jobID AND DashNo = :dashId AND StageNo = :stageId " +
            "AND Status = :status AND date(RecDateTime) = date('now') " +
            "AND time(RecDateTime) BETWEEN '07:00:00' AND '20:00:00'")
    suspend fun getTodayScansWithinWorkingHours(jobID: Int, dashId: Int, stageId: Int, status: String): List<Scans>

    @Query("UPDATE Scans SET InCharge = :inCharge  WHERE JobNo = :jobID " +
            "AND DashNo = :dashId AND StageNo = :stageId AND Status = :status AND CardNo = :cardNo")
    suspend fun updateScanInCharge(cardNo: Int, jobID: Int, dashId: Int, stageId: Int, status: String, inCharge: Int)

    @Query("""
        SELECT s1.CardNo 
        FROM Scans s1
        WHERE s1.JobNo = :jobID 
        AND s1.DashNo = :dashId 
        AND s1.StageNo = :stageId 
        AND s1.Status = 'IN' 
        AND date(s1.RecDateTime) = date('now') 
        AND time(s1.RecDateTime) BETWEEN '07:00:00' AND '20:00:00'
        AND InCharge = :inCharge
        AND NOT EXISTS (
            SELECT 1 FROM Scans s2 
            WHERE s2.CardNo = s1.CardNo 
            AND s2.Status IN ('OUT', 'SWITCH', 'DONE') 
            AND date(s2.RecDateTime) = date('now') 
            AND time(s2.RecDateTime) BETWEEN '07:00:00' AND '20:00:00'
        )
    """)
    fun getListOfUsersWhoSignIn(jobID: Int, dashId: Int, stageId: Int, inCharge: Int): List<Int>

    @Query("SELECT * FROM Scans WHERE SyncStatus = :syncStatus")
    suspend fun getUnSyncScans(syncStatus: Int): List<Scans>

    @Query("DELETE FROM Scans")
    suspend fun clearScansTable()

    @Query("DELETE FROM Scans WHERE SyncStatus = :syncStatus")
    suspend fun deleteOldRecords(syncStatus: Int)

    @Query("DELETE FROM Scans WHERE SyncStatus = :syncStatus AND CardNo = :cardNo AND JobNo = :jobNo AND DashNo = :dashNo AND StageNo = :stageNo")
    suspend fun deleteScanRecords(syncStatus: Int, cardNo: Int, jobNo: Int, dashNo: Int, stageNo: Int)

    @Query("""
    SELECT * FROM Scans
    WHERE JobNo = :jobID
    AND DashNo = :dashId
    AND StageNo = :stageId
    AND Status = 'IN'
    AND date(RecDateTime) = date('now')
    AND time(RecDateTime) BETWEEN '07:00:00' AND '20:00:00'
    AND NOT EXISTS (
        SELECT 1 FROM Scans s2 
        WHERE s2.CardNo = Scans.CardNo 
        AND s2.Status IN ('OUT', 'SWITCH', 'DONE') 
        AND date(s2.RecDateTime) = date('now') 
        AND time(s2.RecDateTime) BETWEEN '07:00:00' AND '20:00:00'
    )
""")
    suspend fun getScansToUpdate(jobID: Int, dashId: Int, stageId: Int): List<Scans>

    @Update
    suspend fun updateScans(scans: List<Scans>)

    @Query("""
    UPDATE Scans 
    SET Status = :status 
    WHERE JobNo = :jobID 
    AND DashNo = :dashId 
    AND StageNo = :stageId 
    AND Status = 'IN' 
    AND date(RecDateTime) = date('now') 
    AND time(RecDateTime) BETWEEN '07:00:00' AND '20:00:00'
    AND NOT EXISTS (
        SELECT 1 FROM Scans s2 
        WHERE s2.CardNo = Scans.CardNo 
        AND s2.Status IN ('OUT', 'SWITCH', 'DONE') 
        AND date(s2.RecDateTime) = date('now') 
        AND time(s2.RecDateTime) BETWEEN '07:00:00' AND '20:00:00'
    )
""")
    suspend fun batchUpdateScans(jobID: Int, dashId: Int, stageId: Int, status: String): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun batchInsertScans(scans: List<Scans>): List<Long>


    @Query("""
        SELECT 
            s.JobNo,
            s.DashNo,
            s.StageNo,
            s.EmplNo
        FROM Scans s
        INNER JOIN Employee e
        ON s.CardNo = e.CardNumber
        WHERE e.CardNumber = :cardNumber 
        AND s.Status = :status 
        AND e.Enabled = 1
        LIMIT 1
    """)
    suspend fun getScanDetailsByCardNumber(cardNumber: String, status: String): ScanDetails?

    @Query("""
        SELECT 
        s1.*, 
        e.*, 
        j.JobName, 
        d.DashName, 
        st.StageName
    FROM Scans s1
    JOIN Employee e ON s1.CardNo = CAST(e.CardNumber AS INT)
    JOIN Job j ON s1.JobNo = j.JobID
    JOIN Dash d ON s1.DashNo = d.DashID
    JOIN Stage st ON s1.StageNo = st.StageID
    WHERE s1.Status = 'IN'
      AND date(s1.RecDateTime) = date('now')
      AND time(s1.RecDateTime) BETWEEN '07:00:00' AND '20:00:00'
      AND s1.DeviceID = :deviceId
""")
    suspend fun getScansWithEmployeeByDevice(
        deviceId: Int
    ): List<ScanWithEmployee>

}