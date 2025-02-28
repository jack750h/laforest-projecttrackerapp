package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query
import com.laforest.projecttracker.entity.Employee

@Dao
interface EmployeeDao {
    @Query("INSERT INTO Employee(EmployeeID, FirstName, LastName, FullName, CardNumber, Enabled) VALUES (:empId, :fname, :lname, :fullname, :cardNo, :enabled)")
    suspend fun insertEmployee(empId: Int, fname: String, lname: String, fullname: String, cardNo: String, enabled: Boolean)

    @Query("UPDATE Employee SET FirstName = :fname, LastName = :lname, FullName = :fullname, CardNumber = :cardNo, Enabled = :enabled WHERE EmployeeID = :empId")
    suspend fun updateEmployee(empId: Int, fname: String, lname: String, fullname: String, cardNo: String, enabled: Boolean)

    @Query("SELECT EXISTS(SELECT 1 FROM Employee WHERE EmployeeID = :empId)")
    suspend fun employeeExists(empId: Int): Boolean

    @Query("SELECT * FROM Employee")
    suspend fun getAllEmployee(): List<Employee>

    @Query("SELECT * FROM Employee WHERE CardNumber = :cardNo")
    suspend fun getEmployeeByCard(cardNo: String): Employee?
}